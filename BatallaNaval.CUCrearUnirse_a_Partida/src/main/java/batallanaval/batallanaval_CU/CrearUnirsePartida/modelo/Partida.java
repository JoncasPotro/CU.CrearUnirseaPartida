/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Partida entre dos jugadores: codigo, reglas, jugadores, turno y estado. */
public class Partida {

    private final String codigo;
    private final ReglasPartida reglas;
    private final List<Jugador> jugadores = new ArrayList<>();
    private EstadoPartida estado = EstadoPartida.ESPERANDO;
    private int turnoInicial = 0;
    private int turnoActual = 0;
    private Jugador ganador;

    public Partida(String codigo, ReglasPartida reglas, Jugador anfitrion) {
        this.codigo = codigo;
        this.reglas = reglas;
        anfitrion.prepararTablero(reglas.getTamanoTablero());
        jugadores.add(anfitrion);
    }

    public String getCodigo() {
        return codigo;
    }

    public ReglasPartida getReglas() {
        return reglas;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public List<Jugador> getJugadores() {
        return Collections.unmodifiableList(jugadores);
    }

    public Jugador getAnfitrion() {
        return jugadores.get(0);
    }

    public Jugador getGanador() {
        return ganador;
    }

    public boolean estaLlena() {
        return jugadores.size() >= 2;
    }

    public void agregarJugador(Jugador jugador) {
        if (estado != EstadoPartida.ESPERANDO || estaLlena()) {
            throw new IllegalStateException("La partida ya no admite mas jugadores.");
        }
        jugador.prepararTablero(reglas.getTamanoTablero());
        jugadores.add(jugador);
        estado = EstadoPartida.PREPARACION;
    }

    public void iniciar() {
        estado = EstadoPartida.EN_CURSO;
        turnoActual = turnoInicial;
        ganador = null;
    }

    public Jugador jugadorEnTurno() {
        return jugadores.get(turnoActual);
    }

    public Jugador rivalDe(Jugador jugador) {
        return jugadores.get(0) == jugador ? jugadores.get(1) : jugadores.get(0);
    }

    public void pasarTurno() {
        turnoActual = 1 - turnoActual;
    }

    public void terminar(Jugador ganador) {
        this.ganador = ganador;
        estado = EstadoPartida.TERMINADA;
    }

    public void cancelar() {
        estado = EstadoPartida.CANCELADA;
    }

    /** Prepara una revancha: tableros nuevos y empieza el otro jugador. */
    public void reiniciar() {
        for (Jugador jugador : jugadores) {
            jugador.prepararTablero(reglas.getTamanoTablero());
        }
        ganador = null;
        turnoInicial = 1 - turnoInicial;
        estado = EstadoPartida.PREPARACION;
    }
}