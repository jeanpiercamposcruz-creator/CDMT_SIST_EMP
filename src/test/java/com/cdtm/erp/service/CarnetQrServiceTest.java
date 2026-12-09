package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;

import com.cdtm.erp.model.Alumno;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.awt.image.BufferedImage;
import org.junit.Test;

public class CarnetQrServiceTest {

    private static Alumno alumno() {
        Alumno a = new Alumno();
        a.setId("260001");
        a.setNombres("Luis");
        a.setApellidos("Vega");
        return a;
    }

    @Test
    public void elQrCodificaCdtmDosPuntosId() {
        assertEquals("CDTM:260001", CarnetQrService.contenidoQr(alumno()));
    }

    @Test
    public void idDesdeLecturaAceptaQrCodigoYTeclasDelLector() {
        assertEquals("260001", CarnetQrService.idDesdeLectura("CDTM:260001"));
        assertEquals("260001", CarnetQrService.idDesdeLectura("cdtm;260001\r\n"));
        assertEquals("260001", CarnetQrService.idDesdeLectura("  260001 "));
        assertEquals("74125896", CarnetQrService.idDesdeLectura("74125896"));
        assertEquals("", CarnetQrService.idDesdeLectura("  "));
        assertEquals("", CarnetQrService.idDesdeLectura(null));
    }

    @Test
    public void elCarnetTraeUnQrLegibleConElIdDelAlumno() throws Exception {
        BufferedImage carnet = CarnetQrService.generarCarnetPng(alumno());
        assertEquals(1011, carnet.getWidth());
        assertEquals(638, carnet.getHeight());
        String leido = new MultiFormatReader().decode(
                new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(carnet)))).getText();
        assertEquals("CDTM:260001", leido);
    }

    @Test
    public void elPdfEsUnaPaginaDeTarjetaCr80() throws Exception {
        byte[] pdf = CarnetQrService.generarCarnetPdf(alumno());
        com.lowagie.text.pdf.PdfReader lector = new com.lowagie.text.pdf.PdfReader(pdf);
        assertEquals(1, lector.getNumberOfPages());
        assertEquals(85.6 / 25.4 * 72, lector.getPageSize(1).getWidth(), 0.5);
        assertEquals(54.0 / 25.4 * 72, lector.getPageSize(1).getHeight(), 0.5);
    }
}
