package co.sena.aciel.inventario;

import co.sena.aciel.inventario.modelo.Activo;
import co.sena.aciel.inventario.modelo.EstadoActivo;
import co.sena.aciel.inventario.modelo.TipoActivo;
import co.sena.aciel.inventario.servicio.ActivoServicio;
import co.sena.aciel.inventario.vista.Consola;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Prueba de humo del CRUD completo contra la base de datos real.
 *
 * <p>Inserta un activo de prueba, lo consulta, lo actualiza, lo lista por
 * estado y lo elimina. Al finalizar no deja registros de prueba.</p>
 */
public final class PruebaCrud {

    private static final String SERIAL_PRUEBA = "JDBC-SN-0001";

    private PruebaCrud() {
        // Clase de utilidad: no se instancia.
    }

    public static void main(String[] args) {
        ActivoServicio servicio = new ActivoServicio();
        long id = 0;
        boolean error = false;
        System.out.println("=== PRUEBA CRUD JDBC · MÓDULO DE ACTIVOS ===");
        System.out.println();

        try {
            limpiarRegistroPrevio(servicio);

            List<TipoActivo> tipos = servicio.listarTipos();
            if (tipos.isEmpty()) {
                throw new IllegalStateException("No hay tipos de activo registrados en la base de datos.");
            }
            long idTipo = tipos.stream()
                    .filter(tipo -> tipo.getNombre().equalsIgnoreCase("Laptop"))
                    .map(TipoActivo::getId)
                    .findFirst()
                    .orElse(tipos.get(0).getId());

            System.out.println("[PASO 1] INSERCIÓN");
            Activo nuevo = new Activo();
            nuevo.setNumeroPlaca("ACIEL-JDBC-001");
            nuevo.setSerial(SERIAL_PRUEBA);
            nuevo.setModelo("ThinkPad E14 Gen 5");
            nuevo.setMarca("Lenovo");
            nuevo.setIdTipo(idTipo);
            nuevo.setEstado(EstadoActivo.DISPONIBLE);
            nuevo.setUbicacionFisica("Laboratorio de sistemas");
            nuevo.setFechaCompra(LocalDate.of(2026, 11, 15));
            nuevo.setFechaFinGarantia(LocalDate.of(2028, 11, 15));
            nuevo.setValor(new BigDecimal("4200000.00"));
            nuevo.setObservaciones("Registro creado por la prueba CRUD de la evidencia AA2-EV01.");

            Activo creado = servicio.registrar(nuevo);
            id = creado.getId();
            verificar(id > 0, "El activo debe tener un id generado.");
            System.out.println("[OK] Activo insertado con el id " + id
                    + " y el serial " + creado.getSerial() + ".");

            System.out.println();
            System.out.println("[PASO 2] CONSULTA POR ID");
            Activo consultado = servicio.buscarPorId(id)
                    .orElseThrow(() -> new IllegalStateException("No se encontró el activo insertado."));
            verificar(SERIAL_PRUEBA.equals(consultado.getSerial()),
                    "El serial consultado debe coincidir con el insertado.");
            Consola.imprimirActivo(consultado);

            System.out.println();
            System.out.println("[PASO 3] ACTUALIZACIÓN");
            consultado.setEstado(EstadoActivo.MANTENIMIENTO);
            consultado.setValor(new BigDecimal("3850000.00"));
            consultado.setUbicacionFisica("Laboratorio de sistemas - piso 2");
            consultado.setObservaciones("Activo actualizado por la prueba CRUD.");
            servicio.actualizar(consultado);
            System.out.println("[OK] Estado, valor y ubicación actualizados.");

            System.out.println();
            System.out.println("[PASO 4] CONSULTA DEL REGISTRO ACTUALIZADO");
            Activo actualizado = servicio.buscarPorId(id)
                    .orElseThrow(() -> new IllegalStateException("No se encontró el activo actualizado."));
            verificar(actualizado.getEstado() == EstadoActivo.MANTENIMIENTO,
                    "El estado debe ser Mantenimiento.");
            verificar(actualizado.getValor().compareTo(new BigDecimal("3850000.00")) == 0,
                    "El valor debe ser 3.850.000,00.");
            Consola.imprimirActivo(actualizado);

            System.out.println();
            System.out.println("[PASO 5] LISTADO POR ESTADO (Mantenimiento)");
            List<Activo> mantenimiento = servicio.listarPorEstado(EstadoActivo.MANTENIMIENTO);
            final long idInsertado = id;
            boolean aparece = mantenimiento.stream().anyMatch(activo -> activo.getId() == idInsertado);
            verificar(aparece, "El activo actualizado debe aparecer en el listado por estado.");
            Consola.imprimirActivos(mantenimiento);

            System.out.println();
            System.out.println("[PASO 6] ELIMINACIÓN");
            servicio.eliminar(id);
            System.out.println("[OK] Activo eliminado con el id " + id + ".");
            id = 0;

            System.out.println();
            System.out.println("[PASO 7] VERIFICACIÓN DE LA ELIMINACIÓN");
            verificar(servicio.buscarPorId(actualizado.getId()).isEmpty(),
                    "El activo eliminado no debe existir.");
            System.out.println("[OK] La consulta por id no devuelve el registro eliminado.");

            System.out.println();
            System.out.println("[RESUMEN] Inserción: OK | Consulta: OK | Actualización: OK | Eliminación: OK");
            System.out.println("[OK] Prueba CRUD completada correctamente.");
        } catch (RuntimeException excepcion) {
            System.out.println("[ERROR] " + excepcion.getMessage());
            if (excepcion.getCause() != null) {
                System.out.println("        Causa: " + excepcion.getCause().getMessage());
            }
            error = true;
        } finally {
            if (id > 0) {
                try {
                    servicio.eliminar(id);
                    System.out.println("[LIMPIEZA] Se eliminó el registro de prueba con id " + id + ".");
                } catch (RuntimeException excepcion) {
                    System.out.println("[AVISO] No fue posible limpiar el registro " + id
                            + ": " + excepcion.getMessage());
                }
            }
        }

        if (error) {
            System.exit(1);
        }
    }

    private static void limpiarRegistroPrevio(ActivoServicio servicio) {
        servicio.buscarPorSerial(SERIAL_PRUEBA).ifPresent(activo -> {
            servicio.eliminar(activo.getId());
            System.out.println("[LIMPIEZA] Se eliminó un registro previo con el serial " + SERIAL_PRUEBA + ".");
        });
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalStateException("Falló la verificación: " + mensaje);
        }
    }
}
