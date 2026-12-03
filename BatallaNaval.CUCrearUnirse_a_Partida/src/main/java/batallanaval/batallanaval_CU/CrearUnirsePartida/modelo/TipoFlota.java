/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

/** Conjunto de naves con el que se juega una partida. */
public enum TipoFlota {
    CLASICA("Clasica (5 naves de 5-4-3-3-2 casillas)",
            new String[] {"Portaaviones", "Acorazado", "Crucero", "Submarino", "Destructor"},
            new int[] {5, 4, 3, 3, 2},
            8),
    REDUCIDA("Reducida (3 naves de 3-3-2 casillas)",
            new String[] {"Crucero", "Submarino", "Destructor"},
            new int[] {3, 3, 2},
            6);

    private final String descripcion;
    private final String[] nombres;
    private final int[] longitudes;
    private final int tamanoMinimo;

    TipoFlota(String descripcion, String[] nombres, int[] longitudes, int tamanoMinimo) {
        this.descripcion = descripcion;
        this.nombres = nombres;
        this.longitudes = longitudes;
        this.tamanoMinimo = tamanoMinimo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int cantidad() {
        return nombres.length;
    }

    public String getNombre(int indice) {
        return nombres[indice];
    }

    public int getLongitud(int indice) {
        return longitudes[indice];
    }

    /** Tamano de tablero minimo para que la flota quepa con comodidad. */
    public int getTamanoMinimo() {
        return tamanoMinimo;
    }
}
