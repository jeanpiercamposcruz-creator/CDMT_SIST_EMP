package com.cdtm.erp.dao;

import com.cdtm.erp.util.Formato;
import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** DAO JDBC para Alumno (incluye emergencia, apoderado completo, Ley 29733 y sedes habilitadas). */
public class AlumnoDAO {

    private static final String SELECT_COLS = "SELECT id, nombres, apellidos, dni, sexo, fecha_nacimiento, "
            + "deporte_id, sede_id, horario_id, foto, seguro, apoderado, celular, correo, "
            + "condicion, modalidad, estado, costo_matricula, costo_mensualidad, meses, monto_pagado, "
            + "fecha_registro, contacto_emergencia_nombre, contacto_emergencia_tel, consentimiento_datos, "
            + "apoderado_dni, apoderado_parentesco, metodo_pago FROM alumno ";

    public List<Alumno> listarTodos() throws SQLException {
        Consulta<List<Alumno>> alumnos = consultaTodos();
        Consulta<Map<String, List<String>>> sedes = consultaSedesHabilitadas();
        Consulta.leerJuntas(alumnos, sedes);
        return unir(alumnos.valor(), sedes.valor());
    }

    Consulta<List<Alumno>> consultaTodos() {
        return Consulta.lista(SELECT_COLS + "ORDER BY id ASC", AlumnoDAO::mapearFicha);
    }

    Consulta<Map<String, List<String>>> consultaSedesHabilitadas() {
        return Consulta.agrupada("SELECT alumno_id, sede_id FROM alumno_sede_habilitada ORDER BY sede_id ASC",
                rs -> rs.getString("alumno_id"), rs -> rs.getString("sede_id"));
    }

    static List<Alumno> unir(List<Alumno> alumnos, Map<String, List<String>> sedes) {
        for (Alumno a : alumnos) {
            a.setSedesHabilitadas(sedes.getOrDefault(a.getId(), new ArrayList<>()));
        }
        return alumnos;
    }

    public Alumno buscarPorId(String id) throws SQLException {
        if (id == null) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(conn, rs) : null;
            }
        }
    }

    public Alumno buscarPorDni(String dni) throws SQLException {
        if (dni == null || dni.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE dni = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(conn, rs) : null;
            }
        }
    }

    public List<Alumno> listarActivosPorHorario(String horarioId) throws SQLException {
        String sql = SELECT_COLS + "WHERE horario_id = ? AND estado = ? ORDER BY apellidos, nombres";
        List<Alumno> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, horarioId);
            ps.setString(2, Alumno.ESTADO_ACTIVO);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(conn, rs));
                }
            }
        }
        return lista;
    }

    public int contarActivosEnHorario(String horarioId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM alumno WHERE horario_id = ? AND estado = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, horarioId);
            ps.setString(2, Alumno.ESTADO_ACTIVO);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int contarPorFechaRegistro(LocalDate fecha) throws SQLException {
        String sql = "SELECT COUNT(*) FROM alumno WHERE fecha_registro = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Formato.fecha(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int contarPorMesRegistro(YearMonth mes) throws SQLException {
        String sql = "SELECT COUNT(*) FROM alumno WHERE "+ConexionDB.fechaOrden("fecha_registro")+" >= ? AND "+ConexionDB.fechaOrden("fecha_registro")+" < ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mes.atDay(1).toString());
            ps.setString(2, mes.plusMonths(1).atDay(1).toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void insertar(Alumno a) throws SQLException {
        TransaccionBD.ejecutar(conn -> {
            insertar(conn, a);
            return null;
        });
    }

    /**
     * Inserta dentro de una transacción abierta; si el alumno no trae código, se lo asigna aquí.
     *
     * @throws SinCupoException si es activo y su horario está completo (no se consume código).
     */
    public void insertar(Connection conn, Alumno a) throws SQLException {
        if (ocupaCupo(a)) {
            Cupos.bloquear(conn, a.getHorarioId().trim());
            Cupos.verificar(conn, a.getHorarioId().trim(), a.getId());
        }
        String sql = "INSERT INTO alumno ("
                + "id, nombres, apellidos, dni, sexo, fecha_nacimiento, deporte_id, sede_id, horario_id, "
                + "foto, seguro, apoderado, celular, correo, condicion, modalidad, estado, "
                + "costo_matricula, costo_mensualidad, meses, monto_pagado, fecha_registro, "
                + "contacto_emergencia_nombre, contacto_emergencia_tel, consentimiento_datos, "
                + "apoderado_dni, apoderado_parentesco, metodo_pago"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        if (nz(a.getId()).isEmpty()) {
            a.setId(Correlativos.siguiente(conn, Correlativos.ALUMNO));
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getId());
            enlazarCampos(ps, a, 2);
            ps.executeUpdate();
        }
        guardarSedesHabilitadas(conn, a.getId(), a.getSedesHabilitadas());
    }

    public boolean actualizar(Alumno a) throws SQLException {
        return TransaccionBD.ejecutar(conn -> actualizar(conn, a));
    }

    /**
     * Actualiza dentro de una transacción abierta. Solo pide cupo si el alumno cambia de horario o se
     * reactiva; el horario que deja queda libre con el mismo COMMIT.
     *
     * @throws SinCupoException si el horario de destino está completo.
     */
    public boolean actualizar(Connection conn, Alumno a) throws SQLException {
        if (ocupaCupo(a)) {
            String destino = a.getHorarioId().trim();
            Cupos.bloquear(conn, destino);
            if (!yaOcupa(conn, a.getId(), destino)) {
                Cupos.verificar(conn, destino, a.getId());
            }
        }
        String sql = "UPDATE alumno SET "
                + "nombres = ?, apellidos = ?, dni = ?, sexo = ?, fecha_nacimiento = ?, "
                + "deporte_id = ?, sede_id = ?, horario_id = ?, foto = ?, seguro = ?, "
                + "apoderado = ?, celular = ?, correo = ?, condicion = ?, modalidad = ?, estado = ?, "
                + "costo_matricula = ?, costo_mensualidad = ?, meses = ?, monto_pagado = ?, fecha_registro = ?, "
                + "contacto_emergencia_nombre = ?, contacto_emergencia_tel = ?, consentimiento_datos = ?, "
                + "apoderado_dni = ?, apoderado_parentesco = ?, metodo_pago = ? "
                + "WHERE id = ?";
        int filas;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, a, 1);
            ps.setString(28, a.getId());
            filas = ps.executeUpdate();
        }
        guardarSedesHabilitadas(conn, a.getId(), a.getSedesHabilitadas());
        return filas > 0;
    }

    private static boolean ocupaCupo(Alumno a) {
        return Alumno.ESTADO_ACTIVO.equals(a.getEstado()) && !nz(a.getHorarioId()).trim().isEmpty();
    }

    private static boolean yaOcupa(Connection conn, String alumnoId, String horarioId) throws SQLException {
        String sql = "SELECT 1 FROM alumno WHERE id = ? AND horario_id = ? AND estado = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alumnoId);
            ps.setString(2, horarioId);
            ps.setString(3, Alumno.ESTADO_ACTIVO);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean eliminar(String id) throws SQLException {
        String sql = "DELETE FROM alumno WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM alumno";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void enlazarCampos(PreparedStatement ps, Alumno a, int i) throws SQLException {
        ps.setString(i++, nz(a.getNombres()));
        ps.setString(i++, nz(a.getApellidos()));
        String dni = nz(a.getDni()).trim();
        if (dni.isEmpty()) {
            ps.setNull(i++, Types.VARCHAR);
        } else {
            ps.setString(i++, dni);
        }
        ps.setString(i++, nz(a.getSexo()));
        ps.setString(i++, Formato.fecha(a.getFechaNacimiento() == null ? LocalDate.now() : a.getFechaNacimiento()));
        ps.setString(i++, a.getDeporteId());
        ps.setString(i++, a.getSedeId());
        String hid = nz(a.getHorarioId()).trim();
        if (hid.isEmpty()) {
            ps.setNull(i++, Types.VARCHAR);
        } else {
            ps.setString(i++, hid);
        }
        ps.setString(i++, nz(a.getFoto()));
        ps.setString(i++, nz(a.getSeguro()));
        ps.setString(i++, nz(a.getApoderado()));
        ps.setString(i++, nz(a.getCelular()));
        ps.setString(i++, nz(a.getCorreo()));
        ps.setString(i++, nz(a.getCondicion()));
        ps.setString(i++, nz(a.getModalidad()));
        ps.setString(i++, nz(a.getEstado()));
        ps.setDouble(i++, a.getCostoMatricula());
        ps.setDouble(i++, a.getCostoMensualidad());
        ps.setInt(i++, a.getMeses());
        ps.setDouble(i++, a.getMontoPagado());
        ps.setString(i++, Formato.fecha(a.getFechaRegistro() == null ? LocalDate.now() : a.getFechaRegistro()));
        ps.setString(i++, nz(a.getContactoEmergenciaNombre()));
        ps.setString(i++, nz(a.getContactoEmergenciaTel()));
        ps.setInt(i++, a.isConsentimientoDatos() ? 1 : 0);
        ps.setString(i++, nz(a.getApoderadoDni()));
        ps.setString(i++, nz(a.getApoderadoParentesco()));
        ps.setString(i, a.getMetodoPago());
    }

    private static Alumno mapear(Connection conn, ResultSet rs) throws SQLException {
        Alumno a = mapearFicha(rs);
        a.setSedesHabilitadas(listarSedesHabilitadas(conn, a.getId()));
        return a;
    }

    private static Alumno mapearFicha(ResultSet rs) throws SQLException {
        Alumno a = new Alumno();
        String id = rs.getString("id");
        a.setId(id);
        a.setNombres(rs.getString("nombres"));
        a.setApellidos(rs.getString("apellidos"));
        a.setDni(nz(rs.getString("dni")));
        a.setSexo(rs.getString("sexo"));
        String fn = rs.getString("fecha_nacimiento");
        a.setFechaNacimiento(fn == null || fn.isEmpty() ? null : Formato.leerFecha(fn));
        a.setDeporteId(rs.getString("deporte_id"));
        a.setSedeId(rs.getString("sede_id"));
        a.setHorarioId(nz(rs.getString("horario_id")));
        a.setFoto(nz(rs.getString("foto")));
        a.setSeguro(nz(rs.getString("seguro")));
        a.setApoderado(nz(rs.getString("apoderado")));
        a.setCelular(nz(rs.getString("celular")));
        a.setCorreo(nz(rs.getString("correo")));
        a.setCondicion(rs.getString("condicion"));
        a.setModalidad(rs.getString("modalidad"));
        a.setEstado(rs.getString("estado"));
        a.setCostoMatricula(rs.getDouble("costo_matricula"));
        a.setCostoMensualidad(rs.getDouble("costo_mensualidad"));
        a.setMeses(rs.getInt("meses"));
        a.setMontoPagado(rs.getDouble("monto_pagado"));
        String fr = rs.getString("fecha_registro");
        a.setFechaRegistro(fr == null || fr.isEmpty() ? null : Formato.leerFecha(fr));
        a.setContactoEmergenciaNombre(nz(rs.getString("contacto_emergencia_nombre")));
        a.setContactoEmergenciaTel(nz(rs.getString("contacto_emergencia_tel")));
        a.setConsentimientoDatos(rs.getInt("consentimiento_datos") != 0);
        a.setApoderadoDni(nz(rs.getString("apoderado_dni")));
        a.setApoderadoParentesco(nz(rs.getString("apoderado_parentesco")));
        a.setMetodoPago(rs.getString("metodo_pago"));
        return a;
    }

    private static List<String> listarSedesHabilitadas(Connection conn, String alumnoId) throws SQLException {
        String sql = "SELECT sede_id FROM alumno_sede_habilitada WHERE alumno_id = ? ORDER BY sede_id ASC";
        List<String> sedes = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alumnoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sedes.add(rs.getString("sede_id"));
                }
            }
        }
        return sedes;
    }

    private static void guardarSedesHabilitadas(Connection conn, String alumnoId, List<String> sedes) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM alumno_sede_habilitada WHERE alumno_id = ?")) {
            del.setString(1, alumnoId);
            del.executeUpdate();
        }
        if (sedes == null || sedes.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO alumno_sede_habilitada (alumno_id, sede_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String sid : sedes) {
                if (sid != null && !sid.trim().isEmpty()) {
                    ps.setString(1, alumnoId);
                    ps.setString(2, sid);
                    ps.executeUpdate();
                }
            }
        }
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}