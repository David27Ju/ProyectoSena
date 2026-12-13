package com.mucraft.controlador;

import com.mucraft.modelo.dto.*;
import com.mucraft.servicio.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión de usuarios, roles y perfil propio (RF-01..RF-07, RF-26).
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/catalogos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<CatalogosUsuarioDTO> obtenerCatalogos() {
        return ResponseEntity.ok(usuarioService.obtenerCatalogos());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<UsuarioDetalleDTO>> buscarUsuarios(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Integer idTipoDocumento,
            @RequestParam(required = false) String numeroDocumento,
            @RequestParam(required = false) String telefono,
            @RequestParam(required = false) String correo,
            @RequestParam(required = false) Integer idRol,
            @RequestParam(required = false) Integer idEstado) {
        return ResponseEntity.ok(usuarioService.buscarUsuarios(
                nombre, idTipoDocumento, numeroDocumento, telefono, correo, idRol, idEstado));
    }

    @GetMapping("/{idTipoDocumento}/{numeroDocumento}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioDetalleDTO> obtenerDetalle(
            @PathVariable Integer idTipoDocumento,
            @PathVariable String numeroDocumento) {
        return ResponseEntity.ok(usuarioService.obtenerDetalle(idTipoDocumento, numeroDocumento));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioDetalleDTO> crearUsuario(@Valid @RequestBody UsuarioCreateDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crearUsuario(request));
    }

    @PutMapping("/{idTipoDocumento}/{numeroDocumento}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioDetalleDTO> actualizarDatos(
            @PathVariable Integer idTipoDocumento,
            @PathVariable String numeroDocumento,
            @Valid @RequestBody UsuarioUpdateDTO request) {
        return ResponseEntity.ok(usuarioService.actualizarDatos(idTipoDocumento, numeroDocumento, request));
    }

    @PatchMapping("/{idTipoDocumento}/{numeroDocumento}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioDetalleDTO> cambiarEstado(
            @PathVariable Integer idTipoDocumento,
            @PathVariable String numeroDocumento,
            @Valid @RequestBody CambioEstadoDTO request) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(idTipoDocumento, numeroDocumento, request));
    }

    @PatchMapping("/{idTipoDocumento}/{numeroDocumento}/rol")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioDetalleDTO> cambiarRol(
            @PathVariable Integer idTipoDocumento,
            @PathVariable String numeroDocumento,
            @Valid @RequestBody CambioRolDTO request) {
        return ResponseEntity.ok(usuarioService.cambiarRol(idTipoDocumento, numeroDocumento, request));
    }

    @PatchMapping("/perfil/contrasena")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> cambiarContrasenaPropia(
            Authentication authentication,
            @Valid @RequestBody CambioContrasenaDTO request) {
        usuarioService.cambiarContrasenaPropia(authentication.getName(), request);
        return ResponseEntity.ok(Map.of(
                "message", "Contraseña actualizada correctamente. Debe iniciar sesión nuevamente."
        ));
    }
}
