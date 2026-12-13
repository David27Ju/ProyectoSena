package com.mucraft.servicio;

import com.mucraft.modelo.*;
import com.mucraft.modelo.dto.*;
import com.mucraft.repositorio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private TipoDocumentoRepository tipoDocumentoRepository;
    @Mock
    private GeneroRepository generoRepository;
    @Mock
    private RolRepository rolRepository;
    @Mock
    private EstadoUsuarioRepository estadoUsuarioRepository;
    @Mock
    private MotivoBloqueoRepository motivoBloqueoRepository;

    private PasswordEncoder passwordEncoder;
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(10);
        usuarioService = new UsuarioService(
                usuarioRepository,
                tipoDocumentoRepository,
                generoRepository,
                rolRepository,
                estadoUsuarioRepository,
                motivoBloqueoRepository,
                passwordEncoder
        );
    }

    @Test
    void crearUsuarioExitosoAsignaEstadoActivoYCifraContrasena() {
        UsuarioCreateDTO dto = new UsuarioCreateDTO(
                1, "10203040", "María", "Andrea", "Pérez", "García",
                2, "maria@mucraft.com", "+57 300 000 0000", 3, "Mucraft2026*"
        );

        when(usuarioRepository.existsById(new UsuarioId(1, "10203040"))).thenReturn(false);
        when(usuarioRepository.existsByCorreoIgnoreCase("maria@mucraft.com")).thenReturn(false);
        when(usuarioRepository.existsByTelefono("+57 300 000 0000")).thenReturn(false);
        when(tipoDocumentoRepository.findById(1)).thenReturn(Optional.of(new TipoDocumento(1, "Cédula de Ciudadanía")));
        when(generoRepository.findById(2)).thenReturn(Optional.of(new Genero(2, "Femenino")));
        when(rolRepository.findById(3)).thenReturn(Optional.of(new Rol(3, "Agente")));
        when(estadoUsuarioRepository.findByNombreEstadoIgnoreCase("Activo"))
                .thenReturn(Optional.of(new EstadoUsuario(1, "Activo")));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioDetalleDTO detalle = usuarioService.crearUsuario(dto);

        assertEquals("María Andrea Pérez García", detalle.nombreCompleto());
        assertEquals("Activo", detalle.estado());
        assertEquals("Agente", detalle.rol());
        verify(usuarioRepository).save(argThat(u ->
                u.getContrasenaHash() != null
                        && !u.getContrasenaHash().equals("Mucraft2026*")
                        && passwordEncoder.matches("Mucraft2026*", u.getContrasenaHash())
        ));
    }

    @Test
    void crearUsuarioBloqueaCorreoDuplicado() {
        UsuarioCreateDTO dto = new UsuarioCreateDTO(
                1, "10203040", "María", null, "Pérez", null,
                2, "admin@mucraft.com", "3001112233", 3, "Mucraft2026*"
        );
        when(usuarioRepository.existsById(new UsuarioId(1, "10203040"))).thenReturn(false);
        when(usuarioRepository.existsByCorreoIgnoreCase("admin@mucraft.com")).thenReturn(true);

        NegocioException ex = assertThrows(NegocioException.class, () -> usuarioService.crearUsuario(dto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void bloquearUsuarioExigeMotivoDelCatalogo() {
        Usuario usuario = crearUsuarioMock("Agente", "Activo", "Clave123*");
        when(usuarioRepository.buscarPorDocumento(1, "1095933861")).thenReturn(Optional.of(usuario));
        when(estadoUsuarioRepository.findById(2)).thenReturn(Optional.of(new EstadoUsuario(2, "Bloqueado")));

        NegocioException ex = assertThrows(
                NegocioException.class,
                () -> usuarioService.cambiarEstado(1, "1095933861", new CambioEstadoDTO(2, null))
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void cambiarRolUltimoAdministradorEsBloqueadoConMensajeExactoRF07() {
        Usuario admin = crearUsuarioMock("Administrador", "Activo", "Clave123*");
        when(usuarioRepository.buscarPorDocumento(1, "1095933861")).thenReturn(Optional.of(admin));
        when(rolRepository.findById(2)).thenReturn(Optional.of(new Rol(2, "Supervisor")));
        when(usuarioRepository.contarAdministradoresActivos()).thenReturn(1L);

        NegocioException ex = assertThrows(
                NegocioException.class,
                () -> usuarioService.cambiarRol(1, "1095933861", new CambioRolDTO(2))
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertTrue(ex.getMessage().startsWith("Operación denegada. El sistema requiere al menos un usuario con rol de Administrador activo"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarContrasenaPropiaValidaActualYActualizaHash() {
        Usuario agente = crearUsuarioMock("Agente", "Activo", "Actual2026*");
        when(usuarioRepository.buscarPorDocumento(1, "1095933861")).thenReturn(Optional.of(agente));

        usuarioService.cambiarContrasenaPropia(
                "1:1095933861",
                new CambioContrasenaDTO("Actual2026*", "NuevaClave2026*", "NuevaClave2026*")
        );

        assertTrue(passwordEncoder.matches("NuevaClave2026*", agente.getContrasenaHash()));
        verify(usuarioRepository).save(agente);
    }

    private Usuario crearUsuarioMock(String rolNombre, String estadoNombre, String rawPwd) {
        Usuario u = new Usuario();
        u.setId(new UsuarioId(1, "1095933861"));
        u.setTipoDocumento(new TipoDocumento(1, "Cédula de Ciudadanía"));
        u.setPrimerNombre("Juan");
        u.setPrimerApellido("Bernal");
        u.setGenero(new Genero(1, "Masculino"));
        u.setCorreo("admin@mucraft.com");
        u.setTelefono("3001234567");
        u.setContrasenaHash(passwordEncoder.encode(rawPwd));
        u.setRol(new Rol(1, rolNombre));
        u.setEstado(new EstadoUsuario(1, estadoNombre));
        u.setIntentosFallidos(0);
        return u;
    }
}
