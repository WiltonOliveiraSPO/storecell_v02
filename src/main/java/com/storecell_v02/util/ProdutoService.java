package com.storecell_v02.util;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.storecell_v02.dao.ProdutoRepository;
import com.storecell_v02.model.Produto;

@Service
public class ProdutoService {

	private final ProdutoRepository repository;

	public ProdutoService(ProdutoRepository repository) {
		// Injeta o repositorio Spring Data para operacoes de produto.
		this.repository = repository;
	}

	public List<Produto> listarTodos() {
		// Recupera todos os produtos ordenados pelo nome.
		return repository.findAll()
				.stream()
				.sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome()))
				.toList();
	}

	public List<Produto> buscarPorNome(String nome) {
		// Aplica busca por nome parcial.
		return repository.findByNomeContainingIgnoreCase(nome);
	}

	public Optional<Produto> buscarPorId(Integer id) {
		// Consulta um produto pelo ID.
		return repository.findById(id);
	}

	public Produto salvar(Produto produto) {
		// Salva produto novo ou existente.
		return repository.save(produto);
	}

	public void excluir(Integer id) {
		// Remove o produto pelo ID.
		repository.deleteById(id);
	}

	@Transactional
	public boolean ajustarEstoque(Integer produtoId, int delta) {
		// Ajusta o estoque somando um delta (positivo ou negativo).
		Optional<Produto> produtoOpt = repository.findById(produtoId);
		if (produtoOpt.isEmpty()) {
			return false;
		}
		Produto produto = produtoOpt.get();
		int estoqueAtual = produto.getQuantidadeEstoque() == null ? 0 : produto.getQuantidadeEstoque();
		int novoEstoque = estoqueAtual + delta;
		if (novoEstoque < 0) {
			return false;
		}
		produto.setQuantidadeEstoque(novoEstoque);
		repository.save(produto);
		return true;
	}

	@Transactional
	public boolean reduzirEstoque(Integer produtoId, int quantidadeVendida) {
		// Reduz o estoque a cada venda, garantindo que nao fique negativo.
		return ajustarEstoque(produtoId, -quantidadeVendida);
	}
}
