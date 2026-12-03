/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ColorFlota;

/** Selector de color de la flota, compartido por "Crear partida" y "Unirse a partida". */
final class VistaColor {

    private VistaColor() {
    }

    /**
     * Muestra los colores y pide uno (Enter = el primero). Si "ocupado" no es null, ese color
     * ya lo eligio el rival y no se puede repetir. Escribir "regresar" vuelve al menu.
     */
    static ColorFlota pedir(ColorFlota ocupado) {
        ColorFlota[] colores = ColorFlota.values();
        System.out.println();
        System.out.println("ELIGE TU COLOR:");
        for (int i = 0; i < colores.length; i++) {
            String etiqueta = "  " + (i + 1) + ". "
                    + Consola.color(colores[i].getNombre(), colores[i].getCodigoAnsi());
            if (colores[i] == ocupado) {
                etiqueta += "  (ya lo eligio tu rival)";
            }
            System.out.println(etiqueta);
        }
        while (true) {
            String texto = Consola.leerLinea("Color [1]: ");
            Consola.revisarRegreso(texto);
            int eleccion = 1;
            if (!texto.isEmpty()) {
                try {
                    eleccion = Integer.parseInt(texto);
                } catch (NumberFormatException e) {
                    eleccion = 0;
                }
            }
            if (eleccion < 1 || eleccion > colores.length) {
                System.out.println("  [!] Escribe un numero del 1 al " + colores.length + ".");
            } else if (colores[eleccion - 1] == ocupado) {
                System.out.println("  [!] Ese color ya lo eligio tu rival. Elige otro.");
            } else {
                return colores[eleccion - 1];
            }
        }
    }
}
