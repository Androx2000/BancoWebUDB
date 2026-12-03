package sv.udb.banco.seguridad;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hash de contraseñas con PBKDF2 (incluido en Java, sin librerías extra).
 *
 * <p>La clave nunca se guarda: se guarda "pbkdf2$iteraciones$sal$hash". La sal es
 * aleatoria por usuario, así dos personas con la misma clave tienen hashes distintos.
 * Para verificar se repite el cálculo con la misma sal y se comparan los resultados.</p>
 */
public final class Claves {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 210_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Claves() { }

    public static String hashear(String clave) {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = calcular(clave, sal, ITERACIONES);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERACIONES + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(hash);
    }

    public static boolean verificar(String clave, String guardado) {
        String[] partes = guardado.split("\\$");
        if (partes.length != 4 || !partes[0].equals("pbkdf2")) {
            return false;
        }
        Base64.Decoder b64 = Base64.getDecoder();
        byte[] sal = b64.decode(partes[2]);
        byte[] esperado = b64.decode(partes[3]);
        byte[] calculado = calcular(clave, sal, Integer.parseInt(partes[1]));
        // Comparación en tiempo constante: no revela cuántos bytes coincidieron.
        return MessageDigest.isEqual(esperado, calculado);
    }

    private static byte[] calcular(String clave, byte[] sal, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, iteraciones, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la clave", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Genera el hash de una clave para insertarlo a mano en la base. */
    public static void main(String[] args) {
        for (String clave : args) {
            System.out.println(clave + " -> " + hashear(clave));
        }
    }
}
