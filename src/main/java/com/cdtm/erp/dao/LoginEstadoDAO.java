package com.cdtm.erp.dao;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.model.LoginEstado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;

/**
 * Persistencia del estado global del login (tabla {@code login_estado}).
 * Guarda los intentos fallidos, el nivel de bloqueo y la hora UTC de desbloqueo,
 * para que la espera no se reinicie al cerrar y volver a abrir la aplicación.
 */
public class LoginEstadoDAO {

    private static final String SELECT_ESTADO =
            "SELECT intentos, nivel, bloqueado_hasta, actualizado_en FROM login_estado WHERE id = 1";
    private static final String GUARDAR_ESTADO =
            "INSERT INTO login_estado (id, intentos, nivel, bloqueado_hasta, actualizado_en) "
            + "VALUES (1, ?, ?, ?, ?) "
            + "ON CONFLICT(id) DO UPDATE SET "
            + "intentos = excluded.intentos, "
            + "nivel = excluded.nivel, "
            + "bloqueado_hasta = excluded.bloqueado_hasta, "
            + "actualizado_en = excluded.actualizado_en";
    private static final DateTimeFormatter FMT_LOCAL =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    /** Texto de un TIMESTAMPTZ de PostgreSQL, p. ej. {@code 2026-12-08 21:00:00.123-05}. */
    private static final DateTimeFormatter FMT_POSTGRES = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .appendOffset("+HH:mm", "+00")
            .toFormatter();

    /** Lee el estado actual; si la fila no existe, la crea con valores iniciales. */
    public LoginEstado cargar() throws SQLException {
        ConexionDB.inicializarEsquema();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ESTADO);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new LoginEstado(
                        rs.getInt("intentos"),
                        rs.getInt("nivel"),
                        parsearInstante(rs.getString("bloqueado_hasta")),
                        parsearInstante(rs.getString("actualizado_en")));
            }
        }
        LoginEstado inicial = new LoginEstado(0, 0, null, Instant.now());
        guardar(inicial);
        return inicial;
    }

    /** Inserta o actualiza la fila única del estado. */
    public void guardar(LoginEstado estado) throws SQLException {
        ConexionDB.inicializarEsquema();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(GUARDAR_ESTADO)) {
            ps.setInt(1, estado.getIntentos());
            ps.setInt(2, estado.getNivel());
            if (estado.getBloqueadoHasta() == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, estado.getBloqueadoHasta().toString());
            }
            ps.setString(4, estado.getActualizadoEn() == null
                    ? Instant.now().toString()
                    : estado.getActualizadoEn().toString());
            ps.executeUpdate();
        }
    }

    private static Instant parsearInstante(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return Instant.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            try {
                return OffsetDateTime.parse(texto.trim(), FMT_POSTGRES).toInstant();
            } catch (DateTimeParseException ex2) {
                try {
                    return LocalDateTime.parse(texto.trim(), FMT_LOCAL)
                            .atZone(ZoneId.systemDefault()).toInstant();
                } catch (DateTimeParseException ex3) {
                    return null;
                }
            }
        }
    }
}
