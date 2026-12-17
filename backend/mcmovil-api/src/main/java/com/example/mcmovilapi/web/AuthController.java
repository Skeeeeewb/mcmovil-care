package com.example.mcmovilapi.web;

import com.example.mcmovilapi.domain.Usuario;
import com.example.mcmovilapi.service.AuthService;
import com.example.mcmovilapi.web.dto.AuthDtos.AuthResponse;
import com.example.mcmovilapi.web.dto.AuthDtos.LoginRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.MensajeResponse;
import com.example.mcmovilapi.web.dto.AuthDtos.PerfilUpdateRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RecuperarPasswordRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RegistroRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.RestablecerPasswordRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.UsuarioResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public MensajeResponse logout(HttpServletRequest request) {
        authService.logout(AuthTokenResolver.extraerToken(request));
        return new MensajeResponse("Sesión cerrada");
    }

    @PostMapping("/recuperar")
    public MensajeResponse recuperar(@Valid @RequestBody RecuperarPasswordRequest request) {
        return authService.solicitarRecuperacion(request);
    }

    @PostMapping("/restablecer")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerPasswordRequest request) {
        return authService.restablecerPassword(request);
    }

    @GetMapping("/perfil")
    public UsuarioResponse perfil(HttpServletRequest request) {
        Usuario usuario = (Usuario) request.getAttribute(AuthInterceptor.USUARIO_ATTR);
        return authService.perfil(usuario);
    }

    @PutMapping("/perfil")
    public UsuarioResponse actualizarPerfil(HttpServletRequest request,
                                            @Valid @RequestBody PerfilUpdateRequest body) {
        Usuario usuario = (Usuario) request.getAttribute(AuthInterceptor.USUARIO_ATTR);
        return authService.actualizarPerfil(usuario, body);
    }
}
