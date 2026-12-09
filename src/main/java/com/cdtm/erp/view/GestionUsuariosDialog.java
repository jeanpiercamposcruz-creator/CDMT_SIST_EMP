package com.cdtm.erp.view;

import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Usuario;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.GestionUsuarios;
import com.cdtm.erp.util.CampoClave;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/** Gestión de usuarios (solo administradores): listar, crear, editar, activar y restablecer. */
public class GestionUsuariosDialog extends JDialog {

    private final ModeloSoloLectura modelo = new ModeloSoloLectura(
            "Nombre", "Correo", "Rol", "Sede", "Estado", "Último acceso");
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<String> filtro = Combos.textos("Todos", "Activos", "Inactivos");
    /** Cuentas en el mismo orden que las filas de la tabla. */
    private final List<Usuario> visibles = new ArrayList<>();

    public GestionUsuariosDialog(Window padre) {
        super(padre, "Gestión de usuarios", ModalityType.APPLICATION_MODAL);
        construir();
        setSize(980, 520);
        setLocationRelativeTo(padre);
        cargar();
    }

    private void construir() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(Estilo.FONDO);

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        norte.setBackground(Color.WHITE);
        norte.add(Estilo.etiqueta("Mostrar"));
        norte.add(filtro);
        filtro.addActionListener(e -> cargar());
        add(norte, BorderLayout.NORTH);

        tabla.setName("tblUsuarios");
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.tabla(tabla);
        Estilo.anchos(tabla, 170, 210, 100, 170, 70, 130);
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, BorderLayout.CENTER);

        JButton btnNuevo = boton("Nuevo usuario", Estilo.VERDE, true);
        JButton btnEditar = boton("Editar", Estilo.AZUL, false);
        JButton btnEstado = boton("Activar / Desactivar", Estilo.AMBAR_OSC, false);
        JButton btnClave = boton("Restablecer contraseña", Estilo.AZUL, false);
        JButton btnCerrar = boton("Cerrar", Estilo.TEXTO, false);
        btnNuevo.addActionListener(e -> nuevo());
        btnEditar.addActionListener(e -> editar());
        btnEstado.addActionListener(e -> alternarEstado());
        btnClave.addActionListener(e -> restablecerClave());
        btnCerrar.addActionListener(e -> dispose());

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        sur.setBackground(Color.WHITE);
        sur.add(btnNuevo);
        sur.add(btnEditar);
        sur.add(btnEstado);
        sur.add(btnClave);
        sur.add(btnCerrar);
        add(sur, BorderLayout.SOUTH);
    }

    private static JButton boton(String texto, Color color, boolean relleno) {
        JButton b = new JButton(texto);
        b.setOpaque(relleno);
        if (relleno) {
            b.setBackground(color);
        }
        b.setForeground(relleno ? Color.WHITE : color);
        Estilo.boton(b);
        return b;
    }

    private void cargar() {
        visibles.clear();
        List<Object[]> filas = new ArrayList<>();
        try {
            for (Usuario u : GestionUsuarios.listar(DatosCompartidos.getIdSesion())) {
                int f = filtro.getSelectedIndex();
                if ((f == 1 && !u.isActivo()) || (f == 2 && u.isActivo())) {
                    continue;
                }
                visibles.add(u);
                filas.add(new Object[]{u.getNombre(), u.getUsuario(), u.getRolEtiqueta(), sedes(u),
                    u.isActivo() ? "Activo" : "Inactivo",
                    u.getUltimoAcceso().isEmpty() ? "Nunca" : u.getUltimoAcceso()});
            }
        } catch (SQLException ex) {
            FormularioCuenta.avisarError(this, ex);
        }
        modelo.setFilas(filas);
    }

    /** Sedes donde dicta el personal vinculado a la cuenta. */
    private static String sedes(Usuario u) {
        Set<String> nombres = new LinkedHashSet<>();
        if (!u.getPersonalId().isEmpty()) {
            for (Horario h : DatosCompartidos.HORARIOS) {
                if (h.getProfesores().contains(u.getPersonalId())) {
                    Sede s = DatosCompartidos.buscarSede(h.getSedeId());
                    if (s != null) {
                        nombres.add(s.getNombre());
                    }
                }
            }
        }
        return nombres.isEmpty() ? "—" : String.join(", ", nombres);
    }

    private Usuario seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            com.cdtm.erp.ui.ModernDialog.message(this, "Selecciona un usuario de la lista.", "Usuarios",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return visibles.get(tabla.convertRowIndexToModel(fila));
    }

    private static JComboBox<Opcion> comboRol(String actual) {
        List<Opcion> roles = new ArrayList<>();
        for (String r : new String[]{Usuario.ROL_RECEPCION, Usuario.ROL_ENTRENADOR, Usuario.ROL_ADMIN}) {
            roles.add(new Opcion(r, Usuario.etiquetaRol(r)));
        }
        JComboBox<Opcion> c = Combos.nuevo();
        Combos.llenar(c, roles, actual);
        return c;
    }

    private static JComboBox<Opcion> comboPersonal(String actual) {
        List<Opcion> opciones = new ArrayList<>();
        opciones.add(new Opcion("", "(sin vincular)"));
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            if (p.isActivo() || p.getId().equals(actual)) {
                opciones.add(new Opcion(p.getId(), p.getNombre() + " · " + p.getId()));
            }
        }
        // El vínculo se conserva aunque ese personal todavía no esté cargado en este equipo.
        if (!actual.isEmpty() && !opciones.contains(new Opcion(actual, actual))) {
            opciones.add(new Opcion(actual, actual));
        }
        JComboBox<Opcion> c = Combos.nuevo();
        Combos.llenar(c, opciones, actual);
        return c;
    }

    private void nuevo() {
        JTextField correo = new JTextField();
        JTextField nombre = new JTextField();
        JComboBox<Opcion> rol = comboRol(Usuario.ROL_RECEPCION);
        JComboBox<Opcion> personal = comboPersonal("");
        CampoClave clave = new CampoClave();
        CampoClave confirmacion = new CampoClave();
        boolean creado = new FormularioCuenta()
                .campo("Correo (con el que ingresará)", correo)
                .campo("Nombre", nombre)
                .campo("Rol", rol)
                .campo("Personal vinculado (define la sede)", personal)
                .campo("Contraseña temporal", clave)
                .campo("Confirmar contraseña", confirmacion)
                .mostrar(this, "Nuevo usuario", () -> GestionUsuarios.crear(DatosCompartidos.getIdSesion(),
                        correo.getText(), nombre.getText(), Combos.clave(rol), Combos.clave(personal),
                        new String(clave.getPassword()), new String(confirmacion.getPassword())));
        if (creado) {
            cargar();
        }
    }

    private void editar() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        JTextField nombre = new JTextField(u.getNombre());
        JComboBox<Opcion> rol = comboRol(u.getRol());
        JComboBox<Opcion> personal = comboPersonal(u.getPersonalId());
        boolean guardado = new FormularioCuenta()
                .campo("Nombre", nombre)
                .campo("Rol", rol)
                .campo("Personal vinculado (define la sede)", personal)
                .mostrar(this, "Editar " + u.getUsuario(), () -> GestionUsuarios.editar(
                        DatosCompartidos.getIdSesion(), u.getId(), nombre.getText(), Combos.clave(rol),
                        Combos.clave(personal)));
        if (!guardado) {
            return;
        }
        if (u.getId() == DatosCompartidos.getIdSesion() && !Usuario.ROL_ADMIN.equals(Combos.clave(rol))) {
            salirPorCambioPropio("Tu rol cambió.");
        } else {
            cargar();
        }
    }

    private void alternarEstado() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        boolean activar = !u.isActivo();
        if (com.cdtm.erp.ui.ModernDialog.option(this,
                "¿" + (activar ? "Activar" : "Desactivar") + " la cuenta " + u.getUsuario() + "?",
                "Usuarios", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            GestionUsuarios.cambiarEstado(DatosCompartidos.getIdSesion(), u.getId(), activar);
        } catch (SQLException ex) {
            FormularioCuenta.avisarError(this, ex);
            cargar();
            return;
        }
        if (!activar && u.getId() == DatosCompartidos.getIdSesion()) {
            salirPorCambioPropio("Desactivaste tu propia cuenta.");
        } else {
            cargar();
        }
    }

    private void restablecerClave() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        if (u.getId() == DatosCompartidos.getIdSesion()) {
            com.cdtm.erp.ui.ModernDialog.message(this, "Para tu propia cuenta usa \"Cambiar contraseña\".",
                    "Usuarios", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        CampoClave clave = new CampoClave();
        CampoClave confirmacion = new CampoClave();
        boolean listo = new FormularioCuenta()
                .campo("Nueva contraseña temporal", clave)
                .campo("Confirmar contraseña", confirmacion)
                .mostrar(this, "Restablecer " + u.getUsuario(), () -> GestionUsuarios.restablecerClave(
                        DatosCompartidos.getIdSesion(), u.getId(), new String(clave.getPassword()),
                        new String(confirmacion.getPassword())));
        if (listo) {
            com.cdtm.erp.ui.ModernDialog.message(this, "Contraseña restablecida. Entrégala al usuario "
                    + "y pídele que la cambie.", "Usuarios", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void salirPorCambioPropio(String motivo) {
        com.cdtm.erp.ui.ModernDialog.message(this, motivo + " Vuelve a iniciar sesión.", "Usuarios",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
        Ventanas.cerrarSesion();
    }
}
