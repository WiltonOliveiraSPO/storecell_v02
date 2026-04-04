// Script para adicionar/remover servicos na ordem.
document.addEventListener("DOMContentLoaded", () => {
	// Seleciona o container de itens e botoes de acao.
	const itensContainer = document.querySelector(".itens");
	const addButton = document.querySelector(".add-item");
	const totalInput = document.querySelector("#valor-total-ordem");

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

	const obterValorServico = (select) => {
		// Recupera valor do servico a partir do option selecionado.
		const option = select.options[select.selectedIndex];
		const valor = option?.dataset?.valor ? Number(option.dataset.valor) : 0;
		return valor;
	};

	const atualizarTotais = () => {
		// Atualiza subtotais por item e o total geral.
		let total = 0;
		const rows = itensContainer.querySelectorAll(".item-row");
		rows.forEach((row) => {
			const select = row.querySelector("select[name='servicoId']");
			const quantidadeInput = row.querySelector("input[name='quantidade']");
			const subtotalInput = row.querySelector(".subtotal");

			const quantidade = Number(quantidadeInput?.value || 0);
			const valor = obterValorServico(select);
			const subtotal = valor * quantidade;
			total += subtotal;

			if (subtotalInput) {
				subtotalInput.value = formatarMoeda(subtotal);
			}
		});

		if (totalInput) {
			totalInput.value = formatarMoeda(total);
		}
	};

	const validarDuplicados = (select) => {
		// Impede servicos duplicados nas linhas.
		if (!select || !select.value) {
			return;
		}
		const selecionados = Array.from(itensContainer.querySelectorAll("select[name='servicoId']"))
			.filter((el) => el !== select)
			.map((el) => el.value);
		if (selecionados.includes(select.value)) {
			alert("Este serviço já foi selecionado. Escolha outro.");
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
		// Recalcula totais e valida duplicados ao trocar servico.
		if (event.target.matches("select[name='servicoId']")) {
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

	atualizarBotoesRemover();
	atualizarTotais();
});
