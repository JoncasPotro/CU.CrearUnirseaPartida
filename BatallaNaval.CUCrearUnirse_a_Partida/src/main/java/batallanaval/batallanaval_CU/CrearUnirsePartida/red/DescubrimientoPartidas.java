/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

import java.io.IOException;
import java.net.DatagramPacket;
//import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Encuentra partidas sin servidor central: el que busca pregunta (BUSCAR) a un grupo UDP de
 * multidifusion y el anfitrion de esa partida contesta (ANUNCIO) directamente a quien pregunto.
 * La direccion IP del anfitrion es la de origen de la respuesta.
 */
public class DescubrimientoPartidas {

    private static final String GRUPO = System.getProperty("batallanaval.grupo", "230.0.77.7");
    private static final int PUERTO = Integer.getInteger("batallanaval.puertoUdp", 45678);
    private static final int INTENTOS = 3;
    private static final int ESPERA_MS = 700;

    /** codigo -> "puertoTcp;tamano;tiempo;FLOTA" de las partidas que este nodo anuncia. */
    private final Map<String, String> anunciadas = new ConcurrentHashMap<>();
    private MulticastSocket escucha;

    /** Empieza a contestar las busquedas de esta partida. */
    public synchronized void anunciar(String codigo, String reglas, int puertoTcp) {
        anunciadas.put(codigo, puertoTcp + ";" + reglas);
        if (escucha != null) {
            return;
        }
        try {
            escucha = new MulticastSocket(null);
            escucha.setReuseAddress(true);
            escucha.bind(new java.net.InetSocketAddress(PUERTO));
            escucha.joinGroup(InetAddress.getByName(GRUPO));
        } catch (IOException e) {
            System.out.println("  [Red] No se pudo anunciar la partida en la red: " + e.getMessage());
            cerrar();
            return;
        }
        final MulticastSocket socket = escucha;
        Thread hilo = new Thread(new Runnable() {
            public void run() {
                atender(socket);
            }
        }, "descubrimiento-escucha");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void atender(MulticastSocket socket) {
        byte[] buffer = new byte[512];
        while (!socket.isClosed()) {
            try {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);
                String texto = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8);
                Mensaje busqueda = Mensaje.desdeLinea(texto);
                if (busqueda.getTipo() != TipoMensaje.BUSCAR) {
                    continue;
                }
                String datos = anunciadas.get(busqueda.getCodigo());
                if (datos != null) {
                    byte[] respuesta = new Mensaje(TipoMensaje.ANUNCIO, busqueda.getCodigo(), "", null, datos)
                            .aLinea().getBytes(StandardCharsets.UTF_8);
                    socket.send(new DatagramPacket(respuesta, respuesta.length, paquete.getSocketAddress()));
                }
            } catch (IOException e) {
                if (socket.isClosed()) {
                    return;
                }
            } catch (IllegalArgumentException e) {
                // paquete ajeno al juego: se ignora
            }
        }
    }

    /**
     * Pregunta por la partida. Devuelve un ANUNCIO cuyo detalle es "ip;puertoTcp;tamano;tiempo;FLOTA",
     * o null si nadie contesto.
     */
    public Mensaje buscar(String codigo) {
        try (MulticastSocket socket = new MulticastSocket()) {
            socket.setTimeToLive(1);
            socket.setSoTimeout(ESPERA_MS);
            byte[] pregunta = new Mensaje(TipoMensaje.BUSCAR, codigo, "", null, "")
                    .aLinea().getBytes(StandardCharsets.UTF_8);
            InetAddress grupo = InetAddress.getByName(GRUPO);
            for (int intento = 0; intento < INTENTOS; intento++) {
                socket.send(new DatagramPacket(pregunta, pregunta.length, grupo, PUERTO));
                byte[] buffer = new byte[512];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(paquete);
                } catch (SocketTimeoutException e) {
                    continue;
                }
                try {
                    Mensaje anuncio = Mensaje.desdeLinea(
                            new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8));
                    if (anuncio.getTipo() == TipoMensaje.ANUNCIO && anuncio.getCodigo().equals(codigo)) {
                        return new Mensaje(TipoMensaje.ANUNCIO, codigo, "", null,
                                paquete.getAddress().getHostAddress() + ";" + anuncio.getDetalle());
                    }
                } catch (IllegalArgumentException e) {
                    // respuesta ajena: se vuelve a preguntar
                }
            }
        } catch (IOException e) {
            return null;
        }
        return null;
    }

    public synchronized void cerrar() {
        if (escucha != null) {
            escucha.close();
            escucha = null;
        }
    }
}
