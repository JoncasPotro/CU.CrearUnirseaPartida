/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package batallanaval.batallanaval_CU.CrearUnirsePartida.vista;

/** Se lanza cuando ya no hay mas texto que leer (por ejemplo, Ctrl+D o entrada redirigida). */
public class FinDeEntradaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FinDeEntradaException() {
        super("Fin de la entrada");
    }
}