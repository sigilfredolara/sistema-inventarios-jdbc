package co.sena.aciel.inventario.excepcion;

/**
 * Excepción no verificada para los datos que no cumplen las reglas del negocio.
 */
public class ValidacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
