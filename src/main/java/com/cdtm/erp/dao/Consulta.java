package com.cdtm.erp.dao;

import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un SELECT sin parámetros y la forma de leer su resultado. Varias consultas pueden viajar juntas:
 * en PostgreSQL remoto cada ida y vuelta cuesta mucho más que leer las filas.
 */
final class Consulta<T> {

    interface Fila<R> {
        R leer(ResultSet rs) throws SQLException;
    }

    private final String sql;
    private final Fila<T> resultado;
    private T valor;

    private Consulta(String sql, Fila<T> resultado) {
        this.sql = sql;
        this.resultado = resultado;
    }

    static <R> Consulta<List<R>> lista(String sql, Fila<R> fila) {
        return new Consulta<>(sql, rs -> {
            List<R> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(fila.leer(rs));
            }
            return lista;
        });
    }

    /** Filas indexadas por su columna {@code id}, en el orden de la consulta. */
    static <R> Consulta<Map<Integer, R>> porId(String sql, Fila<R> fila) {
        return new Consulta<>(sql, rs -> {
            Map<Integer, R> mapa = new LinkedHashMap<>();
            while (rs.next()) {
                mapa.put(rs.getInt("id"), fila.leer(rs));
            }
            return mapa;
        });
    }

    /** Filas hijas agrupadas por la clave de su padre. */
    static <K, R> Consulta<Map<K, List<R>>> agrupada(String sql, Fila<K> clave, Fila<R> fila) {
        return new Consulta<>(sql, rs -> {
            Map<K, List<R>> grupos = new LinkedHashMap<>();
            while (rs.next()) {
                grupos.computeIfAbsent(clave.leer(rs), k -> new ArrayList<>()).add(fila.leer(rs));
            }
            return grupos;
        });
    }

    T valor() {
        return valor;
    }

    T ejecutar() throws SQLException {
        leerJuntas(this);
        return valor;
    }

    /**
     * Ejecuta las consultas con una sola conexión, en orden. En PostgreSQL se envían en un único
     * viaje; el driver de SQLite solo admite una por sentencia y, al ser local, no lo necesita.
     */
    static void leerJuntas(Consulta<?>... consultas) throws SQLException {
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement()) {
            if (!ConexionDB.esPostgres()) {
                for (Consulta<?> c : consultas) {
                    try (ResultSet rs = st.executeQuery(c.sql)) {
                        c.recibir(rs);
                    }
                }
                return;
            }
            StringBuilder lote = new StringBuilder();
            for (Consulta<?> c : consultas) {
                lote.append(c.sql).append(";\n");
            }
            boolean hayFilas = st.execute(lote.toString());
            for (Consulta<?> c : consultas) {
                if (!hayFilas) {
                    throw new SQLException("La base no devolvió todos los resultados esperados.");
                }
                try (ResultSet rs = st.getResultSet()) {
                    c.recibir(rs);
                }
                hayFilas = st.getMoreResults();
            }
        }
    }

    private void recibir(ResultSet rs) throws SQLException {
        valor = resultado.leer(rs);
    }
}
