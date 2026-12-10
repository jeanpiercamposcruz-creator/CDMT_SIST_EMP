package com.cdtm.erp.dao;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.model.PreRegistro;
import com.cdtm.erp.service.PreRegistroService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** DAO de la tabla temporal preregistro_solicitudes. Nunca toca la tabla alumno. */
public class PreRegistroDAO {

    static final String SQL_PENDIENTES = "SELECT * FROM preregistro_solicitudes WHERE estado = 'Pendiente'";
    static final String SQL_CONTAR = "SELECT COUNT(*), COALESCE(SUM(CASE WHEN requiere_ayuda THEN 1 ELSE 0 END), 0) "
            + "FROM preregistro_solicitudes WHERE estado = 'Pendiente'";
    static final String SQL_ATENDIDO = "UPDATE preregistro_solicitudes SET estado = 'Atendido' WHERE id = ? AND estado = 'Pendiente'";
    /** Botón "Limpiar presenciales del día": presenciales sin atender. */
    static final String SQL_LIMPIAR_PRESENCIALES = "DELETE FROM preregistro_solicitudes "
            + "WHERE modalidad = 'Presencial' AND estado = 'Pendiente'";
    /** Limpieza automática: presenciales y atendidas de días anteriores (creado_en empieza con dd/MM/yyyy). */
    static final String SQL_PURGA_ANTERIORES = "DELETE FROM preregistro_solicitudes "
            + "WHERE SUBSTR(creado_en, 1, 10) <> ? AND (modalidad = 'Presencial' OR estado <> 'Pendiente')";

    public List<PreRegistro> listarPendientes() throws SQLException {
        try (Connection c = ConexionDB.getConnection()) {
            return listarPendientes(c);
        }
    }

    static List<PreRegistro> listarPendientes(Connection c) throws SQLException {
        List<PreRegistro> r = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(SQL_PENDIENTES); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                r.add(leer(rs));
            }
        }
        return PreRegistroService.ordenar(r);
    }

    /** {total pendientes, de ellos con alerta de ayuda}. */
    public int[] contarPendientes() throws SQLException {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_CONTAR); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? new int[]{rs.getInt(1), rs.getInt(2)} : new int[2];
        }
    }

    public boolean marcarAtendido(int id) throws SQLException {
        try (Connection c = ConexionDB.getConnection(); PreparedStatement ps = c.prepareStatement(SQL_ATENDIDO)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int limpiarPresencialesDelDia() throws SQLException {
        try (Connection c = ConexionDB.getConnection(); PreparedStatement ps = c.prepareStatement(SQL_LIMPIAR_PRESENCIALES)) {
            return ps.executeUpdate();
        }
    }

    public int purgarDiasAnteriores() throws SQLException {
        try (Connection c = ConexionDB.getConnection()) {
            return purgarDiasAnteriores(c, LocalDate.now());
        }
    }

    static int purgarDiasAnteriores(Connection c, LocalDate hoy) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PURGA_ANTERIORES)) {
            ps.setString(1, hoy.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            return ps.executeUpdate();
        }
    }

    private static PreRegistro leer(ResultSet rs) throws SQLException {
        PreRegistro p = new PreRegistro();
        p.id = rs.getInt("id");
        p.codigo = nz(rs.getString("codigo_solicitud"));
        p.modalidad = nz(rs.getString("modalidad"));
        p.nombres = nz(rs.getString("nombres"));
        p.apellidos = nz(rs.getString("apellidos"));
        p.dni = nz(rs.getString("dni"));
        p.sexo = nz(rs.getString("sexo"));
        p.fechaNacimiento = nz(rs.getString("fecha_nacimiento"));
        p.deporteId = nz(rs.getString("deporte_id"));
        p.sedeId = nz(rs.getString("sede_id"));
        p.apoderado = nz(rs.getString("apoderado"));
        p.celular = nz(rs.getString("celular"));
        p.correo = nz(rs.getString("correo"));
        p.seguro = nz(rs.getString("seguro"));
        p.observaciones = nz(rs.getString("observaciones"));
        p.requiereAyuda = rs.getBoolean("requiere_ayuda");
        p.intentosFallidos = rs.getInt("intentos_fallidos");
        p.celularAlumno = nz(rs.getString("celular_alumno"));
        p.emergenciaNombre = nz(rs.getString("contacto_emergencia_nombre"));
        p.emergenciaTelefono = nz(rs.getString("contacto_emergencia_telefono"));
        p.fotoBase64 = nz(rs.getString("foto_base64"));
        p.consentimiento = rs.getBoolean("consentimiento_datos");
        p.dniApoderado = nz(rs.getString("dni_apoderado"));
        p.parentesco = nz(rs.getString("parentesco"));
        p.horarioId = nz(rs.getString("horario_id"));
        p.sedesHabilitadas = nz(rs.getString("sedes_habilitadas"));
        p.modalidadFormativa = nz(rs.getString("modalidad_formativa"));
        p.planMeses = rs.getInt("plan_meses");
        p.estado = nz(rs.getString("estado"));
        p.creadoEn = nz(rs.getString("creado_en"));
        return p;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
