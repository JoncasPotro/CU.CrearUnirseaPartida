/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;

/** Red desactivada: las dos partes comparten el mismo programa y no se envia nada. */
public class ServicioRedLocal implements ServicioRed {

    @Override
    public void publicarPartida(Partida partida) {
        // no hay nadie a quien anunciarla
    }

    @Override
    public Mensaje solicitarUnirse(String codigo, Jugador jugador) {
        return new Mensaje(TipoMensaje.RECHAZADA, codigo, null, null, "La red esta desactivada (inicia con --red).");
    }

    @Override
    public void detener() {
    }
}
