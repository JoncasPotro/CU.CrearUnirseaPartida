/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ColorFlota;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ReglasPartida;

/**
 * Pantalla "UNIRSE A PARTIDA": nombre, color, codigo que compartio el anfitrion y los botones
 * UNIRSE y REGRESAR. En cualquier campo se puede escribir "regresar" para volver al menu.
 */
public class VistaUnirsePartida {

    public void mostrarTitulo() {
        System.out.println();
        System.out.println("=====================================");
        System.out.println("          UNIRSE A PARTIDA");
        System.out.println("=====================================");
        System.out.println("  (escribe 'regresar' en cualquier momento para volver al menu)");
        System.out.println();
    }

    public String pedirNombre(String porDefecto) {
        return Consola.leerNombre(porDefecto);
    }

    /** Pide el color. "ocupado" es el color del anfitrion si ya se conoce, o null. */
    public ColorFlota pedirColor(ColorFlota ocupado) {
        return VistaColor.pedir(ocupado);
    }

    /** Pide el codigo (en mayusculas). Nunca devuelve vacio. */
    public String pedirCodigo() {
        System.out.println();
        while (true) {
            String texto = Consola.leerLinea("INGRESA EL CODIGO: ");
            Consola.revisarRegreso(texto);
            if (!texto.isEmpty()) {
                return texto.toUpperCase();
            }
            mostrarError("Escribe el codigo que te compartio el anfitrion.");
        }
    }

    /** Boton UNIRSE (Enter) o REGRESAR (escribir "regresar"). */
    public void confirmarUnirse() {
        while (true) {
            String texto = Consola.leerLinea("Pulsa Enter para UNIRSE o escribe 'regresar': ");
            Consola.revisarRegreso(texto);
            if (texto.isEmpty()) {
                return;
            }
            mostrarError("Pulsa Enter o escribe regresar.");
        }
    }

    public void mostrarError(String mensaje) {
        System.out.println("  [!] " + mensaje);
    }

    public void mostrarUnido(Partida partida) {
        ReglasPartida r = partida.getReglas();
        System.out.println();
        System.out.println("*** Te uniste a la partida " + partida.getCodigo() + " contra "
                + partida.getAnfitrion().getNombre() + " ***");
        System.out.println("  Tablero: " + r.getTamanoTablero() + "x" + r.getTamanoTablero()
                + "   Flota: " + r.getTipoFlota().name().toLowerCase()
                + "   Tiempo por turno: " + r.descripcionTiempo());
    }
}

