package br.unifei.bolaria.repository;

/** Falha de acesso ao banco de dados (conexão, SQL, etc.). */
public class ErroBancoException extends RuntimeException {

    public ErroBancoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
