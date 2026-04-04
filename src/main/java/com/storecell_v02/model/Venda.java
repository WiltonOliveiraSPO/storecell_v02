package com.storecell_v02.model;

import java.math.BigDecimal;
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

@Entity
@Table(name = "vendas")
public class Venda {

	// Chave primaria auto increment da tabela vendas.
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "venda_id")
	private Integer vendaId;

	// Cliente associado a venda.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cliente_id")
	private Cliente cliente;

	// Data da venda gerada pelo banco (CURRENT_TIMESTAMP).
	@Column(name = "data_venda", insertable = false, updatable = false)
	private LocalDateTime dataVenda;

	// Valor total calculado da venda.
	@Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
	private BigDecimal valorTotal;

	// Desconto aplicado na venda.
	@Column(name = "desconto", precision = 10, scale = 2)
	private BigDecimal desconto;

	// Metodo de pagamento (Cartao, Dinheiro, PIX, etc).
	@Column(name = "metodo_pagamento", nullable = false, length = 50)
	private String metodoPagamento;

	// Chave NFe (44 digitos) gerada externamente pela SEFAZ.
	@Column(name = "chave_nfe", length = 44)
	private String chaveNfe;

	// Itens da venda vinculados ao registro.
	@OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ItemVenda> itens = new ArrayList<>();

	public Venda() {
		// Construtor padrao exigido pelo JPA.
	}

	public Integer getVendaId() {
		return vendaId;
	}

	public void setVendaId(Integer vendaId) {
		this.vendaId = vendaId;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public LocalDateTime getDataVenda() {
		return dataVenda;
	}

	public void setDataVenda(LocalDateTime dataVenda) {
		this.dataVenda = dataVenda;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public void setValorTotal(BigDecimal valorTotal) {
		this.valorTotal = valorTotal;
	}

	public BigDecimal getDesconto() {
		return desconto;
	}

	public void setDesconto(BigDecimal desconto) {
		this.desconto = desconto;
	}

	public String getMetodoPagamento() {
		return metodoPagamento;
	}

	public void setMetodoPagamento(String metodoPagamento) {
		this.metodoPagamento = metodoPagamento;
	}

	public String getChaveNfe() {
		return chaveNfe;
	}

	public void setChaveNfe(String chaveNfe) {
		this.chaveNfe = chaveNfe;
	}

	public List<ItemVenda> getItens() {
		return itens;
	}

	public void setItens(List<ItemVenda> itens) {
		this.itens = itens;
	}

	public void adicionarItem(ItemVenda item) {
		// Garante o vinculo bidirecional entre venda e item.
		itens.add(item);
		item.setVenda(this);
	}

	public void removerItens() {
		// Remove itens garantindo limpeza do vinculo.
		itens.clear();
	}
}
