package com.cdtm.erp.dao;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.model.CentroCosto;
import com.cdtm.erp.model.CertificacionPersonal;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.CuotaPension;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.KitVenta;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.model.Producto;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.model.VentaDetalle;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Todo lo que la aplicación mantiene en memoria, leído de una sola vez. */
public final class LecturaCompleta {

    /** Valor guardado en configuracion, o {@code null}. */
    public final String pagoCampo;
    public final List<Sede> sedes;
    public final List<CentroCosto> centros;
    public final Map<Integer, ContratoAlquiler> contratos;
    public final List<Deporte> deportes;
    public final List<Personal> personal;
    public final List<CertificacionPersonal> certificaciones;
    public final List<Horario> horarios;
    public final List<Alumno> alumnos;
    public final List<CuotaPension> cuotas;
    public final List<Asistencia> asistencias;
    public final Map<Integer, KitVenta> kits;
    public final Map<Integer, MovimientoCaja> caja;
    public final List<Producto> productos;
    public final List<Venta> ventas;

    private LecturaCompleta() throws SQLException {
        Consulta<List<String>> cPago = Consulta.lista(
                "SELECT valor FROM configuracion WHERE clave = 'pago_campo'", rs -> rs.getString("valor"));
        Consulta<List<Sede>> cSedes = new SedeDAO().consultaTodos();
        Consulta<List<CentroCosto>> cCentros = new CentroCostoDAO().consultaTodos();
        Consulta<Map<Integer, ContratoAlquiler>> cContratos = new ContratoAlquilerDAO().consultaTodosConId();
        Consulta<List<Deporte>> cDeportes = new DeporteDAO().consultaTodos();
        Consulta<List<Personal>> cPersonal = new PersonalDAO().consultaTodos();
        Consulta<List<CertificacionPersonal>> cCerts = new CertificacionPersonalDAO().consultaTodos();
        HorarioDAO horarioDao = new HorarioDAO();
        Consulta<List<Horario>> cHorarios = horarioDao.consultaTodos();
        Consulta<Map<String, List<String>>> cProfes = horarioDao.consultaProfesores();
        AlumnoDAO alumnoDao = new AlumnoDAO();
        Consulta<List<Alumno>> cAlumnos = alumnoDao.consultaTodos();
        Consulta<Map<String, List<String>>> cSedesAlumno = alumnoDao.consultaSedesHabilitadas();
        Consulta<List<CuotaPension>> cCuotas = new CuotaPensionDAO().consultaTodos();
        Consulta<List<Asistencia>> cAsistencias = new AsistenciaDAO().consultaTodos();
        Consulta<Map<Integer, KitVenta>> cKits = new KitVentaDAO().consultaTodosConId();
        Consulta<Map<Integer, MovimientoCaja>> cCaja = new MovimientoCajaDAO().consultaTodosConId();
        Consulta<List<Producto>> cProductos = new ProductoDAO().consultaTodos();
        VentaDAO ventaDao = new VentaDAO();
        Consulta<List<Venta>> cVentas = ventaDao.consultaTodos();
        Consulta<Map<Integer, List<VentaDetalle>>> cDetalles = ventaDao.consultaDetalles();

        // Cada tabla padre antes que sus hijas: una fila nueva nunca queda sin su detalle.
        Consulta.leerJuntas(cPago, cSedes, cCentros, cContratos, cDeportes, cPersonal, cCerts, cHorarios,
                cProfes, cAlumnos, cSedesAlumno, cCuotas, cAsistencias, cKits, cCaja, cProductos, cVentas,
                cDetalles);

        pagoCampo = cPago.valor().isEmpty() ? null : cPago.valor().get(0);
        sedes = cSedes.valor();
        centros = cCentros.valor();
        contratos = cContratos.valor();
        deportes = cDeportes.valor();
        personal = cPersonal.valor();
        certificaciones = cCerts.valor();
        horarios = HorarioDAO.unir(cHorarios.valor(), cProfes.valor());
        alumnos = AlumnoDAO.unir(cAlumnos.valor(), cSedesAlumno.valor());
        cuotas = cCuotas.valor();
        asistencias = cAsistencias.valor();
        kits = cKits.valor();
        caja = cCaja.valor();
        productos = cProductos.valor();
        ventas = VentaDAO.unir(cVentas.valor(), cDetalles.valor());
    }

    public static LecturaCompleta leer() throws SQLException {
        return new LecturaCompleta();
    }
}
