package br.unifei.bolaria.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** RNF07 / RE01: os dados pessoais do cliente são cifrados e decifrados corretamente. */
class CriptografiaTest {

    @Test
    void cifrarEDecifrarDevolveOTextoOriginal() {
        String original = "Maria da Silva, (35) 99999-0000";

        String cifrado = Criptografia.cifrar(original);

        assertNotEquals(original, cifrado);
        assertEquals(original, Criptografia.decifrar(cifrado));
    }

    @Test
    void duasCifragensDoMesmoTextoGeramResultadosDiferentes() {
        // O IV aleatório garante isso; evita que dois clientes com o mesmo nome fiquem idênticos no banco.
        assertNotEquals(Criptografia.cifrar("Maria"), Criptografia.cifrar("Maria"));
    }

    @Test
    void decifrarTextoInvalidoFalhaDeFormaControlada() {
        assertThrows(IllegalStateException.class, () -> Criptografia.decifrar("isto-nao-e-um-texto-cifrado"));
    }

    @Test
    void nuloPermanecendoNulo() {
        assertEquals(null, Criptografia.cifrar(null));
        assertEquals(null, Criptografia.decifrar(null));
    }
}
