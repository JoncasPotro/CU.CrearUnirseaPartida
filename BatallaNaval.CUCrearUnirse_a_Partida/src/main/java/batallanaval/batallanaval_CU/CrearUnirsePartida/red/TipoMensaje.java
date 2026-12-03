/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

/** Tipos de mensaje entre dos nodos. BUSCAR y ANUNCIO viajan por UDP; el resto, por TCP. */
public enum TipoMensaje {
    BUSCAR,
    ANUNCIO,
    SOLICITUD_UNIRSE,
    ACEPTADA,
    RECHAZADA
}
