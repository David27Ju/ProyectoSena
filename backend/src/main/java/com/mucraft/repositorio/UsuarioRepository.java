package com.mucraft.repositorio;

import com.mucraft.modelo.Usuario;
import com.mucraft.modelo.UsuarioId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la gestión y consulta parametrizada de usuarios (RF-01..RF-04, RF-07, RF-25).
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UsuarioId> {

    @Query("""
           SELECT u FROM Usuario u
           JOIN FETCH u.tipoDocumento
           JOIN FETCH u.genero
           JOIN FETCH u.rol
           JOIN FETCH u.estado
           LEFT JOIN FETCH u.motivoBloqueo
           WHERE u.id.idTipoDocumento = :idTipoDocumento
             AND u.id.numeroDocumento = :numeroDocumento
           """)
    Optional<Usuario> buscarPorDocumento(@Param("idTipoDocumento") Integer idTipoDocumento,
                                         @Param("numeroDocumento") String numeroDocumento);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByTelefono(String telefono);

    @Query("""
           SELECT COUNT(u) > 0 FROM Usuario u
           WHERE LOWER(u.correo) = LOWER(:correo)
             AND NOT (u.id.idTipoDocumento = :idTipoDocumento AND u.id.numeroDocumento = :numeroDocumento)
           """)
    boolean existeCorreoEnOtroUsuario(@Param("correo") String correo,
                                      @Param("idTipoDocumento") Integer idTipoDocumento,
                                      @Param("numeroDocumento") String numeroDocumento);

    @Query("""
           SELECT COUNT(u) > 0 FROM Usuario u
           WHERE u.telefono = :telefono
             AND NOT (u.id.idTipoDocumento = :idTipoDocumento AND u.id.numeroDocumento = :numeroDocumento)
           """)
    boolean existeTelefonoEnOtroUsuario(@Param("telefono") String telefono,
                                        @Param("idTipoDocumento") Integer idTipoDocumento,
                                        @Param("numeroDocumento") String numeroDocumento);

    @Query("""
           SELECT COUNT(u) FROM Usuario u
           WHERE UPPER(u.rol.nombreRol) = 'ADMINISTRADOR'
             AND UPPER(u.estado.nombreEstado) = 'ACTIVO'
           """)
    long contarAdministradoresActivos();

    @Query("""
           SELECT u FROM Usuario u
           JOIN FETCH u.tipoDocumento td
           JOIN FETCH u.genero g
           JOIN FETCH u.rol r
           JOIN FETCH u.estado e
           LEFT JOIN FETCH u.motivoBloqueo mb
           WHERE (:idTipoDocumento IS NULL OR td.idTipoDocumento = :idTipoDocumento)
             AND (:numeroDocumento IS NULL OR LOWER(u.id.numeroDocumento) LIKE LOWER(CONCAT('%', :numeroDocumento, '%')))
             AND (:nombre IS NULL OR LOWER(CONCAT(
                    u.primerNombre, ' ',
                    COALESCE(u.segundoNombre, ''), ' ',
                    u.primerApellido, ' ',
                    COALESCE(u.segundoApellido, '')
                 )) LIKE LOWER(CONCAT('%', :nombre, '%')))
             AND (:telefono IS NULL OR u.telefono LIKE CONCAT('%', :telefono, '%'))
             AND (:correo IS NULL OR LOWER(u.correo) LIKE LOWER(CONCAT('%', :correo, '%')))
             AND (:idRol IS NULL OR r.idRol = :idRol)
             AND (:idEstado IS NULL OR e.idEstado = :idEstado)
           ORDER BY u.primerNombre ASC, u.primerApellido ASC
           """)
    List<Usuario> buscarConFiltros(
            @Param("nombre") String nombre,
            @Param("idTipoDocumento") Integer idTipoDocumento,
            @Param("numeroDocumento") String numeroDocumento,
            @Param("telefono") String telefono,
            @Param("correo") String correo,
            @Param("idRol") Integer idRol,
            @Param("idEstado") Integer idEstado
    );
}
