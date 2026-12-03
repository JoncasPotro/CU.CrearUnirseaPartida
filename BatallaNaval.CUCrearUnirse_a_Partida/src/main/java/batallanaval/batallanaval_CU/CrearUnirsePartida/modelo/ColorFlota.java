/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

/** Colores que el jugador puede elegir para su flota (codigos ANSI brillantes). */
public enum ColorFlota {
    AZUL("Azul", "94"),
    ROJO("Rojo", "91"),
    VERDE("Verde", "92"),
    MORADO("Morado", "95");

    private final String nombre;
    private final String codigoAnsi;

    ColorFlota(String nombre, String codigoAnsi) {
        this.nombre = nombre;
        this.codigoAnsi = codigoAnsi;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigoAnsi() {
        return codigoAnsi;
    }
}
