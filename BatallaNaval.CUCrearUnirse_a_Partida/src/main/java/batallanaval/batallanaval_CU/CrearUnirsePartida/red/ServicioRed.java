/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;

/** Lo unico que el controlador conoce de la red. */
public interface ServicioRed {

    /** Hace visible la partida para los demas nodos y empieza a atender solicitudes. */
    void publicarPartida(Partida partida);

    /** Busca la partida en la red y pide unirse. Devuelve ACEPTADA o RECHAZADA (nunca null). */
    Mensaje solicitarUnirse(String codigo, Jugador jugador);

    /** Cierra los sockets abiertos. */
    void detener();
}
