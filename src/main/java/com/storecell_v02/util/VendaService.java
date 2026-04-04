package com.storecell_v02.util;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.storecell_v02.dao.VendaRepository;
import com.storecell_v02.model.Cliente;
import com.storecell_v02.model.ItemVenda;
import com.storecell_v02.model.Produto;
import com.storecell_v02.model.Venda;

@Service
public class VendaService {

	private final VendaRepository vendaRepository;
	private final ClienteService clienteService;
	private final ProdutoService produtoService;

	public VendaService(VendaRepository vendaRepository, ClienteService clienteService, ProdutoService produtoService) {
		// Injecao de dependencias para vendas, clientes e produtos.
		this.vendaRepository = vendaRepository;
		this.clienteService = clienteService;
		this.produtoService = produtoService;
	}

	public List<Venda> listarTodas() {
		// Recupera todas as vendas ordenadas pelo id.
		return vendaRepository.findAll()
				.stream()
				.sorted((a, b) -> a.getVendaId().compareTo(b.getVendaId()))
				.toList();
	}

	public Optional<Venda> buscarPorId(Integer id) {
		// Consulta uma venda pelo ID.
		return vendaRepository.findById(id);
	}

	@Transactional
	public Optional<Venda> salvarVenda(Integer vendaId, Integer clienteId, List<Integer> produtoIds,
			List<Integer> quantidades, BigDecimal desconto, String metodoPagamento, String chaveNfe) {
		// Valida cliente e produto.
		Optional<Cliente> clienteOpt = clienteService.buscarPorId(clienteId);
		if (clienteOpt.isEmpty()) {
			return Optional.empty();
		}
		if (produtoIds == null || quantidades == null || produtoIds.isEmpty()
				|| produtoIds.size() != quantidades.size()) {
			return Optional.empty();
		}

		// Calcula subtotal somando todos os itens informados.
		BigDecimal subtotal = BigDecimal.ZERO;
		for (int i = 0; i < produtoIds.size(); i++) {
			Integer produtoId = produtoIds.get(i);
			Integer quantidade = quantidades.get(i);
			if (produtoId == null || quantidade == null || quantidade <= 0) {
				return Optional.empty();
			}
			Optional<Produto> produtoOpt = produtoService.buscarPorId(produtoId);
			if (produtoOpt.isEmpty()) {
				return Optional.empty();
			}
			BigDecimal precoUnitario = produtoOpt.get().getPrecoVenda();
			subtotal = subtotal.add(precoUnitario.multiply(BigDecimal.valueOf(quantidade)));
		}

		BigDecimal descontoAplicado = desconto == null ? BigDecimal.ZERO : desconto;
		BigDecimal total = subtotal.subtract(descontoAplicado);
		if (total.compareTo(BigDecimal.ZERO) < 0) {
			total = BigDecimal.ZERO;
		}

		// Ajusta estoque considerando edicao de venda.
		Venda venda;
		if (vendaId != null) {
			Optional<Venda> vendaOpt = vendaRepository.findById(vendaId);
			if (vendaOpt.isEmpty()) {
				return Optional.empty();
			}
			venda = vendaOpt.get();

			// Restaura estoque do item anterior (se existir).
			for (ItemVenda itemAnterior : venda.getItens()) {
				Integer produtoAnteriorId = itemAnterior.getProduto().getProdutoId();
				int quantidadeAnterior = itemAnterior.getQuantidade();
				produtoService.ajustarEstoque(produtoAnteriorId, quantidadeAnterior);
			}

			// Limpa itens atuais para substituir.
			venda.removerItens();
		} else {
			venda = new Venda();
		}

		// Atualiza dados principais da venda.
		venda.setCliente(clienteOpt.get());
		venda.setDesconto(descontoAplicado);
		venda.setMetodoPagamento(metodoPagamento);
		venda.setValorTotal(total);
		venda.setChaveNfe(chaveNfe);

		// Reduz estoque e cria itens da venda para cada produto informado.
		for (int i = 0; i < produtoIds.size(); i++) {
			Integer produtoId = produtoIds.get(i);
			Integer quantidade = quantidades.get(i);
			Optional<Produto> produtoOpt = produtoService.buscarPorId(produtoId);
			if (produtoOpt.isEmpty()) {
				return Optional.empty();
			}
			Produto produto = produtoOpt.get();

			boolean estoqueOk = produtoService.reduzirEstoque(produtoId, quantidade);
			if (!estoqueOk) {
				// Forca rollback da transacao em caso de estoque insuficiente.
				throw new IllegalStateException("Estoque insuficiente para produto " + produtoId);
			}

			ItemVenda item = new ItemVenda();
			item.setProduto(produto);
			item.setQuantidade(quantidade);
			item.setPrecoUnitario(produto.getPrecoVenda());
			venda.adicionarItem(item);
		}

		// Salva venda e itens em cascata.
		return Optional.of(vendaRepository.save(venda));
	}

	@Transactional
	public boolean excluirVenda(Integer vendaId) {
		// Remove venda e devolve o estoque dos itens.
		Optional<Venda> vendaOpt = vendaRepository.findById(vendaId);
		if (vendaOpt.isEmpty()) {
			return false;
		}
		Venda venda = vendaOpt.get();
		for (ItemVenda item : venda.getItens()) {
			Integer produtoId = item.getProduto().getProdutoId();
			int quantidade = item.getQuantidade();
			produtoService.ajustarEstoque(produtoId, quantidade);
		}
		vendaRepository.delete(venda);
		return true;
	}
}
