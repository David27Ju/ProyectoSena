package com.mucraft.controlador;

import com.mucraft.modelo.dto.LoginRequestDTO;
import com.mucraft.modelo.dto.LoginResponseDTO;
import com.mucraft.modelo.dto.TipoDocumentoDTO;
import com.mucraft.servicio.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la autenticación y gestión de sesión de Mucraft (RF-25, RF-06, RNF-03).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/tipos-documento")
    public ResponseEntity<List<TipoDocumentoDTO>> listarTiposDocumento() {
        return ResponseEntity.ok(authService.listarTiposDocumento());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.autenticar(request));
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponseDTO> sesionActual(
            Authentication authentication,
            HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = (authHeader != null && authHeader.startsWith("Bearer "))
                ? authHeader.substring(7)
                : "";
        return ResponseEntity.ok(authService.obtenerSesionActual(authentication.getName(), token));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refrescarSesion(Authentication authentication) {
        return ResponseEntity.ok(authService.refrescarSesion(authentication.getName()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Sesión cerrada correctamente."));
    }
}
