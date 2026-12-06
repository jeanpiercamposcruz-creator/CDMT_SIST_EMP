package com.cdtm.erp.dao;

import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para la entidad Deporte. */
public class DeporteDAO {

    public List<Deporte> listarTodos() throws SQLException {
        String sql = "SELECT id, nombre FROM deporte ORDER BY rowid ASC";
        List<Deporte> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Deporte(rs.getString("id"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    public Deporte buscarPorId(String id) throws SQLException {
        if (id == null) {
            return null;
        }
        String sql = "SELECT id, nombre FROM deporte WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Deporte(rs.getString("id"), rs.getString("nombre")) : null;
            }
        }
    }

    public void insertar(Deporte d) throws SQLException {
        String sql = "INSERT INTO deporte (id, nombre) VALUES (?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getId());
            ps.setString(2, d.getNombre() == null ? "" : d.getNombre());
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Deporte d) throws SQLException {
        String sql = "UPDATE deporte SET nombre = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNombre() == null ? "" : d.getNombre());
            ps.setString(2, d.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String id) throws SQLException {
        String sql = "DELETE FROM deporte WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM deporte";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}