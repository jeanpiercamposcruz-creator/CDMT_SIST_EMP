package com.cdtm.erp.config;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Ejecuta varias sentencias como una sola transacción, igual en SQLite y PostgreSQL.
 * <pre>{@code
 * int id = TransaccionBD.ejecutar(conn -> {
 *     // ... usar solo "conn"; no abrir otras conexiones aquí dentro
 *     return idGenerado;
 * });
 * }</pre>
 * Confirma si el bloque termina bien, revierte ante cualquier excepción y siempre cierra la
 * conexión (en PostgreSQL vuelve al pool, que restablece su auto-commit).
 */
public final class TransaccionBD {

    /** Trabajo a realizar dentro de la transacción; devuelva {@code null} si no hay resultado. */
    @FunctionalInterface
    public interface Operacion<T> {
        T ejecutar(Connection conn) throws SQLException;
    }

    private TransaccionBD() {
    }

    public static <T> T ejecutar(Operacion<T> operacion) throws SQLException {
        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(conn);
                conn.commit();
                return resultado;
            } catch (SQLException | RuntimeException | Error ex) {
                try {
                    conn.rollback();
                } catch (SQLException fallo) {
                    // Se conserva la causa original; el fallo del rollback queda adjunto.
                    ex.addSuppressed(fallo);
                }
                throw ex;
            }
        }
    }
}
