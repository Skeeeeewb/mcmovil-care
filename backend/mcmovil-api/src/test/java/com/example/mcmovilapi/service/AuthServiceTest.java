package com.example.mcmovilapi.service;

import com.example.mcmovilapi.domain.RecuperacionPassword;
import com.example.mcmovilapi.domain.Rol;
import com.example.mcmovilapi.domain.Sesion;
import com.example.mcmovilapi.domain.Usuario;
import com.example.mcmovilapi.repository.RecuperacionPasswordRepository;
import com.example.mcmovilapi.repository.SesionRepository;
import com.example.mcmovilapi.repository.UsuarioRepository;
import com.example.mcmovilapi.web.dto.AuthDtos.LoginRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RecuperarPasswordRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RegistroRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RestablecerPasswordRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private SesionRepository sesionRepository;
    @Mock
    private RecuperacionPasswordRepository recuperacionRepository;

    @InjectMocks
    private AuthService authService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void registrarCreaUsuarioClienteYSesion() {
        when(usuarioRepository.existsByEmailIgnoreCase("nuevo@mcmovil.cl")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(sesionRepository.save(any(Sesion.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = authService.registrar(new RegistroRequest("Nuevo", "nuevo@mcmovil.cl", "secreto123"));

        assertNotNull(respuesta.token());
        assertEquals(Rol.CLIENTE, respuesta.usuario().rol());
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertTrue(encoder.matches("secreto123", captor.getValue().getPasswordHash()));
    }

    @Test
    void registrarCorreoDuplicadoLanza400() {
        when(usuarioRepository.existsByEmailIgnoreCase("existe@mcmovil.cl")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.registrar(new RegistroRequest("X", "existe@mcmovil.cl", "secreto123")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void loginValidoDevuelveToken() {
        Usuario usuario = new Usuario(1L, "Admin", "admin@mcmovil.cl", encoder.encode("Admin123"), Rol.ADMIN, true);
        when(usuarioRepository.findByEmailIgnoreCase("admin@mcmovil.cl")).thenReturn(Optional.of(usuario));
        when(sesionRepository.save(any(Sesion.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = authService.login(new LoginRequest("admin@mcmovil.cl", "Admin123"));

        assertEquals("admin@mcmovil.cl", respuesta.usuario().email());
        assertFalse(respuesta.token().isBlank());
    }

    @Test
    void loginInvalidoLanza401() {
        Usuario usuario = new Usuario(1L, "Admin", "admin@mcmovil.cl", encoder.encode("Admin123"), Rol.ADMIN, true);
        when(usuarioRepository.findByEmailIgnoreCase("admin@mcmovil.cl")).thenReturn(Optional.of(usuario));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("admin@mcmovil.cl", "mala")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void solicitarRecuperacionGeneraCodigoDemo() {
        Usuario usuario = new Usuario(2L, "Cliente", "cliente@mcmovil.cl", encoder.encode("Cliente123"), Rol.CLIENTE, true);
        when(usuarioRepository.findByEmailIgnoreCase("cliente@mcmovil.cl")).thenReturn(Optional.of(usuario));
        when(recuperacionRepository.save(any(RecuperacionPassword.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = authService.solicitarRecuperacion(new RecuperarPasswordRequest("cliente@mcmovil.cl"));

        assertNotNull(respuesta.codigoDemo());
        assertEquals(6, respuesta.codigoDemo().length());
        verify(recuperacionRepository).save(any(RecuperacionPassword.class));
    }

    @Test
    void restablecerPasswordConCodigoValidoActualizaClave() {
        Usuario usuario = new Usuario(2L, "Cliente", "cliente@mcmovil.cl", encoder.encode("Cliente123"), Rol.CLIENTE, true);
        RecuperacionPassword rec = new RecuperacionPassword(usuario, "123456", LocalDateTime.now().plusMinutes(10));
        when(usuarioRepository.findByEmailIgnoreCase("cliente@mcmovil.cl")).thenReturn(Optional.of(usuario));
        when(recuperacionRepository.findTopByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(usuario, "123456"))
                .thenReturn(Optional.of(rec));
        when(recuperacionRepository.save(any(RecuperacionPassword.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = authService.restablecerPassword(new RestablecerPasswordRequest("cliente@mcmovil.cl", "123456", "Nueva123"));

        assertEquals("Contraseña actualizada correctamente", respuesta.mensaje());
        assertTrue(encoder.matches("Nueva123", usuario.getPasswordHash()));
        assertTrue(rec.isUsado());
    }

    @Test
    void restablecerPasswordCodigoExpiradoLanza400() {
        Usuario usuario = new Usuario(2L, "Cliente", "cliente@mcmovil.cl", encoder.encode("Cliente123"), Rol.CLIENTE, true);
        RecuperacionPassword rec = new RecuperacionPassword(usuario, "123456", LocalDateTime.now().minusMinutes(1));
        when(usuarioRepository.findByEmailIgnoreCase("cliente@mcmovil.cl")).thenReturn(Optional.of(usuario));
        when(recuperacionRepository.findTopByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(usuario, "123456"))
                .thenReturn(Optional.of(rec));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.restablecerPassword(new RestablecerPasswordRequest("cliente@mcmovil.cl", "123456", "Nueva123")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void cambiarRolActualizaUsuario() {
        Usuario usuario = new Usuario(3L, "Cliente", "cliente@mcmovil.cl", encoder.encode("Cliente123"), Rol.CLIENTE, true);
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = authService.cambiarRol(3L, "TECNICO");

        assertEquals(Rol.TECNICO, respuesta.rol());
        verify(usuarioRepository).save(usuario);
    }
}
