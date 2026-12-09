package com.cdtm.erp.service;

import com.cdtm.erp.dao.LoginEstadoDAO;
import com.cdtm.erp.model.LoginEstado;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;

/**
 * Reglas del bloqueo de inicio de sesión.
 *
 * <p>Cada bloqueo se aplica al acumular 5 intentos fallidos y la espera crece:
 * 20 segundos (nivel 1), 60 segundos (nivel 2) y 5 minutos (nivel 3 en adelante).
 * El estado se guarda en SQLite para que cerrar la aplicación no reinicie la espera;
 * un inicio de sesión correcto vuelve a dejar el contador en cero.</p>
 */
public final class ControlAcceso {

    /** Intentos fallidos necesarios para aplicar (o subir de nivel) un bloqueo. */
    public static final int INTENTOS_POR_NIVEL = 5;
    public static final int NIVEL_MAXIMO = 3;

    private static final int[] DURACIONES = {0, 20, 60, 300};
    private static final LoginEstadoDAO DAO = new LoginEstadoDAO();

    private ControlAcceso() {
    }

    /** Duración en segundos que corresponde a un nivel de bloqueo. */
    public static int duracionSegundos(int nivel) {
        int indice = Math.max(0, Math.min(nivel, DURACIONES.length - 1));
        return DURACIONES[indice];
    }

    /** Nivel que corresponde a una cantidad acumulada de intentos fallidos. */
    public static int nivelParaIntentos(int intentos) {
        if (intentos < INTENTOS_POR_NIVEL) {
            return 0;
        }
        return Math.min(intentos / INTENTOS_POR_NIVEL, NIVEL_MAXIMO);
    }

    /**
     * Segundos que faltan para habilitar el botón, calculados desde la hora de desbloqueo.
     * Devuelve 0 cuando no hay bloqueo o cuando ya venció.
     */
    public static int segundosRestantes(LoginEstado estado, Instant ahora) {
        if (estado == null || estado.getBloqueadoHasta() == null) {
            return 0;
        }
        long milisegundos = Duration.between(ahora, estado.getBloqueadoHasta()).toMillis();
        if (milisegundos <= 0) {
            return 0;
        }
        return (int) Math.ceil(milisegundos / 1000.0);
    }

    /** Segundos restantes según el estado guardado en la base. */
    public static int segundosRestantes(Instant ahora) throws SQLException {
        return segundosRestantes(DAO.cargar(), ahora);
    }

    /** Indica si en este momento el login está bloqueado. */
    public static boolean estaBloqueado(Instant ahora) throws SQLException {
        return segundosRestantes(ahora) > 0;
    }

    /**
     * Registra un intento fallido y aplica el bloqueo cuando se alcanza un múltiplo de
     * {@link #INTENTOS_POR_NIVEL}. Devuelve el resultado para que la vista muestre la espera.
     */
    public static Resultado registrarFallo(String usuario, Instant ahora) throws SQLException {
        LoginEstado estado = DAO.cargar();
        estado.setIntentos(estado.getIntentos() + 1);
        estado.setActualizadoEn(ahora);

        boolean bloqueado = false;
        if (estado.getIntentos() % INTENTOS_POR_NIVEL == 0) {
            int nivel = nivelParaIntentos(estado.getIntentos());
            estado.setNivel(nivel);
            estado.setBloqueadoHasta(ahora.plusSeconds(duracionSegundos(nivel)));
            bloqueado = true;
        }
        DAO.guardar(estado);

        return new Resultado(bloqueado, estado.getNivel(), estado.getIntentos(),
                segundosRestantes(estado, ahora));
    }

    /** Deja el contador en cero después de un inicio de sesión correcto. */
    public static void registrarExito() throws SQLException {
        DAO.guardar(new LoginEstado(0, 0, null, Instant.now()));
    }

    /** Quita la marca de bloqueo cuando la espera ya terminó, conservando los intentos. */
    public static void limpiarBloqueoVencido(Instant ahora) throws SQLException {
        LoginEstado estado = DAO.cargar();
        if (estado.getBloqueadoHasta() != null && !estado.getBloqueadoHasta().isAfter(ahora)) {
            estado.setBloqueadoHasta(null);
            estado.setActualizadoEn(ahora);
            DAO.guardar(estado);
        }
    }

    /** Formato de espera legible: 20 s → {@code 0:20}, 60 s → {@code 1:00}, 300 s → {@code 5:00}. */
    public static String formatearTiempo(int segundos) {
        int total = Math.max(0, segundos);
        return String.format("%d:%02d", total / 60, total % 60);
    }

    /** Resultado de un intento fallido. */
    public static final class Resultado {

        private final boolean bloqueado;
        private final int nivel;
        private final int intentos;
        private final int segundosRestantes;

        public Resultado(boolean bloqueado, int nivel, int intentos, int segundosRestantes) {
            this.bloqueado = bloqueado;
            this.nivel = nivel;
            this.intentos = intentos;
            this.segundosRestantes = segundosRestantes;
        }

        public boolean isBloqueado() {
            return bloqueado;
        }

        public int getNivel() {
            return nivel;
        }

        public int getIntentos() {
            return intentos;
        }

        public int getSegundosRestantes() {
            return segundosRestantes;
        }
    }
}
