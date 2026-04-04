package com.storecell_v02.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.storecell_v02.model.OrdemReparo;

@Repository
public interface OrdemReparoRepository extends JpaRepository<OrdemReparo, Integer> {
	// Repositorio basico para ordens de reparo.
}
