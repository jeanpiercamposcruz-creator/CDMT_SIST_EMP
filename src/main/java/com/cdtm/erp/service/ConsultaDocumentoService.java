package com.cdtm.erp.service;

import java.io.Reader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Consulta DNI (8 dígitos) / RUC (11) en Decolecta. Lee {@code api.reniec.url}, {@code api.sunat.url} y
 * {@code api.reniec.token} de config.properties. Nunca lanza: sin token, sin red o con respuesta inválida
 * devuelve cadena vacía para que el cajero escriba el nombre a mano.
 */
public final class ConsultaDocumentoService {

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    /** Detalle del último fallo de {@link #consultar} (vacío si no hubo). */
    public static volatile String diagnostico = "";

    private ConsultaDocumentoService() {
    }

    /** Archivo junto al .jar en ejecución; si no existe allí, el de user.dir. Si no existe en ninguno, la ruta junto al .jar (o user.dir al correr desde clases). */
    public static java.io.File resolverArchivoExterno(String nombre) {
        java.io.File local = new java.io.File(nombre);
        try {
            java.io.File src = new java.io.File(ConsultaDocumentoService.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            boolean jar = src.isFile();
            java.io.File f = new java.io.File(jar ? src.getParentFile() : src, nombre);
            if (f.exists()) {
                return f;
            }
            java.io.File padre = new java.io.File(local.getAbsoluteFile().getParentFile().getParentFile(), nombre);
            if (!local.exists() && padre.exists()) {
                return padre;
            }
            if (jar && !local.exists()) {
                return f;
            }
        } catch (Exception ex) {
            // sin ubicación del jar: user.dir
        }
        return local;
    }

    /** Nombre o razón social del documento; cadena vacía si no se pudo obtener. */
    public static String consultar(String doc) {
        diagnostico = "";
        try {
            if (doc == null || !doc.matches("\\d{8}|\\d{11}")) {
                return "";
            }
            Properties p = new Properties();
            java.io.File cfg = resolverArchivoExterno("config.properties");
            try (Reader r = Files.newBufferedReader(cfg.toPath(), StandardCharsets.UTF_8)) {
                p.load(r);
            }
            String token = p.getProperty("api.reniec.token", "").replaceAll("[\\s\"']", "");
            String base = p.getProperty(doc.length() == 8 ? "api.reniec.url" : "api.sunat.url", "").trim();
            if (token.isEmpty()) {
                diagnostico = "Token no encontrado en config.properties";
                return "";
            }
            if (base.isEmpty()) {
                diagnostico = "Falta la URL api.reniec.url / api.sunat.url en config.properties";
                return "";
            }
            // GET (Decolecta) solo si la URL termina en "?numero=" o "/"; el resto (p. ej. apiperu.dev) es POST JSON.
            boolean get = !base.contains("apiperu.dev") && (base.endsWith("?numero=") || base.endsWith("/"));
            HttpRequest req;
            if (get) {
                // Decolecta: el token va en la URL y en el header a la vez.
                String url = base + doc + (base.contains("?") ? "&" : "?") + "token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
                req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8))
                        .header("Accept", "application/json")
                        .header("Authorization", "Bearer " + token)
                        .GET().build();
            } else {
                String body = "{\"" + (doc.length() == 8 ? "dni" : "ruc") + "\":\"" + doc + "\"}";
                req = HttpRequest.newBuilder(URI.create(base)).timeout(Duration.ofSeconds(8))
                        .header("Accept", "application/json")
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + token.trim())
                        .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
            }
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String json = res.body();
            if (res.statusCode() != 200 || json.matches("(?s).*\"success\"\\s*:\\s*false.*")) {
                String msg = valor(json, "message");
                diagnostico = msg.isEmpty() ? "No se pudo consultar el documento (HTTP " + res.statusCode() + ")" : msg;
                return "";
            }
            return nombreDesdeJson(json);
        } catch (Exception ex) {
            diagnostico = String.valueOf(ex);
            return "";
        }
    }

    /** Extrae el nombre de los campos de Decolecta o de los estándar. Visible para pruebas. */
    static String nombreDesdeJson(String json) {
        String n = primero(json, "nombre_completo", "nombre_o_razon_social", "full_name", "nombre", "razon_social", "razonSocial");
        if (n.isEmpty()) {
            n = unir(json, "nombres", "apellido_paterno", "apellido_materno");
        }
        if (n.isEmpty()) {
            n = unir(json, "first_name", "first_last_name", "second_last_name");
        }
        if (n.isEmpty()) {
            n = unir(json, "nombres", "apellidoPaterno", "apellidoMaterno");
        }
        return n;
    }

    private static String primero(String json, String... claves) {
        for (String c : claves) {
            String v = valor(json, c);
            if (!v.isEmpty()) {
                return v;
            }
        }
        return "";
    }

    private static String unir(String json, String... claves) {
        StringBuilder sb = new StringBuilder();
        for (String c : claves) {
            String v = valor(json, c);
            if (!v.isEmpty()) {
                sb.append(sb.length() > 0 ? " " : "").append(v);
            }
        }
        return sb.toString();
    }

    private static String valor(String json, String clave) {
        Matcher m = Pattern.compile("\"" + clave + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        if (!m.find()) {
            return "";
        }
        String s = m.group(1);
        Matcher u = Pattern.compile("\\\\u([0-9a-fA-F]{4})").matcher(s);
        StringBuffer sb = new StringBuffer();
        while (u.find()) {
            u.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf((char) Integer.parseInt(u.group(1), 16))));
        }
        u.appendTail(sb);
        return sb.toString().replace("\\\"", "\"").replace("\\\\", "\\").trim();
    }
}
