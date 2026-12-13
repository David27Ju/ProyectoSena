package com.mucraft.servicio;

import com.mucraft.config.JwtService;
import com.mucraft.modelo.*;
import com.mucraft.modelo.dto.LoginRequestDTO;
import com.mucraft.modelo.dto.LoginResponseDTO;
import com.mucraft.repositorio.TipoDocumentoRepository;
import com.mucraft.repositorio.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TipoDocumentoRepository tipoDocumentoRepository;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private MenuService menuService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(10);
        jwtService = new JwtService("MucraftClaveSecretaParaPruebasUnitariasJWT2026Segura!", 900000L);
        menuService = new MenuService();
        authService = new AuthService(
                usuarioRepository,
                tipoDocumentoRepository,
                passwordEncoder,
                jwtService,
                menuService,
                5,
                15L
        );
    }

    @Test
    void autenticarExitosoRestableceIntentosYRetornaTokenYMenu() {
        Usuario usuario = crearUsuarioBase("Activo", "Administrador", "ClaveSegura1*");
        usuario.setIntentosFallidos(3);

        when(usuarioRepository.buscarPorDocumento(1, "1095933861"))
                .thenReturn(Optional.of(usuario));

        LoginResponseDTO response = authService.autenticar(new LoginRequestDTO(1, "1095933861", "ClaveSegura1*"));

        assertNotNull(response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresInSeconds());
        assertEquals("Juan Bernal", response.usuario().nombreCompleto());
        assertEquals("Administrador", response.usuario().rol());
        assertEquals(3, response.menu().size());
        assertEquals(0, usuario.getIntentosFallidos());
        assertNull(usuario.getBloqueadoHasta());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void autenticarUsuarioBloqueadoAdministrativamenteRetornaMensajeExactoRF25() {
        Usuario usuario = crearUsuarioBase("Bloqueado", "Agente", "ClaveSegura1*");
        when(usuarioRepository.buscarPorDocumento(1, "1095933861"))
                .thenReturn(Optional.of(usuario));

        AutenticacionException ex = assertThrows(
                AutenticacionException.class,
                () -> authService.autenticar(new LoginRequestDTO(1, "1095933861", "ClaveSegura1*"))
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("Acceso denegado. Su usuario se encuentra inactivo", ex.getMessage());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void autenticarQuintoIntentoFallidoBloqueaPor15Minutos() {
        Usuario usuario = crearUsuarioBase("Activo", "Supervisor", "ClaveSegura1*");
        usuario.setIntentosFallidos(4);

        when(usuarioRepository.buscarPorDocumento(1, "1095933861"))
                .thenReturn(Optional.of(usuario));

        AutenticacionException ex = assertThrows(
                AutenticacionException.class,
                () -> authService.autenticar(new LoginRequestDTO(1, "1095933861", "Incorrecta"))
        );

        assertEquals(HttpStatus.LOCKED, ex.getStatus());
        assertEquals(5, usuario.getIntentosFallidos());
        assertNotNull(usuario.getBloqueadoHasta());
        assertTrue(usuario.getBloqueadoHasta().isAfter(LocalDateTime.now().plusMinutes(14)));
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void autenticarMientrasBloqueoTemporalVigenteRechazaSinValidarClave() {
        Usuario usuario = crearUsuarioBase("Activo", "Agente", "ClaveSegura1*");
        usuario.setIntentosFallidos(5);
        usuario.setBloqueadoHasta(LocalDateTime.now().plusMinutes(10));

        when(usuarioRepository.buscarPorDocumento(1, "1095933861"))
                .thenReturn(Optional.of(usuario));

        AutenticacionException ex = assertThrows(
                AutenticacionException.class,
                () -> authService.autenticar(new LoginRequestDTO(1, "1095933861", "ClaveSegura1*"))
        );

        assertEquals(HttpStatus.LOCKED, ex.getStatus());
        verify(usuarioRepository, never()).save(any());
    }

    private Usuario crearUsuarioBase(String estadoNombre, String rolNombre, String rawPassword) {
        Usuario usuario = new Usuario();
        usuario.setId(new UsuarioId(1, "1095933861"));
        usuario.setTipoDocumento(new TipoDocumento(1, "Cédula de Ciudadanía"));
        usuario.setPrimerNombre("Juan");
        usuario.setPrimerApellido("Bernal");
        usuario.setGenero(new Genero(1, "Masculino"));
        usuario.setCorreo("admin@mucraft.com");
        usuario.setTelefono("3001234567");
        usuario.setContrasenaHash(passwordEncoder.encode(rawPassword));
        usuario.setRol(new Rol(1, rolNombre));
        usuario.setEstado(new EstadoUsuario(1, estadoNombre));
        usuario.setIntentosFallidos(0);
        return usuario;
    }
}
