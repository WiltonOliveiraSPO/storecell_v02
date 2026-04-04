package com.storecell_v02.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.storecell_v02.model.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

	// Busca clientes pelo nome contendo o texto informado (case-insensitive).
	List<Cliente> findByNomeContainingIgnoreCase(String nome);
}
