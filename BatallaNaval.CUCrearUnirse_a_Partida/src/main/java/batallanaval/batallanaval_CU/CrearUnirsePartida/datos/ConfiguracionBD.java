/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.datos;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Datos de conexion a MySQL. Se leen del archivo bd.properties (en la carpeta desde donde se
 * ejecuta el juego) y se pueden sobreescribir con las variables de entorno BATTELSHIP_URL,
 * BATTELSHIP_USUARIO y BATTELSHIP_CLAVE. Si no hay nada configurado se usa MySQL local,
 * base de datos "battelship", usuario root y sin clave.
 */
public final class ConfiguracionBD {

    public static final String ARCHIVO = "bd.properties";

    static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/battelship"
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private final String url;
    private final String usuario;
    private final String clave;

    public ConfiguracionBD(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    public static ConfiguracionBD cargar() {
        Properties propiedades = new Properties();
        File archivo = new File(System.getProperty("bd.config", ARCHIVO));
        if (archivo.isFile()) {
            try (InputStream entrada = new FileInputStream(archivo)) {
                propiedades.load(entrada);
            } catch (IOException e) {
                System.out.println("  [BD] No se pudo leer " + archivo + ": " + e.getMessage());
            }
        }
        String url = elegir(System.getenv("BATTELSHIP_URL"),
                propiedades.getProperty("bd.url"), URL_POR_DEFECTO).trim();
        String usuario = elegir(System.getenv("BATTELSHIP_USUARIO"),
                propiedades.getProperty("bd.usuario"), "root").trim();
        // La clave puede estar vacia a proposito, asi que solo se descarta si es null.
        String claveEnv = System.getenv("BATTELSHIP_CLAVE");
        String clave = claveEnv != null ? claveEnv : propiedades.getProperty("bd.clave", "");
        return new ConfiguracionBD(url, usuario, clave);
    }

    private static String elegir(String entorno, String archivo, String porDefecto) {
        if (entorno != null && !entorno.trim().isEmpty()) {
            return entorno;
        }
        if (archivo != null && !archivo.trim().isEmpty()) {
            return archivo;
        }
        return porDefecto;
    }

    public String getUrl() {
        return url;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getClave() {
        return clave;
    }

    /** La URL sin parametros, para mostrarla en pantalla. */
    public String urlParaMostrar() {
        int corte = url.indexOf('?');
        return corte < 0 ? url : url.substring(0, corte);
    }
}
