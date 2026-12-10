package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.service.EmailTemplateService;
import com.cdtm.erp.service.PdfDocumentService;
import com.cdtm.erp.service.PdfDocumentService.DatosRecibo;
import com.cdtm.erp.service.PdfDocumentService.FormatoRecibo;
import com.cdtm.erp.service.ServicioCorreo;
import com.cdtm.erp.util.Contactos;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Tema;
import com.cdtm.erp.view.components.BarraAccionesDocumento;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Window;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Puntos de entrada de los botones "Recibo PDF", "Ficha PDF" y "Contrato PDF". Cada uno abre un cuadro pequeño
 * para abrir, imprimir o guardar el PDF y, en el recibo, enviarlo adjunto por correo al apoderado cuando el
 * alumno tiene correo registrado. El PDF se genera con {@link PdfDocumentService}.
 */
public final class AccionesPdf {

    /** Genera el PDF a partir del formato elegido (el formato solo aplica al recibo). */
    private interface Generador {

        byte[] generar(FormatoRecibo formato) throws IOException;
    }

    private AccionesPdf() {
    }

    // ------------------------------------------------------------------ recibos

    /** Recibo de un ingreso de Caja Chica; los egresos no tienen recibo. */
    public static void recibo(Window padre, MovimientoCaja m) {
        if (m == null) {
            aviso(padre, "Selecciona un movimiento de la tabla.");
            return;
        }
        if (!m.isIngreso()) {
            aviso(padre, "El Recibo de Ingreso solo se emite para ingresos. Selecciona un movimiento de tipo Ingreso.");
            return;
        }
        abrirRecibo(padre, PdfDocumentService.reciboDesdeMovimiento(m));
    }

    /** Recibo de una venta de indumentaria del POS. */
    public static void recibo(Window padre, Venta v) {
        abrirRecibo(padre, PdfDocumentService.reciboDesdeVenta(v));
    }

    /** Recibo de una venta del POS con el alumno elegido (correo, celular y disciplina); puede ser nulo. */
    public static void recibo(Window padre, Venta v, Alumno alumno) {
        abrirRecibo(padre, PdfDocumentService.reciboDesdeVenta(v, alumno));
    }

    private static void abrirRecibo(Window padre, DatosRecibo d) {
        if (d.numero.isEmpty()) {
            aviso(padre, "Este movimiento todav\u00eda no tiene N.\u00b0 de recibo porque a\u00fan no se guard\u00f3 en la base. "
                    + "Espera a que se sincronice y vuelve a intentarlo.");
            return;
        }
        String resumen = "N.\u00b0 " + d.numero + "  \u00b7  " + Formato.dinero(d.importe)
                + (d.recibiDe.isEmpty() ? "" : "  \u00b7  " + d.recibiDe);
        Envio e = new Envio();
        e.correo = d.correo;
        e.celular = d.celular;
        e.etiqueta = "recibo";
        e.titulo = "Recibo de Ingreso N.\u00b0 " + d.numero;
        e.asunto = e.titulo + " \u00b7 Madrid Trujillo";
        e.para = "Para: " + (d.recibiDe.isEmpty() ? "apoderado(a)" : d.recibiDe);
        e.mensaje = "Adjuntamos el recibo de su pago en PDF. Gracias por confiar en la Academia Madrid Trujillo.";
        e.importe = Formato.dinero(d.importe);
        e.ficha.put("N.\u00b0 de recibo", d.numero);
        e.ficha.put("Fecha", Formato.fecha(d.fecha));
        e.ficha.put("Importe", e.importe);
        e.ficha.put("Detalle", d.detalle);
        if (!d.alumno.isEmpty()) {
            e.ficha.put("Alumno", d.alumno);
        }
        if (!d.disciplina.isEmpty()) {
            e.ficha.put("Disciplina", d.disciplina);
        }
        e.textoWhatsApp = "*ACADEMIA \"MADRID TRUJILLO\"*\n" + PdfDocumentService.RAZON_SOCIAL + " \u00b7 RUC "
                + PdfDocumentService.RUC + "\n\n*Recibo de Ingreso N.\u00b0 " + d.numero + "*\nFecha: "
                + Formato.fecha(d.fecha) + (d.alumno.isEmpty() ? "" : "\nAlumno: " + d.alumno)
                + (d.disciplina.isEmpty() ? "" : "\nDisciplina: " + d.disciplina) + "\nDetalle: " + d.detalle
                + "\n*Importe: " + e.importe + "*\n\nGracias por confiar en la Academia Madrid Trujillo.";
        new Dialogo(padre, "Recibo de Ingreso N.° " + d.numero, resumen,
                formato -> PdfDocumentService.generarReciboIngresoPdf(d, formato), "Recibo_" + d.numero, true, e)
                .setVisible(true);
    }

    // ------------------------------------------------------------------ boleta de liquidaci\u00f3n

    /** Boleta de Liquidaci\u00f3n mensual de un trabajador o entrenador. */
    public static void boleta(Window padre, com.cdtm.erp.model.Personal p, YearMonth mes, double horas, double tarifa,
            double sueldoFijo, double pagoHoras, double extras, double descuentos, double total) {
        String codigo = PdfDocumentService.codigoBoleta(p, mes);
        String periodo = PdfDocumentService.periodoLargo(mes);
        Envio e = new Envio();
        e.correo = p.getCorreo();
        e.celular = Contactos.celular(p.getTelefono());
        e.etiqueta = "boleta";
        e.titulo = "Boleta de Liquidaci\u00f3n " + periodo;
        e.asunto = "Boleta de Liquidaci\u00f3n " + periodo + " \u00b7 Madrid Trujillo";
        e.para = "Para: " + p.getNombre();
        e.mensaje = "Adjuntamos su boleta de liquidaci\u00f3n mensual en PDF. Gracias por su labor en la Academia Madrid Trujillo.";
        e.importe = Formato.dinero(total);
        e.ficha.put("N.\u00b0 de boleta", codigo);
        e.ficha.put("Periodo", periodo);
        e.ficha.put("Horas dictadas", String.format(Locale.ROOT, "%.2f h", horas));
        e.ficha.put("Total neto", e.importe);
        e.textoWhatsApp = "*ACADEMIA \"MADRID TRUJILLO\"*\n" + PdfDocumentService.RAZON_SOCIAL + " \u00b7 RUC "
                + PdfDocumentService.RUC + "\n\n*Boleta de Liquidaci\u00f3n " + codigo + "*\nPersonal: " + p.getNombre()
                + "\nPeriodo: " + periodo + "\nHoras dictadas: " + String.format(Locale.ROOT, "%.2f h", horas)
                + "\n*Total neto: " + e.importe + "*";
        new Dialogo(padre, "Boleta de Liquidaci\u00f3n " + codigo,
                p.getNombre() + "  \u00b7  " + periodo + "  \u00b7  " + Formato.dinero(total),
                formato -> PdfDocumentService.generarBoletaLiquidacionPdf(p, mes, horas, tarifa, sueldoFijo, pagoHoras,
                        extras, descuentos, total),
                "Boleta_" + codigo, false, e).setVisible(true);
    }

    // ------------------------------------------------------------------ ficha y contrato

    public static void ficha(Window padre, Alumno a) {
        if (a == null) {
            aviso(padre, "Selecciona un alumno.");
            return;
        }
        Envio e = new Envio();
        e.correo = PdfDocumentService.correoApoderado(a);
        e.celular = Contactos.celular(a.getCelular());
        e.etiqueta = "ficha de matr\u00edcula";
        e.titulo = "Ficha de Matr\u00edcula " + a.getId();
        e.asunto = e.titulo + " \u00b7 Madrid Trujillo";
        e.para = "Para: " + (a.getApoderado() == null || a.getApoderado().trim().isEmpty()
                ? "apoderado(a)" : a.getApoderado().trim());
        e.mensaje = "Adjuntamos la ficha de matr\u00edcula de " + a.getNombreCompleto() + " en PDF.";
        e.ficha.put("Alumno", a.getNombreCompleto());
        e.ficha.put("C\u00f3digo", a.getId());
        e.textoWhatsApp = "*ACADEMIA \"MADRID TRUJILLO\"*\n\n*Ficha de Matr\u00edcula " + a.getId() + "*\nAlumno: "
                + a.getNombreCompleto() + "\n\nAdjuntamos la ficha de matr\u00edcula. Gracias por confiar en la "
                + "Academia Madrid Trujillo.";
        new Dialogo(padre, "Ficha de Matr\u00edcula " + a.getId(), a.getId() + "  \u00b7  " + a.getNombreCompleto(),
                formato -> PdfDocumentService.generarFichaMatriculaPdf(a), "Ficha_" + a.getId(), false, e)
                .setVisible(true);
    }

    public static void contrato(Window padre, ContratoAlquiler c) {
        if (c == null) {
            aviso(padre, "Selecciona un contrato de la tabla.");
            return;
        }
        String codigo = com.cdtm.erp.util.GeneradorPdfContrato.codigoDocumento(c);
        Envio e = new Envio();
        for (com.cdtm.erp.model.Sede s : com.cdtm.erp.service.DatosCompartidos.SEDES) {
            if (s.getId() != null && s.getId().equals(c.getSedeId())) {
                e.celular = Contactos.celular(s.getContacto());
                e.correo = Contactos.correoValido(s.getContacto()) ? s.getContacto().trim() : "";
                break;
            }
        }
        e.etiqueta = "contrato";
        e.titulo = "Contrato de Alquiler " + codigo;
        e.asunto = e.titulo + " \u00b7 Madrid Trujillo";
        e.para = "Para: " + (c.getArrendador() == null || c.getArrendador().trim().isEmpty()
                ? "propietario de la sede" : c.getArrendador().trim());
        e.mensaje = "Adjuntamos el contrato de alquiler de la sede en PDF.";
        e.ficha.put("N.\u00b0 de contrato", codigo);
        e.ficha.put("Vigencia", Formato.fecha(c.getFechaInicio()) + " al " + Formato.fecha(c.getFechaFin()));
        e.textoWhatsApp = "*ACADEMIA \"MADRID TRUJILLO\"*\n\n*Contrato de Alquiler " + codigo + "*\nVigencia: "
                + Formato.fecha(c.getFechaInicio()) + " al " + Formato.fecha(c.getFechaFin())
                + "\n\nAdjuntamos el contrato de alquiler en PDF.";
        new Dialogo(padre, "Contrato de Alquiler " + codigo,
                codigo + "  \u00b7  " + Formato.fecha(c.getFechaInicio()) + " al " + Formato.fecha(c.getFechaFin()),
                formato -> PdfDocumentService.generarContratoSedePdf(c), "Contrato_" + codigo, false, e)
                .setVisible(true);
    }

    private static void aviso(java.awt.Component padre, String mensaje) {
        com.cdtm.erp.ui.ModernDialog.message(padre, mensaje, "Documento PDF", JOptionPane.WARNING_MESSAGE);
    }

    // ------------------------------------------------------------------ cuadro de acciones

    /** Datos para enviar un documento por correo (con PDF adjunto) o WhatsApp. */
    private static final class Envio {

        String correo = "";
        String celular = "";
        String etiqueta = "documento";
        String titulo = "";
        String asunto = "";
        String para = "";
        String mensaje = "";
        String importe = "";
        String textoWhatsApp = "";
        final Map<String, String> ficha = new LinkedHashMap<>();
    }

    private static final class Dialogo extends JDialog {

        private final JComboBox<FormatoRecibo> cmbFormato = new JComboBox<>(FormatoRecibo.values());

        Dialogo(Window padre, String titulo, String resumen, Generador generador, String nombreBase,
                boolean conFormato, Envio e) {
            super(padre, titulo, ModalityType.APPLICATION_MODAL);
            getContentPane().setBackground(Tema.FONDO_LIENZO);
            setLayout(new BorderLayout(0, 12));

            JPanel centro = new JPanel(new BorderLayout(0, 10));
            centro.setOpaque(false);
            centro.setBorder(BorderFactory.createEmptyBorder(16, 20, 0, 20));
            JLabel lbl = new JLabel(resumen);
            lbl.setForeground(Tema.TEXTO);
            centro.add(lbl, BorderLayout.NORTH);
            if (conFormato) {
                JPanel fila = new JPanel(new BorderLayout(10, 0));
                fila.setOpaque(false);
                fila.add(new JLabel("Formato de papel:"), BorderLayout.WEST);
                fila.add(cmbFormato, BorderLayout.CENTER);
                centro.add(fila, BorderLayout.CENTER);
            }
            add(centro, BorderLayout.CENTER);

            BarraAccionesDocumento barra = new BarraAccionesDocumento(this, e.etiqueta, nombreBase,
                    () -> generador.generar((FormatoRecibo) cmbFormato.getSelectedItem()))
                    .conSufijo(() -> cmbFormato.getSelectedItem() == FormatoRecibo.TICKET_80MM ? "_ticket" : "")
                    .conEnvio(e.correo, e.celular, e.textoWhatsApp, (destino, pdf, nombreAdjunto) -> {
                        ServicioCorreo srv = ServicioCorreo.desdeConfiguracion();
                        if (!srv.estaConfigurado()) {
                            throw new IllegalStateException("El correo no est\u00e1 configurado. Completa smtp.user y "
                                    + "smtp.pass en config.properties.");
                        }
                        String html = EmailTemplateService.construir(e.titulo, e.para, e.mensaje, e.ficha, e.importe,
                                EmailTemplateService.Tono.INSTITUCIONAL);
                        srv.enviarConAdjunto(destino, e.asunto, html, nombreAdjunto, pdf);
                    })
                    .construir(this::dispose);
            add(barra, BorderLayout.SOUTH);
            pack();
            setSize(Math.max(getWidth() + 20, 760), getHeight());
            setLocationRelativeTo(padre);
        }
    }
}
