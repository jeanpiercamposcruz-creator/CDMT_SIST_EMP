package com.cdtm.erp.service;

import com.cdtm.erp.util.Seguridad;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

/** Código de recuperación de un solo uso. Solo se conserva su huella, nunca el código. */
final class CodigoTemporal {

    static final Duration VIGENCIA = Duration.ofMinutes(15);
    static final Duration ESPERA_REENVIO = Duration.ofSeconds(60);
    static final int MAX_INTENTOS = 5;

    enum Resultado {
        CORRECTO, INCORRECTO, VENCIDO, AGOTADO
    }

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final String sal = Seguridad.nuevaSal();
    private final String huella;
    private final Instant creado;
    /** Huella de la contraseña vigente al pedir el código: si cambia, el código deja de servir. */
    private final String huellaClaveAnterior;
    private int intentos;

    CodigoTemporal(String codigo, String huellaClaveAnterior, Instant creado) {
        this.huella = Seguridad.derivarClave(codigo, sal);
        this.huellaClaveAnterior = huellaClaveAnterior;
        this.creado = creado;
    }

    static String nuevoCodigo() {
        return String.format("%06d", ALEATORIO.nextInt(1_000_000));
    }

    String getHuellaClaveAnterior() {
        return huellaClaveAnterior;
    }

    int intentosRestantes() {
        return Math.max(0, MAX_INTENTOS - intentos);
    }

    long segundosParaReenviar(Instant ahora) {
        long milisegundos = Duration.between(ahora, creado.plus(ESPERA_REENVIO)).toMillis();
        return milisegundos <= 0 ? 0 : (milisegundos + 999) / 1000;
    }

    /** Comprueba el código; cada fallo consume un intento. */
    Resultado verificar(String codigo, Instant ahora) {
        if (!ahora.isBefore(creado.plus(VIGENCIA))) {
            return Resultado.VENCIDO;
        }
        if (intentosRestantes() == 0) {
            return Resultado.AGOTADO;
        }
        if (Seguridad.verificarClave(codigo, sal, huella)) {
            return Resultado.CORRECTO;
        }
        intentos++;
        return intentosRestantes() == 0 ? Resultado.AGOTADO : Resultado.INCORRECTO;
    }
}
