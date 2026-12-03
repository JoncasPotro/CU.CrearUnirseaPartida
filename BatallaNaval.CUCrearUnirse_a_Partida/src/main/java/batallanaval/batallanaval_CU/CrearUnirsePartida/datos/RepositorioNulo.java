/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.datos;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;

/** No guarda nada. Se usa cuando no hay base de datos o se ejecuta con --sin-bd. */
public class RepositorioNulo implements RepositorioPartidas {

    @Override
    public boolean codigoExiste(String codigo) {
        return false;
    }

    @Override
    public void guardarPartida(Partida partida) {
        // nada que guardar
    }

    @Override
    public void registrarInvitado(Partida partida) {
        // nada que guardar
    }

    @Override
    public void actualizarEstado(Partida partida) {
        // nada que guardar
    }

    @Override
    public void registrarResultado(Partida partida, boolean porAbandono) {
        // nada que guardar
    }

    public void guardarPartida(Object partida) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void registrarInvitado(Object partida) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void actualizarEstado(Object partida) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void registrarResultado(Object partida, boolean porAbandono) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}

