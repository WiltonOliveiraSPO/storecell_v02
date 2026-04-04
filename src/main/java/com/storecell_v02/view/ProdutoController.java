package com.storecell_v02.view;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.storecell_v02.model.Produto;
import com.storecell_v02.util.ProdutoService;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

	private final ProdutoService service;

	public ProdutoController(ProdutoService service) {
		// Injecao do service que centraliza as regras de produtos.
		this.service = service;
	}

	@GetMapping
	public String listar(@RequestParam(value = "index", required = false) Integer index, Model model) {
		// Carrega todos os produtos para navegacao.
		List<Produto> produtos = service.listarTodos();

		// Define o produto atual com base no indice informado.
		Produto produtoAtual = new Produto();
		int currentIndex = -1;
		if (!produtos.isEmpty()) {
			currentIndex = index == null ? 0 : index;
			if (currentIndex < 0) {
				currentIndex = 0;
			}
			if (currentIndex >= produtos.size()) {
				currentIndex = produtos.size() - 1;
			}
			produtoAtual = produtos.get(currentIndex);
		}

		// Prepara dados da pagina: lista, produto atual e indices para navegacao.
		model.addAttribute("produtos", produtos);
		model.addAttribute("produtoForm", produtoAtual);
		model.addAttribute("currentIndex", currentIndex);
		model.addAttribute("lastIndex", produtos.isEmpty() ? -1 : produtos.size() - 1);
		return "produtos";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		// Exibe formulario vazio sem selecionar nenhum produto.
		List<Produto> produtos = service.listarTodos();
		model.addAttribute("produtos", produtos);
		model.addAttribute("produtoForm", new Produto());
		model.addAttribute("currentIndex", -1);
		model.addAttribute("lastIndex", produtos.isEmpty() ? -1 : produtos.size() - 1);
		return "produtos";
	}

	@GetMapping("/{id}")
	public String editar(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
		// Busca produto para edicao e calcula indice atual para navegacao.
		return service.buscarPorId(id)
				.map(produto -> {
					List<Produto> produtos = service.listarTodos();
					int currentIndex = -1;
					for (int i = 0; i < produtos.size(); i++) {
						if (produtos.get(i).getProdutoId().equals(id)) {
							currentIndex = i;
							break;
						}
					}
					model.addAttribute("produtos", produtos);
					model.addAttribute("produtoForm", produto);
					model.addAttribute("currentIndex", currentIndex);
					model.addAttribute("lastIndex", produtos.isEmpty() ? -1 : produtos.size() - 1);
					return "produtos";
				})
				.orElseGet(() -> {
					// Se nao encontrar, retorna para a lista com aviso.
					redirectAttributes.addFlashAttribute("erro", "Produto nao encontrado.");
					return "redirect:/produtos";
				});
	}

	@PostMapping
	public String salvar(Produto produto, RedirectAttributes redirectAttributes) {
		// Validacao simples: nome e precos obrigatorios.
		if (produto.getNome() == null || produto.getNome().isBlank()) {
			redirectAttributes.addFlashAttribute("erro", "Nome e obrigatorio.");
			return "redirect:/produtos";
		}
		if (produto.getPrecoCusto() == null || produto.getPrecoVenda() == null) {
			redirectAttributes.addFlashAttribute("erro", "Precos sao obrigatorios.");
			return "redirect:/produtos";
		}

		// Garante quantidade de estoque nao nula.
		if (produto.getQuantidadeEstoque() == null) {
			produto.setQuantidadeEstoque(0);
		}

		// Persiste o produto e retorna para a tela do registro salvo.
		Produto salvo = service.salvar(produto);
		redirectAttributes.addFlashAttribute("mensagem", "Produto salvo com sucesso.");
		return "redirect:/produtos/" + salvo.getProdutoId();
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
		// Exclui o produto informado.
		service.excluir(id);
		redirectAttributes.addFlashAttribute("mensagem", "Produto excluido.");
		return "redirect:/produtos";
	}

	@PostMapping("/{id}/vender")
	public String vender(@PathVariable("id") Integer id,
			@RequestParam("quantidade") Integer quantidade,
			RedirectAttributes redirectAttributes) {
		// Reduz o estoque na venda, se possivel.
		if (quantidade == null) {
			redirectAttributes.addFlashAttribute("erro", "Quantidade invalida.");
			return "redirect:/produtos/" + id;
		}
		boolean ok = service.reduzirEstoque(id, quantidade);
		if (!ok) {
			redirectAttributes.addFlashAttribute("erro", "Nao foi possivel reduzir o estoque.");
			return "redirect:/produtos/" + id;
		}
		redirectAttributes.addFlashAttribute("mensagem", "Estoque atualizado apos venda.");
		return "redirect:/produtos/" + id;
	}
}
