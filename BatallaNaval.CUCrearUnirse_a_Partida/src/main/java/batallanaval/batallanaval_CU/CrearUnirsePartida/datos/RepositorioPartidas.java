/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.datos;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;

/**
 * Lo que el juego necesita guardar. El controlador solo conoce esta interfaz: puede ser MySQL
 * (RepositorioMySQL) o nada (RepositorioNulo) sin que el juego cambie.
 */
public interface RepositorioPartidas {

    /** true si ya existe una partida guardada con ese codigo. */
    boolean codigoExiste(String codigo);

    /** Guarda una partida recien creada junto con su anfitrion. */
    void guardarPartida(Partida partida);

    /** Guarda al invitado que se unio y marca la partida como PREPARACION. */
    void registrarInvitado(Partida partida);

    /** Guarda la etapa en la que va la partida (EN_CURSO, CANCELADA, etc.). */
    void actualizarEstado(Partida partida);

    /** Guarda el resultado de un juego terminado y marca la partida como TERMINADA. */
    void registrarResultado(Partida partida, boolean porAbandono);
}

