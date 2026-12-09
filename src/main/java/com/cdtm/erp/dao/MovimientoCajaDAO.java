package com.cdtm.erp.dao;

import com.cdtm.erp.util.Formato;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** DAO JDBC para MovimientoCaja (incluye medio_pago). */
public class MovimientoCajaDAO {

    private static final String SELECT_COLS = "SELECT id, fecha, sede_id, tipo, concepto, detalle, "
            + "monto, origen, medio_pago FROM movimiento_caja ";

    public List<MovimientoCaja> listarTodos() throws SQLException {
        return new ArrayList<>(listarTodosConId().values());
    }

    public Map<Integer, MovimientoCaja> listarTodosConId() throws SQLException {
        return consultaTodosConId().ejecutar();
    }

    Consulta<Map<Integer, MovimientoCaja>> consultaTodosConId() {
        return Consulta.porId(SELECT_COLS + "ORDER BY id ASC",
                MovimientoCajaDAO::mapear);
    }

    public MovimientoCaja buscarPorId(int id) throws SQLException {
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<MovimientoCaja> listarPorSede(String sedeId) throws SQLException {
        String sql = SELECT_COLS + "WHERE sede_id = ? ORDER BY id DESC";
        List<MovimientoCaja> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<MovimientoCaja> listarPorSedeYMes(String sedeId, YearMonth mes) throws SQLException {
        String sql = SELECT_COLS + "WHERE sede_id = ? AND " + ConexionDB.fechaOrden("fecha") + " >= ? AND "
                + ConexionDB.fechaOrden("fecha") + " < ? ORDER BY id ASC";
        List<MovimientoCaja> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            ps.setString(2, mes.atDay(1).toString());
            ps.setString(3, mes.plusMonths(1).atDay(1).toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public double calcularSaldoSede(String sedeId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN tipo = 'I' THEN monto ELSE -monto END), 0.0) "
                + "FROM movimiento_caja WHERE sede_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    public int insertar(MovimientoCaja m) throws SQLException {
        try (Connection conn = ConexionDB.getConnection()) {
            return insertar(conn, m);
        }
    }

    /** Inserta con la conexión indicada, para formar parte de una transacción mayor. */
    public int insertar(Connection conn, MovimientoCaja m) throws SQLException {
        String sql = "INSERT INTO movimiento_caja (fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            enlazarCampos(ps, m, 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean actualizar(int id, MovimientoCaja m) throws SQLException {
        String sql = "UPDATE movimiento_caja SET fecha = ?, sede_id = ?, tipo = ?, concepto = ?, "
                + "detalle = ?, monto = ?, origen = ?, medio_pago = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, m, 0);
            ps.setInt(9, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM movimiento_caja WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int eliminarPorOrigen(String origen) throws SQLException {
        if (origen == null) {
            return 0;
        }
        String sql = "DELETE FROM movimiento_caja WHERE origen = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, origen);
            return ps.executeUpdate();
        }
    }

    /**
     * Inserta varios movimientos con una sola sentencia.
     *
     * @return sus ids, en el mismo orden que la lista.
     */
    public List<Integer> insertarVarios(List<MovimientoCaja> movimientos) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        if (movimientos.isEmpty()) {
            return ids;
        }
        String sql = "INSERT INTO movimiento_caja (fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) "
                + "VALUES " + String.join(", ", Collections.nCopies(movimientos.size(), "(?, ?, ?, ?, ?, ?, ?, ?)"))
                + " RETURNING id";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < movimientos.size(); i++) {
                enlazarCampos(ps, movimientos.get(i), i * 8);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        Collections.sort(ids);
        return ids;
    }

    private static void enlazarCampos(PreparedStatement ps, MovimientoCaja m, int base) throws SQLException {
        ps.setString(base + 1, Formato.fecha(m.getFecha() == null ? LocalDate.now() : m.getFecha()));
        ps.setString(base + 2, m.getSedeId());
        ps.setString(base + 3, m.getTipo());
        ps.setString(base + 4, nz(m.getConcepto()));
        ps.setString(base + 5, nz(m.getDetalle()));
        ps.setDouble(base + 6, m.getMonto());
        if (m.getOrigen() == null || m.getOrigen().isEmpty()) {
            ps.setNull(base + 7, Types.VARCHAR);
        } else {
            ps.setString(base + 7, m.getOrigen());
        }
        ps.setString(base + 8, m.getMedioPago());
    }

    private static MovimientoCaja mapear(ResultSet rs) throws SQLException {
        return new MovimientoCaja(
                Formato.leerFecha(rs.getString("fecha")),
                rs.getString("sede_id"),
                rs.getString("tipo"),
                rs.getString("concepto"),
                nz(rs.getString("detalle")),
                rs.getDouble("monto"),
                rs.getString("origen"),
                rs.getString("medio_pago"));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}