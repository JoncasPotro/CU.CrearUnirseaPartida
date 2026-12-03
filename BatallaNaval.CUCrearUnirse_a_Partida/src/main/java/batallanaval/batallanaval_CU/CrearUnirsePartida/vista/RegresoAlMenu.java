/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

/** Se lanza cuando el jugador pulsa "REGRESAR" (escribe "regresar") en una pantalla del menu. */
public class RegresoAlMenu extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegresoAlMenu() {
        super("El jugador regresa al menu principal");
    }
}
