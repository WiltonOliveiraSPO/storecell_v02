package com.storecell_v02.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "itens_venda")
public class ItemVenda {

	// Chave primaria auto increment da tabela itens_venda.
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "item_venda_id")
	private Integer itemVendaId;

	// Venda associada ao item.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "venda_id", nullable = false)
	private Venda venda;

	// Produto associado ao item.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "produto_id", nullable = false)
	private Produto produto;

	// Quantidade vendida do produto.
	@Column(name = "quantidade", nullable = false)
	private Integer quantidade;

	// Preco unitario no momento da venda.
	@Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
	private BigDecimal precoUnitario;

	public ItemVenda() {
		// Construtor padrao exigido pelo JPA.
	}

	public Integer getItemVendaId() {
		return itemVendaId;
	}

	public void setItemVendaId(Integer itemVendaId) {
		this.itemVendaId = itemVendaId;
	}

	public Venda getVenda() {
		return venda;
	}

	public void setVenda(Venda venda) {
		this.venda = venda;
	}

	public Produto getProduto() {
		return produto;
	}

	public void setProduto(Produto produto) {
		this.produto = produto;
	}

	public Integer getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(Integer quantidade) {
		this.quantidade = quantidade;
	}

	public BigDecimal getPrecoUnitario() {
		return precoUnitario;
	}

	public void setPrecoUnitario(BigDecimal precoUnitario) {
		this.precoUnitario = precoUnitario;
	}
}
