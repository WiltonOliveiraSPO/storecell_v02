package com.storecell_v02.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.storecell_v02.model.Venda;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Integer> {
	// Repositorio basico para operacoes de vendas.
}
