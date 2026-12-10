package com.cdtm.erp.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Criptografía del inicio de sesión. Ni el usuario ni la contraseña se guardan en texto plano:
 * la contraseña se deriva con PBKDF2-HMAC-SHA256 (sal aleatoria + 120 000 iteraciones) y la
 * huella resultante se almacena en la tabla {@code usuario}.
 */
public final class Seguridad {

    public static final int ITERACIONES = 120000;

    /** Credenciales de demostración creadas automáticamente en la primera ejecución. */
    public static final String USUARIO_DEMO = "admin@cdmt.com";
    public static final String CLAVE_DEMO = "Fuerzagreen";
    public static final String SAL_DEMO = "9edb7db7a388a1808875ae9b364cc6f9";
    public static final String HUELLA_CLAVE_DEMO = "9f93ed5275b1695ff5e079ff6fdd7157476fa9d4272bc548b60fd1ba43fff8d8";

    private Seguridad() {
    }

    /** SHA-256 en hexadecimal (huella del usuario, útil para auditoría). */
    public static String hash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest((texto == null ? "" : texto).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Genera una sal aleatoria de 16 bytes expresada en hexadecimal. */
    public static String nuevaSal() {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return hex(sal);
    }

    /** Deriva la contraseña con PBKDF2-HMAC-SHA256 usando la sal indicada. */
    public static String derivarClave(String clave, String salHex) {
        if (clave == null || clave.isEmpty() || salHex == null || salHex.isEmpty()) {
            return "";
        }
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), desdeHex(salHex), ITERACIONES, 256);
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return hex(f.generateSecret(spec).getEncoded());
        } catch (NoSuchAlgorithmException | InvalidKeySpecException | RuntimeException ex) {
            return "";
        }
    }

    /** Compara una contraseña con la huella y la sal guardadas, en tiempo constante. */
    public static boolean verificarClave(String clave, String salHex, String huellaHex) {
        if (clave == null || clave.isEmpty() || salHex == null || salHex.isEmpty()
                || huellaHex == null || huellaHex.isEmpty()) {
            return false;
        }
        String calculada = derivarClave(clave, salHex);
        return !calculada.isEmpty() && iguales(calculada, huellaHex);
    }

    private static boolean iguales(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    private static String hex(byte[] d) {
        StringBuilder sb = new StringBuilder();
        for (byte x : d) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }

    private static byte[] desdeHex(String s) {
        byte[] r = new byte[s.length() / 2];
        for (int i = 0; i < r.length; i++) {
            r[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        }
        return r;
    }

    /**
     * Herramienta para crear o cambiar una cuenta sin escribir contraseñas en texto plano.
     * Uso: java -cp "target/classes;lib/*" com.cdtm.erp.util.Seguridad usuario@correo.com nuevaClave
     * Imprime una sentencia SQL lista para pegar en DB Browser (tabla {@code usuario}).
     */
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Uso: Seguridad <usuario> <clave>");
            return;
        }
        String usuario = args[0].trim().toLowerCase();
        String sal = nuevaSal();
        String huella = derivarClave(args[1], sal);
        System.out.println("-- Pega esta sentencia en DB Browser, pestaña Execute SQL:");
        System.out.println("INSERT INTO usuario (usuario, clave_hash, sal, nombre, rol, activo) VALUES ('"
                + usuario.replace("'", "''") + "', '" + huella + "', '" + sal + "', '"
                + usuario.replace("'", "''") + "', 'ADMIN', 1)");
        System.out.println("ON CONFLICT(usuario) DO UPDATE SET clave_hash = excluded.clave_hash, "
                + "sal = excluded.sal, activo = 1;");
    }
}
