package com.example.mcmovilapi.service;

import com.example.mcmovilapi.domain.RecuperacionPassword;
import com.example.mcmovilapi.domain.Rol;
import com.example.mcmovilapi.domain.Sesion;
import com.example.mcmovilapi.domain.Usuario;
import com.example.mcmovilapi.repository.RecuperacionPasswordRepository;
import com.example.mcmovilapi.repository.SesionRepository;
import com.example.mcmovilapi.repository.UsuarioRepository;
import com.example.mcmovilapi.web.dto.AuthDtos.AuthResponse;
import com.example.mcmovilapi.web.dto.AuthDtos.LoginRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.MensajeResponse;
import com.example.mcmovilapi.web.dto.AuthDtos.PerfilUpdateRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RecuperarPasswordRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RegistroRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RestablecerPasswordRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.UsuarioResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private static final int HORAS_SESION = 8;
    private static final int MINUTOS_CODIGO = 15;

    private final UsuarioRepository usuarioRepository;
    private final SesionRepository sesionRepository;
    private final RecuperacionPasswordRepository recuperacionRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UsuarioRepository usuarioRepository,
                       SesionRepository sesionRepository,
                       RecuperacionPasswordRepository recuperacionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.sesionRepository = sesionRepository;
        this.recuperacionRepository = recuperacionRepository;
    }

    public AuthResponse registrar(RegistroRequest request) {
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya está registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);
        usuario = usuarioRepository.save(usuario);
        return crearSesion(usuario);
    }

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(normalizarEmail(request.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
        if (!usuario.isActivo() || !passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
        return crearSesion(usuario);
    }

    public void logout(String token) {
        if (token != null && !token.isBlank()) {
            sesionRepository.deleteById(token);
        }
    }

    public Usuario obtenerUsuarioPorToken(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida");
        }
        Sesion sesion = sesionRepository.findById(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida"));
        if (sesion.getExpiraEn().isBefore(LocalDateTime.now())) {
            sesionRepository.deleteById(token);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión expiró");
        }
        Usuario usuario = sesion.getUsuario();
        if (!usuario.isActivo()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuario inactivo");
        }
        return usuario;
    }

    public UsuarioResponse perfil(Usuario usuario) {
        return toResponse(usuario);
    }

    public UsuarioResponse actualizarPerfil(Usuario usuario, PerfilUpdateRequest request) {
        String email = normalizarEmail(request.email());
        boolean emailOcupado = usuarioRepository.findByEmailIgnoreCase(email)
                .filter(otro -> !otro.getId().equals(usuario.getId()))
                .isPresent();
        if (emailOcupado) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya está registrado");
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        return toResponse(usuarioRepository.save(usuario));
    }

    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponse cambiarRol(Long id, String rolTexto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        try {
            usuario.setRol(Rol.valueOf(rolTexto.trim().toUpperCase(Locale.ROOT)));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol inválido");
        }
        return toResponse(usuarioRepository.save(usuario));
    }

    public MensajeResponse solicitarRecuperacion(RecuperarPasswordRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(normalizarEmail(request.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un usuario con ese correo"));
        String codigo = String.valueOf(100000 + new java.security.SecureRandom().nextInt(900000));
        RecuperacionPassword recuperacion = new RecuperacionPassword(usuario, codigo,
                LocalDateTime.now().plusMinutes(MINUTOS_CODIGO));
        recuperacionRepository.save(recuperacion);
        // P1 académica: no hay SMTP; se devuelve código demo para prueba local/defensa.
        return new MensajeResponse("Código de recuperación generado. En producción se enviaría por correo.", codigo);
    }

    public MensajeResponse restablecerPassword(RestablecerPasswordRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(normalizarEmail(request.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un usuario con ese correo"));
        RecuperacionPassword recuperacion = recuperacionRepository
                .findTopByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(usuario, request.codigo().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de recuperación inválido"));
        if (recuperacion.getExpiraEn().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código de recuperación expiró");
        }
        recuperacion.setUsado(true);
        recuperacionRepository.save(recuperacion);
        usuario.setPasswordHash(passwordEncoder.encode(request.nuevaPassword()));
        usuarioRepository.save(usuario);
        return new MensajeResponse("Contraseña actualizada correctamente");
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }

    private AuthResponse crearSesion(Usuario usuario) {
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        Sesion sesion = new Sesion(token, usuario, LocalDateTime.now().plusHours(HORAS_SESION));
        sesionRepository.save(sesion);
        return new AuthResponse(token, toResponse(usuario));
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
