package com.storecell_v02.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.storecell_v02.model.Servico;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Integer> {

	// Busca servicos pelo nome contendo o texto informado (case-insensitive).
	List<Servico> findByNomeContainingIgnoreCase(String nome);
}
