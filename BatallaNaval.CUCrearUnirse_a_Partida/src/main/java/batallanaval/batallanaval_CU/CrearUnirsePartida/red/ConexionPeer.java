/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.red;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Conexion TCP directa con otro nodo: un mensaje por linea. */
public class ConexionPeer {

    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;

    public ConexionPeer(Socket socket) throws IOException {
        this.socket = socket;
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    /** Abre el puerto donde el anfitrion espera solicitudes (0 = cualquier puerto libre). */
    public static ServerSocket escuchar(int puerto) throws IOException {
        return new ServerSocket(puerto);
    }

    /** Se conecta con el anfitrion; si no responde en unos segundos, falla. */
    public static ConexionPeer conectar(String ip, int puerto, int esperaMs) throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(ip, puerto), esperaMs);
        socket.setSoTimeout(esperaMs);
        return new ConexionPeer(socket);
    }

    public void enviar(Mensaje mensaje) {
        salida.println(mensaje.aLinea());
    }

    public Mensaje recibir() throws IOException {
        String linea = entrada.readLine();
        if (linea == null) {
            throw new IOException("El otro nodo cerro la conexion.");
        }
        return Mensaje.desdeLinea(linea);
    }

    public void cerrar() {
        try {
            socket.close();
        } catch (IOException e) {
            // ya estaba cerrado
        }
    }
}

