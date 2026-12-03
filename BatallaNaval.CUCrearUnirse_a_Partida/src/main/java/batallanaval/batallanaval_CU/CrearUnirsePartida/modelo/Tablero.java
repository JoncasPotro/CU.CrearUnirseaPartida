/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Tablero cuadrado de un jugador: guarda sus naves y los disparos que ha recibido. */
public class Tablero {

    private final int tamano;
    private final Nave[][] celdas;
    private final boolean[][] disparos;
    private final List<Nave> flota = new ArrayList<>();
    private Nave ultimaNaveHundida;

    public Tablero(int tamano) {
        this.tamano = tamano;
        this.celdas = new Nave[tamano][tamano];
        this.disparos = new boolean[tamano][tamano];
    }

    public int getTamano() {
        return tamano;
    }

    public boolean estaDentro(int fila, int columna) {
        return fila >= 0 && fila < tamano && columna >= 0 && columna < tamano;
    }

    /** Nave que ocupa la casilla, o null si es agua. */
    public Nave naveEn(int fila, int columna) {
        return celdas[fila][columna];
    }

    public boolean fueDisparada(int fila, int columna) {
        return disparos[fila][columna];
    }

    public List<Nave> getFlota() {
        return Collections.unmodifiableList(flota);
    }

    public Nave getUltimaNaveHundida() {
        return ultimaNaveHundida;
    }

    /** Comprueba si una nave cabe: dentro del tablero, sin cruzarse y (opcional) sin tocar otras. */
    public boolean puedeColocar(int longitud, int fila, int columna, boolean horizontal,
                                boolean separadas) {
        for (int i = 0; i < longitud; i++) {
            int f = horizontal ? fila : fila + i;
            int c = horizontal ? columna + i : columna;
            if (!estaDentro(f, c) || celdas[f][c] != null) {
                return false;
            }
            if (separadas && tieneVecina(f, c)) {
                return false;
            }
        }
        return true;
    }

    private boolean tieneVecina(int fila, int columna) {
        for (int df = -1; df <= 1; df++) {
            for (int dc = -1; dc <= 1; dc++) {
                int f = fila + df;
                int c = columna + dc;
                if (estaDentro(f, c) && celdas[f][c] != null) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Coloca una nave. Devuelve la nave, o null si no cabe. */
    public Nave colocar(String nombre, int longitud, int fila, int columna, boolean horizontal) {
        if (!puedeColocar(longitud, fila, columna, horizontal, false)) {
            return null;
        }
        Nave nave = new Nave(nombre, longitud);
        for (int i = 0; i < longitud; i++) {
            int f = horizontal ? fila : fila + i;
            int c = horizontal ? columna + i : columna;
            nave.agregarPosicion(new Posicion(f, c));
            celdas[f][c] = nave;
        }
        flota.add(nave);
        return nave;
    }

    /** Vacia el tablero y coloca toda la flota al azar. */
    public boolean colocarFlotaAleatoria(TipoFlota tipo, boolean separadas, Random azar) {
        for (int intento = 0; intento < 200; intento++) {
            vaciar();
            if (colocarTodas(tipo, separadas, azar)) {
                return true;
            }
        }
        if (separadas) {
            // Si no hubo forma de separarlas, se acepta una colocacion normal.
            return colocarFlotaAleatoria(tipo, false, azar);
        }
        return false;
    }

    private boolean colocarTodas(TipoFlota tipo, boolean separadas, Random azar) {
        for (int i = 0; i < tipo.cantidad(); i++) {
            boolean colocada = false;
            for (int intento = 0; intento < 300 && !colocada; intento++) {
                boolean horizontal = azar.nextBoolean();
                int fila = azar.nextInt(tamano);
                int columna = azar.nextInt(tamano);
                if (puedeColocar(tipo.getLongitud(i), fila, columna, horizontal, separadas)) {
                    colocar(tipo.getNombre(i), tipo.getLongitud(i), fila, columna, horizontal);
                    colocada = true;
                }
            }
            if (!colocada) {
                return false;
            }
        }
        return true;
    }

    public ResultadoDisparo recibirDisparo(Posicion posicion) {
        int f = posicion.getFila();
        int c = posicion.getColumna();
        if (!estaDentro(f, c)) {
            return ResultadoDisparo.INVALIDO;
        }
        if (disparos[f][c]) {
            return ResultadoDisparo.REPETIDO;
        }
        disparos[f][c] = true;
        Nave nave = celdas[f][c];
        if (nave == null) {
            return ResultadoDisparo.AGUA;
        }
        nave.registrarImpacto(posicion);
        if (nave.estaHundida()) {
            ultimaNaveHundida = nave;
            return ResultadoDisparo.HUNDIDO;
        }
        return ResultadoDisparo.TOCADO;
    }

    public int navesRestantes() {
        int restantes = 0;
        for (Nave nave : flota) {
            if (!nave.estaHundida()) {
                restantes++;
            }
        }
        return restantes;
    }

    public boolean todasHundidas() {
        return !flota.isEmpty() && navesRestantes() == 0;
    }

    public void vaciar() {
        for (int f = 0; f < tamano; f++) {
            for (int c = 0; c < tamano; c++) {
                celdas[f][c] = null;
                disparos[f][c] = false;
            }
        }
        flota.clear();
        ultimaNaveHundida = null;
    }
}
