package com.cdtm.erp.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Seguridad del inicio de sesion. Ni el usuario ni la contrasena se guardan en texto plano:
 * el usuario se compara por su huella SHA-256 y la contrasena con PBKDF2-HMAC-SHA256 (sal + 120 000 iteraciones).
 */
public final class Seguridad {

    private static final int ITERACIONES = 120000;
    private static final String SAL = "0de3eba0866af097e9da22efb2dc2cef";
    private static final String HUELLA_CLAVE = "208008896b25a35e75e04374978d8e8713c42f2b14e4978ef3a937fb8baa862c";
    private static final String HUELLA_USUARIO = "813c68edb6ac52adcb21919a113688bb6d212e97fc81d89e47caa53190024fe5";

    private Seguridad() {
    }

    /** SHA-256 en hexadecimal (se usa para comparar el usuario sin guardarlo). */
    public static String hash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest((texto == null ? "" : texto).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Valida usuario y contrasena. Siempre hace el mismo trabajo, sea cual sea el dato incorrecto. */
    public static boolean verificarCredenciales(String usuario, String clave) {
        String u = usuario == null ? "" : usuario.trim().toLowerCase();
        boolean usuarioOk = iguales(hash(u), HUELLA_USUARIO);
        boolean claveOk = iguales(derivar(clave == null ? "" : clave), HUELLA_CLAVE);
        return usuarioOk && claveOk;
    }

    private static String derivar(String clave) {
        return derivar(clave, desdeHex(SAL));
    }

    private static String derivar(String clave, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, 256);
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return hex(f.generateSecret(spec).getEncoded());
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        } catch (InvalidKeySpecException ex) {
            throw new IllegalStateException(ex);
        }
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
     * Herramienta para cambiar las credenciales sin escribirlas en texto plano en el codigo.
     * Uso: java -cp build/classes com.cdtm.erp.util.Seguridad usuario@correo.com nuevaClave
     * e imprime las tres constantes (SAL, HUELLA_CLAVE, HUELLA_USUARIO) que se pegan arriba.
     */
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Uso: Seguridad <usuario> <clave>");
            return;
        }
        byte[] sal = new byte[16];
        new java.security.SecureRandom().nextBytes(sal);
        System.out.println("private static final String SAL = \"" + hex(sal) + "\";");
        System.out.println("private static final String HUELLA_CLAVE = \"" + derivar(args[1], sal) + "\";");
        System.out.println("private static final String HUELLA_USUARIO = \"" + hash(args[0].trim().toLowerCase()) + "\";");
    }
}
