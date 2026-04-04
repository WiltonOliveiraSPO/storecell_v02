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
@Table(name = "ordens_reparo_itens")
public class OrdemServicoItem {

	// Chave primaria auto increment da tabela de itens.
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "item_id")
	private Integer itemId;

	// Ordem associada ao item.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ordem_id", nullable = false)
	private OrdemReparo ordem;

	// Servico associado ao item.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "servico_id", nullable = false)
	private Servico servico;

	// Quantidade do servico (ex: 2 trocas).
	@Column(name = "quantidade", nullable = false)
	private Integer quantidade;

	// Valor unitario do servico.
	@Column(name = "valor_unitario", nullable = false, precision = 10, scale = 2)
	private BigDecimal valorUnitario;

	public OrdemServicoItem() {
		// Construtor padrao exigido pelo JPA.
	}

	public Integer getItemId() {
		return itemId;
	}

	public void setItemId(Integer itemId) {
		this.itemId = itemId;
	}

	public OrdemReparo getOrdem() {
		return ordem;
	}

	public void setOrdem(OrdemReparo ordem) {
		this.ordem = ordem;
	}

	public Servico getServico() {
		return servico;
	}

	public void setServico(Servico servico) {
		this.servico = servico;
	}

	public Integer getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(Integer quantidade) {
		this.quantidade = quantidade;
	}

	public BigDecimal getValorUnitario() {
		return valorUnitario;
	}

	public void setValorUnitario(BigDecimal valorUnitario) {
		this.valorUnitario = valorUnitario;
	}
}
