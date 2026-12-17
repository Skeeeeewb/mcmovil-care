package com.example.mcmovilapi.config;

import com.example.mcmovilapi.domain.Rol;
import com.example.mcmovilapi.domain.Usuario;
import com.example.mcmovilapi.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DatosInicialesConfig {

    @Bean
    CommandLineRunner cargarUsuariosDemo(UsuarioRepository usuarioRepository) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            crearSiNoExiste(usuarioRepository, encoder, "Cliente Demo", "cliente@mcmovil.cl", "Cliente123", Rol.CLIENTE);
            crearSiNoExiste(usuarioRepository, encoder, "Tecnico Demo", "tecnico@mcmovil.cl", "Tecnico123", Rol.TECNICO);
            crearSiNoExiste(usuarioRepository, encoder, "Supervisor Demo", "supervisor@mcmovil.cl", "Supervisor123", Rol.SUPERVISOR);
            crearSiNoExiste(usuarioRepository, encoder, "Admin Demo", "admin@mcmovil.cl", "Admin123", Rol.ADMIN);
        };
    }

    private void crearSiNoExiste(UsuarioRepository repo, BCryptPasswordEncoder encoder,
                                 String nombre, String email, String password, Rol rol) {
        if (repo.existsByEmailIgnoreCase(email)) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPasswordHash(encoder.encode(password));
        usuario.setRol(rol);
        usuario.setActivo(true);
        repo.save(usuario);
    }
}
