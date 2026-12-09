package com.cdtm.erp.dao;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import com.cdtm.erp.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para las cuentas de acceso (tabla {@code usuario}). */
public class UsuarioDAO {

    private static final String SELECT_COLS = "SELECT id, usuario, clave_hash, sal, nombre, rol, "
            + "personal_id, activo, ultimo_acceso, creado_en FROM usuario ";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<Usuario> listarTodos() throws SQLException {
        String sql = SELECT_COLS + "ORDER BY usuario ASC";
        List<Usuario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorUsuario(String usuario) throws SQLException {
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

    public int insertar(Usuario u) throws SQLException {
        try (Connection conn = ConexionDB.getConnection()) {
            return insertar(conn, u);
        }
    }

    private static int insertar(Connection conn, Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario (usuario, clave_hash, sal, nombre, rol, personal_id, "
                + "activo, ultimo_acceso, creado_en) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            enlazarCampos(ps, u, 1);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    u.setId(id);
                    return id;
                }
                return -1;
            }
        }
    }

    // ------------------------------------------------------------------ administración de cuentas
    // Cada operación bloquea las cuentas administradoras antes de leer, así dos equipos no pueden
    // dejar el sistema sin administrador ni actuar con un permiso que acaba de retirarse.

    /** Crea la cuenta; el correo no puede repetirse (sin distinguir mayúsculas). */
    public void crearPorAdmin(int adminId, Usuario nuevo) throws SQLException {
        String duplicado = "Ya existe un usuario con el correo " + nuevo.getUsuario() + ".";
        try {
            TransaccionBD.ejecutar(conn -> {
                exigirAdmin(conn, adminId);
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT 1 FROM usuario WHERE LOWER(usuario) = LOWER(?)")) {
                    ps.setString(1, nuevo.getUsuario());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new ReglaUsuarioException(duplicado);
                        }
                    }
                }
                return insertar(conn, nuevo);
            });
        } catch (SQLException ex) {
            // Otro equipo pudo registrar el mismo correo entre la consulta y el alta.
            if ("23505".equals(ex.getSQLState()) || nz(ex.getMessage()).contains("usuario.usuario")) {
                throw new ReglaUsuarioException(duplicado);
            }
            throw ex;
        }
    }

    /** Cambia nombre, rol y personal vinculado, sin tocar la contraseña ni el estado. */
    public void editarPorAdmin(int adminId, int id, String nombre, String rol, String personalId)
            throws SQLException {
        TransaccionBD.ejecutar(conn -> {
            exigirAdmin(conn, adminId);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE usuario SET nombre = ?, rol = ?, personal_id = ? WHERE id = ?")) {
                ps.setString(1, nz(nombre));
                ps.setString(2, rol);
                if (nz(personalId).isEmpty()) {
                    ps.setNull(3, Types.VARCHAR);
                } else {
                    ps.setString(3, personalId);
                }
                ps.setInt(4, id);
                exigirCambio(ps.executeUpdate());
            }
            exigirQueQuedeAdmin(conn);
            return null;
        });
    }

    public void cambiarEstadoPorAdmin(int adminId, int id, boolean activo) throws SQLException {
        TransaccionBD.ejecutar(conn -> {
            exigirAdmin(conn, adminId);
            try (PreparedStatement ps = conn.prepareStatement("UPDATE usuario SET activo = ? WHERE id = ?")) {
                ps.setInt(1, activo ? 1 : 0);
                ps.setInt(2, id);
                exigirCambio(ps.executeUpdate());
            }
            exigirQueQuedeAdmin(conn);
            return null;
        });
    }

    public void restablecerClavePorAdmin(int adminId, int id, String claveHash, String sal)
            throws SQLException {
        TransaccionBD.ejecutar(conn -> {
            exigirAdmin(conn, adminId);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE usuario SET clave_hash = ?, sal = ? WHERE id = ?")) {
                ps.setString(1, claveHash);
                ps.setString(2, sal);
                ps.setInt(3, id);
                exigirCambio(ps.executeUpdate());
            }
            return null;
        });
    }

    /**
     * Cambio de la propia contraseña. Solo se aplica si la cuenta sigue activa y conserva la huella
     * que se acaba de verificar (no pisa un restablecimiento hecho desde otro equipo).
     */
    public boolean reemplazarClave(int id, String huellaAnterior, String claveHash, String sal)
            throws SQLException {
        String sql = "UPDATE usuario SET clave_hash = ?, sal = ? "
                + "WHERE id = ? AND clave_hash = ? AND activo = 1";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, claveHash);
            ps.setString(2, sal);
            ps.setInt(3, id);
            ps.setString(4, huellaAnterior);
            return ps.executeUpdate() > 0;
        }
    }

    private static void exigirAdmin(Connection conn, int adminId) throws SQLException {
        // Escritura sin cambios: en PostgreSQL bloquea esas filas y en SQLite toma el bloqueo de
        // escritura, hasta el COMMIT.
        try (PreparedStatement ps = conn.prepareStatement("UPDATE usuario SET rol = rol WHERE rol = ?")) {
            ps.setString(1, Usuario.ROL_ADMIN);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM usuario WHERE id = ? AND rol = ? AND activo = 1")) {
            ps.setInt(1, adminId);
            ps.setString(2, Usuario.ROL_ADMIN);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new ReglaUsuarioException("Tu cuenta ya no tiene permisos de administrador.");
                }
            }
        }
    }

    private static void exigirQueQuedeAdmin(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM usuario WHERE rol = ? AND activo = 1")) {
            ps.setString(1, Usuario.ROL_ADMIN);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    throw new ReglaUsuarioException(
                            "Es el último administrador activo: no se puede desactivar ni cambiar su rol.");
                }
            }
        }
    }

    private static void exigirCambio(int filas) throws SQLException {
        if (filas == 0) {
            throw new ReglaUsuarioException("El usuario ya no existe.");
        }
    }

    public boolean actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuario SET usuario = ?, clave_hash = ?, sal = ?, nombre = ?, rol = ?, "
                + "personal_id = ?, activo = ?, ultimo_acceso = ?, creado_en = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, u, 1);
            ps.setInt(10, u.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarClave(int id, String claveHash, String sal) throws SQLException {
        String sql = "UPDATE usuario SET clave_hash = ?, sal = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nz(claveHash));
            ps.setString(2, nz(sal));
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarUltimoAcceso(int id, String fechaHora) throws SQLException {
        String sql = "UPDATE usuario SET ultimo_acceso = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarFechaHora(ps, 1, fechaHora);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarEstado(int id, boolean activo) throws SQLException {
        String sql = "UPDATE usuario SET activo = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activo ? 1 : 0);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM usuario WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM usuario");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void enlazarCampos(PreparedStatement ps, Usuario u, int i) throws SQLException {
        ps.setString(i++, nz(u.getUsuario()).trim().toLowerCase());
        ps.setString(i++, nz(u.getClaveHash()));
        ps.setString(i++, nz(u.getSal()));
        ps.setString(i++, nz(u.getNombre()));
        ps.setString(i++, u.getRol());
        String personalId = nz(u.getPersonalId()).trim();
        if (personalId.isEmpty()) {
            ps.setNull(i++, Types.VARCHAR);
        } else {
            ps.setString(i++, personalId);
        }
        ps.setInt(i++, u.isActivo() ? 1 : 0);
        enlazarFechaHora(ps, i++, u.getUltimoAcceso());
        String creadoEn = nz(u.getCreadoEn()).trim();
        ps.setString(i, creadoEn.isEmpty() ? LocalDateTime.now().format(FMT) : creadoEn);
    }

    /** Una fecha vacía se guarda como NULL: PostgreSQL no admite '' en columnas de fecha. */
    private static void enlazarFechaHora(PreparedStatement ps, int idx, String valor) throws SQLException {
        if (nz(valor).trim().isEmpty()) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, valor.trim());
        }
    }

    /** Recorta fracciones y zona horaria que añade PostgreSQL: deja "yyyy-MM-dd HH:mm:ss". */
    private static String leerFechaHora(ResultSet rs, String columna) throws SQLException {
        String s = nz(rs.getString(columna)).replace('T', ' ');
        return s.length() > 19 ? s.substring(0, 19) : s;
    }

    private static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("usuario"),
                rs.getString("clave_hash"),
                rs.getString("sal"),
                rs.getString("nombre"),
                rs.getString("rol"),
                nz(rs.getString("personal_id")),
                rs.getInt("activo") != 0,
                leerFechaHora(rs, "ultimo_acceso"),
                leerFechaHora(rs, "creado_en"));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
