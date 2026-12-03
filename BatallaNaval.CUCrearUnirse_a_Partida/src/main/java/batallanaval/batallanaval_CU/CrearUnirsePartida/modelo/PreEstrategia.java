/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

/** Pre-estrategia de colocacion que el jugador elige antes de iniciar la partida. */
public enum PreEstrategia {
    MANUAL("Manual: coloco cada nave yo mismo", false, false),
    ALEATORIA("Aleatoria: el sistema coloca toda la flota", true, false),
    DISPERSA("Dispersa: aleatoria, con las naves separadas entre si", true, true);

    private final String descripcion;
    private final boolean automatica;
    private final boolean separadas;

    PreEstrategia(String descripcion, boolean automatica, boolean separadas) {
        this.descripcion = descripcion;
        this.automatica = automatica;
        this.separadas = separadas;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isAutomatica() {
        return automatica;
    }

    /** true si las naves no deben tocarse (ni en diagonal). */
    public boolean isSeparadas() {
        return separadas;
    }
}

