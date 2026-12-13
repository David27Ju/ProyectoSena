package com.mucraft.repositorio;

import com.mucraft.modelo.MotivoBloqueo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MotivoBloqueoRepository extends JpaRepository<MotivoBloqueo, Integer> {
    List<MotivoBloqueo> findAllByOrderByIdMotivoAsc();
}
