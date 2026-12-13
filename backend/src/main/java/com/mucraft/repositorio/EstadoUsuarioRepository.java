package com.mucraft.repositorio;

import com.mucraft.modelo.EstadoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstadoUsuarioRepository extends JpaRepository<EstadoUsuario, Integer> {
    List<EstadoUsuario> findAllByOrderByIdEstadoAsc();
    Optional<EstadoUsuario> findByNombreEstadoIgnoreCase(String nombreEstado);
}
