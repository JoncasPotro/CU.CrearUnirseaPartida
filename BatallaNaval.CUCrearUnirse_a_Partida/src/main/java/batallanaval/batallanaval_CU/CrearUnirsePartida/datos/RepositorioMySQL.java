/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.datos;

import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Jugador;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.Partida;
import batallanaval.batallanaval_CU.CrearUnirsePartida.modelo.ReglasPartida;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Guarda las partidas en MySQL con JDBC (base de datos "battelship", ver bd/battelship.sql).
 * Cada operacion abre su propia conexion y, si algo falla, lo avisa por pantalla y el juego
 * sigue: la base de datos nunca debe detener una partida.
 */
public class RepositorioMySQL implements RepositorioPartidas {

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

    /** Una operacion SQL que se ejecuta dentro de una transaccion. */
    private interface Operacion {
        void ejecutar(Connection conexion) throws SQLException;
    }

    private final ConfiguracionBD configuracion;

    public RepositorioMySQL(ConfiguracionBD configuracion) {
        this.configuracion = configuracion;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(configuracion.getUrl(),
                configuracion.getUsuario(), configuracion.getClave());
    }

    /** Comprueba que se pueda conectar y que existan las tablas. */
    public void verificar() throws SQLException {
        try (Connection conexion = conectar();
             Statement consulta = conexion.createStatement();
             ResultSet resultado = consulta.executeQuery(
                     "SELECT COUNT(*) FROM partida")) {
            resultado.next();
        }
    }

    // ------------------------------------------------------------------

    @Override
    public boolean codigoExiste(String codigo) {
        try (Connection conexion = conectar();
             PreparedStatement consulta = conexion.prepareStatement(
                     "SELECT 1 FROM partida WHERE codigo = ?")) {
            consulta.setString(1, codigo);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            avisar("comprobar el codigo", e);
            return false;
        }
    }

    @Override
    public void guardarPartida(final Partida partida) {
        enTransaccion("guardar la partida", new Operacion() {
            @Override
            public void ejecutar(Connection conexion) throws SQLException {
                ReglasPartida reglas = partida.getReglas();
                try (PreparedStatement insertar = conexion.prepareStatement(
                        "INSERT INTO partida (codigo, tamano_tablero, tiempo_turno, tipo_flota, estado) "
                                + "VALUES (?, ?, ?, ?, ?)")) {
                    insertar.setString(1, partida.getCodigo());
                    insertar.setInt(2, reglas.getTamanoTablero());
                    insertar.setInt(3, reglas.getTiempoPorTurno());
                    insertar.setString(4, reglas.getTipoFlota().name());
                    insertar.setString(5, partida.getEstado().name());
                    insertar.executeUpdate();
                }
                insertarJugador(conexion, partida.getCodigo(), partida.getAnfitrion(), true);
            }
        });
    }

    @Override
    public void registrarInvitado(final Partida partida) {
        enTransaccion("guardar al invitado", new Operacion() {
            @Override
            public void ejecutar(Connection conexion) throws SQLException {
                insertarJugador(conexion, partida.getCodigo(), partida.getJugadores().get(1), false);
                actualizarEstado(conexion, partida);
            }
        });
    }

    @Override
    public void actualizarEstado(final Partida partida) {
        enTransaccion("actualizar la partida", new Operacion() {
            @Override
            public void ejecutar(Connection conexion) throws SQLException {
                actualizarEstado(conexion, partida);
            }
        });
    }

    @Override
    public void registrarResultado(final Partida partida, final boolean porAbandono) {
        enTransaccion("guardar el resultado", new Operacion() {
            @Override
            public void ejecutar(Connection conexion) throws SQLException {
                Jugador ganador = partida.getGanador();
                Jugador perdedor = partida.rivalDe(ganador);
                try (PreparedStatement insertar = conexion.prepareStatement(
                        "INSERT INTO resultado (codigo_partida, ganador, perdedor, por_abandono) "
                                + "VALUES (?, ?, ?, ?)")) {
                    insertar.setString(1, partida.getCodigo());
                    insertar.setString(2, ganador.getNombre());
                    insertar.setString(3, perdedor.getNombre());
                    insertar.setBoolean(4, porAbandono);
                    insertar.executeUpdate();
                }
                actualizarEstado(conexion, partida);
            }
        });
    }

    // ------------------------------------------------------------------

    private static void insertarJugador(Connection conexion, String codigo, Jugador jugador,
                                        boolean anfitrion) throws SQLException {
        try (PreparedStatement insertar = conexion.prepareStatement(
                "INSERT INTO jugador_partida (codigo_partida, nombre, color, es_anfitrion) "
                        + "VALUES (?, ?, ?, ?)")) {
            insertar.setString(1, codigo);
            insertar.setString(2, jugador.getNombre());
            insertar.setString(3, jugador.getColor().name());
            insertar.setBoolean(4, anfitrion);
            insertar.executeUpdate();
        }
    }

    private static void actualizarEstado(Connection conexion, Partida partida) throws SQLException {
        try (PreparedStatement actualizar = conexion.prepareStatement(
                "UPDATE partida SET estado = ? WHERE codigo = ?")) {
            actualizar.setString(1, partida.getEstado().name());
            actualizar.setString(2, partida.getCodigo());
            actualizar.executeUpdate();
        }
    }

    /** Ejecuta la operacion en una transaccion; si falla deshace todo y lo avisa. */
    private void enTransaccion(String queHacia, Operacion operacion) {
        try (Connection conexion = conectar()) {
            conexion.setAutoCommit(false);
            try {
                operacion.ejecutar(conexion);
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            avisar(queHacia, e);
        }
    }

    private static void avisar(String queHacia, SQLException e) {
        System.out.println("  [BD] No se pudo " + queHacia + ": " + e.getMessage()
                + " (el juego continua sin guardar este dato)");
    }
}
