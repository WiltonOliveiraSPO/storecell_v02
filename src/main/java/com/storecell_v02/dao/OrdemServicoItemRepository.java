package com.storecell_v02.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.storecell_v02.model.OrdemServicoItem;

@Repository
public interface OrdemServicoItemRepository extends JpaRepository<OrdemServicoItem, Integer> {
	// Repositorio basico para itens de ordem de reparo.
}
