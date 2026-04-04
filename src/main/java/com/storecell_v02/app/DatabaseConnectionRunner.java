package com.storecell_v02.app;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConnectionRunner implements CommandLineRunner {

	private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConnectionRunner.class);

	private final DataSource dataSource;

	public DatabaseConnectionRunner(DataSource dataSource) {
		// Injecao do DataSource configurado via application.properties.
		this.dataSource = dataSource;
	}

	@Override
	public void run(String... args) {
		// Abre uma conexao simples para validar a configuracao do MySQL na inicializacao.
		try (Connection connection = dataSource.getConnection()) {
			// Extrai metadados para exibir informacoes basicas sobre o banco conectado.
			DatabaseMetaData metaData = connection.getMetaData();
			LOGGER.info("Conexao OK com o banco: {} - URL: {}", metaData.getDatabaseProductName(),
					metaData.getURL());
		} catch (SQLException ex) {
			// Registra o erro de conexao para facilitar o diagnostico.
			LOGGER.error("Falha ao conectar no banco. Verifique URL/usuario/senha.", ex);
		}
	}
}
