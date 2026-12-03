/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Red peer-to-peer: no hay servidor. Cada nodo anuncia sus partidas por UDP de multidifusion
 * (DescubrimientoPartidas) y atiende las solicitudes por una conexion TCP directa (ConexionPeer).
 */
public class ServicioRedP2P implements ServicioRed {

    private static final int ESPERA_TCP_MS = 5000;

    private final DescubrimientoPartidas descubrimiento = new DescubrimientoPartidas();
    private ServerSocket servidor;
    private volatile OyenteRed oyente;

    public void setOyente(OyenteRed oyente) {
        this.oyente = oyente;
    }

    @Override
    public synchronized void publicarPartida(Partida partida) {
        try {
            if (servidor == null) {
                servidor = ConexionPeer.escuchar(0);
                iniciarAtencion(servidor);
            }
            descubrimiento.anunciar(partida.getCodigo(), Mensaje.codificarReglas(partida.getReglas()),
                    servidor.getLocalPort());
        } catch (IOException e) {
            System.out.println("  [Red] No se pudo publicar la partida: " + e.getMessage());
        }
    }

    private void iniciarAtencion(final ServerSocket socketServidor) {
        Thread hilo = new Thread(new Runnable() {
            public void run() {
                while (!socketServidor.isClosed()) {
                    try {
                        final Socket cliente = socketServidor.accept();
                        Thread atencion = new Thread(new Runnable() {
                            public void run() {
                                atender(cliente);
                            }
                        }, "red-solicitud");
                        atencion.setDaemon(true);
                        atencion.start();
                    } catch (IOException e) {
                        return;
                    }
                }
            }
        }, "red-escucha");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void atender(Socket cliente) {
        ConexionPeer conexion = null;
        try {
            cliente.setSoTimeout(ESPERA_TCP_MS);
            conexion = new ConexionPeer(cliente);
            Mensaje solicitud = conexion.recibir();
            Mensaje respuesta;
            if (solicitud.getTipo() != TipoMensaje.SOLICITUD_UNIRSE || oyente == null) {
                respuesta = new Mensaje(TipoMensaje.RECHAZADA, solicitud.getCodigo(), null, null,
                        "Solicitud no valida.");
            } else {
                respuesta = oyente.alRecibirSolicitud(solicitud);
            }
            conexion.enviar(respuesta);
        } catch (IOException | IllegalArgumentException e) {
            // el otro nodo se fue o mando algo ilegible: no hay a quien contestar
        } finally {
            if (conexion != null) {
                conexion.cerrar();
            } else {
                try {
                    cliente.close();
                } catch (IOException e) {
                    // nada que hacer
                }
            }
        }
    }

    @Override
    public Mensaje solicitarUnirse(String codigo, Jugador jugador) {
        Mensaje anuncio = descubrimiento.buscar(codigo);
        if (anuncio == null) {
            return rechazo(codigo, "No existe ninguna partida con el codigo " + codigo + " en la red.");
        }
        String[] datos = anuncio.getDetalle().split(";");
        ConexionPeer conexion = null;
        try {
            conexion = ConexionPeer.conectar(datos[0], Integer.parseInt(datos[1]), ESPERA_TCP_MS);
            conexion.enviar(new Mensaje(TipoMensaje.SOLICITUD_UNIRSE, codigo, jugador.getNombre(),
                    jugador.getColor(), ""));
            return conexion.recibir();
        } catch (IOException | RuntimeException e) {
            return rechazo(codigo, "No se pudo hablar con el anfitrion de la partida " + codigo + ".");
        } finally {
            if (conexion != null) {
                conexion.cerrar();
            }
        }
    }

    private static Mensaje rechazo(String codigo, String motivo) {
        return new Mensaje(TipoMensaje.RECHAZADA, codigo, null, null, motivo);
    }

    @Override
    public synchronized void detener() {
        descubrimiento.cerrar();
        if (servidor != null) {
            try {
                servidor.close();
            } catch (IOException e) {
                // ya estaba cerrado
            }
            servidor = null;
        }
    }
}
