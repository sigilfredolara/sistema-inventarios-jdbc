package co.sena.aciel.inventario.vista;

import co.sena.aciel.inventario.modelo.Activo;
import co.sena.aciel.inventario.modelo.EstadoActivo;
import co.sena.aciel.inventario.modelo.TipoActivo;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Utilidades de entrada y salida para la aplicación de consola.
 */
public final class Consola {

    private static final NumberFormat FORMATO_MONEDA =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));

    private Consola() {
        // Clase de utilidad: no se instancia.
    }

    public static String leerTexto(Scanner lector, String mensaje) {
        System.out.print(mensaje);
        return lector.nextLine();
    }

    public static String leerTextoConDefecto(Scanner lector, String mensaje, String valorActual) {
        System.out.print(mensaje + " [" + valorActual + "]: ");
        String valor = lector.nextLine().trim();
        return valor.isEmpty() ? valorActual : valor;
    }

    public static long leerLong(Scanner lector, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = lector.nextLine().trim();
            try {
                return Long.parseLong(valor);
            } catch (NumberFormatException excepcion) {
                System.out.println("[ERROR] Debe ingresar un número entero.");
            }
        }
    }

    public static long leerLongConDefecto(Scanner lector, String mensaje, long valorActual) {
        System.out.print(mensaje + " [" + valorActual + "]: ");
        String valor = lector.nextLine().trim();
        if (valor.isEmpty()) {
            return valorActual;
        }
        try {
            return Long.parseLong(valor);
        } catch (NumberFormatException excepcion) {
            System.out.println("[ERROR] Valor no válido; se conserva " + valorActual + ".");
            return valorActual;
        }
    }

    public static BigDecimal leerDecimal(Scanner lector, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = lector.nextLine().trim();
            if (valor.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(valor);
            } catch (NumberFormatException excepcion) {
                try {
                    return new BigDecimal(valor.replace(".", "").replace(',', '.'));
                } catch (NumberFormatException segundaExcepcion) {
                    System.out.println("[ERROR] Debe ingresar un valor numérico. Ejemplo: 3500000");
                }
            }
        }
    }

    public static BigDecimal leerDecimalConDefecto(Scanner lector, String mensaje, BigDecimal valorActual) {
        System.out.print(mensaje + " [" + (valorActual == null ? "sin valor" : valorActual) + "]: ");
        String valor = lector.nextLine().trim();
        if (valor.isEmpty()) {
            return valorActual;
        }
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException excepcion) {
            try {
                return new BigDecimal(valor.replace(".", "").replace(',', '.'));
            } catch (NumberFormatException segundaExcepcion) {
                System.out.println("[ERROR] Valor no válido; se conserva el anterior.");
                return valorActual;
            }
        }
    }

    public static LocalDate leerFecha(Scanner lector, String mensaje) {
        while (true) {
            System.out.print(mensaje + " (AAAA-MM-DD, Enter para omitir): ");
            String valor = lector.nextLine().trim();
            if (valor.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException excepcion) {
                System.out.println("[ERROR] Formato de fecha no válido. Use AAAA-MM-DD.");
            }
        }
    }

    public static LocalDate leerFechaConDefecto(Scanner lector, String mensaje, LocalDate valorActual) {
        System.out.print(mensaje + " [" + (valorActual == null ? "sin fecha" : valorActual)
                + ", Enter para conservar]: ");
        String valor = lector.nextLine().trim();
        if (valor.isEmpty()) {
            return valorActual;
        }
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException excepcion) {
            System.out.println("[ERROR] Fecha no válida; se conserva la anterior.");
            return valorActual;
        }
    }

    public static EstadoActivo leerEstado(Scanner lector) {
        return leerEstadoConDefecto(lector, null);
    }

    public static EstadoActivo leerEstadoConDefecto(Scanner lector, EstadoActivo valorActual) {
        System.out.println("Estados: 1) Disponible  2) Asignado  3) Mantenimiento  4) De baja");
        while (true) {
            String defecto = valorActual == null ? "" : " [" + valorActual + "]";
            System.out.print("Seleccione el estado" + defecto + ": ");
            String valor = lector.nextLine().trim();
            if (valor.isEmpty() && valorActual != null) {
                return valorActual;
            }
            switch (valor) {
                case "1" -> {
                    return EstadoActivo.DISPONIBLE;
                }
                case "2" -> {
                    return EstadoActivo.ASIGNADO;
                }
                case "3" -> {
                    return EstadoActivo.MANTENIMIENTO;
                }
                case "4" -> {
                    return EstadoActivo.DE_BAJA;
                }
                default -> System.out.println("[ERROR] Opción de estado no válida.");
            }
        }
    }

    public static boolean confirmar(Scanner lector, String mensaje) {
        System.out.print(mensaje + " (s/n): ");
        String valor = lector.nextLine().trim();
        return valor.equalsIgnoreCase("s") || valor.equalsIgnoreCase("si") || valor.equalsIgnoreCase("sí");
    }

    public static void imprimirTipos(List<TipoActivo> tipos) {
        System.out.println("Tipos de activo disponibles:");
        for (TipoActivo tipo : tipos) {
            System.out.printf("  %2d) %s%n", tipo.getId(), tipo.getNombre());
        }
    }

    public static void imprimirActivos(List<Activo> activos) {
        if (activos.isEmpty()) {
            System.out.println("[INFO] No hay activos para mostrar.");
            return;
        }
        System.out.printf("%-4s %-16s %-18s %-14s %-14s %16s%n",
                "ID", "PLACA", "SERIAL", "TIPO", "ESTADO", "VALOR");
        System.out.println("-".repeat(88));
        for (Activo activo : activos) {
            System.out.printf("%-4d %-16s %-18s %-14s %-14s %16s%n",
                    activo.getId(),
                    recortar(activo.getNumeroPlaca(), 16),
                    recortar(activo.getSerial(), 18),
                    recortar(activo.getNombreTipo(), 14),
                    recortar(activo.getEstado().getEtiqueta(), 14),
                    formatearValor(activo.getValor()));
        }
        System.out.println("-".repeat(88));
        System.out.println("Total de registros: " + activos.size());
    }

    public static void imprimirActivo(Activo activo) {
        System.out.println("  ID                : " + activo.getId());
        System.out.println("  Número de placa   : " + activo.getNumeroPlaca());
        System.out.println("  Serial            : " + activo.getSerial());
        System.out.println("  Tipo              : " + activo.getNombreTipo());
        System.out.println("  Modelo            : " + valorONulo(activo.getModelo()));
        System.out.println("  Marca             : " + valorONulo(activo.getMarca()));
        System.out.println("  Estado            : " + activo.getEstado());
        System.out.println("  Ubicación física  : " + valorONulo(activo.getUbicacionFisica()));
        System.out.println("  Fecha de compra   : " + valorONulo(activo.getFechaCompra()));
        System.out.println("  Fin de garantía   : " + valorONulo(activo.getFechaFinGarantia()));
        System.out.println("  Valor             : " + formatearValor(activo.getValor()));
        System.out.println("  Observaciones     : " + valorONulo(activo.getObservaciones()));
        System.out.println("  Habilitado        : " + (activo.isActivo() ? "Sí" : "No"));
    }

    public static String formatearValor(BigDecimal valor) {
        return valor == null ? "-" : FORMATO_MONEDA.format(valor);
    }

    private static String valorONulo(Object valor) {
        return valor == null ? "-" : String.valueOf(valor);
    }

    private static String recortar(String texto, int ancho) {
        if (texto == null) {
            return "-";
        }
        return texto.length() <= ancho ? texto : texto.substring(0, ancho - 1) + "…";
    }
}
