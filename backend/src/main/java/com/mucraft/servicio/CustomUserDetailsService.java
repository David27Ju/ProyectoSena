package com.mucraft.servicio;

import com.mucraft.modelo.Usuario;
import com.mucraft.modelo.UsuarioId;
import com.mucraft.repositorio.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Adaptador de usuarios de Mucraft para Spring Security.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String subjectKey) throws UsernameNotFoundException {
        UsuarioId id;
        try {
            id = UsuarioId.fromSubjectKey(subjectKey);
        } catch (IllegalArgumentException ex) {
            throw new UsernameNotFoundException("Identificador de usuario inválido", ex);
        }

        Usuario usuario = usuarioRepository.buscarPorDocumento(id.getIdTipoDocumento(), id.getNumeroDocumento())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String roleAuthority = "ROLE_" + usuario.getRol().getNombreRol().trim().toUpperCase();
        boolean habilitado = !usuario.isEstadoBloqueado();
        boolean noBloqueadoTemporal = !usuario.isBloqueadoTemporalmente(LocalDateTime.now());

        return User.builder()
                .username(usuario.getId().toSubjectKey())
                .password(usuario.getContrasenaHash())
                .authorities(List.of(new SimpleGrantedAuthority(roleAuthority)))
                .disabled(!habilitado)
                .accountLocked(!noBloqueadoTemporal)
                .build();
    }
}
