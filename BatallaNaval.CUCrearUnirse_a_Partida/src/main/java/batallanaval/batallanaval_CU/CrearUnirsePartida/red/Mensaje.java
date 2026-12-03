/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ColorFlota;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ReglasPartida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.TipoFlota;

/**
 * Mensaje entre nodos. Se envia como una linea de texto: TIPO|codigo|nombre|COLOR|detalle.
 * En detalle van las reglas ("tamano;tiempo;FLOTA"), la direccion del anfitrion o el motivo
 * de un rechazo, segun el tipo.
 */
public class Mensaje {

    private final TipoMensaje tipo;
    private final String codigo;
    private final String nombre;
    private final ColorFlota color;
    private final String detalle;

    public Mensaje(TipoMensaje tipo, String codigo, String nombre, ColorFlota color, String detalle) {
        this.tipo = tipo;
        this.codigo = limpiar(codigo);
        this.nombre = limpiar(nombre);
        this.color = color;
        this.detalle = limpiar(detalle);
    }

    public TipoMensaje getTipo() {
        return tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public ColorFlota getColor() {
        return color;
    }

    public String getDetalle() {
        return detalle;
    }

    /** Linea lista para enviar por red. */
    public String aLinea() {
        return tipo.name() + "|" + codigo + "|" + nombre + "|" + (color == null ? "" : color.name()) + "|" + detalle;
    }

    /** Lee una linea recibida. @throws IllegalArgumentException si no tiene el formato esperado */
    public static Mensaje desdeLinea(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException("Mensaje vacio.");
        }
        String[] partes = linea.split("\\|", 5);
        if (partes.length < 4) {
            throw new IllegalArgumentException("Mensaje mal formado.");
        }
        TipoMensaje tipo = TipoMensaje.valueOf(partes[0]);
        ColorFlota color = partes[3].isEmpty() ? null : ColorFlota.valueOf(partes[3]);
        return new Mensaje(tipo, partes[1], partes[2], color, partes.length > 4 ? partes[4] : "");
    }

    public static String codificarReglas(ReglasPartida reglas) {
        return reglas.getTamanoTablero() + ";" + reglas.getTiempoPorTurno() + ";" + reglas.getTipoFlota().name();
    }

    public static ReglasPartida decodificarReglas(String texto) {
        String[] p = texto.split(";");
        return new ReglasPartida(Integer.parseInt(p[0]), Integer.parseInt(p[1]), TipoFlota.valueOf(p[2]));
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.replace('|', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}