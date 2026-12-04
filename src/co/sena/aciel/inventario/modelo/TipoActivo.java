package co.sena.aciel.inventario.modelo;

import java.util.Objects;

/**
 * Tipo o categoría de un activo (por ejemplo, Laptop, Monitor o Impresora).
 */
public final class TipoActivo {

    private final long id;
    private final String nombre;
    private final boolean activo;

    public TipoActivo(long id, String nombre, boolean activo) {
        this.id = id;
        this.nombre = Objects.requireNonNull(nombre, "El nombre del tipo es obligatorio");
        this.activo = activo;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
