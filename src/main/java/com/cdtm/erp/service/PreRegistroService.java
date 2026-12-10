package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.model.PreRegistro;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Reglas del pre-registro: prioridad de atención, autocorrección de textos y campos que faltan para Matrícula. */
public final class PreRegistroService {

    public static final String URL_POR_DEFECTO = "https://cdtm-preregistro.vercel.app";

    private PreRegistroService() {
    }

    /** Enlace público del formulario ({@code preregistro.url} en config.properties). */
    public static String enlaceFormulario() {
        try {
            String u = ConexionDB.propiedad("preregistro.url");
            return u.isEmpty() ? URL_POR_DEFECTO : u;
        } catch (Exception e) {
            return URL_POR_DEFECTO;
        }
    }

    /** 1) Presencial con ayuda, 2) Presencial por llegada, 3) Virtual por llegada (id ascendente). */
    public static final Comparator<PreRegistro> PRIORIDAD = Comparator
            .comparingInt(PreRegistroService::grupo)
            .thenComparingInt(p -> p.id);

    private static int grupo(PreRegistro p) {
        if (p.esPresencial()) {
            return p.requiereAyuda ? 0 : 1;
        }
        return 2;
    }

    public static List<PreRegistro> ordenar(List<PreRegistro> lista) {
        List<PreRegistro> r = new ArrayList<>(lista);
        r.sort(PRIORIDAD);
        return r;
    }

    /** "  JUAN   pérez-SOLIS " → "Juan Pérez-Solis". */
    public static String tituloPropio(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim().replaceAll("\\s+", " ").toLowerCase(new Locale("es", "PE"));
        StringBuilder b = new StringBuilder(t.length());
        boolean inicio = true;
        for (char c : t.toCharArray()) {
            b.append(inicio ? Character.toUpperCase(c) : c);
            inicio = c == ' ' || c == '-' || c == '\'';
        }
        return b.toString();
    }

    /** Solo dígitos: "987 654-321" → "987654321". */
    public static String soloDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    /** Campos de la ficha de Matrícula que el padre dejó en blanco (para pintarlos en rojo suave). */
    public static List<String> camposFaltantes(PreRegistro p) {
        List<String> f = new ArrayList<>();
        if (vacio(p.dni)) f.add("dni");
        if (!"M".equals(p.sexo) && !"F".equals(p.sexo)) f.add("sexo");
        if (vacio(p.fechaNacimiento)) f.add("fecha_nacimiento");
        if (vacio(p.deporteId)) f.add("deporte");
        if (vacio(p.sedeId)) f.add("sede");
        if (vacio(p.horarioId)) f.add("horario");
        if (vacio(p.apoderado)) f.add("apoderado");
        if (vacio(p.celular)) f.add("celular");
        if (vacio(p.correo)) f.add("correo");
        if (vacio(p.seguro)) f.add("seguro");
        return f;
    }

    /** Prefijo que genera el canvas del formulario web (unico formato aceptado tambien en Supabase). */
    public static final String PREFIJO_FOTO = "data:image/jpeg;base64,";

    /**
     * Guarda la foto enviada en base64 como {@code <dir>/<codigo>.jpg} para el visor de Matricula.
     * Devuelve la ruta absoluta, o "" si no hay foto o no es un JPEG base64 valido.
     */
    public static String guardarFoto(String dataUrl, java.nio.file.Path dir, String codigo) throws java.io.IOException {
        if (vacio(dataUrl) || !dataUrl.startsWith(PREFIJO_FOTO) || !codigo.matches("PR-[A-Z0-9]{6,12}")) {
            return "";
        }
        byte[] jpg;
        try {
            jpg = java.util.Base64.getDecoder().decode(dataUrl.substring(PREFIJO_FOTO.length()));
        } catch (IllegalArgumentException e) {
            return "";
        }
        java.nio.file.Files.createDirectories(dir);
        java.nio.file.Path f = dir.resolve(codigo + ".jpg");
        java.nio.file.Files.write(f, jpg);
        return f.toAbsolutePath().toString();
    }

    /** "SED-A, SED-B" -> [SED-A, SED-B] sin vacios. */
    public static List<String> sedesHabilitadas(PreRegistro p) {
        List<String> r = new ArrayList<>();
        for (String s : (p.sedesHabilitadas == null ? "" : p.sedesHabilitadas).split(",")) {
            if (!s.trim().isEmpty()) r.add(s.trim());
        }
        return r;
    }

    // ---- Validaciones contra datos falsos o de prueba (mismas reglas que el formulario web y Supabase) ----

    public static final int EDAD_MIN = 5, EDAD_MAX = 17;
    public static final String MSG_DNI = "DNI no valido. Ingrese los 8 digitos reales del documento";
    public static final String MSG_CELULAR = "Ingrese un numero de celular real de 9 digitos";
    public static final String MSG_CORREO = "Ingrese un correo con un dominio valido (ej. nombre@gmail.com)";
    public static final List<String> SEGUROS = java.util.Arrays.asList("", "Sin seguro", "SIS", "EsSalud",
            "Rimac Seguros", "Pacifico Seguros", "Mapfre", "La Positiva", "Sanitas", "Otro");
    private static final List<String> DOMINIOS_PRUEBA = java.util.Arrays.asList(
            "cmt", "test", "ejemplo", "example", "correo", "mail", "prueba");
    private static final java.util.regex.Pattern PALABRAS_PRUEBA = java.util.regex.Pattern.compile(
            "(?iu)\\b(test|prueba|asdf|qwer|nombre|apellido|alumno|padre)\\b");

    public static String msgEdad(int anioActual) {
        return "Edad fuera de rango: solo se aceptan alumnos de " + EDAD_MIN + " a " + EDAD_MAX
                + " anos (categorias " + (anioActual - EDAD_MAX) + " a " + (anioActual - EDAD_MIN) + ")";
    }

    /** Categoria = anio de nacimiento: valido si esta entre (anio actual - 17) y (anio actual - 5). */
    public static boolean anioPermitido(int anioNac, int anioActual) {
        return anioNac >= anioActual - EDAD_MAX && anioNac <= anioActual - EDAD_MIN;
    }

    /** dd/MM/yyyy real del calendario y dentro del rango de categorias. Vacio = "" (opcional). */
    public static String validarFechaNacimiento(String v, java.time.LocalDate hoy) {
        if (vacio(v)) return "";
        java.time.LocalDate d;
        try {
            d = java.time.LocalDate.parse(v.trim(), java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT));
        } catch (java.time.format.DateTimeParseException e) {
            return "Fecha no valida. Use dd/mm/aaaa con una fecha real";
        }
        return anioPermitido(d.getYear(), hoy.getYear()) ? "" : msgEdad(hoy.getYear());
    }

    /** true si todos los digitos son iguales o forman una escalera ascendente/descendente. */
    private static boolean trivial(String d) {
        boolean iguales = true, sube = true, baja = true;
        for (int i = 1; i < d.length(); i++) {
            int a = d.charAt(i - 1), b = d.charAt(i);
            iguales &= a == b;
            sube &= b - a == 1;
            baja &= a - b == 1;
        }
        return iguales || sube || baja;
    }

    public static String validarDni(String v) {
        if (vacio(v)) return "";
        String d = v.trim();
        return !d.matches("\\d{8}") || trivial(d) || d.startsWith("00") ? MSG_DNI : "";
    }

    public static String validarCelular(String v) {
        String d = soloDigitos(v);
        if (!d.matches("9\\d{8}")) return MSG_CELULAR;
        // "900000000"/"911111111": el resto tras el 9 es trivial; menos de 3 digitos distintos tambien se rechaza
        return trivial(d) || trivial(d.substring(1)) || d.chars().distinct().count() < 3 ? MSG_CELULAR : "";
    }

    public static String validarCorreo(String v) {
        if (vacio(v)) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^[a-z0-9._%+\\-]+@([a-z0-9\\-]+)((\\.[a-z]{2,})+)$").matcher(v.trim().toLowerCase(Locale.ROOT));
        if (!m.matches()) return MSG_CORREO;
        String dom = m.group(1);
        boolean igual = dom.chars().distinct().count() == 1;
        return dom.length() < 2 || igual || dom.matches("\\d+") || DOMINIOS_PRUEBA.contains(dom) ? MSG_CORREO : "";
    }

    /** Valor del selector; si es "Otro: xxx" el detalle debe ser 3-40 letras/espacios sin letras repetidas x3. */
    public static String validarSeguro(String v) {
        if (vacio(v) || SEGUROS.contains(v.trim())) return "";
        String t = v.trim();
        if (t.startsWith("Otro:")) {
            String det = t.substring(5).trim();
            if (det.matches("[\\p{L} ]{3,40}") && !det.matches("(?iu).*(\\p{L})\\1\\1.*")) return "";
            return "Indique el seguro solo con letras (3 a 40 caracteres)";
        }
        return "Seleccione un seguro de la lista";
    }

    /** Nombre ya en Title Case: solo letras, sin "aaa", sin palabras de prueba y con un minimo de palabras. */
    public static String validarNombre(String v, int minPalabras) {
        String t = tituloPropio(v);
        if (t.isEmpty()) return "Complete este campo";
        if (!t.matches("[\\p{L} '\\-]+")) return "Escriba solo letras, sin numeros ni simbolos";
        if (t.matches("(?iu).*(\\p{L})\\1\\1.*")) return "No repita la misma letra 3 o mas veces seguidas";
        if (PALABRAS_PRUEBA.matcher(t).find()) return "Escriba el nombre real, no datos de prueba";
        if (t.split(" ").length < minPalabras) {
            return minPalabras == 2 ? "Escriba al menos dos palabras (ej. nombre y apellido)" : "Complete este campo";
        }
        return "";
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
