package com.example.mcmovilapi.web;

import com.example.mcmovilapi.service.AuthService;
import com.example.mcmovilapi.web.dto.AuthDtos.CambioRolRequest;
import com.example.mcmovilapi.web.dto.AuthDtos.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final AuthService authService;

    public UsuarioController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return authService.listarUsuarios();
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRolRequest request) {
        return authService.cambiarRol(id, request.rol());
    }
}
