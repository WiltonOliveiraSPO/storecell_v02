package com.storecell_v02.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.storecell_v02.model.Produto;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Integer> {

	// Busca produtos pelo nome contendo o texto informado (case-insensitive).
	List<Produto> findByNomeContainingIgnoreCase(String nome);
}
