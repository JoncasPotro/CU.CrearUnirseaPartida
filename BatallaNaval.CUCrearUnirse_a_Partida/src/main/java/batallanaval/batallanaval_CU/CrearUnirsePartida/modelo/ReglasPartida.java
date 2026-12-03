/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

/**
 * Reglas de la partida. La pantalla "Crear partida" no pide reglas, asi que se usan las
 * reglas por defecto; el constructor sigue permitiendo reglas propias.
 */
public class ReglasPartida {

    public static final int TAMANO_MINIMO = 6;
    public static final int TAMANO_MAXIMO = 12;

    /** Flota clasica, tablero de 10x10 y sin limite de tiempo por turno. */
    public static ReglasPartida porDefecto() {
        return new ReglasPartida(10, 0, TipoFlota.CLASICA);
    }

    private final int tamanoTablero;
    private final int tiempoPorTurno; // en segundos; 0 = sin limite
    private final TipoFlota tipoFlota;

    public ReglasPartida(int tamanoTablero, int tiempoPorTurno, TipoFlota tipoFlota) {
        if (tamanoTablero < TAMANO_MINIMO || tamanoTablero > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("El tablero debe medir entre " + TAMANO_MINIMO
                    + " y " + TAMANO_MAXIMO + ".");
        }
        if (tipoFlota == null) {
            throw new IllegalArgumentException("Falta el tipo de flota.");
        }
        if (tamanoTablero < tipoFlota.getTamanoMinimo()) {
            throw new IllegalArgumentException("Esa flota necesita un tablero de al menos "
                    + tipoFlota.getTamanoMinimo() + ".");
        }
        if (tiempoPorTurno < 0) {
            throw new IllegalArgumentException("El tiempo por turno no puede ser negativo.");
        }
        this.tamanoTablero = tamanoTablero;
        this.tiempoPorTurno = tiempoPorTurno;
        this.tipoFlota = tipoFlota;
    }

    public int getTamanoTablero() {
        return tamanoTablero;
    }

    public int getTiempoPorTurno() {
        return tiempoPorTurno;
    }

    public TipoFlota getTipoFlota() {
        return tipoFlota;
    }

    public String descripcionTiempo() {
        return tiempoPorTurno == 0 ? "sin limite" : tiempoPorTurno + " s";
    }
}

