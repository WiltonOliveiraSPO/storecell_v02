package com.storecell_v02.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.storecell_v02.model.Cliente;
import com.storecell_v02.model.OrdemReparo;
import com.storecell_v02.model.OrdemServicoItem;
import com.storecell_v02.model.Servico;
import com.storecell_v02.model.StatusOrdem;
import com.storecell_v02.util.ClienteService;
import com.storecell_v02.util.OrdemReparoService;
import com.storecell_v02.util.PdfService;
import com.storecell_v02.util.ServicoService;

@Controller
@RequestMapping("/ordens")
public class OrdemReparoController {

	private final OrdemReparoService ordemService;
	private final ClienteService clienteService;
	private final ServicoService servicoService;
	private final PdfService pdfService;

	public OrdemReparoController(OrdemReparoService ordemService, ClienteService clienteService,
			ServicoService servicoService, PdfService pdfService) {
		// Injecao de dependencias para ordens, clientes e servicos.
		this.ordemService = ordemService;
		this.clienteService = clienteService;
		this.servicoService = servicoService;
		this.pdfService = pdfService;
	}

	@GetMapping
	public String listar(@RequestParam(value = "index", required = false) Integer index, Model model) {
		// Carrega todas as ordens para navegacao.
		List<OrdemReparo> ordens = ordemService.listarTodas();

		// Define a ordem atual com base no indice informado.
		OrdemReparo ordemAtual = new OrdemReparo();
		int currentIndex = -1;
		if (!ordens.isEmpty()) {
			currentIndex = index == null ? 0 : index;
			if (currentIndex < 0) {
				currentIndex = 0;
			}
			if (currentIndex >= ordens.size()) {
				currentIndex = ordens.size() - 1;
			}
			ordemAtual = ordens.get(currentIndex);
		}

		// Carrega listas de clientes e servicos para os comboboxes.
		List<Cliente> clientes = clienteService.listarTodos();
		List<Servico> servicos = servicoService.listarTodos();

		model.addAttribute("ordens", ordens);
		model.addAttribute("ordemForm", ordemAtual);
		model.addAttribute("ordemItens", prepararItens(ordemAtual));
		model.addAttribute("clientes", clientes);
		model.addAttribute("servicos", servicos);
		model.addAttribute("statusList", StatusOrdem.values());
		model.addAttribute("currentIndex", currentIndex);
		model.addAttribute("lastIndex", ordens.isEmpty() ? -1 : ordens.size() - 1);
		return "ordens";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		// Exibe formulario vazio sem selecionar nenhuma ordem.
		List<OrdemReparo> ordens = ordemService.listarTodas();
		List<Cliente> clientes = clienteService.listarTodos();
		List<Servico> servicos = servicoService.listarTodos();

		model.addAttribute("ordens", ordens);
		model.addAttribute("ordemForm", new OrdemReparo());
		model.addAttribute("ordemItens", prepararItens(new OrdemReparo()));
		model.addAttribute("clientes", clientes);
		model.addAttribute("servicos", servicos);
		model.addAttribute("statusList", StatusOrdem.values());
		model.addAttribute("currentIndex", -1);
		model.addAttribute("lastIndex", ordens.isEmpty() ? -1 : ordens.size() - 1);
		return "ordens";
	}

	@GetMapping("/{id}")
	public String editar(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
		// Busca ordem para edicao e calcula indice atual para navegacao.
		return ordemService.buscarPorId(id)
				.map(ordem -> {
					List<OrdemReparo> ordens = ordemService.listarTodas();
					int currentIndex = -1;
					for (int i = 0; i < ordens.size(); i++) {
						if (ordens.get(i).getOrdemId().equals(id)) {
							currentIndex = i;
							break;
						}
					}

					List<Cliente> clientes = clienteService.listarTodos();
					List<Servico> servicos = servicoService.listarTodos();

					model.addAttribute("ordens", ordens);
					model.addAttribute("ordemForm", ordem);
					model.addAttribute("ordemItens", prepararItens(ordem));
					model.addAttribute("clientes", clientes);
					model.addAttribute("servicos", servicos);
					model.addAttribute("statusList", StatusOrdem.values());
					model.addAttribute("currentIndex", currentIndex);
					model.addAttribute("lastIndex", ordens.isEmpty() ? -1 : ordens.size() - 1);
					return "ordens";
				})
				.orElseGet(() -> {
					// Se nao encontrar, retorna para a lista com aviso.
					redirectAttributes.addFlashAttribute("erro", "Ordem nao encontrada.");
					return "redirect:/ordens";
				});
	}

	@PostMapping
	public String salvar(@RequestParam(value = "ordemId", required = false) Integer ordemId,
			@RequestParam("clienteId") Integer clienteId,
			@RequestParam("servicoId") List<Integer> servicoIds,
			@RequestParam("quantidade") List<Integer> quantidades,
			@RequestParam(value = "desconto", required = false) BigDecimal desconto,
			@RequestParam("status") StatusOrdem status,
			@RequestParam("dispositivoModelo") String dispositivoModelo,
			@RequestParam("problemaRelatado") String problemaRelatado,
			@RequestParam(value = "observacoes", required = false) String observacoes,
			@RequestParam(value = "dataPrevisaoEntrega", required = false) String dataPrevisaoEntrega,
			RedirectAttributes redirectAttributes) {
		// Validacoes basicas do formulario.
		if (clienteId == null || servicoIds == null || servicoIds.isEmpty()) {
			redirectAttributes.addFlashAttribute("erro", "Cliente e servicos sao obrigatorios.");
			return "redirect:/ordens";
		}
		if (quantidades == null || quantidades.isEmpty()) {
			redirectAttributes.addFlashAttribute("erro", "Quantidade invalida.");
			return "redirect:/ordens";
		}
		if (dispositivoModelo == null || dispositivoModelo.isBlank()) {
			redirectAttributes.addFlashAttribute("erro", "Modelo do dispositivo obrigatorio.");
			return "redirect:/ordens";
		}
		if (problemaRelatado == null || problemaRelatado.isBlank()) {
			redirectAttributes.addFlashAttribute("erro", "Problema relatado obrigatorio.");
			return "redirect:/ordens";
		}

		LocalDate dataPrevisao = dataPrevisaoEntrega == null || dataPrevisaoEntrega.isBlank()
				? null
				: LocalDate.parse(dataPrevisaoEntrega);

		Optional<OrdemReparo> ordemOpt = ordemService.salvarOrdem(ordemId, clienteId, servicoIds, quantidades,
				desconto, status, dispositivoModelo, problemaRelatado, observacoes, dataPrevisao);
		if (ordemOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute("erro", "Nao foi possivel salvar a ordem.");
			return "redirect:/ordens";
		}
		redirectAttributes.addFlashAttribute("mensagem", "Ordem salva com sucesso.");
		return "redirect:/ordens/" + ordemOpt.get().getOrdemId();
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
		// Exclui a ordem informada.
		boolean ok = ordemService.excluirOrdem(id);
		if (!ok) {
			redirectAttributes.addFlashAttribute("erro", "Nao foi possivel excluir a ordem.");
			return "redirect:/ordens";
		}
		redirectAttributes.addFlashAttribute("mensagem", "Ordem excluida.");
		return "redirect:/ordens";
	}

	@GetMapping("/{id}/pdf")
	public org.springframework.http.ResponseEntity<byte[]> pdf(@PathVariable("id") Integer id) {
		// Gera PDF da ordem para impressao.
		Optional<OrdemReparo> ordemOpt = ordemService.buscarPorId(id);
		if (ordemOpt.isEmpty()) {
			return org.springframework.http.ResponseEntity.notFound().build();
		}
		byte[] pdf = pdfService.gerarPdfOrdem(ordemOpt.get());
		return org.springframework.http.ResponseEntity.ok()
				.header("Content-Disposition", "inline; filename=ordem-" + id + ".pdf")
				.contentType(org.springframework.http.MediaType.APPLICATION_PDF)
				.body(pdf);
	}

	private List<OrdemServicoItem> prepararItens(OrdemReparo ordem) {
		// Garante que a tela sempre tenha ao menos uma linha de item.
		List<OrdemServicoItem> itens = new ArrayList<>();
		if (ordem != null && ordem.getItens() != null && !ordem.getItens().isEmpty()) {
			itens.addAll(ordem.getItens());
		} else {
			itens.add(new OrdemServicoItem());
		}
		return itens;
	}
}
