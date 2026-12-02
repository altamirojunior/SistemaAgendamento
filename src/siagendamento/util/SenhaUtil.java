package siagendamento.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * RNF003: as senhas dos usuários não ficam em texto puro no banco, só o hash SHA-256.
 * O mesmo cálculo é feito pelo MySQL com SHA2('senha', 256) no script de criação.
 */
public class SenhaUtil {

    public static String gerarHash(String senha) {
        try {
            MessageDigest algoritmo = MessageDigest.getInstance("SHA-256");
            byte[] bytes = algoritmo.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexadecimal = new StringBuilder();
            for (byte b : bytes) {
                hexadecimal.append(String.format("%02x", b));
            }
            return hexadecimal.toString();
        } catch (NoSuchAlgorithmException erro) {
            throw new RuntimeException("SHA-256 não disponível", erro);
        }
    }
}
