package br.unifei.bolaria.repository.jdbc;

import br.unifei.bolaria.repository.ErroBancoException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Cria as tabelas na primeira execução (equivalente a um script de migração simples). */
public final class Esquema {

    private Esquema() {
    }

    public static void criarSeNecessario() {
        try (Connection c = Conexao.abrir(); Statement st = c.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS usuario (
                    id BIGSERIAL PRIMARY KEY,
                    nome VARCHAR(100) NOT NULL UNIQUE,
                    senha_hash VARCHAR(255) NOT NULL,
                    perfil VARCHAR(20) NOT NULL
                )""");
            // RNF07 / RE01: nome, telefone e endereço são gravados cifrados (ver ClienteJdbc),
            // por isso usam TEXT em vez de VARCHAR: o texto em Base64 fica maior que o original.
            st.execute("""
                CREATE TABLE IF NOT EXISTS cliente (
                    id BIGSERIAL PRIMARY KEY,
                    nome TEXT NOT NULL,
                    telefone TEXT NOT NULL,
                    endereco TEXT NOT NULL
                )""");
            // Caso a tabela já exista de uma versão anterior (sem criptografia), amplia as colunas.
            st.execute("ALTER TABLE cliente ALTER COLUMN nome TYPE TEXT");
            st.execute("ALTER TABLE cliente ALTER COLUMN telefone TYPE TEXT");
            st.execute("ALTER TABLE cliente ALTER COLUMN endereco TYPE TEXT");
            st.execute("""
                CREATE TABLE IF NOT EXISTS produto (
                    id BIGSERIAL PRIMARY KEY,
                    nome VARCHAR(150) NOT NULL,
                    sabor VARCHAR(100) NOT NULL,
                    tamanho VARCHAR(50) NOT NULL,
                    preco NUMERIC(10,2) NOT NULL
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS pedido (
                    id BIGSERIAL PRIMARY KEY,
                    cliente_id BIGINT NOT NULL REFERENCES cliente(id),
                    data_entrega TIMESTAMP NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    criado_em TIMESTAMP NOT NULL
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS item_pedido (
                    id BIGSERIAL PRIMARY KEY,
                    pedido_id BIGINT NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
                    produto_id BIGINT NOT NULL REFERENCES produto(id),
                    quantidade INT NOT NULL,
                    preco_unitario NUMERIC(10,2) NOT NULL
                )""");
        } catch (SQLException e) {
            throw new ErroBancoException("Não foi possível conectar ao banco de dados: " + e.getMessage(), e);
        }
    }
}
