package br.unifei.bolaria.repository.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre conexões com o PostgreSQL. Os valores padrão correspondem ao docker-compose.yml;
 * podem ser trocados pelas variáveis de ambiente BOLARIA_DB_URL, BOLARIA_DB_USER e BOLARIA_DB_PASSWORD.
 */
public final class Conexao {

    private static final String URL = valor("BOLARIA_DB_URL", "jdbc:postgresql://localhost:5432/bolaria");
    private static final String USUARIO = valor("BOLARIA_DB_USER", "bolaria");
    private static final String SENHA = valor("BOLARIA_DB_PASSWORD", "bolaria");

    private Conexao() {
    }

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    private static String valor(String variavel, String padrao) {
        String v = System.getenv(variavel);
        return (v == null || v.isBlank()) ? padrao : v;
    }
}
