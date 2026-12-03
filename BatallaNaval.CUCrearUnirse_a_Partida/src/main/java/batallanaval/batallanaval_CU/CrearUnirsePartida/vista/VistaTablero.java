/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Nave;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Tablero;
import java.util.ArrayList;
import java.util.List;

/** Dibuja tableros en texto. Solo la clase Consola y las vistas la usan. */
final class VistaTablero {

    private static final String ROJO = "91";
    private static final String SEPARACION = "     ";

    private VistaTablero() {
    }

    static String leyenda() {
        return "  N nave   X tocado   # hundida   o agua   . sin disparar";
    }

    private static String encabezado(int tamano) {
        StringBuilder sb = new StringBuilder("  ");
        for (int c = 0; c < tamano; c++) {
            sb.append(' ').append((char) ('A' + c));
        }
        return sb.toString();
    }

    /** Lineas del tablero de un jugador viendo sus propias naves. */
    static List<String> lineasPropias(Jugador jugador) {
        Tablero t = jugador.getTablero();
        List<String> lineas = new ArrayList<>();
        lineas.add(encabezado(t.getTamano()));
        for (int f = 0; f < t.getTamano(); f++) {
            StringBuilder sb = new StringBuilder(String.format("%2d", f + 1));
            for (int c = 0; c < t.getTamano(); c++) {
                Nave nave = t.naveEn(f, c);
                boolean disparada = t.fueDisparada(f, c);
                String simbolo;
                if (nave != null && disparada) {
                    simbolo = Consola.color(nave.estaHundida() ? "#" : "X", ROJO);
                } else if (nave != null) {
                    simbolo = Consola.color("N", jugador.getColor().getCodigoAnsi());
                } else if (disparada) {
                    simbolo = "o";
                } else {
                    simbolo = ".";
                }
                sb.append(' ').append(simbolo);
            }
            lineas.add(sb.toString());
        }
        return lineas;
    }

    /** Lineas del tablero enemigo: solo se ven los disparos ya hechos. */
    static List<String> lineasEnemigas(Tablero t) {
        List<String> lineas = new ArrayList<>();
        lineas.add(encabezado(t.getTamano()));
        for (int f = 0; f < t.getTamano(); f++) {
            StringBuilder sb = new StringBuilder(String.format("%2d", f + 1));
            for (int c = 0; c < t.getTamano(); c++) {
                String simbolo = ".";
                if (t.fueDisparada(f, c)) {
                    Nave nave = t.naveEn(f, c);
                    if (nave == null) {
                        simbolo = "o";
                    } else {
                        simbolo = Consola.color(nave.estaHundida() ? "#" : "X", ROJO);
                    }
                }
                sb.append(' ').append(simbolo);
            }
            lineas.add(sb.toString());
        }
        return lineas;
    }

    static void mostrarUno(String titulo, List<String> lineas) {
        System.out.println("  " + titulo);
        for (String linea : lineas) {
            System.out.println("  " + linea);
        }
    }

    /** Muestra dos tableros del mismo tamano, uno al lado del otro. */
    static void mostrarLadoALado(String tituloIzq, List<String> izq,
                                 String tituloDer, List<String> der, int tamano) {
        int anchoTablero = 2 + 2 * tamano;
        int ancho = Math.max(anchoTablero, Math.max(tituloIzq.length(), tituloDer.length()));
        System.out.println("  " + String.format("%-" + ancho + "s", tituloIzq) + SEPARACION + tituloDer);
        String relleno = espacios(ancho - anchoTablero);
        for (int i = 0; i < izq.size(); i++) {
            System.out.println("  " + izq.get(i) + relleno + SEPARACION + der.get(i));
        }
    }

    private static String espacios(int cantidad) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantidad; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }
}

