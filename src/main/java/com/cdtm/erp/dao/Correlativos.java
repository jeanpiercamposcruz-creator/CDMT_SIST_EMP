package com.cdtm.erp.dao;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.model.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Siguiente código o número de comprobante, calculado dentro de la misma transacción que inserta el
 * registro: si la transacción se revierte, el número no se consume.
 * <p>
 * En PostgreSQL lo entrega {@code cdtm.siguiente_correlativo}, que bloquea la fila hasta el COMMIT.
 * En SQLite se toma el bloqueo de escritura y se lee el mayor número guardado.
 * <p>
 * Debe llamarse dentro de {@code TransaccionBD.ejecutar(...)}, antes del INSERT.
 */
public final class Correlativos {

    public static final String ALUMNO = "alumno";
    public static final String HORARIO = "horario";
    public static final String CENTRO_COSTO = "centro_costo";
    private static final String PERSONAL = "personal_";

    /** Texto que muestran las pantallas mientras el registro aún no se ha guardado. */
    public static final String PENDIENTE = "(Se asigna al guardar)";

    private Correlativos() {
    }

    /** Entidad de correlativo del personal, una por rol (ADM, REC, ENT). */
    public static String personal(String rol) {
        return PERSONAL + rol;
    }

    /** @param entidad una de las constantes de esta clase o una serie de comprobante ({@code B001}). */
    public static String siguiente(Connection conn, String entidad) throws SQLException {
        if (conn.getAutoCommit()) {
            throw new SQLException("El correlativo se pide dentro de una transacción (TransaccionBD).");
        }
        return ConexionDB.esPostgres() ? siguientePostgres(conn, entidad) : siguienteSqlite(conn, entidad);
    }

    private static String siguientePostgres(Connection conn, String entidad) throws SQLException {
        if (ALUMNO.equals(entidad)) {
            // El código de alumno empieza con el año: al cambiar de año el contador vuelve a 1.
            // Se usa la fecha del servidor para no depender del reloj de cada PC.
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE cdtm.correlativo SET prefijo = to_char(CURRENT_DATE, 'YY'), ultimo = 0 "
                        + "WHERE entidad = 'alumno' AND prefijo < to_char(CURRENT_DATE, 'YY')");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement("SELECT cdtm.siguiente_correlativo(?)")) {
            ps.setString(1, entidad);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("La base no devolvió el correlativo de " + entidad);
                }
                return rs.getString(1);
            }
        }
    }

    private static String siguienteSqlite(Connection conn, String entidad) throws SQLException {
        // Una escritura vacía toma el bloqueo de escritura antes de leer el máximo,
        // así otra conexión no puede calcular el mismo número hasta el COMMIT.
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("UPDATE configuracion SET valor = valor WHERE 0");
        }
        if (ALUMNO.equals(entidad)) {
            String anio = String.valueOf(LocalDate.now().getYear()).substring(2);
            return porSufijo(conn, "alumno", anio, 4);
        }
        if (HORARIO.equals(entidad)) {
            return porSufijo(conn, "horario", "HOR-", 4);
        }
        if (CENTRO_COSTO.equals(entidad)) {
            return porSufijo(conn, "centro_costo", "CC-", 3);
        }
        if (entidad.startsWith(PERSONAL)) {
            return porSufijo(conn, "personal", "PER-" + entidad.substring(PERSONAL.length()) + "-", 4);
        }
        return comprobante(conn, entidad.isEmpty() ? Venta.SERIE_DEFECTO : entidad);
    }

    /** Mayor número entre los ID con ese prefijo, más uno. {@code tabla} es siempre un literal interno. */
    private static String porSufijo(Connection conn, String tabla, String prefijo, int ancho) throws SQLException {
        long max = 0;
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM " + tabla + " WHERE id LIKE ?")) {
            ps.setString(1, prefijo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String resto = rs.getString(1).substring(prefijo.length());
                    if (resto.matches("\\d{1,12}")) {
                        max = Math.max(max, Long.parseLong(resto));
                    }
                }
            }
        }
        return prefijo + String.format("%0" + ancho + "d", max + 1);
    }

    private static String comprobante(Connection conn, String serie) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(numero_comprobante AS INTEGER)), 0) FROM venta WHERE serie_comprobante = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serie);
            try (ResultSet rs = ps.executeQuery()) {
                long max = rs.next() ? rs.getLong(1) : 0;
                return String.format("%06d", max + 1);
            }
        }
    }
}
