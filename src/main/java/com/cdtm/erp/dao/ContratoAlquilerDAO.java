package com.cdtm.erp.dao;

import com.cdtm.erp.util.Formato;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** DAO JDBC para contratos de alquiler (clave autonumerica). */
public class ContratoAlquilerDAO {

    /** Id que no corresponde a ningún contrato: en un alta no hay nada que excluir. */
    private static final int SIN_ID = -1;

    public Map<Integer, ContratoAlquiler> listarTodosConId() throws SQLException {
        return consultaTodosConId().ejecutar();
    }

    Consulta<Map<Integer, ContratoAlquiler>> consultaTodosConId() {
        return Consulta.porId("SELECT id, sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones, rescindido "
                + "FROM contrato_alquiler ORDER BY sede_id, " + ConexionDB.fechaOrden("fecha_inicio"),
                rs -> new ContratoAlquiler(rs.getString("sede_id"),
                        Formato.leerFecha(rs.getString("fecha_inicio")), Formato.leerFecha(rs.getString("fecha_fin")),
                        rs.getDouble("monto_mensual"), rs.getString("arrendador"), rs.getString("observaciones"),
                        rs.getInt("rescindido") == 1));
    }

    /**
     * Inserta el contrato comprobando en la misma transacción que no se cruce con otro de la sede.
     *
     * @throws ContratoSolapadoException si hay cruce; no se guarda nada.
     */
    public int insertar(ContratoAlquiler c) throws SQLException {
        String sql = "INSERT INTO contrato_alquiler (sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, "
                + "observaciones, rescindido) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return guardarSinCruce(c, SIN_ID, conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                poner(ps, c);
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k.next()) {
                        return k.getInt(1);
                    }
                }
            }
            throw new SQLException("No se obtuvo el id del contrato insertado.");
        });
    }

    /**
     * Actualiza el contrato con la misma comprobación de {@link #insertar}, sin contarse a sí mismo.
     *
     * @return {@code false} si el contrato ya no existe.
     * @throws ContratoSolapadoException si hay cruce; no se guarda nada.
     */
    public boolean actualizar(int id, ContratoAlquiler c) throws SQLException {
        String sql = "UPDATE contrato_alquiler SET sede_id = ?, fecha_inicio = ?, fecha_fin = ?, monto_mensual = ?, "
                + "arrendador = ?, observaciones = ?, rescindido = ? WHERE id = ?";
        return guardarSinCruce(c, id, conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                poner(ps, c);
                ps.setInt(8, id);
                return ps.executeUpdate() > 0;
            }
        });
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM contrato_alquiler WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Bloquea la sede, verifica el cruce y escribe, todo en una transacción. Un contrato rescindido
     * no ocupa la sede (igual que la restricción {@code ex_contrato_sin_cruce}), así que no se verifica.
     */
    private <T> T guardarSinCruce(ContratoAlquiler c, int idPropio, TransaccionBD.Operacion<T> escritura)
            throws SQLException {
        try {
            return TransaccionBD.ejecutar(conn -> {
                if (!c.isRescindido()) {
                    bloquearSede(conn, c.getSedeId());
                    ContratoSolapadoException cruce = buscarCruce(conn, c, idPropio);
                    if (cruce != null) {
                        throw cruce;
                    }
                }
                return escritura.ejecutar(conn);
            });
        } catch (SQLException ex) {
            throw traducirCruce(ex, c, idPropio);
        }
    }

    /**
     * Retiene la sede hasta el COMMIT para que dos contratos de la misma sede se guarden uno tras otro.
     * Debe ser la primera sentencia de la transacción: en SQLite la escritura sin cambios toma el
     * bloqueo de escritura (como BEGIN IMMEDIATE) antes de leer los contratos.
     */
    private static void bloquearSede(Connection conn, String sedeId) throws SQLException {
        boolean postgres = ConexionDB.esPostgres();
        String sql = postgres ? "SELECT 1 FROM sede WHERE id = ? FOR UPDATE"
                : "UPDATE sede SET nombre = nombre WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            boolean existe;
            if (postgres) {
                try (ResultSet rs = ps.executeQuery()) {
                    existe = rs.next();
                }
            } else {
                existe = ps.executeUpdate() > 0;
            }
            if (!existe) {
                throw new SQLException("La sede " + sedeId + " ya no existe.");
            }
        }
    }

    /** Primer contrato no rescindido de la sede que comparte algún día con {@code c}, o {@code null}. */
    private static ContratoSolapadoException buscarCruce(Connection conn, ContratoAlquiler c, int idPropio)
            throws SQLException {
        String sql = "SELECT fecha_inicio, fecha_fin, arrendador FROM contrato_alquiler "
                + "WHERE sede_id = ? AND rescindido = 0 AND id <> ? AND " + ConexionDB.fechaOrden("fecha_inicio")
                + " <= ? AND " + ConexionDB.fechaOrden("fecha_fin") + " >= ? "
                + "ORDER BY " + ConexionDB.fechaOrden("fecha_inicio");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getSedeId());
            ps.setInt(2, idPropio);
            ps.setString(3, Formato.fecha(c.getFechaFin()));
            ps.setString(4, c.getFechaInicio().toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new ContratoSolapadoException(c.getSedeId(),
                        Formato.leerFecha(rs.getString("fecha_inicio")), Formato.leerFecha(rs.getString("fecha_fin")),
                        rs.getString("arrendador")) : null;
            }
        }
    }

    /**
     * Convierte el rechazo de PostgreSQL en {@link ContratoSolapadoException}. La transacción ya está
     * revertida, así que el contrato en conflicto se consulta con otra conexión. Un 23505 (clave
     * duplicada) solo se trata como cruce si ese contrato existe.
     */
    private static SQLException traducirCruce(SQLException ex, ContratoAlquiler c, int idPropio) {
        boolean exclusion = "23P01".equals(ex.getSQLState());
        if (ex instanceof ContratoSolapadoException || !(exclusion || "23505".equals(ex.getSQLState()))) {
            return ex;
        }
        try (Connection conn = ConexionDB.getConnection()) {
            ContratoSolapadoException cruce = buscarCruce(conn, c, idPropio);
            if (cruce != null) {
                cruce.initCause(ex);
                return cruce;
            }
        } catch (SQLException fallo) {
            ex.addSuppressed(fallo);
        }
        return exclusion ? new ContratoSolapadoException(c.getSedeId(), ex) : ex;
    }

    private static void poner(PreparedStatement ps, ContratoAlquiler c) throws SQLException {
        ps.setString(1, c.getSedeId());
        ps.setString(2, Formato.fecha(c.getFechaInicio()));
        ps.setString(3, Formato.fecha(c.getFechaFin()));
        ps.setDouble(4, c.getMontoMensual());
        ps.setString(5, c.getArrendador());
        ps.setString(6, c.getObservaciones());
        ps.setInt(7, c.isRescindido() ? 1 : 0);
    }
}
