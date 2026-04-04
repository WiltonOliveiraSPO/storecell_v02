package com.storecell_v02.util;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.storecell_v02.dao.ClienteRepository;
import com.storecell_v02.model.Cliente;

@Service
public class ClienteService {

	private final ClienteRepository repository;

	public ClienteService(ClienteRepository repository) {
		// Injeta o repositorio Spring Data para operacoes de cliente.
		this.repository = repository;
	}

	public List<Cliente> listarTodos() {
		// Recupera todos os clientes ordenados pelo nome.
		return repository.findAll()
				.stream()
				.sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome()))
				.toList();
	}

	public List<Cliente> buscarPorNome(String nome) {
		// Aplica busca por nome parcial.
		return repository.findByNomeContainingIgnoreCase(nome);
	}

	public Optional<Cliente> buscarPorId(Integer id) {
		// Consulta um cliente pelo ID.
		return repository.findById(id);
	}

	public Cliente salvar(Cliente cliente) {
		// Salva cliente novo ou existente.
		return repository.save(cliente);
	}

	public void excluir(Integer id) {
		// Remove o cliente pelo ID.
		repository.deleteById(id);
	}
}
