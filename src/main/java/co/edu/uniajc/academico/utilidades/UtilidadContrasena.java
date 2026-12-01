package co.edu.uniajc.academico.utilidades;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/** Hash de contraseñas: SHA-512 con sal aleatoria e iteraciones. Formato guardado: base64(sal):base64(hash). */
public final class UtilidadContrasena {
    private static final int ITERACIONES = 10_000;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private UtilidadContrasena() { }

    public static String hash(String password) {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal) + ":"
                + Base64.getEncoder().encodeToString(derivar(password, sal));
    }

    public static boolean verificar(String password, String guardado) {
        if (password == null || guardado == null) return false;
        String[] partes = guardado.split(":");
        if (partes.length != 2) return false;
        try {
            byte[] sal = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            return MessageDigest.isEqual(esperado, derivar(password, sal));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(String password, byte[] sal) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            md.update(sal);
            byte[] h = md.digest(password.getBytes(StandardCharsets.UTF_8));
            for (int i = 1; i < ITERACIONES; i++) {
                md.reset();
                h = md.digest(h);
            }
            return h;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
