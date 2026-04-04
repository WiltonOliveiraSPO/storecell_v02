package com.storecell_v02.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "servicos")
public class Servico {

	// Chave primaria auto increment da tabela servicos.
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "servico_id")
	private Integer servicoId;

	// Nome do servico (obrigatorio).
	@Column(name = "nome", nullable = false, length = 150)
	private String nome;

	// Descricao do servico.
	@Column(name = "descricao", columnDefinition = "TEXT")
	private String descricao;

	// Valor do servico.
	@Column(name = "valor", nullable = false, precision = 10, scale = 2)
	private BigDecimal valor;

	// Tempo estimado em horas.
	@Column(name = "tempo_estimado_horas", precision = 5, scale = 2)
	private BigDecimal tempoEstimadoHoras;

	public Servico() {
		// Construtor padrao exigido pelo JPA.
	}

	public Integer getServicoId() {
		return servicoId;
	}

	public void setServicoId(Integer servicoId) {
		this.servicoId = servicoId;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

	public BigDecimal getTempoEstimadoHoras() {
		return tempoEstimadoHoras;
	}

	public void setTempoEstimadoHoras(BigDecimal tempoEstimadoHoras) {
		this.tempoEstimadoHoras = tempoEstimadoHoras;
	}

	@Override
	public String toString() {
		// Representacao simples para logs e selecoes.
		return servicoId + " - " + nome;
	}
}
