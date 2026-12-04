package co.sena.aciel.inventario;

import co.sena.aciel.inventario.excepcion.ValidacionException;
import co.sena.aciel.inventario.modelo.Activo;
import co.sena.aciel.inventario.modelo.EstadoActivo;
import co.sena.aciel.inventario.servicio.ActivoServicio;

import java.math.BigDecimal;

/**
 * Prueba de las validaciones de negocio del módulo de activos.
 *
 * <p>Cada caso provoca un error controlado y comprueba que la capa de
 * servicio lo reporte con un mensaje claro. No modifica datos de la base.</p>
 */
public final class PruebaValidaciones {

    private PruebaValidaciones() {
        // Clase de utilidad: no se instancia.
    }

    public static void main(String[] args) {
        ActivoServicio servicio = new ActivoServicio();
        System.out.println("=== PRUEBA DE VALIDACIONES DE NEGOCIO ===");
        System.out.println();

        int casos = 0;

        casos += esperarError("Serial duplicado", "Ya existe un activo con el serial",
                () -> servicio.registrar(activoValido("ACIEL-VAL-001", "SN-LAP-0001", 1, new BigDecimal("100000"))));

        casos += esperarError("Placa con espacios y minúsculas", "solo admite letras mayúsculas",
                () -> servicio.registrar(activoValido("aciel val 001", "JDBC-VAL-001", 1, new BigDecimal("100000"))));

        casos += esperarError("Tipo de activo inexistente", "no existe",
                () -> servicio.registrar(activoValido("ACIEL-VAL-002", "JDBC-VAL-002", 9999, new BigDecimal("100000"))));

        casos += esperarError("Valor negativo", "no puede ser negativo",
                () -> servicio.registrar(activoValido("ACIEL-VAL-003", "JDBC-VAL-003", 1, new BigDecimal("-1"))));

        casos += esperarError("Eliminación de un id inexistente", "No existe un activo con el id",
                () -> servicio.eliminar(999999));

        casos += esperarError("Consulta con id inválido", "debe ser mayor que cero",
                () -> servicio.buscarPorId(0));

        System.out.println();
        System.out.println("[RESUMEN] Casos de validación verificados: " + casos);
        System.out.println("[OK] Todas las validaciones respondieron con el mensaje esperado.");
    }

    private static Activo activoValido(String placa, String serial, long idTipo, BigDecimal valor) {
        Activo activo = new Activo();
        activo.setNumeroPlaca(placa);
        activo.setSerial(serial);
        activo.setIdTipo(idTipo);
        activo.setEstado(EstadoActivo.DISPONIBLE);
        activo.setValor(valor);
        return activo;
    }

    private static int esperarError(String caso, String fragmento, Runnable accion) {
        try {
            accion.run();
            throw new IllegalStateException("El caso '" + caso + "' no generó la excepción esperada.");
        } catch (ValidacionException excepcion) {
            if (!excepcion.getMessage().contains(fragmento)) {
                throw new IllegalStateException(
                        "El mensaje del caso '" + caso + "' no contiene '" + fragmento
                                + "'. Mensaje real: " + excepcion.getMessage());
            }
            System.out.println("[OK] " + caso);
            System.out.println("     Mensaje: " + excepcion.getMessage());
            return 1;
        }
    }
}
