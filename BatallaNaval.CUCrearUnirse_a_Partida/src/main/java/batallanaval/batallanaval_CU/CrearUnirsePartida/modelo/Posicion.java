/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

/** Casilla del tablero. Fila y columna empiezan en 0; se muestra como letra + numero (ej. B5). */
public final class Posicion {

    private final int fila;
    private final int columna;

    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Posicion)) {
            return false;
        }
        Posicion p = (Posicion) otro;
        return fila == p.fila && columna == p.columna;
    }

    @Override
    public int hashCode() {
        return 31 * fila + columna;
    }

    @Override
    public String toString() {
        return String.valueOf((char) ('A' + columna)) + (fila + 1);
    }
}