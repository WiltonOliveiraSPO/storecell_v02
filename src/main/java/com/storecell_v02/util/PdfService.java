package com.storecell_v02.util;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.storecell_v02.model.OrdemReparo;
import com.storecell_v02.model.OrdemServicoItem;

@Service
public class PdfService {

	private final QrCodeService qrCodeService;

	public PdfService(QrCodeService qrCodeService) {
		// Injecao do gerador de QR Code para a OS.
		this.qrCodeService = qrCodeService;
	}

	public byte[] gerarPdfOrdem(OrdemReparo ordem) {
		// Gera um PDF A4 com os dados da ordem de servico.
		try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
			Document document = new Document(PageSize.A4, 36, 36, 36, 36);
			PdfWriter.getInstance(document, outputStream);
			document.open();

			Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
			Font subtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
			Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);

			// Cabecalho com dados da empresa (placeholder).
			Paragraph empresa = new Paragraph("Storecell", titulo);
			empresa.setAlignment(Element.ALIGN_CENTER);
			document.add(empresa);
			document.add(new Paragraph("Rua Exemplo, 123 - Centro", normal));
			document.add(new Paragraph("São Paulo - SP", normal));
			document.add(new Paragraph("Telefone: (11) 0000-0000", normal));
			document.add(new Paragraph("CNPJ: 00.000.000/0001-00", normal));
			document.add(new Paragraph(" "));

			// Dados principais da ordem.
			document.add(new Paragraph("Ordem de Serviço #" + ordem.getOrdemId(), subtitulo));
			document.add(new Paragraph("Cliente: " + ordem.getCliente().getClienteId() + " - "
					+ ordem.getCliente().getNome(), normal));
			document.add(new Paragraph("Status: " + (ordem.getStatus() != null ? ordem.getStatus().getDescricao() : ""),
					normal));
			document.add(new Paragraph("Dispositivo: " + ordem.getDispositivoModelo(), normal));
			document.add(new Paragraph("Problema relatado: " + ordem.getProblemaRelatado(), normal));
			document.add(new Paragraph("Previsão de entrega: "
					+ (ordem.getDataPrevisaoEntrega() != null ? ordem.getDataPrevisaoEntrega() : ""), normal));
			document.add(new Paragraph(" "));

			// Tabela de itens da ordem.
			PdfPTable tabela = new PdfPTable(4);
			tabela.setWidthPercentage(100);
			tabela.setWidths(new float[] { 45, 15, 20, 20 });

			adicionarCabecalho(tabela, "Serviço");
			adicionarCabecalho(tabela, "Qtd");
			adicionarCabecalho(tabela, "Valor");
			adicionarCabecalho(tabela, "Subtotal");

			BigDecimal total = BigDecimal.ZERO;
			for (OrdemServicoItem item : ordem.getItens()) {
				BigDecimal subtotal = item.getValorUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));
				total = total.add(subtotal);

				tabela.addCell(new Phrase(item.getServico().getNome(), normal));
				tabela.addCell(new Phrase(String.valueOf(item.getQuantidade()), normal));
				tabela.addCell(new Phrase("R$ " + item.getValorUnitario(), normal));
				tabela.addCell(new Phrase("R$ " + subtotal, normal));
			}
			document.add(tabela);
			document.add(new Paragraph(" "));

			// Total final.
			document.add(new Paragraph("Total: R$ " + total, subtitulo));
			if (ordem.getObservacoes() != null && !ordem.getObservacoes().isBlank()) {
				document.add(new Paragraph("Observações: " + ordem.getObservacoes(), normal));
			}

			document.add(new Paragraph(" "));

			// QR Code da OS para consulta rapida.
			String conteudoQr = "http://localhost:8080/ordens/" + ordem.getOrdemId();
			byte[] qrBytes = qrCodeService.gerarQrCodePng(conteudoQr, 160);
			Image qrImage = Image.getInstance(qrBytes);
			qrImage.setAlignment(Element.ALIGN_CENTER);
			document.add(new Paragraph("Consulta da OS:", normal));
			document.add(qrImage);

			document.add(new Paragraph(" "));

			// Linha de assinatura do cliente.
			Paragraph assinatura = new Paragraph("Assinatura do Cliente: ____________________________________", normal);
			assinatura.setSpacingBefore(20);
			document.add(assinatura);

			document.close();
			return outputStream.toByteArray();
		} catch (Exception ex) {
			// Encapsula erro de geracao do PDF em runtime.
			throw new RuntimeException("Erro ao gerar PDF da ordem", ex);
		}
	}

	private void adicionarCabecalho(PdfPTable tabela, String texto) {
		// Adiciona celula de cabecalho com estilo simples.
		Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
		PdfPCell cell = new PdfPCell(new Phrase(texto, headerFont));
		cell.setHorizontalAlignment(Element.ALIGN_LEFT);
		tabela.addCell(cell);
	}
}
