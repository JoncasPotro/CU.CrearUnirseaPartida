/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Posicion;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.PreEstrategia;

/** Pantallas para personalizar la flota y colocar las naves. */
public class VistaFlota {

    public void mostrarEncabezado(Jugador jugador) {
        System.out.println();
        System.out.println("=== Preparacion de la flota de " + jugador.getNombre() + " ===");
    }

    /** Pregunta la pre-estrategia de colocacion. Enter conserva la actual. */
    public PreEstrategia pedirPreEstrategia(PreEstrategia actual) {
        PreEstrategia[] opciones = PreEstrategia.values();
        System.out.println();
        System.out.println("--- Personalizar flota: pre-estrategia de colocacion ---");
        for (int i = 0; i < opciones.length; i++) {
            System.out.println("  " + (i + 1) + ". " + opciones[i].getDescripcion());
        }
        int predeterminado = actual.ordinal() + 1;
        int eleccion = Consola.leerEnteroPorDefecto("Estrategia [" + predeterminado + "]: ",
                1, opciones.length, predeterminado);
        return opciones[eleccion - 1];
    }

    public void mostrarTablero(Jugador jugador) {
        System.out.println();
        VistaTablero.mostrarUno("Flota de " + jugador.getNombre() + " (" + jugador.getColor().getNombre() + ")",
                VistaTablero.lineasPropias(jugador));
        System.out.println(VistaTablero.leyenda());
        System.out.println();
    }

    /**
     * Pide la casilla inicial de una nave. Devuelve null si el jugador pide colocar toda la
     * flota al azar ("auto"). Lanza AbandonoSolicitado si el jugador abandona.
     */
    public Posicion pedirPosicion(String nombreNave, int longitud, int tamano) {
        while (true) {
            String texto = Consola.leerLinea("Casilla inicial del " + nombreNave + " (" + longitud
                    + " casillas), ej. B3  ['auto' = toda la flota al azar]: ");
            if (Consola.revisarAbandono(texto)) {
                continue;
            }
            if (texto.equalsIgnoreCase("auto")) {
                return null;
            }
            Posicion posicion = Consola.parsearPosicion(texto, tamano);
            if (posicion != null) {
                return posicion;
            }
            mostrarError("Casilla invalida. Usa una letra (A-" + (char) ('A' + tamano - 1)
                    + ") y un numero (1-" + tamano + ").");
        }
    }

    /** true = horizontal (hacia la derecha), false = vertical (hacia abajo). */
    public boolean pedirOrientacion() {
        while (true) {
            String texto = Consola.leerLinea("Orientacion: H = horizontal (derecha), V = vertical (abajo): ");
            if (Consola.revisarAbandono(texto)) {
                continue;
            }
            if (texto.equalsIgnoreCase("h")) {
                return true;
            }
            if (texto.equalsIgnoreCase("v")) {
                return false;
            }
            mostrarError("Escribe H o V.");
        }
    }

    /** Muestra la flota terminada. Devuelve true si el jugador la acepta, false si quiere recolocarla. */
    public boolean confirmarFlota(Jugador jugador) {
        mostrarTablero(jugador);
        while (true) {
            String texto = Consola.leerLinea("Pulsa Enter para confirmar tu flota o escribe 'r' para recolocarla: ");
            if (Consola.revisarAbandono(texto)) {
                continue;
            }
            if (texto.isEmpty()) {
                return true;
            }
            if (texto.equalsIgnoreCase("r")) {
                return false;
            }
            mostrarError("Pulsa Enter o escribe r.");
        }
    }

    public void mostrarError(String mensaje) {
        System.out.println("  [!] " + mensaje);
    }
}
