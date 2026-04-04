package com.storecell_v02;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Define explicitamente o pacote base para garantir o scan de controllers e services.
@SpringBootApplication(scanBasePackages = "com.storecell_v02")
public class StorecellV02Application {

	public static void main(String[] args) {
		// Inicia o contexto Spring Boot e todos os componentes da aplicacao.
		SpringApplication.run(StorecellV02Application.class, args);
	}

}
