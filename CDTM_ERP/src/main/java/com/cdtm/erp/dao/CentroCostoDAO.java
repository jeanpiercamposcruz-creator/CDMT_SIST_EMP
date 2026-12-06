package com.cdtm.erp.dao;

import com.cdtm.erp.model.CentroCosto;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para centros de costo. */
public class CentroCostoDAO {

    public List<CentroCosto> listarTodos() throws SQLException {
        String sql = "SELECT id, nombre, descripcion, activo FROM centro_costo ORDER BY id ASC";
        List<CentroCosto> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new CentroCosto(rs.getString("id"), rs.getString("nombre"), rs.getString("descripcion"),
                        rs.getInt("activo") == 1));
            }
        }
        return lista;
    }

    public void insertar(CentroCosto c) throws SQLException {
        String sql = "INSERT INTO centro_costo (id, nombre, descripcion, activo) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getDescripcion());
            ps.setInt(4, c.isActivo() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public boolean actualizar(CentroCosto c) throws SQLException {
        String sql = "UPDATE centro_costo SET nombre = ?, descripcion = ?, activo = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setInt(3, c.isActivo() ? 1 : 0);
            ps.setString(4, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String id) throws SQLException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM centro_costo WHERE id = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
