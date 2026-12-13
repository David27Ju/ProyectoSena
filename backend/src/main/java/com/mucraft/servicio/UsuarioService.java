package com.mucraft.servicio;

import com.mucraft.modelo.*;
import com.mucraft.modelo.dto.*;
import com.mucraft.modelo.dto.CatalogosUsuarioDTO.OpcionCatalogoDTO;
import com.mucraft.repositorio.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de negocio para la gestión integral de usuarios, roles y perfil (RF-01..RF-07, RF-26).
 */
@Service
public class UsuarioService {

    private static final String MENSAJE_PROTECCION_ULTIMO_ADMIN =
            "Operación denegada. El sistema requiere al menos un usuario con rol de Administrador activo para funcionar. "
                    + "Asigne el rol de Administrador a otro usuario antes de cambiar su propio rol.";

    private final UsuarioRepository usuarioRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final GeneroRepository generoRepository;
    private final RolRepository rolRepository;
    private final EstadoUsuarioRepository estadoUsuarioRepository;
    private final MotivoBloqueoRepository motivoBloqueoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            TipoDocumentoRepository tipoDocumentoRepository,
            GeneroRepository generoRepository,
            RolRepository rolRepository,
            EstadoUsuarioRepository estadoUsuarioRepository,
            MotivoBloqueoRepository motivoBloqueoRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.generoRepository = generoRepository;
        this.rolRepository = rolRepository;
        this.estadoUsuarioRepository = estadoUsuarioRepository;
        this.motivoBloqueoRepository = motivoBloqueoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public CatalogosUsuarioDTO obtenerCatalogos() {
        List<TipoDocumentoDTO> tipos = tipoDocumentoRepository.findAllByOrderByIdTipoDocumentoAsc().stream()
                .map(t -> new TipoDocumentoDTO(t.getIdTipoDocumento(), t.getNombreTipoDocumento()))
                .toList();
        List<OpcionCatalogoDTO> generos = generoRepository.findAllByOrderByIdGeneroAsc().stream()
                .map(g -> new OpcionCatalogoDTO(g.getIdGenero(), g.getNombreGenero()))
                .toList();
        List<OpcionCatalogoDTO> roles = rolRepository.findAllByOrderByIdRolAsc().stream()
                .map(r -> new OpcionCatalogoDTO(r.getIdRol(), r.getNombreRol()))
                .toList();
        List<OpcionCatalogoDTO> estados = estadoUsuarioRepository.findAllByOrderByIdEstadoAsc().stream()
                .map(e -> new OpcionCatalogoDTO(e.getIdEstado(), e.getNombreEstado()))
                .toList();
        List<OpcionCatalogoDTO> motivos = motivoBloqueoRepository.findAllByOrderByIdMotivoAsc().stream()
                .map(m -> new OpcionCatalogoDTO(m.getIdMotivo(), m.getDescripcionMotivo()))
                .toList();

        return new CatalogosUsuarioDTO(tipos, generos, roles, estados, motivos);
    }

    /**
     * Registra un nuevo usuario validando no duplicidad, estado inicial Activo y cifrado BCrypt (RF-01, RF-02, RNF-05).
     */
    @Transactional
    public UsuarioDetalleDTO crearUsuario(UsuarioCreateDTO dto) {
        String numeroDoc = dto.numeroDocumento().trim();
        String correo = dto.correo().trim().toLowerCase();
        String telefono = dto.telefono().trim();

        UsuarioId id = new UsuarioId(dto.idTipoDocumento(), numeroDoc);
        if (usuarioRepository.existsById(id)) {
            throw new NegocioException(
                    "Ya existe un usuario registrado con ese tipo y número de documento.",
                    HttpStatus.CONFLICT);
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new NegocioException(
                    "El correo electrónico ingresado ya está registrado en otra cuenta.",
                    HttpStatus.CONFLICT);
        }
        if (usuarioRepository.existsByTelefono(telefono)) {
            throw new NegocioException(
                    "El número de teléfono ingresado ya está registrado en otra cuenta.",
                    HttpStatus.CONFLICT);
        }

        TipoDocumento tipoDoc = tipoDocumentoRepository.findById(dto.idTipoDocumento())
                .orElseThrow(() -> new NegocioException("Tipo de documento no encontrado.", HttpStatus.BAD_REQUEST));
        Genero genero = generoRepository.findById(dto.idGenero())
                .orElseThrow(() -> new NegocioException("Género no encontrado.", HttpStatus.BAD_REQUEST));
        Rol rol = rolRepository.findById(dto.idRol())
                .orElseThrow(() -> new NegocioException("Rol no encontrado.", HttpStatus.BAD_REQUEST));
        EstadoUsuario estadoActivo = estadoUsuarioRepository.findByNombreEstadoIgnoreCase("Activo")
                .orElseThrow(() -> new NegocioException("Estado inicial 'Activo' no configurado.", HttpStatus.INTERNAL_SERVER_ERROR));

        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setTipoDocumento(tipoDoc);
        usuario.setPrimerNombre(dto.primerNombre().trim());
        usuario.setSegundoNombre(normalizarOpcional(dto.segundoNombre()));
        usuario.setPrimerApellido(dto.primerApellido().trim());
        usuario.setSegundoApellido(normalizarOpcional(dto.segundoApellido()));
        usuario.setGenero(genero);
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);
        usuario.setContrasenaHash(passwordEncoder.encode(dto.contrasena()));
        usuario.setRol(rol);
        usuario.setEstado(estadoActivo);
        usuario.setMotivoBloqueo(null);
        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);

        Usuario guardado = usuarioRepository.save(usuario);
        return mapearDetalle(guardado);
    }

    /**
     * Consulta dinámica con múltiples filtros simultáneos para el Gestor de Usuarios (RF-03).
     */
    @Transactional(readOnly = true)
    public List<UsuarioDetalleDTO> buscarUsuarios(
            String nombre,
            Integer idTipoDocumento,
            String numeroDocumento,
            String telefono,
            String correo,
            Integer idRol,
            Integer idEstado) {
        return usuarioRepository.buscarConFiltros(
                        normalizarOpcional(nombre),
                        idTipoDocumento,
                        normalizarOpcional(numeroDocumento),
                        normalizarOpcional(telefono),
                        normalizarOpcional(correo),
                        idRol,
                        idEstado
                )
                .stream()
                .map(this::mapearDetalle)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDetalleDTO obtenerDetalle(Integer idTipoDocumento, String numeroDocumento) {
        Usuario usuario = cargarUsuario(idTipoDocumento, numeroDocumento);
        return mapearDetalle(usuario);
    }

    /**
     * Actualiza datos personales y de contacto preservando la inmutabilidad del documento (RF-04).
     */
    @Transactional
    public UsuarioDetalleDTO actualizarDatos(Integer idTipoDocumento, String numeroDocumento, UsuarioUpdateDTO dto) {
        Usuario usuario = cargarUsuario(idTipoDocumento, numeroDocumento);
        String correo = dto.correo().trim().toLowerCase();
        String telefono = dto.telefono().trim();

        if (usuarioRepository.existeCorreoEnOtroUsuario(correo, idTipoDocumento, numeroDocumento)) {
            throw new NegocioException(
                    "El correo electrónico ya se encuentra registrado en otra cuenta de usuario.",
                    HttpStatus.CONFLICT);
        }
        if (usuarioRepository.existeTelefonoEnOtroUsuario(telefono, idTipoDocumento, numeroDocumento)) {
            throw new NegocioException(
                    "El número de teléfono ya se encuentra registrado en otra cuenta de usuario.",
                    HttpStatus.CONFLICT);
        }

        Genero genero = generoRepository.findById(dto.idGenero())
                .orElseThrow(() -> new NegocioException("Género no encontrado.", HttpStatus.BAD_REQUEST));

        usuario.setPrimerNombre(dto.primerNombre().trim());
        usuario.setSegundoNombre(normalizarOpcional(dto.segundoNombre()));
        usuario.setPrimerApellido(dto.primerApellido().trim());
        usuario.setSegundoApellido(normalizarOpcional(dto.segundoApellido()));
        usuario.setGenero(genero);
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);

        return mapearDetalle(usuarioRepository.save(usuario));
    }

    /**
     * Alterna entre Activo y Bloqueado exigiendo motivo del catálogo al bloquear (RF-02, RF-05).
     */
    @Transactional
    public UsuarioDetalleDTO cambiarEstado(Integer idTipoDocumento, String numeroDocumento, CambioEstadoDTO dto) {
        Usuario usuario = cargarUsuario(idTipoDocumento, numeroDocumento);
        EstadoUsuario nuevoEstado = estadoUsuarioRepository.findById(dto.idEstado())
                .orElseThrow(() -> new NegocioException("Estado seleccionado no válido.", HttpStatus.BAD_REQUEST));

        boolean seraBloqueado = "Bloqueado".equalsIgnoreCase(nuevoEstado.getNombreEstado());
        if (seraBloqueado) {
            if (dto.idMotivoBloqueo() == null) {
                throw new NegocioException(
                        "Debe seleccionar obligatoriamente un motivo de bloqueo del catálogo.",
                        HttpStatus.BAD_REQUEST);
            }
            if (esAdministradorActivo(usuario) && usuarioRepository.contarAdministradoresActivos() <= 1) {
                throw new NegocioException(MENSAJE_PROTECCION_ULTIMO_ADMIN, HttpStatus.CONFLICT);
            }
            MotivoBloqueo motivo = motivoBloqueoRepository.findById(dto.idMotivoBloqueo())
                    .orElseThrow(() -> new NegocioException("Motivo de bloqueo no encontrado.", HttpStatus.BAD_REQUEST));
            usuario.setEstado(nuevoEstado);
            usuario.setMotivoBloqueo(motivo);
        } else {
            usuario.setEstado(nuevoEstado);
            usuario.setMotivoBloqueo(null);
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(null);
        }

        return mapearDetalle(usuarioRepository.save(usuario));
    }

    /**
     * Cambia el rol jerárquico del usuario protegiendo la existencia del último Administrador activo (RF-07, RF-05).
     */
    @Transactional
    public UsuarioDetalleDTO cambiarRol(Integer idTipoDocumento, String numeroDocumento, CambioRolDTO dto) {
        Usuario usuario = cargarUsuario(idTipoDocumento, numeroDocumento);
        Rol nuevoRol = rolRepository.findById(dto.idRol())
                .orElseThrow(() -> new NegocioException("Rol seleccionado no válido.", HttpStatus.BAD_REQUEST));

        boolean dejaDeSerAdmin = "Administrador".equalsIgnoreCase(usuario.getRol().getNombreRol())
                && !"Administrador".equalsIgnoreCase(nuevoRol.getNombreRol());

        if (dejaDeSerAdmin && esAdministradorActivo(usuario) && usuarioRepository.contarAdministradoresActivos() <= 1) {
            throw new NegocioException(MENSAJE_PROTECCION_ULTIMO_ADMIN, HttpStatus.CONFLICT);
        }

        usuario.setRol(nuevoRol);
        return mapearDetalle(usuarioRepository.save(usuario));
    }

    /**
     * Permite a cualquier usuario autenticado cambiar su propia contraseña (RF-26, RNF-05).
     */
    @Transactional
    public void cambiarContrasenaPropia(String subjectKey, CambioContrasenaDTO dto) {
        UsuarioId id = UsuarioId.fromSubjectKey(subjectKey);
        Usuario usuario = cargarUsuario(id.getIdTipoDocumento(), id.getNumeroDocumento());

        if (!passwordEncoder.matches(dto.contrasenaActual(), usuario.getContrasenaHash())) {
            throw new NegocioException("La contraseña actual ingresada es incorrecta.", HttpStatus.BAD_REQUEST);
        }
        if (!dto.nuevaContrasena().equals(dto.confirmarNuevaContrasena())) {
            throw new NegocioException("La nueva contraseña y su confirmación no coinciden.", HttpStatus.BAD_REQUEST);
        }
        if (passwordEncoder.matches(dto.nuevaContrasena(), usuario.getContrasenaHash())) {
            throw new NegocioException(
                    "La nueva contraseña debe ser diferente a la contraseña actual.",
                    HttpStatus.BAD_REQUEST);
        }

        usuario.setContrasenaHash(passwordEncoder.encode(dto.nuevaContrasena()));
        usuarioRepository.save(usuario);
    }

    private Usuario cargarUsuario(Integer idTipoDocumento, String numeroDocumento) {
        return usuarioRepository.buscarPorDocumento(idTipoDocumento, numeroDocumento.trim())
                .orElseThrow(() -> new NegocioException("Usuario no encontrado.", HttpStatus.NOT_FOUND));
    }

    private boolean esAdministradorActivo(Usuario usuario) {
        return usuario.getRol() != null
                && "Administrador".equalsIgnoreCase(usuario.getRol().getNombreRol())
                && !usuario.isEstadoBloqueado();
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) return null;
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private UsuarioDetalleDTO mapearDetalle(Usuario u) {
        return new UsuarioDetalleDTO(
                u.getId().getIdTipoDocumento(),
                u.getTipoDocumento().getNombreTipoDocumento(),
                u.getId().getNumeroDocumento(),
                u.getPrimerNombre(),
                u.getSegundoNombre(),
                u.getPrimerApellido(),
                u.getSegundoApellido(),
                u.getNombreCompleto(),
                u.getGenero().getIdGenero(),
                u.getGenero().getNombreGenero(),
                u.getCorreo(),
                u.getTelefono(),
                u.getRol().getIdRol(),
                u.getRol().getNombreRol(),
                u.getEstado().getIdEstado(),
                u.getEstado().getNombreEstado(),
                u.getMotivoBloqueo() != null ? u.getMotivoBloqueo().getIdMotivo() : null,
                u.getMotivoBloqueo() != null ? u.getMotivoBloqueo().getDescripcionMotivo() : null
        );
    }
}
