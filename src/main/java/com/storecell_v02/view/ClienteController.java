package com.storecell_v02.view;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.storecell_v02.model.Cliente;
import com.storecell_v02.util.ClienteService;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

	private final ClienteService service;

	public ClienteController(ClienteService service) {
		// Injecao do service que centraliza as regras de clientes.
		this.service = service;
	}

	@GetMapping
	public String listar(@RequestParam(value = "index", required = false) Integer index, Model model) {
		// Carrega todos os clientes para navegação.
		List<Cliente> clientes = service.listarTodos();

		// Define o cliente atual com base no indice informado.
		Cliente clienteAtual = new Cliente();
		int currentIndex = -1;
		if (!clientes.isEmpty()) {
			currentIndex = index == null ? 0 : index;
			if (currentIndex < 0) {
				currentIndex = 0;
			}
			if (currentIndex >= clientes.size()) {
				currentIndex = clientes.size() - 1;
			}
			clienteAtual = clientes.get(currentIndex);
		}

		// Prepara dados da pagina: lista, cliente atual e indices para navegacao.
		model.addAttribute("clientes", clientes);
		model.addAttribute("clienteForm", clienteAtual);
		model.addAttribute("currentIndex", currentIndex);
		model.addAttribute("lastIndex", clientes.isEmpty() ? -1 : clientes.size() - 1);
		return "clientes";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		// Exibe formulario vazio sem selecionar nenhum cliente.
		List<Cliente> clientes = service.listarTodos();
		model.addAttribute("clientes", clientes);
		model.addAttribute("clienteForm", new Cliente());
		model.addAttribute("currentIndex", -1);
		model.addAttribute("lastIndex", clientes.isEmpty() ? -1 : clientes.size() - 1);
		return "clientes";
	}

	@GetMapping("/{id}")
	public String editar(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
		// Busca cliente para edicao e calcula indice atual para navegacao.
		return service.buscarPorId(id)
				.map(cliente -> {
					List<Cliente> clientes = service.listarTodos();
					int currentIndex = -1;
					for (int i = 0; i < clientes.size(); i++) {
						if (clientes.get(i).getClienteId().equals(id)) {
							currentIndex = i;
							break;
						}
					}
					model.addAttribute("clientes", clientes);
					model.addAttribute("clienteForm", cliente);
					model.addAttribute("currentIndex", currentIndex);
					model.addAttribute("lastIndex", clientes.isEmpty() ? -1 : clientes.size() - 1);
					return "clientes";
				})
				.orElseGet(() -> {
					// Se nao encontrar, retorna para a lista com aviso.
					redirectAttributes.addFlashAttribute("erro", "Cliente nao encontrado.");
					return "redirect:/clientes";
				});
	}

	@PostMapping
	public String salvar(Cliente cliente, RedirectAttributes redirectAttributes) {
		// Validacao simples: nome obrigatorio.
		if (cliente.getNome() == null || cliente.getNome().isBlank()) {
			redirectAttributes.addFlashAttribute("erro", "Nome e obrigatorio.");
			return "redirect:/clientes";
		}

		// Persiste o cliente e retorna para a lista.
		Cliente salvo = service.salvar(cliente);
		redirectAttributes.addFlashAttribute("mensagem", "Cliente salvo com sucesso.");
		return "redirect:/clientes/" + salvo.getClienteId();
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
		// Exclui o cliente informado.
		service.excluir(id);
		redirectAttributes.addFlashAttribute("mensagem", "Cliente excluido.");
		return "redirect:/clientes";
	}
}
