// Script para adicionar/remover itens da venda no formulario.
document.addEventListener("DOMContentLoaded", () => {
	// Seleciona o container de itens e botoes de acao.
	const itensContainer = document.querySelector(".itens");
	const addButton = document.querySelector(".add-item");
	const totalInput = document.querySelector("#valor-total");

	if (!itensContainer || !addButton) {
		return;
	}

	// Clona a primeira linha de item para usar como template.
	const templateRow = itensContainer.querySelector(".item-row");

	const formatarMoeda = (valor) => {
		// Formata valor decimal no padrao brasileiro.
		return new Intl.NumberFormat("pt-BR", {
			style: "currency",
			currency: "BRL",
		}).format(valor);
	};

	const obterPrecoEstoque = (select) => {
		// Recupera preco e estoque do option selecionado.
		const option = select.options[select.selectedIndex];
		const preco = option?.dataset?.preco ? Number(option.dataset.preco) : 0;
		const estoque = option?.dataset?.estoque ? Number(option.dataset.estoque) : 0;
		return { preco, estoque };
	};

	const atualizarTotais = () => {
		// Atualiza subtotais por item e o total geral da venda.
		let total = 0;
		const rows = itensContainer.querySelectorAll(".item-row");
		rows.forEach((row) => {
			const select = row.querySelector("select[name='produtoId']");
			const quantidadeInput = row.querySelector("input[name='quantidade']");
			const subtotalInput = row.querySelector(".subtotal");
			const aviso = row.querySelector(".estoque-aviso");

			const quantidade = Number(quantidadeInput?.value || 0);
			const { preco, estoque } = obterPrecoEstoque(select);
			const subtotal = preco * quantidade;
			total += subtotal;

			if (subtotalInput) {
				subtotalInput.value = formatarMoeda(subtotal);
			}

			// Mostra aviso de estoque insuficiente.
			if (aviso) {
				if (select?.value && quantidade > estoque) {
					aviso.textContent = `Estoque insuficiente. Disponível: ${estoque}`;
				} else {
					aviso.textContent = "";
				}
			}
		});

		if (totalInput) {
			totalInput.value = formatarMoeda(total);
		}
	};

	const validarDuplicados = (select) => {
		// Impede produtos duplicados nas linhas.
		if (!select || !select.value) {
			return;
		}
		const selecionados = Array.from(itensContainer.querySelectorAll("select[name='produtoId']"))
			.filter((el) => el !== select)
			.map((el) => el.value);
		if (selecionados.includes(select.value)) {
			alert("Este produto já foi selecionado. Escolha outro.");
			select.selectedIndex = 0;
		}
	};

	const atualizarBotoesRemover = () => {
		// Desativa o botao remover quando houver apenas um item.
		const rows = itensContainer.querySelectorAll(".item-row");
		rows.forEach((row) => {
			const removeButton = row.querySelector(".remove-item");
			if (removeButton) {
				removeButton.disabled = rows.length <= 1;
			}
		});
	};

	const adicionarItem = () => {
		// Adiciona nova linha baseada no template.
		if (!templateRow) {
			return;
		}
		const newRow = templateRow.cloneNode(true);
		const selects = newRow.querySelectorAll("select");
		const inputs = newRow.querySelectorAll("input");

		// Limpa selecao e quantidade.
		selects.forEach((select) => {
			select.selectedIndex = 0;
		});
		inputs.forEach((input) => {
			if (input.classList.contains("subtotal")) {
				input.value = formatarMoeda(0);
			} else {
				input.value = "1";
			}
		});

		itensContainer.appendChild(newRow);
		atualizarBotoesRemover();
		atualizarTotais();
	};

	const removerItem = (target) => {
		// Remove a linha clicada mantendo ao menos um item.
		const row = target.closest(".item-row");
		if (row) {
			row.remove();
			atualizarBotoesRemover();
			atualizarTotais();
		}
	};

	addButton.addEventListener("click", adicionarItem);

	itensContainer.addEventListener("click", (event) => {
		if (event.target.classList.contains("remove-item")) {
			removerItem(event.target);
		}
	});

	itensContainer.addEventListener("change", (event) => {
		// Recalcula totais e valida duplicados ao trocar produto.
		if (event.target.matches("select[name='produtoId']")) {
			validarDuplicados(event.target);
			atualizarTotais();
		}
	});

	itensContainer.addEventListener("input", (event) => {
		// Recalcula totais ao ajustar quantidades.
		if (event.target.matches("input[name='quantidade']")) {
			atualizarTotais();
		}
	});

	const formulario = document.querySelector("#venda-form");
	if (formulario) {
		formulario.addEventListener("submit", (event) => {
			// Bloqueia envio se houver algum item com estoque insuficiente.
			const avisos = itensContainer.querySelectorAll(".estoque-aviso");
			const existeAviso = Array.from(avisos).some((aviso) => aviso.textContent.trim().length > 0);
			if (existeAviso) {
				event.preventDefault();
				alert("Ajuste as quantidades para não exceder o estoque.");
			}
		});
	}

	atualizarBotoesRemover();
	atualizarTotais();
});
