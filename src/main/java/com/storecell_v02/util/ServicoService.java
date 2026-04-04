package com.storecell_v02.util;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.storecell_v02.dao.ServicoRepository;
import com.storecell_v02.model.Servico;

@Service
public class ServicoService {

	private final ServicoRepository repository;

	public ServicoService(ServicoRepository repository) {
		// Injecao do repositorio Spring Data para operacoes de servico.
		this.repository = repository;
	}

	public List<Servico> listarTodos() {
		// Recupera todos os servicos ordenados pelo nome.
		return repository.findAll()
				.stream()
				.sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome()))
				.toList();
	}

	public Optional<Servico> buscarPorId(Integer id) {
		// Consulta um servico pelo ID.
		return repository.findById(id);
	}

	public Servico salvar(Servico servico) {
		// Salva servico novo ou existente.
		return repository.save(servico);
	}

	public void excluir(Integer id) {
		// Remove o servico pelo ID.
		repository.deleteById(id);
	}
}
