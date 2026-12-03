/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ColorFlota;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ReglasPartida;

/**
 * Pantalla "CREAR PARTIDA": nombre, color, codigo y los botones CREAR PARTIDA y REGRESAR.
 * En cualquier campo se puede escribir "regresar" para volver al menu.
 */
public class VistaCrearPartida {

    public void mostrarTitulo() {
        System.out.println();
        System.out.println("=====================================");
        System.out.println("            CREAR PARTIDA");
        System.out.println("=====================================");
        System.out.println("  (escribe 'regresar' en cualquier momento para volver al menu)");
        System.out.println();
    }

    public String pedirNombre(String porDefecto) {
        return Consola.leerNombre(porDefecto);
    }

    public ColorFlota pedirColor() {
        return VistaColor.pedir(null);
    }

    /** Muestra el codigo que tendra la partida, listo para compartirlo con el rival. */
    public void mostrarCodigo(String codigo) {
        System.out.println();
        System.out.println("CODIGO: " + Consola.color(codigo, "92"));
    }

    /** Boton CREAR PARTIDA (Enter) o REGRESAR (escribir "regresar"). */
    public void confirmarCreacion() {
        while (true) {
            String texto = Consola.leerLinea("Pulsa Enter para CREAR PARTIDA o escribe 'regresar': ");
            Consola.revisarRegreso(texto);
            if (texto.isEmpty()) {
                return;
            }
            System.out.println("  [!] Pulsa Enter o escribe regresar.");
        }
    }

    public void mostrarEspera(Partida partida) {
        ReglasPartida reglas = partida.getReglas();
        System.out.println();
        System.out.println("*** Partida creada ***");
        System.out.println("  Anfitrion: " + partida.getAnfitrion().getNombre() + " ("
                + partida.getAnfitrion().getColor().getNombre() + ")");
        System.out.println("  Codigo de la partida: " + partida.getCodigo());
        System.out.println("  Tablero: " + reglas.getTamanoTablero() + "x" + reglas.getTamanoTablero()
                + "   Flota: " + reglas.getTipoFlota().name().toLowerCase()
                + "   Tiempo por turno: " + reglas.descripcionTiempo());
        System.out.println("  Esperando rival. El otro jugador debe elegir 'Unirse a partida'");
        System.out.println("  en el menu e ingresar este codigo.");
    }

    public void mostrarCancelada(String codigo) {
        System.out.println("  La partida " + codigo + " fue cancelada.");
    }
}
