package com.storecell_v02.view;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.google.zxing.WriterException;
import com.storecell_v02.model.Cliente;
import com.storecell_v02.model.ItemVenda;
import com.storecell_v02.model.Produto;
import com.storecell_v02.model.Venda;
import com.storecell_v02.util.ClienteService;
import com.storecell_v02.util.ProdutoService;
import com.storecell_v02.util.QrCodeService;
import com.storecell_v02.util.VendaService;

@Controller
@RequestMapping("/vendas")
public class VendaController {

	private final VendaService vendaService;
	private final ClienteService clienteService;
	private final ProdutoService produtoService;
	private final QrCodeService qrCodeService;

	public VendaController(VendaService vendaService, ClienteService clienteService, ProdutoService produtoService,
			QrCodeService qrCodeService) {
		// Injecao de dependencias para vendas, clientes, produtos e QR Code.
		this.vendaService = vendaService;
		this.clienteService = clienteService;
		this.produtoService = produtoService;
		this.qrCodeService = qrCodeService;
	}

	@GetMapping
	public String listar(@RequestParam(value = "index", required = false) Integer index, Model model) {
		// Carrega todas as vendas para navegacao.
		List<Venda> vendas = vendaService.listarTodas();

		// Define a venda atual com base no indice informado.
		Venda vendaAtual = new Venda();
		int currentIndex = -1;
		if (!vendas.isEmpty()) {
			currentIndex = index == null ? 0 : index;
			if (currentIndex < 0) {
				currentIndex = 0;
			}
			if (currentIndex >= vendas.size()) {
				currentIndex = vendas.size() - 1;
			}
			vendaAtual = vendas.get(currentIndex);
		}

		// Carrega listas de clientes e produtos para os comboboxes.
		List<Cliente> clientes = clienteService.listarTodos();
		List<Produto> produtos = produtoService.listarTodos();

		// Prepara dados da pagina.
		model.addAttribute("vendas", vendas);
		model.addAttribute("vendaForm", vendaAtual);
		model.addAttribute("clientes", clientes);
		model.addAttribute("produtos", produtos);
		model.addAttribute("currentIndex", currentIndex);
		model.addAttribute("lastIndex", vendas.isEmpty() ? -1 : vendas.size() - 1);
		return "vendas";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		// Exibe formulario vazio sem selecionar nenhuma venda.
		List<Venda> vendas = vendaService.listarTodas();
		List<Cliente> clientes = clienteService.listarTodos();
		List<Produto> produtos = produtoService.listarTodos();

		model.addAttribute("vendas", vendas);
		model.addAttribute("vendaForm", new Venda());
		model.addAttribute("clientes", clientes);
		model.addAttribute("produtos", produtos);
		model.addAttribute("currentIndex", -1);
		model.addAttribute("lastIndex", vendas.isEmpty() ? -1 : vendas.size() - 1);
		return "vendas";
	}

	@GetMapping("/{id}")
	public String editar(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
		// Busca venda para edicao e calcula indice atual para navegacao.
		return vendaService.buscarPorId(id)
				.map(venda -> {
					List<Venda> vendas = vendaService.listarTodas();
					int currentIndex = -1;
					for (int i = 0; i < vendas.size(); i++) {
						if (vendas.get(i).getVendaId().equals(id)) {
							currentIndex = i;
							break;
						}
					}

					List<Cliente> clientes = clienteService.listarTodos();
					List<Produto> produtos = produtoService.listarTodos();

					model.addAttribute("vendas", vendas);
					model.addAttribute("vendaForm", venda);
					model.addAttribute("clientes", clientes);
					model.addAttribute("produtos", produtos);
					model.addAttribute("currentIndex", currentIndex);
					model.addAttribute("lastIndex", vendas.isEmpty() ? -1 : vendas.size() - 1);
					return "vendas";
				})
				.orElseGet(() -> {
					// Se nao encontrar, retorna para a lista com aviso.
					redirectAttributes.addFlashAttribute("erro", "Venda nao encontrada.");
					return "redirect:/vendas";
				});
	}

	@PostMapping
	public String salvar(@RequestParam(value = "vendaId", required = false) Integer vendaId,
			@RequestParam("clienteId") Integer clienteId,
			@RequestParam("produtoId") List<Integer> produtoIds,
			@RequestParam("quantidade") List<Integer> quantidades,
			@RequestParam(value = "desconto", required = false) BigDecimal desconto,
			@RequestParam("metodoPagamento") String metodoPagamento,
			@RequestParam(value = "chaveNfe", required = false) String chaveNfe,
			RedirectAttributes redirectAttributes) {
		// Validacoes basicas do formulario.
		if (clienteId == null || produtoIds == null || produtoIds.isEmpty()) {
			redirectAttributes.addFlashAttribute("erro", "Cliente e produto sao obrigatorios.");
			return "redirect:/vendas";
		}
		if (quantidades == null || quantidades.isEmpty()) {
			redirectAttributes.addFlashAttribute("erro", "Quantidade invalida.");
			return "redirect:/vendas";
		}
		if (metodoPagamento == null || metodoPagamento.isBlank()) {
			redirectAttributes.addFlashAttribute("erro", "Metodo de pagamento obrigatorio.");
			return "redirect:/vendas";
		}

		// Salva a venda com item unico e calcula total.
		Optional<Venda> vendaOpt = vendaService.salvarVenda(vendaId, clienteId, produtoIds, quantidades, desconto,
				metodoPagamento, chaveNfe);
		if (vendaOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute("erro", "Nao foi possivel salvar a venda.");
			return "redirect:/vendas";
		}
		redirectAttributes.addFlashAttribute("mensagem", "Venda salva com sucesso.");
		return "redirect:/vendas/" + vendaOpt.get().getVendaId();
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
		// Exclui a venda e devolve estoque.
		boolean ok = vendaService.excluirVenda(id);
		if (!ok) {
			redirectAttributes.addFlashAttribute("erro", "Nao foi possivel excluir a venda.");
			return "redirect:/vendas";
		}
		redirectAttributes.addFlashAttribute("mensagem", "Venda excluida.");
		return "redirect:/vendas";
	}

	@GetMapping("/{id}/nota")
	public String notaFiscal(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
		// Carrega dados da venda para a nota fiscal.
		Optional<Venda> vendaOpt = vendaService.buscarPorId(id);
		if (vendaOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute("erro", "Venda nao encontrada.");
			return "redirect:/vendas";
		}
		Venda venda = vendaOpt.get();
		ItemVenda item = venda.getItens().isEmpty() ? null : venda.getItens().get(0);

		model.addAttribute("venda", venda);
		model.addAttribute("item", item);
		return "nota-fiscal";
	}

	@GetMapping("/{id}/qr")
	public ResponseEntity<byte[]> qrCode(@PathVariable("id") Integer id) throws WriterException {
		// Gera o QR Code para consulta da nota fiscal.
		String conteudo = "http://localhost:8080/vendas/" + id + "/nota";
		byte[] imagem = qrCodeService.gerarQrCodePng(conteudo, 240);
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_PNG)
				.body(imagem);
	}

	@GetMapping("/{id}/barcode")
	public ResponseEntity<byte[]> codigoBarras(@PathVariable("id") Integer id) throws WriterException {
		// Gera o codigo de barras Code128 com a chave NFe.
		Optional<Venda> vendaOpt = vendaService.buscarPorId(id);
		if (vendaOpt.isEmpty() || vendaOpt.get().getChaveNfe() == null || vendaOpt.get().getChaveNfe().isBlank()) {
			return ResponseEntity.notFound().build();
		}
		String chave = vendaOpt.get().getChaveNfe();
		byte[] imagem = qrCodeService.gerarCodigoBarrasCode128Png(chave, 520, 120);
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_PNG)
				.body(imagem);
	}
}
