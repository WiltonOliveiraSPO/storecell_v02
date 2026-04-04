package com.storecell_v02.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class StatusOrdemConverter implements AttributeConverter<StatusOrdem, String> {

	@Override
	public String convertToDatabaseColumn(StatusOrdem status) {
		// Salva o texto amigavel no banco (ex: "Aberto").
		return status == null ? null : status.getDescricao();
	}

	@Override
	public StatusOrdem convertToEntityAttribute(String dbData) {
		// Converte o texto do banco para o enum correspondente.
		if (dbData == null) {
			return null;
		}
		for (StatusOrdem status : StatusOrdem.values()) {
			if (status.getDescricao().equalsIgnoreCase(dbData.trim())) {
				return status;
			}
		}
		throw new IllegalArgumentException("Status desconhecido: " + dbData);
	}
}
