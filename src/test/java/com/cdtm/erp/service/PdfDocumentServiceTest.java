package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.cdtm.erp.service.PdfDocumentService.DatosRecibo;
import com.cdtm.erp.service.PdfDocumentService.FormatoRecibo;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.Test;

/** Pruebas de lo que no depende de la base: números a letras, correlativo de recibo y generación de PDF. */
public class PdfDocumentServiceTest {

    @Test
    public void montoEnLetras() {
        assertEquals("Ciento cincuenta con 00/100 soles", PdfDocumentService.numeroALetras(150));
        assertEquals("Un con 00/100 soles", PdfDocumentService.numeroALetras(1));
        assertEquals("Cien con 00/100 soles", PdfDocumentService.numeroALetras(100));
        assertEquals("Mil doscientos cincuenta con 50/100 soles", PdfDocumentService.numeroALetras(1250.5));
        assertEquals("Veintiún mil veintiún con 99/100 soles", PdfDocumentService.numeroALetras(21021.99));
        assertEquals("Un millón con 00/100 soles", PdfDocumentService.numeroALetras(1_000_000));
        assertEquals("Cero con 50/100 soles", PdfDocumentService.numeroALetras(0.5));
        assertEquals("Treinta y cinco con 00/100 soles", PdfDocumentService.numeroALetras(35));
    }

    @Test
    public void numeroDeReciboEmpiezaEn005570() {
        assertEquals("005570", PdfDocumentService.numeroRecibo(1));
        assertEquals("005580", PdfDocumentService.numeroRecibo(11));
    }

    @Test
    public void fechaLarga() {
        assertEquals("Trujillo, 09 de diciembre del 2026", PdfDocumentService.fechaLarga(LocalDate.of(2026, 12, 9)));
    }

    @Test
    public void medioDePagoMarcaLaCasillaCorrecta() {
        DatosRecibo d = new DatosRecibo();
        d.aplicarMedio("Yape / Plin");
        assertTrue(d.yape);
        d = new DatosRecibo();
        d.aplicarMedio("Transferencia");
        assertTrue(d.transferencia);
        d = new DatosRecibo();
        d.aplicarMedio("Efectivo");
        assertTrue(d.efectivo);
        d = new DatosRecibo();
        d.aplicarMedio("Tarjeta");
        assertEquals("Tarjeta", d.otroMedio);
    }

    @Test
    public void generaReciboEnAmbosFormatos() throws IOException {
        DatosRecibo d = new DatosRecibo();
        d.numero = PdfDocumentService.numeroRecibo(1);
        d.recibiDe = "Rosa Vega";
        d.importe = 150;
        d.pension = true;
        d.efectivo = true;
        d.detalle = "Pensión de diciembre " + "x".repeat(300);   // detalle largo: no debe romper el diseño
        d.sede = "San Juan";
        d.proximoPago = LocalDate.of(2027, 1, 5);
        for (FormatoRecibo f : FormatoRecibo.values()) {
            byte[] pdf = PdfDocumentService.generarReciboIngresoPdf(d, f);
            assertTrue(f + ": tamaño", pdf.length > 1500);
            assertEquals(f + ": cabecera", "%PDF", new String(pdf, 0, 4, StandardCharsets.ISO_8859_1));
        }
        d.anulado = true;
        assertTrue(PdfDocumentService.generarReciboIngresoPdf(d, FormatoRecibo.TICKET_80MM).length > 1500);
    }
}
