/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;
import java.util.List;

/** Menu principal. */
public class VistaMenu {

    public void mostrarBienvenida() {
        System.out.println();
        System.out.println("=====================================");
        System.out.println("           BATALLA NAVAL");
        System.out.println("=====================================");
        System.out.println("  Los dos jugadores comparten esta consola: cada quien juega");
        System.out.println("  en su turno y la pantalla se limpia entre turnos.");
    }

    /** Muestra las opciones y devuelve la elegida (1 a 4). */
    public int pedirOpcion(int partidasEnEspera) {
        System.out.println();
        System.out.println("--- Menu principal ---");
        System.out.println("  Partidas esperando rival: " + partidasEnEspera);
        System.out.println("  1. Crear partida");
        System.out.println("  2. Unirse a partida");
        System.out.println("  3. Cancelar una partida en espera");
        System.out.println("  4. Salir");
        return Consola.leerEntero("Elige una opcion: ", 1, 4);
    }

    /** Lista las partidas que esperan rival (para cancelar una). */
    public void mostrarPartidasEnEspera(List<Partida> partidas) {
        System.out.println();
        System.out.println("--- Partidas en espera ---");
        System.out.println("  Codigo  Anfitrion");
        for (Partida p : partidas) {
            System.out.println(String.format("  %-6s  %s (%s)", p.getCodigo(),
                    p.getAnfitrion().getNombre(), p.getAnfitrion().getColor().getNombre()));
        }
    }

    /** Devuelve el codigo a cancelar en mayusculas, o "" si el jugador quiere volver al menu. */
    public String pedirCodigoCancelar() {
        return Consola.leerLinea("Codigo de la partida a cancelar (Enter para volver): ").toUpperCase();
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println("  " + mensaje);
    }

    public void mostrarDespedida() {
        System.out.println();
        System.out.println("Gracias por jugar. Hasta la proxima!");
    }
}
