package com.storecell_v02.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "produtos")
public class Produto {

	// Chave primaria auto increment da tabela produtos.
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "produto_id")
	private Integer produtoId;

	// Nome do produto (obrigatorio).
	@Column(name = "nome", nullable = false, length = 150)
	private String nome;

	// Descricao do produto.
	@Column(name = "descricao", columnDefinition = "TEXT")
	private String descricao;

	// Preco de custo do produto.
	@Column(name = "preco_custo", nullable = false, precision = 10, scale = 2)
	private BigDecimal precoCusto;

	// Preco de venda do produto.
	@Column(name = "preco_venda", nullable = false, precision = 10, scale = 2)
	private BigDecimal precoVenda;

	// Quantidade atual em estoque.
	@Column(name = "quantidade_estoque", nullable = false)
	private Integer quantidadeEstoque;

	// Codigo de barras unico.
	@Column(name = "codigo_barras", length = 50, unique = true)
	private String codigoBarras;

	// Data de cadastro gerada pelo banco (CURRENT_TIMESTAMP).
	@Column(name = "data_cadastro", insertable = false, updatable = false)
	private LocalDateTime dataCadastro;

	public Produto() {
		// Construtor padrao exigido pelo JPA.
	}

	public Produto(Integer produtoId, String nome, String descricao, BigDecimal precoCusto, BigDecimal precoVenda,
			Integer quantidadeEstoque, String codigoBarras, LocalDateTime dataCadastro) {
		// Construtor completo para facilitar uso em testes e conversoes.
		this.produtoId = produtoId;
		this.nome = nome;
		this.descricao = descricao;
		this.precoCusto = precoCusto;
		this.precoVenda = precoVenda;
		this.quantidadeEstoque = quantidadeEstoque;
		this.codigoBarras = codigoBarras;
		this.dataCadastro = dataCadastro;
	}

	public Integer getProdutoId() {
		return produtoId;
	}

	public void setProdutoId(Integer produtoId) {
		this.produtoId = produtoId;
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

	public BigDecimal getPrecoCusto() {
		return precoCusto;
	}

	public void setPrecoCusto(BigDecimal precoCusto) {
		this.precoCusto = precoCusto;
	}

	public BigDecimal getPrecoVenda() {
		return precoVenda;
	}

	public void setPrecoVenda(BigDecimal precoVenda) {
		this.precoVenda = precoVenda;
	}

	public Integer getQuantidadeEstoque() {
		return quantidadeEstoque;
	}

	public void setQuantidadeEstoque(Integer quantidadeEstoque) {
		this.quantidadeEstoque = quantidadeEstoque;
	}

	public String getCodigoBarras() {
		return codigoBarras;
	}

	public void setCodigoBarras(String codigoBarras) {
		this.codigoBarras = codigoBarras;
	}

	public LocalDateTime getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(LocalDateTime dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	@Override
	public String toString() {
		// Representacao simples para logs e selecoes.
		return produtoId + " - " + nome;
	}

	@Override
	public boolean equals(Object o) {
		// Comparacao por identidade da chave primaria.
		if (this == o) {
			return true;
		}
		if (!(o instanceof Produto)) {
			return false;
		}
		Produto produto = (Produto) o;
		return produtoId != null && produtoId.equals(produto.produtoId);
	}

	@Override
	public int hashCode() {
		// Hash baseado na chave primaria para colecoes.
		return produtoId == null ? 0 : produtoId.hashCode();
	}
}
