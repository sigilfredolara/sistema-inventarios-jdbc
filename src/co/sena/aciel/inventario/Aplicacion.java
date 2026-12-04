package co.sena.aciel.inventario;

import co.sena.aciel.inventario.excepcion.AccesoDatosException;
import co.sena.aciel.inventario.excepcion.ValidacionException;
import co.sena.aciel.inventario.modelo.Activo;
import co.sena.aciel.inventario.modelo.EstadoActivo;
import co.sena.aciel.inventario.servicio.ActivoServicio;
import co.sena.aciel.inventario.vista.Consola;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Punto de entrada del módulo JDBC del Sistema de Inventarios ACIEL.
 *
 * <p>Ofrece un menú de consola con las operaciones de inserción, consulta,
 * actualización y eliminación sobre la tabla {@code activos}.</p>
 */
public final class Aplicacion {

    private final ActivoServicio servicio = new ActivoServicio();
    private final Scanner lector = new Scanner(System.in, StandardCharsets.UTF_8);

    public static void main(String[] args) {
        new Aplicacion().ejecutar();
    }

    private void ejecutar() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  SISTEMA DE INVENTARIOS ACIEL · MÓDULO JDBC DE ACTIVOS");
        System.out.println("  Java 21 · MySQL 8 · Connector/J");
        System.out.println("============================================================");

        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            long opcion = Consola.leerLong(lector, "Seleccione una opción: ");
            try {
                switch ((int) opcion) {
                    case 1 -> listarActivos();
                    case 2 -> buscarActivo();
                    case 3 -> registrarActivo();
                    case 4 -> actualizarActivo();
                    case 5 -> eliminarActivo();
                    case 6 -> listarPorEstado();
                    case 7 -> salir = true;
                    default -> System.out.println("[ERROR] Opción no válida.");
                }
            } catch (ValidacionException | AccesoDatosException excepcion) {
                System.out.println("[ERROR] " + excepcion.getMessage());
                if (excepcion.getCause() != null) {
                    System.out.println("        Causa: " + excepcion.getCause().getMessage());
                }
            }
        }
        System.out.println("Sesión finalizada. ¡Hasta pronto!");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("---------------------------- MENÚ ----------------------------");
        System.out.println("  1. Listar todos los activos");
        System.out.println("  2. Buscar un activo por ID");
        System.out.println("  3. Registrar un activo");
        System.out.println("  4. Actualizar un activo");
        System.out.println("  5. Eliminar un activo");
        System.out.println("  6. Listar activos por estado");
        System.out.println("  7. Salir");
        System.out.println("--------------------------------------------------------------");
    }

    private void listarActivos() {
        List<Activo> activos = servicio.listar();
        System.out.println();
        System.out.println("=== LISTADO DE ACTIVOS ===");
        Consola.imprimirActivos(activos);
    }

    private void buscarActivo() {
        long id = Consola.leerLong(lector, "ID del activo a consultar: ");
        Optional<Activo> activo = servicio.buscarPorId(id);
        System.out.println();
        if (activo.isPresent()) {
            System.out.println("=== ACTIVO ENCONTRADO ===");
            Consola.imprimirActivo(activo.get());
        } else {
            System.out.println("[INFO] No existe un activo con el id " + id + ".");
        }
    }

    private void registrarActivo() {
        System.out.println();
        System.out.println("=== REGISTRAR ACTIVO ===");
        Consola.imprimirTipos(servicio.listarTipos());

        Activo activo = new Activo();
        activo.setNumeroPlaca(Consola.leerTexto(lector, "Número de placa (ej. ACIEL-0011): "));
        activo.setSerial(Consola.leerTexto(lector, "Serial: "));
        activo.setModelo(Consola.leerTexto(lector, "Modelo (opcional): "));
        activo.setMarca(Consola.leerTexto(lector, "Marca (opcional): "));
        activo.setIdTipo(Consola.leerLong(lector, "ID del tipo de activo: "));
        activo.setEstado(Consola.leerEstado(lector));
        activo.setUbicacionFisica(Consola.leerTexto(lector, "Ubicación física (opcional): "));
        activo.setFechaCompra(Consola.leerFecha(lector, "Fecha de compra"));
        activo.setFechaFinGarantia(Consola.leerFecha(lector, "Fecha de fin de garantía"));
        activo.setValor(Consola.leerDecimal(lector, "Valor (opcional): "));
        activo.setObservaciones(Consola.leerTexto(lector, "Observaciones (opcional): "));

        Activo creado = servicio.registrar(activo);
        System.out.println();
        System.out.println("[OK] Activo registrado con el id " + creado.getId() + ".");
    }

    private void actualizarActivo() {
        long id = Consola.leerLong(lector, "ID del activo a actualizar: ");
        Optional<Activo> encontrado = servicio.buscarPorId(id);
        if (encontrado.isEmpty()) {
            System.out.println("[INFO] No existe un activo con el id " + id + ".");
            return;
        }

        Activo activo = encontrado.get();
        System.out.println();
        System.out.println("=== DATOS ACTUALES ===");
        Consola.imprimirActivo(activo);
        System.out.println();
        System.out.println("Presione Enter para conservar el valor actual.");

        activo.setNumeroPlaca(Consola.leerTextoConDefecto(
                lector, "Número de placa", activo.getNumeroPlaca()));
        activo.setSerial(Consola.leerTextoConDefecto(
                lector, "Serial", activo.getSerial()));
        activo.setModelo(Consola.leerTextoConDefecto(
                lector, "Modelo", activo.getModelo() == null ? "" : activo.getModelo()));
        activo.setMarca(Consola.leerTextoConDefecto(
                lector, "Marca", activo.getMarca() == null ? "" : activo.getMarca()));

        Consola.imprimirTipos(servicio.listarTipos());
        activo.setIdTipo(Consola.leerLongConDefecto(
                lector, "ID del tipo de activo", activo.getIdTipo()));
        activo.setEstado(Consola.leerEstadoConDefecto(lector, activo.getEstado()));
        activo.setUbicacionFisica(Consola.leerTextoConDefecto(
                lector, "Ubicación física",
                activo.getUbicacionFisica() == null ? "" : activo.getUbicacionFisica()));
        activo.setFechaCompra(Consola.leerFechaConDefecto(
                lector, "Fecha de compra", activo.getFechaCompra()));
        activo.setFechaFinGarantia(Consola.leerFechaConDefecto(
                lector, "Fecha de fin de garantía", activo.getFechaFinGarantia()));
        activo.setValor(Consola.leerDecimalConDefecto(lector, "Valor", activo.getValor()));
        activo.setObservaciones(Consola.leerTextoConDefecto(
                lector, "Observaciones",
                activo.getObservaciones() == null ? "" : activo.getObservaciones()));

        servicio.actualizar(activo);
        System.out.println();
        System.out.println("[OK] Activo actualizado correctamente.");
    }

    private void eliminarActivo() {
        long id = Consola.leerLong(lector, "ID del activo a eliminar: ");
        Optional<Activo> encontrado = servicio.buscarPorId(id);
        if (encontrado.isEmpty()) {
            System.out.println("[INFO] No existe un activo con el id " + id + ".");
            return;
        }
        System.out.println();
        System.out.println("=== ACTIVO A ELIMINAR ===");
        Consola.imprimirActivo(encontrado.get());
        if (!Consola.confirmar(lector, "¿Confirma la eliminación?")) {
            System.out.println("[INFO] Operación cancelada.");
            return;
        }
        servicio.eliminar(id);
        System.out.println("[OK] Activo eliminado con el id " + id + ".");
    }

    private void listarPorEstado() {
        EstadoActivo estado = Consola.leerEstado(lector);
        List<Activo> activos = servicio.listarPorEstado(estado);
        System.out.println();
        System.out.println("=== ACTIVOS EN ESTADO " + estado.getEtiqueta().toUpperCase() + " ===");
        Consola.imprimirActivos(activos);
    }
}
