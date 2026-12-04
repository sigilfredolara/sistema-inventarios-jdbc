package co.sena.aciel.inventario.modelo;

import java.util.Arrays;

/**
 * Estados posibles de un activo dentro del inventario.
 *
 * <p>Los valores coinciden con los utilizados por el Sistema de Inventarios
 * ACIEL en la columna {@code activos.estado}.</p>
 */
public enum EstadoActivo {

    DISPONIBLE("Disponible"),
    ASIGNADO("Asignado"),
    MANTENIMIENTO("Mantenimiento"),
    DE_BAJA("De baja");

    private final String etiqueta;

    EstadoActivo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte el texto almacenado en la base de datos al valor del enum.
     *
     * @param valor etiqueta del estado
     * @return estado correspondiente
     * @throws IllegalArgumentException si el valor no corresponde a un estado válido
     */
    public static EstadoActivo desdeEtiqueta(String valor) {
        return Arrays.stream(values())
                .filter(estado -> estado.etiqueta.equalsIgnoreCase(valor))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Estado no válido: " + valor
                                + ". Valores permitidos: Disponible, Asignado, Mantenimiento, De baja."));
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
