package com.mucraft.servicio;

import com.mucraft.config.JwtService;
import com.mucraft.modelo.Usuario;
import com.mucraft.modelo.UsuarioId;
import com.mucraft.modelo.dto.LoginRequestDTO;
import com.mucraft.modelo.dto.LoginResponseDTO;
import com.mucraft.modelo.dto.MenuItemDTO;
import com.mucraft.modelo.dto.TipoDocumentoDTO;
import com.mucraft.modelo.dto.UsuarioSesionDTO;
import com.mucraft.repositorio.TipoDocumentoRepository;
import com.mucraft.repositorio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de negocio para autenticación, prevención de fuerza bruta y gestión de sesión (RF-25, RNF-03, RNF-05).
 */
@Service
public class AuthService {

    private static final String MENSAJE_CREDENCIALES_INVALIDAS =
            "Credenciales inválidas. Verifique sus datos e intente nuevamente.";
    private static final String MENSAJE_USUARIO_BLOQUEADO_ADMIN =
            "Acceso denegado. Su usuario se encuentra inactivo";

    private final UsuarioRepository usuarioRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MenuService menuService;
    private final int maxFailedAttempts;
    private final long lockDurationMinutes;

    public AuthService(
            UsuarioRepository usuarioRepository,
            TipoDocumentoRepository tipoDocumentoRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            MenuService menuService,
            @Value("${mucraft.security.auth.max-failed-attempts:5}") int maxFailedAttempts,
            @Value("${mucraft.security.auth.lock-duration-minutes:15}") long lockDurationMinutes) {
        this.usuarioRepository = usuarioRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.menuService = menuService;
        this.maxFailedAttempts = maxFailedAttempts;
        this.lockDurationMinutes = lockDurationMinutes;
    }

    /**
     * Obtiene el catálogo ordenado de tipos de documento para el formulario de login.
     */
    @Transactional(readOnly = true)
    public List<TipoDocumentoDTO> listarTiposDocumento() {
        return tipoDocumentoRepository.findAllByOrderByIdTipoDocumentoAsc()
                .stream()
                .map(td -> new TipoDocumentoDTO(td.getIdTipoDocumento(), td.getNombreTipoDocumento()))
                .toList();
    }

    /**
     * Valida identidad por combinación exacta de Tipo + Número de Documento y contraseña BCrypt.
     * Persiste intentos fallidos y bloqueos temporales aun cuando lanza AutenticacionException.
     */
    @Transactional(noRollbackFor = AutenticacionException.class)
    public LoginResponseDTO autenticar(LoginRequestDTO request) {
        String numeroDocumento = request.numeroDocumento().trim();
        Usuario usuario = usuarioRepository
                .buscarPorDocumento(request.idTipoDocumento(), numeroDocumento)
                .orElseThrow(() -> new AutenticacionException(
                        MENSAJE_CREDENCIALES_INVALIDAS, HttpStatus.UNAUTHORIZED));

        if (usuario.isEstadoBloqueado()) {
            throw new AutenticacionException(MENSAJE_USUARIO_BLOQUEADO_ADMIN, HttpStatus.FORBIDDEN);
        }

        LocalDateTime ahora = LocalDateTime.now();
        if (usuario.isBloqueadoTemporalmente(ahora)) {
            long minutosRestantes = Math.max(1L, Duration.between(ahora, usuario.getBloqueadoHasta()).toMinutes() + 1L);
            throw new AutenticacionException(
                    "Cuenta bloqueada temporalmente por seguridad. Intente nuevamente en "
                            + minutosRestantes + " minuto(s).",
                    HttpStatus.LOCKED);
        }

        if (usuario.getBloqueadoHasta() != null) {
            // El bloqueo temporal ya expiró: reiniciar contador antes de validar nuevo intento
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(null);
        }

        if (!passwordEncoder.matches(request.contrasena(), usuario.getContrasenaHash())) {
            registrarIntentoFallido(usuario, ahora);
        }

        if (usuario.getIntentosFallidos() != 0 || usuario.getBloqueadoHasta() != null) {
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(null);
            usuarioRepository.save(usuario);
        }

        return construirRespuestaSesion(usuario);
    }

    /**
     * Recupera los datos de sesión actual y el menú dinámico para el usuario autenticado.
     */
    @Transactional(readOnly = true)
    public LoginResponseDTO obtenerSesionActual(String subjectKey, String tokenActual) {
        Usuario usuario = cargarUsuarioActivo(subjectKey);
        return construirRespuestaSesion(usuario, tokenActual);
    }

    /**
     * Emite un nuevo token JWT manteniendo la sesión activa ante interacción del usuario (RNF-03).
     */
    @Transactional(readOnly = true)
    public LoginResponseDTO refrescarSesion(String subjectKey) {
        Usuario usuario = cargarUsuarioActivo(subjectKey);
        return construirRespuestaSesion(usuario);
    }

    private void registrarIntentoFallido(Usuario usuario, LocalDateTime ahora) {
        int intentosActuales = usuario.getIntentosFallidos() == null ? 0 : usuario.getIntentosFallidos();
        int nuevosIntentos = intentosActuales + 1;
        usuario.setIntentosFallidos(nuevosIntentos);

        if (nuevosIntentos >= maxFailedAttempts) {
            usuario.setBloqueadoHasta(ahora.plusMinutes(lockDurationMinutes));
            usuarioRepository.save(usuario);
            throw new AutenticacionException(
                    "Ha superado el máximo de " + maxFailedAttempts
                            + " intentos fallidos consecutivos. Su cuenta ha sido bloqueada por "
                            + lockDurationMinutes + " minutos.",
                    HttpStatus.LOCKED);
        }

        usuarioRepository.save(usuario);
        throw new AutenticacionException(MENSAJE_CREDENCIALES_INVALIDAS, HttpStatus.UNAUTHORIZED);
    }

    private Usuario cargarUsuarioActivo(String subjectKey) {
        UsuarioId id = UsuarioId.fromSubjectKey(subjectKey);
        Usuario usuario = usuarioRepository
                .buscarPorDocumento(id.getIdTipoDocumento(), id.getNumeroDocumento())
                .orElseThrow(() -> new AutenticacionException("Sesión inválida.", HttpStatus.UNAUTHORIZED));

        if (usuario.isEstadoBloqueado()) {
            throw new AutenticacionException(MENSAJE_USUARIO_BLOQUEADO_ADMIN, HttpStatus.FORBIDDEN);
        }
        return usuario;
    }

    private LoginResponseDTO construirRespuestaSesion(Usuario usuario) {
        String token = jwtService.generarToken(usuario);
        return construirRespuestaSesion(usuario, token);
    }

    private LoginResponseDTO construirRespuestaSesion(Usuario usuario, String token) {
        UsuarioSesionDTO usuarioDto = new UsuarioSesionDTO(
                usuario.getId().getIdTipoDocumento(),
                usuario.getTipoDocumento().getNombreTipoDocumento(),
                usuario.getId().getNumeroDocumento(),
                usuario.getNombreCompleto(),
                usuario.getPrimerNombre(),
                usuario.getPrimerApellido(),
                usuario.getCorreo(),
                usuario.getRol().getNombreRol(),
                usuario.getEstado().getNombreEstado()
        );
        List<MenuItemDTO> menu = menuService.construirMenuPorRol(usuario.getRol().getNombreRol());
        return new LoginResponseDTO(token, "Bearer", jwtService.getExpirationSeconds(), usuarioDto, menu);
    }
}
