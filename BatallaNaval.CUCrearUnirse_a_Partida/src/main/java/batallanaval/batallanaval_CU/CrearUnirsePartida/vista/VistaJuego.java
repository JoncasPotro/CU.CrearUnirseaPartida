/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Nave;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Posicion;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ReglasPartida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ResultadoDisparo;

/** Pantallas de la partida en curso: turnos, disparos y final. */
public class VistaJuego {

    /** Limpia la pantalla y espera a que el jugador este listo para preparar su flota. */
    public void pausaPreparacion(Jugador jugador) {
        Consola.limpiar();
        System.out.println("Preparacion de la flota de " + jugador.getNombre() + ".");
        System.out.println("El otro jugador no debe mirar la pantalla.");
        Consola.esperarEnter("Pulsa Enter cuando estes listo... ");
    }

    /** Limpia la pantalla y espera a que el jugador en turno tome el control. */
    public void pausaTurno(Jugador atacante) {
        Consola.limpiar();
        System.out.println("Turno de " + atacante.getNombre() + ".");
        System.out.println("Pasale el control y que el otro jugador no mire.");
        Consola.esperarEnter("Pulsa Enter para ver tu tablero... ");
    }

    private void mostrarTableros(Jugador atacante, Jugador defensor) {
        int tamano = atacante.getTablero().getTamano();
        System.out.println();
        VistaTablero.mostrarLadoALado(
                "Tu flota (" + atacante.getColor().getNombre() + ")",
                VistaTablero.lineasPropias(atacante),
                "Aguas de " + defensor.getNombre(),
                VistaTablero.lineasEnemigas(defensor.getTablero()),
                tamano);
        System.out.println(VistaTablero.leyenda());
        System.out.println("  Naves enemigas a flote: " + defensor.getTablero().navesRestantes());
        System.out.println();
    }

    /**
     * Muestra los tableros y pide la casilla del disparo. Lanza AbandonoSolicitado si el
     * jugador escribe "abandonar" y lo confirma.
     */
    public Posicion pedirDisparo(Jugador atacante, Jugador defensor, ReglasPartida reglas) {
        mostrarTableros(atacante, defensor);
        if (reglas.getTiempoPorTurno() > 0) {
            System.out.println("  Tienes " + reglas.getTiempoPorTurno() + " segundos para disparar.");
        }
        int tamano = reglas.getTamanoTablero();
        while (true) {
            String texto = Consola.leerLinea("  " + atacante.getNombre()
                    + ", donde disparas? (ej. B5, o 'abandonar'): ");
            if (Consola.revisarAbandono(texto)) {
                continue;
            }
            Posicion posicion = Consola.parsearPosicion(texto, tamano);
            if (posicion != null) {
                return posicion;
            }
            System.out.println("  [!] Casilla invalida. Usa una letra (A-" + (char) ('A' + tamano - 1)
                    + ") y un numero (1-" + tamano + ").");
        }
    }

    public void mostrarDisparoRepetido(Posicion posicion) {
        System.out.println("  [!] Ya disparaste a " + posicion + ". Elige otra casilla.");
    }

    public void mostrarTiempoAgotado(Jugador atacante) {
        System.out.println();
        System.out.println("  Se acabo el tiempo! " + atacante.getNombre() + " pierde su turno.");
        Consola.esperarEnter("  Pulsa Enter para continuar... ");
    }

    /** Muestra el resultado del disparo con los tableros actualizados. */
    public void mostrarResultado(Jugador atacante, Jugador defensor, Posicion posicion,
                                 ResultadoDisparo resultado, Nave naveHundida) {
        mostrarTableros(atacante, defensor);
        switch (resultado) {
            case AGUA:
                System.out.println("  Disparo a " + posicion + ": AGUA.");
                break;
            case TOCADO:
                System.out.println("  Disparo a " + posicion + ": TOCADO!");
                break;
            case HUNDIDO:
                System.out.println("  Disparo a " + posicion + ": HUNDIDO! Hundiste el "
                        + naveHundida.getNombre() + " de " + defensor.getNombre() + ".");
                break;
            default:
                break;
        }
        Consola.esperarEnter("  Pulsa Enter para terminar tu turno... ");
    }

    public void mostrarFin(Partida partida, Jugador ganador, boolean porAbandono) {
        Jugador perdedor = partida.rivalDe(ganador);
        Jugador primero = partida.getJugadores().get(0);
        Jugador segundo = partida.getJugadores().get(1);
        Consola.limpiar();
        System.out.println("=====================================");
        System.out.println("         FIN DE LA PARTIDA");
        System.out.println("=====================================");
        if (porAbandono) {
            System.out.println("  " + perdedor.getNombre() + " abandono la partida.");
        } else {
            System.out.println("  " + ganador.getNombre() + " hundio toda la flota de "
                    + perdedor.getNombre() + ".");
        }
        System.out.println("  GANADOR: " + ganador.getNombre());
        System.out.println();
        VistaTablero.mostrarLadoALado(
                primero.getNombre() + " (" + primero.getColor().getNombre() + ")",
                VistaTablero.lineasPropias(primero),
                segundo.getNombre() + " (" + segundo.getColor().getNombre() + ")",
                VistaTablero.lineasPropias(segundo),
                partida.getReglas().getTamanoTablero());
        System.out.println(VistaTablero.leyenda());
    }

    /** true = volver a jugar con los mismos rivales y reglas; false = retirarse al menu. */
    public boolean preguntarVolverAJugar() {
        System.out.println();
        System.out.println("  1. Volver a jugar (mismos jugadores y reglas)");
        System.out.println("  2. Retirarse y volver al menu");
        return Consola.leerEntero("Elige una opcion: ", 1, 2) == 1;
    }
}

