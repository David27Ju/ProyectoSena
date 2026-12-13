package com.mucraft.repositorio;

import com.mucraft.modelo.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {
    List<Rol> findAllByOrderByIdRolAsc();
    Optional<Rol> findByNombreRolIgnoreCase(String nombreRol);
}
