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
import javax.swing.SwingWorker;

/**
 * Gestión de usuarios (solo administradores): listar, crear, editar, activar y restablecer.
 *
 * <p>Formulario de NetBeans (JDialog Form): el diseño vive en {@code GestionUsuariosDialog.form} y se ve en la
 * pestaña <b>Design</b>; {@code initComponents()} es el código generado a partir de él y no se edita a mano.
 */
public class GestionUsuariosDialog extends JDialog {

    private final ModeloSoloLectura modelo = new ModeloSoloLectura(
            "Nombre", "Correo", "Rol", "Sede", "Estado", "Último acceso");
    /** Cuentas en el mismo orden que las filas de la tabla. */
    private final List<Usuario> visibles = new ArrayList<>();

    public GestionUsuariosDialog(Window padre) {
        super(padre, "Gestión de usuarios", ModalityType.APPLICATION_MODAL);
        initComponents();
        // Detalles que el diseñador no puede representar: estilos propios y anchos de columna.
        Estilo.combo(filtro);
        for (JButton b : new JButton[]{btnNuevo, btnEditar, btnEstado, btnClave, btnCerrar}) {
            Estilo.boton(b);
        }
        getContentPane().setBackground(Estilo.FONDO);
        tabla.setModel(modelo);
        Estilo.tabla(tabla);
        Estilo.anchos(tabla, 170, 210, 100, 170, 70, 130);
        sp.getViewport().setBackground(Color.WHITE);
        setSize(980, 520);
        setLocationRelativeTo(padre);
        cargar();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        norte = new javax.swing.JPanel();
        lblMostrar = new javax.swing.JLabel();
        filtro = new javax.swing.JComboBox<>();
        sp = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        sur = new javax.swing.JPanel();
        btnNuevo = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEstado = new javax.swing.JButton();
        btnClave = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setTitle("Gestión de usuarios");

        norte.setBackground(new java.awt.Color(255, 255, 255));
        norte.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 10));

        lblMostrar.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblMostrar.setForeground(new java.awt.Color(98, 112, 95));
        lblMostrar.setText("Mostrar");
        norte.add(lblMostrar);

        filtro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Activos", "Inactivos" }));
        filtro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                filtroActionPerformed(evt);
            }
        });
        norte.add(filtro);

        getContentPane().add(norte, java.awt.BorderLayout.NORTH);

        sp.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Nombre", "Correo", "Rol", "Sede", "Estado", "Último acceso"
            }
        ));
        tabla.setName("tblUsuarios"); // NOI18N
        tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        sp.setViewportView(tabla);

        getContentPane().add(sp, java.awt.BorderLayout.CENTER);

        sur.setBackground(new java.awt.Color(255, 255, 255));
        sur.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 10));

        btnNuevo.setBackground(new java.awt.Color(20, 99, 63));
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setText("Nuevo usuario");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });
        sur.add(btnNuevo);

        btnEditar.setForeground(new java.awt.Color(27, 94, 155));
        btnEditar.setText("Editar");
        btnEditar.setOpaque(false);
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });
        sur.add(btnEditar);

        btnEstado.setForeground(new java.awt.Color(183, 121, 31));
        btnEstado.setText("Activar / Desactivar");
        btnEstado.setOpaque(false);
        btnEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEstadoActionPerformed(evt);
            }
        });
        sur.add(btnEstado);

        btnClave.setForeground(new java.awt.Color(27, 94, 155));
        btnClave.setText("Restablecer contraseña");
        btnClave.setOpaque(false);
        btnClave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaveActionPerformed(evt);
            }
        });
        sur.add(btnClave);

        btnCerrar.setForeground(new java.awt.Color(23, 35, 28));
        btnCerrar.setText("Cerrar");
        btnCerrar.setOpaque(false);
        btnCerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarActionPerformed(evt);
            }
        });
        sur.add(btnCerrar);

        getContentPane().add(sur, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void filtroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_filtroActionPerformed
        cargar();
    }//GEN-LAST:event_filtroActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        nuevo();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        editar();
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEstadoActionPerformed
        alternarEstado();
    }//GEN-LAST:event_btnEstadoActionPerformed

    private void btnClaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaveActionPerformed
        restablecerClave();
    }//GEN-LAST:event_btnClaveActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    /**
     * Pide las cuentas en segundo plano y las vuelca en la tabla al llegar. La consulta no puede correr en el hilo
     * de la interfaz: si la base tarda, la ventana se queda congelada sin llegar a dibujarse.
     */
    private void cargar() {
        new SwingWorker<List<Usuario>, Void>() {
            @Override
            protected List<Usuario> doInBackground() throws SQLException {
                return GestionUsuarios.listar(DatosCompartidos.getIdSesion());
            }

            @Override
            protected void done() {
                try {
                    mostrar(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    if (causa instanceof SQLException) {
                        FormularioCuenta.avisarError(GestionUsuariosDialog.this, (SQLException) causa);
                    } else {
                        causa.printStackTrace();
                        com.cdtm.erp.ui.ModernDialog.error(GestionUsuariosDialog.this, "Usuarios",
                                "No se pudo consultar las cuentas. Inténtalo nuevamente.");
                    }
                }
            }
        }.execute();
    }

    /** Vuelca en la tabla las cuentas que pasan el filtro elegido. */
    private void mostrar(List<Usuario> cuentas) {
        visibles.clear();
        List<Object[]> filas = new ArrayList<>();
        int f = filtro.getSelectedIndex();
        for (Usuario u : cuentas) {
            if ((f == 1 && !u.isActivo()) || (f == 2 && u.isActivo())) {
                continue;
            }
            visibles.add(u);
            filas.add(new Object[]{u.getNombre(), u.getUsuario(), u.getRolEtiqueta(), sedes(u),
                u.isActivo() ? "Activo" : "Inactivo",
                u.getUltimoAcceso().isEmpty() ? "Nunca" : u.getUltimoAcceso()});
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnClave;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEstado;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JComboBox<String> filtro;
    private javax.swing.JLabel lblMostrar;
    private javax.swing.JPanel norte;
    private javax.swing.JScrollPane sp;
    private javax.swing.JPanel sur;
    private javax.swing.JTable tabla;
    // End of variables declaration//GEN-END:variables
}
