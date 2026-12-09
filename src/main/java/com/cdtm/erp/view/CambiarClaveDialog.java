package com.cdtm.erp.view;

import com.cdtm.erp.service.Autenticacion;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.CampoClave;
import java.awt.Component;
import javax.swing.JOptionPane;

/** Cambio de la propia contraseña: actual, nueva y confirmación. */
final class CambiarClaveDialog {

    private CambiarClaveDialog() {
    }

    static void mostrar(Component padre) {
        CampoClave actual = new CampoClave();
        CampoClave nueva = new CampoClave();
        CampoClave confirmacion = new CampoClave();
        boolean cambiada = new FormularioCuenta()
                .campo("Contraseña actual", actual)
                .campo("Nueva contraseña", nueva)
                .campo("Confirmar nueva contraseña", confirmacion)
                .mostrar(padre, "Cambiar mi contraseña", () -> Autenticacion.cambiarClave(
                        DatosCompartidos.getIdSesion(), new String(actual.getPassword()),
                        new String(nueva.getPassword()), new String(confirmacion.getPassword())));
        if (cambiada) {
            com.cdtm.erp.ui.ModernDialog.message(padre, "Tu contraseña se actualizó.", "Cambiar contraseña",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
