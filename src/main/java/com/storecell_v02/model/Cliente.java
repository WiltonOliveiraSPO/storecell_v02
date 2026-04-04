package com.storecell_v02.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class Cliente {

	// Chave primaria auto increment da tabela clientes.
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "cliente_id")
	private Integer clienteId;

	// Nome do cliente (obrigatorio).
	@Column(name = "nome", nullable = false, length = 100)
	private String nome;

	// Telefone do cliente.
	@Column(name = "telefone", length = 15)
	private String telefone;

	// Email do cliente.
	@Column(name = "email", length = 100)
	private String email;

	// CPF unico do cliente.
	@Column(name = "cpf", length = 14, unique = true)
	private String cpf;

	// Data de cadastro gerada pelo banco (CURRENT_TIMESTAMP).
	@Column(name = "data_cadastro", insertable = false, updatable = false)
	private LocalDateTime dataCadastro;

	public Cliente() {
		// Construtor padrao exigido pelo JPA.
	}

	public Cliente(Integer clienteId, String nome, String telefone, String email, String cpf, LocalDateTime dataCadastro) {
		// Construtor completo para facilitar uso em testes e conversoes.
		this.clienteId = clienteId;
		this.nome = nome;
		this.telefone = telefone;
		this.email = email;
		this.cpf = cpf;
		this.dataCadastro = dataCadastro;
	}

	public Integer getClienteId() {
		return clienteId;
	}

	public void setClienteId(Integer clienteId) {
		this.clienteId = clienteId;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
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
		return clienteId + " - " + nome;
	}

	@Override
	public boolean equals(Object o) {
		// Comparacao por identidade da chave primaria.
		if (this == o) {
			return true;
		}
		if (!(o instanceof Cliente)) {
			return false;
		}
		Cliente cliente = (Cliente) o;
		return clienteId != null && clienteId.equals(cliente.clienteId);
	}

	@Override
	public int hashCode() {
		// Hash baseado na chave primaria para colecoes.
		return clienteId == null ? 0 : clienteId.hashCode();
	}
}
