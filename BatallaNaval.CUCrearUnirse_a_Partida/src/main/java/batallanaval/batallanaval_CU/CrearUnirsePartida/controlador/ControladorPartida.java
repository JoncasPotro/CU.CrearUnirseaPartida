/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.controlador;

import batallanaval.batallanaval_CU.CrearUnirsePartida.datos.RepositorioNulo;
import batallanaval.batallanaval_CU.CrearUnirsePartida.datos.RepositorioPartidas;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ColorFlota;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.EstadoPartida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Posicion;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ReglasPartida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ResultadoDisparo;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Tablero;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.TipoFlota;
import batallanaval.batallanaval_CU.CrearUnirsePartida.red.Mensaje;
import batallanaval.batallanaval_CU.CrearUnirsePartida.red.OyenteRed;
import batallanaval.batallanaval_CU.CrearUnirsePartida.red.ServicioRed;
import batallanaval.batallanaval_CU.CrearUnirsePartida.red.ServicioRedLocal;
import batallanaval.batallanaval_CU.CrearUnirsePartida.red.TipoMensaje;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.AbandonoSolicitado;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.FinDeEntradaException;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.RegresoAlMenu;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.VistaCrearPartida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.VistaFlota;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.VistaJuego;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.VistaMenu;
import batallanaval.batallanaval_CU.CrearUnirsePartida.vista.VistaUnirsePartida;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Controlador unico del juego: lleva el menu, las partidas en espera y el desarrollo de cada
 * partida (preparacion de flotas y turnos). Las vistas solo muestran y piden datos; las reglas
 * del juego viven en el modelo.
 */
public class ControladorPartida implements OyenteRed {

    private static final String ALFABETO_CODIGOS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LONGITUD_CODIGO = 5;

    private final Map<String, Partida> partidas = Collections.synchronizedMap(new LinkedHashMap<String, Partida>());
    private final Random azar = new Random();
    private final RepositorioPartidas repositorio;
    private final ServicioRed red;
    private final boolean redActiva;
    /** Avisos que llegan desde la red; se muestran la siguiente vez que aparece el menu. */
    private final Queue<String> avisos = new ConcurrentLinkedQueue<>();

    private final VistaMenu vistaMenu = new VistaMenu();
    private final VistaCrearPartida vistaCrear = new VistaCrearPartida();
    private final VistaUnirsePartida vistaUnirse = new VistaUnirsePartida();
    private final VistaFlota vistaFlota = new VistaFlota();
    private final VistaJuego vistaJuego = new VistaJuego();

    /** Jugador al que se le esta pidiendo un dato (para saber quien abandona). */
    private Jugador jugadorActivo;

    /** Controlador que no guarda nada en base de datos. */
    public ControladorPartida() {
        this(new RepositorioNulo());
    }

    /** Controlador que guarda las partidas en el repositorio indicado (por ejemplo MySQL). */
    public ControladorPartida(RepositorioPartidas repositorio) {
        this(repositorio, new ServicioRedLocal());
    }

    /**
     * Controlador con repositorio y red. Quien lo crea debe pasarle la red con setOyente(this)
     * para que las solicitudes de otros nodos lleguen a alRecibirSolicitud.
     */
    public ControladorPartida(RepositorioPartidas repositorio, ServicioRed red) {
        this.repositorio = repositorio;
        this.red = red;
        this.redActiva = !(red instanceof ServicioRedLocal);
    }

    // ------------------------------------------------------------------
    // Menu principal
    // ------------------------------------------------------------------

    public void iniciar() {
        try {
            vistaMenu.mostrarBienvenida();
            boolean salir = false;
            while (!salir) {
                mostrarAvisos();
                int opcion = vistaMenu.pedirOpcion(partidasDisponibles().size());
                switch (opcion) {
                    case 1:
                        flujoCrear();
                        break;
                    case 2:
                        flujoUnirse();
                        break;
                    case 3:
                        flujoCancelar();
                        break;
                    default:
                        salir = true;
                        break;
                }
            }
            vistaMenu.mostrarDespedida();
        } catch (FinDeEntradaException e) {
            System.out.println();
            System.out.println("Entrada finalizada. Hasta la proxima!");
        } finally {
            red.detener();
        }
    }

    private void mostrarAvisos() {
        String aviso;
        while ((aviso = avisos.poll()) != null) {
            vistaMenu.mostrarMensaje(aviso);
        }
    }

    // ------------------------------------------------------------------
    // Caso de uso: Crear o unirse a partida
    // ------------------------------------------------------------------

    /**
     * Reglas de la nueva partida. La pantalla "Crear partida" no tiene campos de reglas, asi
     * que se usan las reglas por defecto (tablero 10x10, flota clasica, sin limite de tiempo).
     */
    public ReglasPartida pedirConfiguracion() {
        return ReglasPartida.porDefecto();
    }

    /** Registra una partida nueva con el codigo que se le mostro al anfitrion. */
    public Partida crearPartida(String codigo, ReglasPartida reglas, Jugador anfitrion) {
        Partida partida = new Partida(codigo, reglas, anfitrion);
        partidas.put(partida.getCodigo(), partida);
        repositorio.guardarPartida(partida);
        red.publicarPartida(partida);
        return partida;
    }

    /**
     * Une a un jugador a la partida con ese codigo.
     *
     * @throws IllegalArgumentException si el codigo no existe o la partida ya esta llena
     */
    public Partida unirsePartida(String codigo, Jugador invitado) {
        Partida partida = buscarDisponible(codigo);
        partida.agregarJugador(invitado);
        repositorio.registrarInvitado(partida);
        return partida;
    }

    /**
     * Otro nodo pide unirse a una partida de este nodo (llamado desde un hilo de red).
     * Devuelve ACEPTADA con las reglas y el anfitrion, o RECHAZADA con el motivo; si el rechazo
     * es por el color, la respuesta trae el nombre y el color del anfitrion.
     */
    @Override
    public Mensaje alRecibirSolicitud(Mensaje solicitud) {
        String codigo = solicitud.getCodigo();
        synchronized (partidas) {
            Partida partida = partidas.get(codigo);
            if (partida == null || partida.estaLlena() || partida.getEstado() != EstadoPartida.ESPERANDO) {
                return new Mensaje(TipoMensaje.RECHAZADA, codigo, null, null,
                        "La partida " + codigo + " ya no esta disponible.");
            }
            Jugador anfitrion = partida.getAnfitrion();
            ColorFlota color = solicitud.getColor();
            if (color == null) {
                return new Mensaje(TipoMensaje.RECHAZADA, codigo, null, null, "Falta el color.");
            }
            if (color == anfitrion.getColor()) {
                return new Mensaje(TipoMensaje.RECHAZADA, codigo, anfitrion.getNombre(), anfitrion.getColor(),
                        anfitrion.getNombre() + " ya eligio el color " + color.getNombre() + ".");
            }
            String nombre = solicitud.getNombre().isEmpty() ? "Jugador 2" : solicitud.getNombre();
            if (nombre.equalsIgnoreCase(anfitrion.getNombre())) {
                nombre = nombre + "2";
            }
            Jugador invitado = new Jugador(nombre);
            invitado.setColor(color);
            partida.agregarJugador(invitado);
            repositorio.registrarInvitado(partida);
            avisos.add("  [Red] " + nombre + " (" + color.getNombre() + ") se unio a tu partida " + codigo
                    + ". El juego por red todavia no esta disponible.");
            return new Mensaje(TipoMensaje.ACEPTADA, codigo, anfitrion.getNombre(), anfitrion.getColor(),
                    Mensaje.codificarReglas(partida.getReglas()));
        }
    }

    /** Elimina una partida que aun esperaba rival. */
    public void cancelarPartida(String codigo) {
        Partida partida = partidas.remove(codigo);
        if (partida != null) {
            partida.cancelar();
            repositorio.actualizarEstado(partida);
            vistaCrear.mostrarCancelada(codigo);
        }
    }

    private Partida buscarDisponible(String codigo) {
        Partida partida = partidas.get(codigo);
        if (partida == null) {
            throw new IllegalArgumentException("No existe ninguna partida con el codigo " + codigo + ".");
        }
        if (partida.estaLlena() || partida.getEstado() != EstadoPartida.ESPERANDO) {
            throw new IllegalArgumentException("La partida " + codigo + " ya esta llena.");
        }
        return partida;
    }

    private List<Partida> partidasDisponibles() {
        List<Partida> disponibles = new ArrayList<>();
        synchronized (partidas) {
            for (Partida partida : partidas.values()) {
                if (partida.getEstado() == EstadoPartida.ESPERANDO) {
                    disponibles.add(partida);
                }
            }
        }
        return disponibles;
    }

    /** Codigo unico de 5 caracteres (letras y numeros, sin O, I ni 0, 1), por ejemplo 7T2PU. */
    private String generarCodigo() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < LONGITUD_CODIGO; i++) {
                sb.append(ALFABETO_CODIGOS.charAt(azar.nextInt(ALFABETO_CODIGOS.length())));
            }
            codigo = sb.toString();
        } while (partidas.containsKey(codigo) || repositorio.codigoExiste(codigo));
        return codigo;
    }

    /** Pantalla CREAR PARTIDA: nombre, color, codigo y boton CREAR PARTIDA / REGRESAR. */
    private void flujoCrear() {
        try {
            vistaCrear.mostrarTitulo();
            String nombre = vistaCrear.pedirNombre("Jugador 1");
            ColorFlota color = vistaCrear.pedirColor();
            String codigo = generarCodigo();
            vistaCrear.mostrarCodigo(codigo);
            vistaCrear.confirmarCreacion();

            Jugador anfitrion = new Jugador(nombre);
            anfitrion.setColor(color);
            Partida partida = crearPartida(codigo, pedirConfiguracion(), anfitrion);
            vistaCrear.mostrarEspera(partida);
        } catch (RegresoAlMenu e) {
            vistaMenu.mostrarMensaje("Volviendo al menu principal.");
        }
    }

    /** Pantalla UNIRSE A PARTIDA: nombre, color, codigo y boton UNIRSE / REGRESAR. */
    private void flujoUnirse() {
        Partida elegida = null;
        Jugador invitado = null;
        try {
            vistaUnirse.mostrarTitulo();
            String nombre = vistaUnirse.pedirNombre("Jugador 2");
            ColorFlota color = vistaUnirse.pedirColor(null);

            while (elegida == null) {
                String codigo = vistaUnirse.pedirCodigo();
                try {
                    elegida = buscarDisponible(codigo);
                } catch (IllegalArgumentException e) {
                    if (!redActiva) {
                        vistaUnirse.mostrarError(e.getMessage());
                        continue;
                    }
                    // No esta en este nodo: se busca en la red (otro nodo peer).
                    Partida remota = unirseEnRed(codigo, nombre, color);
                    if (remota != null) {
                        vistaUnirse.mostrarUnido(remota);
                        vistaMenu.mostrarMensaje("  El juego por red todavia no esta disponible: la partida queda en preparacion.");
                        return;
                    }
                }
            }

            // Si el rival ya eligio ese color, se pide otro.
            ColorFlota colorAnfitrion = elegida.getAnfitrion().getColor();
            if (color == colorAnfitrion) {
                vistaUnirse.mostrarError(elegida.getAnfitrion().getNombre()
                        + " ya eligio el color " + color.getNombre() + ".");
                color = vistaUnirse.pedirColor(colorAnfitrion);
            }
            vistaUnirse.confirmarUnirse();

            if (nombre.equalsIgnoreCase(elegida.getAnfitrion().getNombre())) {
                nombre = nombre + "2";
            }
            invitado = new Jugador(nombre);
            invitado.setColor(color);
        } catch (RegresoAlMenu e) {
            vistaMenu.mostrarMensaje("Volviendo al menu principal.");
            return;
        }
        unirsePartida(elegida.getCodigo(), invitado);
        vistaUnirse.mostrarUnido(elegida);
        jugarPartida(elegida);
    }

    /**
     * Pide unirse a una partida que esta en otro nodo. Devuelve la copia local de la partida,
     * o null si el anfitrion no existe o la rechazo (el motivo ya se mostro).
     */
    private Partida unirseEnRed(String codigo, String nombre, ColorFlota color) {
        vistaUnirse.confirmarUnirse();
        Jugador invitado = new Jugador(nombre);
        invitado.setColor(color);
        Mensaje respuesta = red.solicitarUnirse(codigo, invitado);
        while (respuesta.getTipo() == TipoMensaje.RECHAZADA && respuesta.getColor() != null) {
            vistaUnirse.mostrarError(respuesta.getDetalle());
            invitado.setColor(vistaUnirse.pedirColor(respuesta.getColor()));
            respuesta = red.solicitarUnirse(codigo, invitado);
        }
        if (respuesta.getTipo() != TipoMensaje.ACEPTADA) {
            vistaUnirse.mostrarError(respuesta.getDetalle());
            return null;
        }
        Jugador anfitrion = new Jugador(respuesta.getNombre());
        anfitrion.setColor(respuesta.getColor());
        if (nombre.equalsIgnoreCase(anfitrion.getNombre())) {
            Jugador renombrado = new Jugador(nombre + "2");
            renombrado.setColor(invitado.getColor());
            invitado = renombrado;
        }
        Partida copia = new Partida(codigo, Mensaje.decodificarReglas(respuesta.getDetalle()), anfitrion);
        copia.agregarJugador(invitado);
        repositorio.guardarPartida(copia);
        repositorio.registrarInvitado(copia);
        return copia;
    }

    private void flujoCancelar() {
        List<Partida> disponibles = partidasDisponibles();
        if (disponibles.isEmpty()) {
            vistaMenu.mostrarMensaje("No hay partidas en espera que cancelar.");
            return;
        }
        vistaMenu.mostrarPartidasEnEspera(disponibles);
        while (true) {
            String codigo = vistaMenu.pedirCodigoCancelar();
            if (codigo.isEmpty()) {
                return;
            }
            try {
                buscarDisponible(codigo);
            } catch (IllegalArgumentException e) {
                vistaUnirse.mostrarError(e.getMessage());
                continue;
            }
            cancelarPartida(codigo);
            return;
        }
    }

    // ------------------------------------------------------------------
    // Desarrollo de la partida
    // ------------------------------------------------------------------

    private void jugarPartida(Partida partida) {
        boolean otraPartida = true;
        while (otraPartida) {
            Jugador ganador;
            boolean porAbandono = false;
            try {
                prepararFlotas(partida);
                partida.iniciar();
                repositorio.actualizarEstado(partida);
                jugarTurnos(partida);
                ganador = partida.getGanador();
            } catch (AbandonoSolicitado e) {
                // Caso de uso: Abandonar partida. Gana el rival de quien abandona.
                ganador = partida.rivalDe(jugadorActivo);
                partida.terminar(ganador);
                porAbandono = true;
            }
            repositorio.registrarResultado(partida, porAbandono);
            vistaJuego.mostrarFin(partida, ganador, porAbandono);
            otraPartida = vistaJuego.preguntarVolverAJugar();
            if (otraPartida) {
                partida.reiniciar();
                repositorio.actualizarEstado(partida);
            }
        }
        partidas.remove(partida.getCodigo());
    }

    // --- Preparacion: personalizar flota y colocar naves -----------------

    private void prepararFlotas(Partida partida) {
        for (Jugador jugador : partida.getJugadores()) {
            jugadorActivo = jugador;
            vistaJuego.pausaPreparacion(jugador);
            vistaFlota.mostrarEncabezado(jugador);
            jugador.setPreEstrategia(vistaFlota.pedirPreEstrategia(jugador.getPreEstrategia()));

            boolean aceptada = false;
            while (!aceptada) {
                jugador.getTablero().vaciar();
                colocarNaves(jugador, partida.getReglas());
                aceptada = vistaFlota.confirmarFlota(jugador);
            }
        }
    }

    private void colocarNaves(Jugador jugador, ReglasPartida reglas) {
        if (jugador.getPreEstrategia().isAutomatica()) {
            jugador.getTablero().colocarFlotaAleatoria(reglas.getTipoFlota(),
                    jugador.getPreEstrategia().isSeparadas(), azar);
        } else {
            colocarManual(jugador, reglas);
        }
    }

    private void colocarManual(Jugador jugador, ReglasPartida reglas) {
        TipoFlota flota = reglas.getTipoFlota();
        Tablero tablero = jugador.getTablero();
        for (int i = 0; i < flota.cantidad(); i++) {
            boolean colocada = false;
            while (!colocada) {
                vistaFlota.mostrarTablero(jugador);
                Posicion inicio = vistaFlota.pedirPosicion(flota.getNombre(i), flota.getLongitud(i),
                        tablero.getTamano());
                if (inicio == null) {
                    // "auto": se coloca toda la flota al azar
                    tablero.colocarFlotaAleatoria(flota, false, azar);
                    return;
                }
                boolean horizontal = vistaFlota.pedirOrientacion();
                if (tablero.colocar(flota.getNombre(i), flota.getLongitud(i),
                        inicio.getFila(), inicio.getColumna(), horizontal) != null) {
                    colocada = true;
                } else {
                    vistaFlota.mostrarError("La nave no cabe ahi o se cruza con otra. Intenta de nuevo.");
                }
            }
        }
    }

    // --- Turnos: lanzar disparo ---------------------------------------

    private void jugarTurnos(Partida partida) {
        ReglasPartida reglas = partida.getReglas();
        while (partida.getEstado() == EstadoPartida.EN_CURSO) {
            Jugador atacante = partida.jugadorEnTurno();
            Jugador defensor = partida.rivalDe(atacante);
            jugadorActivo = atacante;
            vistaJuego.pausaTurno(atacante);
            long inicio = System.currentTimeMillis();

            boolean turnoResuelto = false;
            while (!turnoResuelto) {
                Posicion objetivo = vistaJuego.pedirDisparo(atacante, defensor, reglas);

                if (reglas.getTiempoPorTurno() > 0
                        && (System.currentTimeMillis() - inicio) / 1000 > reglas.getTiempoPorTurno()) {
                    vistaJuego.mostrarTiempoAgotado(atacante);
                    partida.pasarTurno();
                    turnoResuelto = true;
                    continue;
                }

                ResultadoDisparo resultado = defensor.getTablero().recibirDisparo(objetivo);
                if (resultado == ResultadoDisparo.REPETIDO || resultado == ResultadoDisparo.INVALIDO) {
                    vistaJuego.mostrarDisparoRepetido(objetivo);
                    continue;
                }

                vistaJuego.mostrarResultado(atacante, defensor, objetivo, resultado,
                        defensor.getTablero().getUltimaNaveHundida());
                if (defensor.getTablero().todasHundidas()) {
                    partida.terminar(atacante);
                } else {
                    partida.pasarTurno();
                }
                turnoResuelto = true;
            }
        }
    }
}
