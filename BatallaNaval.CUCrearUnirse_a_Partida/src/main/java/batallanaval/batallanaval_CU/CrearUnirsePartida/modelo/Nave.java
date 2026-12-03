/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Una nave colocada en el tablero. */
public class Nave {

    private final String nombre;
    private final int longitud;
    private final List<Posicion> posiciones = new ArrayList<>();
    private final Set<Posicion> impactos = new HashSet<>();

    public Nave(String nombre, int longitud) {
        this.nombre = nombre;
        this.longitud = longitud;
    }

    public String getNombre() {
        return nombre;
    }

    public int getLongitud() {
        return longitud;
    }

    public List<Posicion> getPosiciones() {
        return Collections.unmodifiableList(posiciones);
    }

    /** Solo el tablero asigna casillas a una nave. */
    void agregarPosicion(Posicion posicion) {
        posiciones.add(posicion);
    }

    /** Registra un impacto si la posicion pertenece a la nave. */
    public boolean registrarImpacto(Posicion posicion) {
        if (posiciones.contains(posicion)) {
            impactos.add(posicion);
            return true;
        }
        return false;
    }

    public boolean estaHundida() {
        return !posiciones.isEmpty() && impactos.size() == posiciones.size();
    }
}
