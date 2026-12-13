package com.mucraft.repositorio;

import com.mucraft.modelo.Genero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GeneroRepository extends JpaRepository<Genero, Integer> {
    List<Genero> findAllByOrderByIdGeneroAsc();
}
