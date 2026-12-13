package br.unifei.bolaria.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class SenhasTest {

    @Test
    void hashNaoContemASenhaEConfereComASenhaCorreta() {
        String hash = Senhas.gerarHash("admin123");

        assertFalse(hash.contains("admin123"));
        assertTrue(Senhas.confere("admin123", hash));
    }

    @Test
    void senhaErradaNaoConfere() {
        assertFalse(Senhas.confere("outra", Senhas.gerarHash("admin123")));
    }

    @Test
    void mesmaSenhaGeraHashesDiferentesPorCausaDoSal() {
        assertNotEquals(Senhas.gerarHash("abc"), Senhas.gerarHash("abc"));
    }

    @Test
    void hashEmFormatoInvalidoNaoConfere() {
        assertFalse(Senhas.confere("abc", "isto-nao-e-um-hash"));
    }
}
