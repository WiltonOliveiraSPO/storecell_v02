package com.storecell_v02.model;

public enum StatusOrdem {
	// Status possiveis da ordem de reparo.
	ABERTO("Aberto"),
	EM_REPARO("Em Reparo"),
	AGUARDANDO_PECA("Aguardando Peça"),
	PRONTO("Pronto"),
	ENTREGUE("Entregue");

	private final String descricao;

	StatusOrdem(String descricao) {
		// Define descricao amigavel para o status.
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}
}
