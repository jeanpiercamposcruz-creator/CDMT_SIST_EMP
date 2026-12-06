package com.cdtm.erp.dao;

import com.cdtm.erp.model.Personal;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para Personal (incluye campos V2 de contrato, sueldo fijo, jornada, correo y foto). */
public class PersonalDAO {

    private static final String SELECT_COLS = "SELECT id, nombre, dni, telefono, especialidad, rol, "
            + "precio_hora, activo, usuario, clave_hash, foto, correo, tipo_contrato, "
            + "fecha_inicio, fecha_fin, sueldo_fijo, jornada, permite_multisede FROM personal ";

    public List<Personal> listarTodos() throws SQLException {
        String sql = SELECT_COLS + "ORDER BY rowid ASC";
        List<Personal> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Personal buscarPorId(String id) throws SQLException {
        if (id == null) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Personal buscarPorUsuario(String usuario) throws SQLException {
        if (usuario == null || usuario.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE LOWER(usuario) = LOWER(?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Personal buscarPorDni(String dni) throws SQLException {
        if (dni == null || dni.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE dni = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Personal> listarEntrenadoresActivos() throws SQLException {
        String sql = SELECT_COLS + "WHERE rol = ? AND activo = 1 ORDER BY nombre ASC";
        List<Personal> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Personal.ROL_ENT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public int obtenerMaximoCorrelativo(String rol) throws SQLException {
        String prefijo = "PER-" + rol + "-";
        String sql = "SELECT id FROM personal WHERE id LIKE ?";
        int max = 0;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefijo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("id");
                    try {
                        int n = Integer.parseInt(id.substring(id.lastIndexOf('-') + 1));
                        if (n > max) {
                            max = n;
                        }
                    } catch (RuntimeException ex) {
                        // ignora formato no estándar
                    }
                }
            }
        }
        return max;
    }

    public void insertar(Personal p) throws SQLException {
        String sql = "INSERT INTO personal (id, nombre, dni, telefono, especialidad, rol, precio_hora, "
                + "activo, usuario, clave_hash, foto, correo, tipo_contrato, fecha_inicio, fecha_fin, "
                + "sueldo_fijo, jornada, permite_multisede) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            enlazarCampos(ps, p, 2);
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Personal p) throws SQLException {
        String sql = "UPDATE personal SET nombre = ?, dni = ?, telefono = ?, especialidad = ?, rol = ?, "
                + "precio_hora = ?, activo = ?, usuario = ?, clave_hash = ?, foto = ?, correo = ?, "
                + "tipo_contrato = ?, fecha_inicio = ?, fecha_fin = ?, sueldo_fijo = ?, jornada = ?, "
                + "permite_multisede = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, p, 1);
            ps.setString(18, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarEstado(String id, boolean activo) throws SQLException {
        String sql = "UPDATE personal SET activo = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activo ? 1 : 0);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String id) throws SQLException {
        String sql = "DELETE FROM personal WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM personal";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void enlazarCampos(PreparedStatement ps, Personal p, int i) throws SQLException {
        ps.setString(i++, nz(p.getNombre()));
        String dni = nz(p.getDni()).trim();
        if (dni.isEmpty()) {
            ps.setNull(i++, Types.VARCHAR);
        } else {
            ps.setString(i++, dni);
        }
        ps.setString(i++, nz(p.getTelefono()));
        ps.setString(i++, nz(p.getEspecialidad()));
        ps.setString(i++, nz(p.getRol()));
        ps.setDouble(i++, p.getPrecioHora());
        ps.setInt(i++, p.isActivo() ? 1 : 0);
        String usr = nz(p.getUsuario()).trim();
        if (usr.isEmpty()) {
            ps.setNull(i++, Types.VARCHAR);
        } else {
            ps.setString(i++, usr);
        }
        ps.setString(i++, nz(p.getClaveHash()));
        ps.setString(i++, nz(p.getFoto()));
        ps.setString(i++, nz(p.getCorreo()));
        ps.setString(i++, p.getTipoContrato());
        if (p.getFechaInicio() == null) {
            ps.setNull(i++, Types.VARCHAR);
        } else {
            ps.setString(i++, p.getFechaInicio().toString());
        }
        if (p.getFechaFin() == null) {
            ps.setNull(i++, Types.VARCHAR);
        } else {
            ps.setString(i++, p.getFechaFin().toString());
        }
        ps.setDouble(i++, p.getSueldoFijo());
        ps.setString(i++, p.getJornada());
        ps.setInt(i, p.isPermiteMultisede() ? 1 : 0);
    }

    private static Personal mapear(ResultSet rs) throws SQLException {
        Personal p = new Personal(
                rs.getString("id"),
                rs.getString("nombre"),
                nz(rs.getString("dni")),
                nz(rs.getString("telefono")),
                nz(rs.getString("especialidad")),
                rs.getString("rol"),
                rs.getDouble("precio_hora"),
                rs.getInt("activo") != 0,
                nz(rs.getString("usuario")),
                nz(rs.getString("clave_hash")));
        p.setFoto(nz(rs.getString("foto")));
        p.setCorreo(nz(rs.getString("correo")));
        p.setTipoContrato(rs.getString("tipo_contrato"));
        String fi = rs.getString("fecha_inicio");
        p.setFechaInicio(fi == null || fi.isEmpty() ? null : LocalDate.parse(fi));
        String ff = rs.getString("fecha_fin");
        p.setFechaFin(ff == null || ff.isEmpty() ? null : LocalDate.parse(ff));
        p.setSueldoFijo(rs.getDouble("sueldo_fijo"));
        p.setJornada(rs.getString("jornada"));
        p.setPermiteMultisede(rs.getInt("permite_multisede") != 0);
        return p;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}