/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.datos;

import java.sql.SQLException;

/** Elige el repositorio: MySQL si se puede conectar y, si no, uno que no guarda nada. */
public final class Repositorios {

    private Repositorios() {
    }

    public static RepositorioPartidas crear(boolean usarBaseDeDatos) {
        if (!usarBaseDeDatos) {
            System.out.println("  Base de datos desactivada (--sin-bd): las partidas no se guardan.");
            return new RepositorioNulo();
        }
        ConfiguracionBD configuracion = ConfiguracionBD.cargar();
        RepositorioMySQL repositorio = new RepositorioMySQL(configuracion);
        try {
            repositorio.verificar();
            System.out.println("  Base de datos conectada: " + configuracion.urlParaMostrar());
            return repositorio;
        } catch (SQLException e) {
            System.out.println("  [BD] No se pudo usar " + configuracion.urlParaMostrar() + ": "
                    + e.getMessage());
            String mensaje = String.valueOf(e.getMessage());
            if (mensaje.contains("No suitable driver")) {
                System.out.println("  [BD] Falta el conector de MySQL: copia el .jar de "
                        + "mysql-connector-j en la carpeta lib.");
            } else if (mensaje.contains("Unknown database") || mensaje.contains("doesn't exist")) {
                System.out.println("  [BD] Crea la base de datos con: mysql -u root -p < bd/battelship.sql");
            }
            System.out.println("  [BD] El juego sigue sin guardar partidas (mas ayuda en el README).");
            return new RepositorioNulo();
        }
    }
}

