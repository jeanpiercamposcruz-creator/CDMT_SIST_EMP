package com.cdtm.erp.dao;

import java.sql.SQLException;

/** Una operación sobre cuentas que las reglas no permiten; el mensaje se muestra tal cual. */
public class ReglaUsuarioException extends SQLException {

    public ReglaUsuarioException(String mensaje) {
        super(mensaje);
    }
}
