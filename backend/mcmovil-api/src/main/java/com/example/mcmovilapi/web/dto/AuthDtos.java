package com.example.mcmovilapi.web.dto;

import com.example.mcmovilapi.domain.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record RegistroRequest(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            @Email(message = "El correo no es válido") @NotBlank(message = "El correo es obligatorio") String email,
            @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password
    ) {}

    public record LoginRequest(
            @Email(message = "El correo no es válido") @NotBlank(message = "El correo es obligatorio") String email,
            @NotBlank(message = "La contraseña es obligatoria") String password
    ) {}

    public record RecuperarPasswordRequest(
            @Email(message = "El correo no es válido") @NotBlank(message = "El correo es obligatorio") String email
    ) {}

    public record RestablecerPasswordRequest(
            @Email(message = "El correo no es válido") @NotBlank(message = "El correo es obligatorio") String email,
            @NotBlank(message = "El código es obligatorio") String codigo,
            @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String nuevaPassword
    ) {}

    public record AuthResponse(String token, UsuarioResponse usuario) {}

    public record UsuarioResponse(Long id, String nombre, String email, Rol rol) {}

    public record MensajeResponse(String mensaje, String codigoDemo) {
        public MensajeResponse(String mensaje) {
            this(mensaje, null);
        }
    }

    public record PerfilUpdateRequest(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            @Email(message = "El correo no es válido") @NotBlank(message = "El correo es obligatorio") String email
    ) {}

    public record CambioRolRequest(
            @NotBlank(message = "El rol es obligatorio") String rol
    ) {}
}
