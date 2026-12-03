/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Posicion;
import java.util.Scanner;

/** Utilidades de entrada y salida por consola compartidas por todas las vistas. */
public final class Consola {

    private static final Scanner ENTRADA = new Scanner(System.in);
    private static boolean colorActivo = false;

    private Consola() {
    }

    public static void setColor(boolean activo) {
        colorActivo = activo;
    }

    public static boolean isColorActivo() {
        return colorActivo;
    }

    /** Muestra un mensaje y lee una linea (sin espacios en los extremos). */
    public static String leerLinea(String mensaje) {
        System.out.print(mensaje);
        System.out.flush();
        if (!ENTRADA.hasNextLine()) {
            throw new FinDeEntradaException();
        }
        return ENTRADA.nextLine().trim();
    }

    public static int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            String texto = leerLinea(mensaje);
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a pedir
            }
            System.out.println("  Escribe un numero entre " + minimo + " y " + maximo + ".");
        }
    }

    /** Igual que leerEntero, pero si el usuario pulsa Enter se usa el valor por defecto. */
    public static int leerEnteroPorDefecto(String mensaje, int minimo, int maximo, int porDefecto) {
        while (true) {
            String texto = leerLinea(mensaje);
            if (texto.isEmpty()) {
                return porDefecto;
            }
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a pedir
            }
            System.out.println("  Escribe un numero entre " + minimo + " y " + maximo
                    + " (o Enter para dejar " + porDefecto + ").");
        }
    }

    public static boolean confirmar(String pregunta) {
        while (true) {
            String respuesta = leerLinea(pregunta + " (s/n): ").toLowerCase();
            if (respuesta.equals("s") || respuesta.equals("si")) {
                return true;
            }
            if (respuesta.equals("n") || respuesta.equals("no")) {
                return false;
            }
            System.out.println("  Responde s o n.");
        }
    }

    /** Boton REGRESAR: si el texto es "regresar" vuelve al menu principal. */
    public static void revisarRegreso(String texto) {
        if (texto.equalsIgnoreCase("regresar")) {
            throw new RegresoAlMenu();
        }
    }

    public static String leerNombre(String porDefecto) {
        String nombre = leerLinea("INGRESA TU NOMBRE [" + porDefecto + "]: ");
        revisarRegreso(nombre);
        if (nombre.isEmpty()) {
            nombre = porDefecto;
        }
        return nombre.length() > 12 ? nombre.substring(0, 12) : nombre;
    }

    public static void esperarEnter(String mensaje) {
        leerLinea(mensaje);
    }

    /** "Limpia" la pantalla con lineas en blanco para que el otro jugador no vea el tablero. */
    public static void limpiar() {
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
    }

    public static String color(String texto, String codigoAnsi) {
        if (!colorActivo) {
            return texto;
        }
        return "\u001B[" + codigoAnsi + "m" + texto + "\u001B[0m";
    }

    /** Convierte "B5" en una Posicion. Devuelve null si el texto no es valido para ese tablero. */
    public static Posicion parsearPosicion(String texto, int tamano) {
        if (texto == null) {
            return null;
        }
        String t = texto.trim().toUpperCase();
        if (!t.matches("[A-Z][0-9]{1,2}")) {
            return null;
        }
        int columna = t.charAt(0) - 'A';
        int fila = Integer.parseInt(t.substring(1)) - 1;
        if (columna < 0 || columna >= tamano || fila < 0 || fila >= tamano) {
            return null;
        }
        return new Posicion(fila, columna);
    }

    /**
     * Si el texto es la orden "abandonar" pide confirmacion. Devuelve true si el texto era esa
     * orden (el llamador debe volver a pedir dato); lanza AbandonoSolicitado si se confirma.
     */
    public static boolean revisarAbandono(String texto) {
        if (texto.equalsIgnoreCase("abandonar")) {
            if (confirmar("  Seguro que quieres abandonar la partida")) {
                throw new AbandonoSolicitado();
            }
            return true;
        }
        return false;
    }
}