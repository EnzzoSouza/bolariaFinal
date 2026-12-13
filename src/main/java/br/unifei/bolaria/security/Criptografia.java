package br.unifei.bolaria.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * RNF07 / RE01: os dados pessoais do cliente (nome, telefone, endereço) são criptografados
 * no banco de dados com AES-256-GCM. A chave vem da variável de ambiente BOLARIA_CHAVE;
 * se ela não existir, uma chave padrão de desenvolvimento é usada (nunca em produção).
 *
 * Formato armazenado: Base64(IV de 12 bytes + texto cifrado + tag de autenticação).
 */
public final class Criptografia {

    private static final String ALGORITMO = "AES/GCM/NoPadding";
    private static final int TAMANHO_IV_BYTES = 12;
    private static final int TAMANHO_TAG_BITS = 128;

    /** Chave padrão de desenvolvimento, usada apenas se BOLARIA_CHAVE não for definida. */
    private static final String CHAVE_PADRAO_DEV = "bolaria-chave-de-desenvolvimento-trocar-em-producao";

    private static final SecretKeySpec CHAVE = derivarChave();

    private Criptografia() {
    }

    public static String cifrar(String textoClaro) {
        if (textoClaro == null) {
            return null;
        }
        try {
            byte[] iv = new byte[TAMANHO_IV_BYTES];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, CHAVE, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));
            byte[] cifrado = cipher.doFinal(textoClaro.getBytes(StandardCharsets.UTF_8));

            byte[] saida = new byte[iv.length + cifrado.length];
            System.arraycopy(iv, 0, saida, 0, iv.length);
            System.arraycopy(cifrado, 0, saida, iv.length, cifrado.length);
            return Base64.getEncoder().encodeToString(saida);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Não foi possível cifrar o dado.", e);
        }
    }

    public static String decifrar(String textoCifrado) {
        if (textoCifrado == null) {
            return null;
        }
        try {
            byte[] entrada = Base64.getDecoder().decode(textoCifrado);
            byte[] iv = new byte[TAMANHO_IV_BYTES];
            System.arraycopy(entrada, 0, iv, 0, TAMANHO_IV_BYTES);
            byte[] cifrado = new byte[entrada.length - TAMANHO_IV_BYTES];
            System.arraycopy(entrada, TAMANHO_IV_BYTES, cifrado, 0, cifrado.length);

            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.DECRYPT_MODE, CHAVE, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));
            return new String(cipher.doFinal(cifrado), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Não foi possível decifrar o dado. Se o banco tinha dados de antes da "
                    + "criptografia ser adicionada, recrie-o (docker compose down -v).", e);
        }
    }

    /** Deriva uma chave AES-256 a partir da variável de ambiente (ou da chave padrão de desenvolvimento). */
    private static SecretKeySpec derivarChave() {
        String segredo = System.getenv("BOLARIA_CHAVE");
        if (segredo == null || segredo.isBlank()) {
            segredo = CHAVE_PADRAO_DEV;
        }
        try {
            byte[] chave256 = MessageDigest.getInstance("SHA-256").digest(segredo.getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(chave256, "AES");
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritmo de hash indisponível.", e);
        }
    }
}
