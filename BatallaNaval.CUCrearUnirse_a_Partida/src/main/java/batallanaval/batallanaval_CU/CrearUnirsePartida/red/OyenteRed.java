/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

/** Lo que el nodo anfitrion debe hacer cuando otro nodo le pide unirse a una partida. */
public interface OyenteRed {

    /**
     * Atiende una SOLICITUD_UNIRSE y devuelve la respuesta (ACEPTADA o RECHAZADA).
     * Se llama desde un hilo de red, no desde el hilo de la consola.
     */
    Mensaje alRecibirSolicitud(Mensaje solicitud);
}