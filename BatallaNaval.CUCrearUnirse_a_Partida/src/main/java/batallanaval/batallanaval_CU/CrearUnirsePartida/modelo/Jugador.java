/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

/** Un jugador con su flota personalizada y su tablero. */
public class Jugador {

    private final String nombre;
    private ColorFlota color = ColorFlota.AZUL;
    private PreEstrategia preEstrategia = PreEstrategia.MANUAL;
    private Tablero tablero;

    public Jugador(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public ColorFlota getColor() {
        return color;
    }

    public void setColor(ColorFlota color) {
        this.color = color;
    }

    public PreEstrategia getPreEstrategia() {
        return preEstrategia;
    }

    public void setPreEstrategia(PreEstrategia preEstrategia) {
        this.preEstrategia = preEstrategia;
    }

    public Tablero getTablero() {
        return tablero;
    }

    /** Crea un tablero nuevo y vacio del tamano indicado. */
    public void prepararTablero(int tamano) {
        this.tablero = new Tablero(tamano);
    }
}
