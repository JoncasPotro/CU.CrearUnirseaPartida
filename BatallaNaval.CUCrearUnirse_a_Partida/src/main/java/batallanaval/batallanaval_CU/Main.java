/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU;

import batallanaval.batallanaval_CU.CrearUnirsePartida.controlador.ControladorPartida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.datos.Repositorios;
import batallanaval.batallanaval_CU.CrearUnirsePartida.red.ServicioRedP2P;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.Consola;

public class Main {

    public static void main(String[] args) {
        // Por defecto hay color solo en una terminal real; los IDE suelen mostrar los codigos ANSI.
        boolean color = System.console() != null;
        boolean baseDeDatos = true;
        boolean red = false;
        for (String argumento : args) {
            if ("--sin-color".equals(argumento)) {
                color = false;
            } else if ("--color".equals(argumento)) {
                color = true;
            } else if ("--sin-bd".equals(argumento)) {
                baseDeDatos = false;
            } else if ("--red".equals(argumento)) {
                red = true;
            }
        }
        Consola.setColor(color);
        System.out.println();
        if (red) {
            ServicioRedP2P p2p = new ServicioRedP2P();
            ControladorPartida controlador = new ControladorPartida(Repositorios.crear(baseDeDatos), p2p);
            p2p.setOyente(controlador);
            System.out.println("Red peer-to-peer activa: las partidas se anuncian por UDP multidifusion.");
            controlador.iniciar();
        } else {
            new ControladorPartida(Repositorios.crear(baseDeDatos)).iniciar();
        }
    }
}
