package com.storecell_v02.util;

import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;

@Service
public class QrCodeService {

	public byte[] gerarQrCodePng(String conteudo, int tamanho) throws WriterException {
		// Gera uma matriz QR com o conteudo informado.
		QRCodeWriter qrCodeWriter = new QRCodeWriter();
		BitMatrix matrix = qrCodeWriter.encode(conteudo, BarcodeFormat.QR_CODE, tamanho, tamanho);

		// Converte a matriz em PNG na memoria.
		try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
			MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
			return outputStream.toByteArray();
		} catch (Exception ex) {
			// Encapsula erro de IO em runtime para simplificar uso.
			throw new RuntimeException("Erro ao gerar QR Code", ex);
		}
	}

	public byte[] gerarCodigoBarrasCode128Png(String conteudo, int largura, int altura) throws WriterException {
		// Gera uma matriz Code128 com o conteudo informado.
		com.google.zxing.oned.Code128Writer writer = new com.google.zxing.oned.Code128Writer();
		BitMatrix matrix = writer.encode(conteudo, BarcodeFormat.CODE_128, largura, altura);

		// Converte a matriz em PNG na memoria.
		try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
			MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
			return outputStream.toByteArray();
		} catch (Exception ex) {
			// Encapsula erro de IO em runtime para simplificar uso.
			throw new RuntimeException("Erro ao gerar codigo de barras", ex);
		}
	}
}
