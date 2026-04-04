package com.storecell_v02.util;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.storecell_v02.dao.OrdemReparoRepository;
import com.storecell_v02.model.Cliente;
import com.storecell_v02.model.OrdemReparo;
import com.storecell_v02.model.OrdemServicoItem;
import com.storecell_v02.model.Servico;
import com.storecell_v02.model.StatusOrdem;

@Service
public class OrdemReparoService {

	private final OrdemReparoRepository ordemRepository;
	private final ClienteService clienteService;
	private final ServicoService servicoService;

	public OrdemReparoService(OrdemReparoRepository ordemRepository, ClienteService clienteService,
			ServicoService servicoService) {
		// Injecao de dependencias para ordens, clientes e servicos.
		this.ordemRepository = ordemRepository;
		this.clienteService = clienteService;
		this.servicoService = servicoService;
	}

	public List<OrdemReparo> listarTodas() {
		// Recupera todas as ordens ordenadas pelo id.
		return ordemRepository.findAll()
				.stream()
				.sorted((a, b) -> a.getOrdemId().compareTo(b.getOrdemId()))
				.toList();
	}

	public Optional<OrdemReparo> buscarPorId(Integer id) {
		// Consulta uma ordem pelo ID.
		return ordemRepository.findById(id);
	}

	@Transactional
	public Optional<OrdemReparo> salvarOrdem(Integer ordemId, Integer clienteId, List<Integer> servicoIds,
			List<Integer> quantidades, BigDecimal desconto, StatusOrdem status, String dispositivoModelo,
			String problemaRelatado, String observacoes, java.time.LocalDate dataPrevisaoEntrega) {
		// Valida cliente e itens.
		Optional<Cliente> clienteOpt = clienteService.buscarPorId(clienteId);
		if (clienteOpt.isEmpty() || servicoIds == null || quantidades == null || servicoIds.isEmpty()
				|| servicoIds.size() != quantidades.size()) {
			return Optional.empty();
		}

		// Calcula subtotal somando todos os servicos informados.
		BigDecimal subtotal = BigDecimal.ZERO;
		for (int i = 0; i < servicoIds.size(); i++) {
			Integer servicoId = servicoIds.get(i);
			Integer quantidade = quantidades.get(i);
			if (servicoId == null || quantidade == null || quantidade <= 0) {
				return Optional.empty();
			}
			Optional<Servico> servicoOpt = servicoService.buscarPorId(servicoId);
			if (servicoOpt.isEmpty()) {
				return Optional.empty();
			}
			BigDecimal valorUnitario = servicoOpt.get().getValor();
			subtotal = subtotal.add(valorUnitario.multiply(BigDecimal.valueOf(quantidade)));
		}

		BigDecimal descontoAplicado = desconto == null ? BigDecimal.ZERO : desconto;
		BigDecimal total = subtotal.subtract(descontoAplicado);
		if (total.compareTo(BigDecimal.ZERO) < 0) {
			total = BigDecimal.ZERO;
		}

		OrdemReparo ordem;
		if (ordemId != null) {
			Optional<OrdemReparo> ordemOpt = ordemRepository.findById(ordemId);
			if (ordemOpt.isEmpty()) {
				return Optional.empty();
			}
			ordem = ordemOpt.get();
			ordem.removerItens();
		} else {
			ordem = new OrdemReparo();
		}

		// Atualiza dados principais da ordem.
		ordem.setCliente(clienteOpt.get());
		ordem.setStatus(status == null ? StatusOrdem.ABERTO : status);
		ordem.setDispositivoModelo(dispositivoModelo);
		ordem.setProblemaRelatado(problemaRelatado);
		ordem.setObservacoes(observacoes);
		ordem.setValorTotal(total);
		ordem.setDataPrevisaoEntrega(dataPrevisaoEntrega);

		// Cria itens da ordem.
		for (int i = 0; i < servicoIds.size(); i++) {
			Integer servicoId = servicoIds.get(i);
			Integer quantidade = quantidades.get(i);
			Servico servico = servicoService.buscarPorId(servicoId).orElse(null);
			if (servico == null) {
				return Optional.empty();
			}
			OrdemServicoItem item = new OrdemServicoItem();
			item.setServico(servico);
			item.setQuantidade(quantidade);
			item.setValorUnitario(servico.getValor());
			ordem.adicionarItem(item);
		}

		return Optional.of(ordemRepository.save(ordem));
	}

	@Transactional
	public boolean excluirOrdem(Integer ordemId) {
		// Remove a ordem pelo ID.
		Optional<OrdemReparo> ordemOpt = ordemRepository.findById(ordemId);
		if (ordemOpt.isEmpty()) {
			return false;
		}
		ordemRepository.delete(ordemOpt.get());
		return true;
	}
}
