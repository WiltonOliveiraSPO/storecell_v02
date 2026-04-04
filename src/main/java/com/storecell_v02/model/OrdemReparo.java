package com.storecell_v02.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Convert;

@Entity
@Table(name = "ordens_reparo")
public class OrdemReparo {

	// Chave primaria auto increment da tabela ordens_reparo.
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ordem_id")
	private Integer ordemId;

	// Cliente associado a ordem de reparo.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cliente_id", nullable = false)
	private Cliente cliente;

	// Servico principal (opcional) conforme a tabela original.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "servico_id")
	private Servico servicoPrincipal;

	// Data de entrada gerada pelo banco (CURRENT_TIMESTAMP).
	@Column(name = "data_entrada", insertable = false, updatable = false)
	private LocalDateTime dataEntrada;

	// Data prevista de entrega.
	@Column(name = "data_previsao_entrega")
	private LocalDate dataPrevisaoEntrega;

	// Data de conclusao.
	@Column(name = "data_conclusao")
	private LocalDateTime dataConclusao;

	// Modelo do dispositivo (obrigatorio).
	@Column(name = "dispositivo_modelo", nullable = false, length = 100)
	private String dispositivoModelo;

	// Problema relatado pelo cliente.
	@Column(name = "problema_relatado", nullable = false, columnDefinition = "TEXT")
	private String problemaRelatado;

	// Status da ordem de reparo (mapeado para o texto salvo no banco).
	@Convert(converter = StatusOrdemConverter.class)
	@Column(name = "status", nullable = false, length = 20)
	private StatusOrdem status;

	// Valor total calculado da ordem.
	@Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
	private BigDecimal valorTotal;

	// Observacoes adicionais.
	@Column(name = "observacoes", columnDefinition = "TEXT")
	private String observacoes;

	// Itens de servico vinculados a ordem.
	@OneToMany(mappedBy = "ordem", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrdemServicoItem> itens = new ArrayList<>();

	public OrdemReparo() {
		// Construtor padrao exigido pelo JPA.
	}

	public Integer getOrdemId() {
		return ordemId;
	}

	public void setOrdemId(Integer ordemId) {
		this.ordemId = ordemId;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public Servico getServicoPrincipal() {
		return servicoPrincipal;
	}

	public void setServicoPrincipal(Servico servicoPrincipal) {
		this.servicoPrincipal = servicoPrincipal;
	}

	public LocalDateTime getDataEntrada() {
		return dataEntrada;
	}

	public void setDataEntrada(LocalDateTime dataEntrada) {
		this.dataEntrada = dataEntrada;
	}

	public LocalDate getDataPrevisaoEntrega() {
		return dataPrevisaoEntrega;
	}

	public void setDataPrevisaoEntrega(LocalDate dataPrevisaoEntrega) {
		this.dataPrevisaoEntrega = dataPrevisaoEntrega;
	}

	public LocalDateTime getDataConclusao() {
		return dataConclusao;
	}

	public void setDataConclusao(LocalDateTime dataConclusao) {
		this.dataConclusao = dataConclusao;
	}

	public String getDispositivoModelo() {
		return dispositivoModelo;
	}

	public void setDispositivoModelo(String dispositivoModelo) {
		this.dispositivoModelo = dispositivoModelo;
	}

	public String getProblemaRelatado() {
		return problemaRelatado;
	}

	public void setProblemaRelatado(String problemaRelatado) {
		this.problemaRelatado = problemaRelatado;
	}

	public StatusOrdem getStatus() {
		return status;
	}

	public void setStatus(StatusOrdem status) {
		this.status = status;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public void setValorTotal(BigDecimal valorTotal) {
		this.valorTotal = valorTotal;
	}

	public String getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(String observacoes) {
		this.observacoes = observacoes;
	}

	public List<OrdemServicoItem> getItens() {
		return itens;
	}

	public void setItens(List<OrdemServicoItem> itens) {
		this.itens = itens;
	}

	public void adicionarItem(OrdemServicoItem item) {
		// Garante o vinculo bidirecional entre ordem e item.
		itens.add(item);
		item.setOrdem(this);
	}

	public void removerItens() {
		// Remove itens garantindo limpeza do vinculo.
		itens.clear();
	}
}
