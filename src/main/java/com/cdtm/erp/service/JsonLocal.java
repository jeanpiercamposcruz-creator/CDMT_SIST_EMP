package com.cdtm.erp.service;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON mínimo por reflexión para los modelos del ERP (campos simples, fechas java.time, listas y
 * mapas con clave Integer/String). Existe solo para el caché y la cola offline: no agrega dependencias.
 * shortcut: no soporta ciclos ni arreglos; si los modelos los usan, cambiar a Gson/Jackson.
 */
final class JsonLocal {

    private JsonLocal() {
    }

    // ------------------------------------------------------------------ escritura

    static String escribir(Object o) {
        StringBuilder sb = new StringBuilder();
        escribir(o, sb);
        return sb.toString();
    }

    private static void escribir(Object o, StringBuilder sb) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof Number || o instanceof Boolean) {
            sb.append(o);
        } else if (o instanceof CharSequence || o instanceof LocalDate || o instanceof LocalDateTime
                || o instanceof LocalTime || o instanceof Instant || o instanceof Enum) {
            texto(o instanceof Enum ? ((Enum<?>) o).name() : o.toString(), sb);
        } else if (o instanceof Iterable) {
            sb.append('[');
            boolean primero = true;
            for (Object e : (Iterable<?>) o) {
                if (!primero) {
                    sb.append(',');
                }
                primero = false;
                escribir(e, sb);
            }
            sb.append(']');
        } else if (o instanceof Map) {
            sb.append('{');
            boolean primero = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) o).entrySet()) {
                if (!primero) {
                    sb.append(',');
                }
                primero = false;
                texto(String.valueOf(e.getKey()), sb);
                sb.append(':');
                escribir(e.getValue(), sb);
            }
            sb.append('}');
        } else {
            sb.append('{');
            boolean primero = true;
            for (Field f : campos(o.getClass())) {
                try {
                    if (!primero) {
                        sb.append(',');
                    }
                    primero = false;
                    texto(f.getName(), sb);
                    sb.append(':');
                    escribir(f.get(o), sb);
                } catch (IllegalAccessException ex) {
                    throw new IllegalStateException(ex);
                }
            }
            sb.append('}');
        }
    }

    private static List<Field> campos(Class<?> c) {
        List<Field> r = new ArrayList<>();
        for (; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && !Modifier.isTransient(f.getModifiers())
                        && !f.isSynthetic()) {
                    f.setAccessible(true);
                    r.add(f);
                }
            }
        }
        return r;
    }

    private static void texto(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }

    // ------------------------------------------------------------------ lectura

    /** Convierte el JSON al tipo indicado (clase o tipo genérico de un campo). */
    static Object leer(String json, Type tipo) {
        Parser p = new Parser(json);
        return convertir(p.valor(), tipo);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object convertir(Object v, Type tipo) {
        Class<?> raw = tipo instanceof Class ? (Class<?>) tipo
                : (Class<?>) ((ParameterizedType) tipo).getRawType();
        if (v == null) {
            return raw.isPrimitive() ? porDefecto(raw) : null;
        }
        if (raw == String.class) {
            return v.toString();
        }
        if (raw == int.class || raw == Integer.class) {
            return ((Number) v).intValue();
        }
        if (raw == long.class || raw == Long.class) {
            return ((Number) v).longValue();
        }
        if (raw == double.class || raw == Double.class) {
            return ((Number) v).doubleValue();
        }
        if (raw == boolean.class || raw == Boolean.class) {
            return v;
        }
        if (raw == LocalDate.class) {
            return LocalDate.parse((String) v);
        }
        if (raw == LocalDateTime.class) {
            return LocalDateTime.parse((String) v);
        }
        if (raw == LocalTime.class) {
            return LocalTime.parse((String) v);
        }
        if (raw == Instant.class) {
            return Instant.parse((String) v);
        }
        if (raw.isEnum()) {
            return Enum.valueOf((Class<Enum>) raw, (String) v);
        }
        Type[] args = tipo instanceof ParameterizedType ? ((ParameterizedType) tipo).getActualTypeArguments()
                : new Type[0];
        if (List.class.isAssignableFrom(raw)) {
            List<Object> r = new ArrayList<>();
            for (Object e : (List<?>) v) {
                r.add(convertir(e, args.length > 0 ? args[0] : Object.class));
            }
            return r;
        }
        if (Map.class.isAssignableFrom(raw)) {
            Map<Object, Object> r = new LinkedHashMap<>();
            for (Map.Entry<String, Object> e : ((Map<String, Object>) v).entrySet()) {
                Object k = args.length > 0 && args[0] == Integer.class ? (Object) Integer.valueOf(e.getKey())
                        : e.getKey();
                r.put(k, convertir(e.getValue(), args.length > 1 ? args[1] : Object.class));
            }
            return r;
        }
        if (raw == Object.class) {
            return v;
        }
        try {
            Constructor<?> ctor = raw.getDeclaredConstructor();
            ctor.setAccessible(true);
            Object o = ctor.newInstance();
            Map<String, Object> m = (Map<String, Object>) v;
            for (Field f : campos(raw)) {
                if (m.containsKey(f.getName())) {
                    f.set(o, convertir(m.get(f.getName()), f.getGenericType()));
                }
            }
            return o;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("No se pudo reconstruir " + raw.getName(), ex);
        }
    }

    private static Object porDefecto(Class<?> c) {
        if (c == boolean.class) {
            return false;
        }
        if (c == double.class) {
            return 0d;
        }
        if (c == long.class) {
            return 0L;
        }
        return 0;
    }

    /** Analizador JSON recursivo: objetos -> Map, arreglos -> List, números -> Double, etc. */
    private static final class Parser {

        private final String s;
        private int i;

        Parser(String s) {
            this.s = s;
        }

        Object valor() {
            blancos();
            char c = s.charAt(i);
            if (c == '{') {
                i++;
                Map<String, Object> m = new LinkedHashMap<>();
                blancos();
                if (s.charAt(i) == '}') {
                    i++;
                    return m;
                }
                while (true) {
                    blancos();
                    String k = cadena();
                    blancos();
                    i++; // ':'
                    m.put(k, valor());
                    blancos();
                    if (s.charAt(i++) == '}') {
                        return m;
                    }
                }
            }
            if (c == '[') {
                i++;
                List<Object> l = new ArrayList<>();
                blancos();
                if (s.charAt(i) == ']') {
                    i++;
                    return l;
                }
                while (true) {
                    l.add(valor());
                    blancos();
                    if (s.charAt(i++) == ']') {
                        return l;
                    }
                }
            }
            if (c == '"') {
                return cadena();
            }
            if (s.startsWith("null", i)) {
                i += 4;
                return null;
            }
            if (s.startsWith("true", i)) {
                i += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", i)) {
                i += 5;
                return Boolean.FALSE;
            }
            int ini = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            return Double.valueOf(s.substring(ini, i));
        }

        private String cadena() {
            StringBuilder sb = new StringBuilder();
            i++; // comilla de apertura
            while (true) {
                char c = s.charAt(i++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                        break;
                    default: sb.append(e);
                }
            }
        }

        private void blancos() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }
    }
}
