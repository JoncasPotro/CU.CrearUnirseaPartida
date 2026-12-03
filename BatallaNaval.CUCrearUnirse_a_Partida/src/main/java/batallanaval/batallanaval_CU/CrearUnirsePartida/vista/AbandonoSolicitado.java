/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

/** Se lanza cuando el jugador en turno escribe "abandonar" y lo confirma. */
public class AbandonoSolicitado extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AbandonoSolicitado() {
        super("El jugador abandona la partida");
    }
}

