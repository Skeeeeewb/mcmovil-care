package com.example.mcmovilapi.web;

import com.example.mcmovilapi.domain.Rol;
import com.example.mcmovilapi.domain.Usuario;
import com.example.mcmovilapi.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USUARIO_ATTR = "usuarioAutenticado";

    private final AuthService authService;

    private final Map<String, List<Rol>> reglas = Map.ofEntries(
            Map.entry("GET:/api/equipos", List.of(Rol.CLIENTE, Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("GET:/api/atenciones", List.of(Rol.CLIENTE, Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("GET:/api/solicitudes", List.of(Rol.CLIENTE, Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("POST:/api/solicitudes", List.of(Rol.CLIENTE, Rol.ADMIN)),
            Map.entry("PUT:/api/solicitudes", List.of(Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("DELETE:/api/solicitudes", List.of(Rol.ADMIN)),
            Map.entry("POST:/api/equipos", List.of(Rol.ADMIN)),
            Map.entry("PUT:/api/equipos", List.of(Rol.ADMIN, Rol.SUPERVISOR)),
            Map.entry("DELETE:/api/equipos", List.of(Rol.ADMIN)),
            Map.entry("POST:/api/atenciones", List.of(Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("PUT:/api/atenciones", List.of(Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("DELETE:/api/atenciones", List.of(Rol.ADMIN)),
            Map.entry("GET:/api/atenciones/*/decision", List.of(Rol.CLIENTE, Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("PUT:/api/atenciones/*/decision", List.of(Rol.CLIENTE, Rol.TECNICO, Rol.SUPERVISOR, Rol.ADMIN)),
            Map.entry("GET:/api/usuarios", List.of(Rol.ADMIN)),
            Map.entry("PUT:/api/usuarios", List.of(Rol.ADMIN))
    );

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !path.startsWith("/api/")) {
            return true;
        }
        if (path.startsWith("/api/auth/login") || path.startsWith("/api/auth/register")
                || path.startsWith("/api/auth/recuperar") || path.startsWith("/api/auth/restablecer")) {
            return true;
        }

        Usuario usuario = authService.obtenerUsuarioPorToken(AuthTokenResolver.extraerToken(request));
        request.setAttribute(USUARIO_ATTR, usuario);

        // perfil propio: cualquier usuario autenticado
        if (path.startsWith("/api/auth/perfil")) {
            return true;
        }

        List<Rol> permitidos = reglaPara(request.getMethod(), path);
        if (permitidos == null) {
            return true; // endpoints no listados: solo requieren autenticación
        }
        if (!permitidos.contains(usuario.getRol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permisos para esta acción");
        }
        return true;
    }

    private List<Rol> reglaPara(String metodo, String path) {
        String clave = metodo.toUpperCase() + ":" + normalizar(path);
        List<Rol> exacta = reglas.get(clave);
        if (exacta != null) return exacta;
        // reglas por prefijo (IDs)
        for (Map.Entry<String, List<Rol>> entry : reglas.entrySet()) {
            if (clave.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String normalizar(String path) {
        // recorta IDs numéricos al final para comparar por prefijo
        return path.replaceAll("/\\d+$", "").replaceAll("/\\d+/", "/");
    }
}
