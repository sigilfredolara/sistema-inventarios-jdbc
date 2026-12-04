package co.sena.aciel.inventario;

import co.sena.aciel.inventario.config.ConexionBD;
import co.sena.aciel.inventario.excepcion.AccesoDatosException;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Comprueba la conexión JDBC y muestra los metadatos de la base de datos.
 */
public final class DiagnosticoBD {

    private DiagnosticoBD() {
        // Clase de utilidad: no se instancia.
    }

    public static void main(String[] args) {
        System.out.println("=== DIAGNÓSTICO DE CONEXIÓN JDBC ===");
        try (Connection conexion = ConexionBD.abrir()) {
            DatabaseMetaData metadatos = conexion.getMetaData();
            System.out.println("Driver           : " + metadatos.getDriverName()
                    + " " + metadatos.getDriverVersion());
            System.out.println("Producto         : " + metadatos.getDatabaseProductName()
                    + " " + metadatos.getDatabaseProductVersion());
            System.out.println("URL JDBC         : " + metadatos.getURL());
            System.out.println("Usuario          : " + metadatos.getUserName());
            System.out.println("Catálogo         : " + conexion.getCatalog());
            System.out.println("Auto-commit      : " + conexion.getAutoCommit());
            System.out.println("Aislamiento      : " + nombreAislamiento(conexion.getTransactionIsolation()));
            System.out.println("Conexión válida  : " + conexion.isValid(5));
            System.out.println("Activos          : " + contar(conexion, "activos") + " registros");
            System.out.println("Tipos de activo  : " + contar(conexion, "tipos_activo") + " registros");
            System.out.println("[OK] Conexión JDBC establecida correctamente.");
        } catch (SQLException | AccesoDatosException excepcion) {
            System.out.println("[ERROR] " + excepcion.getMessage());
            System.exit(1);
        }
    }

    private static long contar(Connection conexion, String tabla) throws SQLException {
        try (Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return resultado.next() ? resultado.getLong(1) : 0L;
        }
    }

    private static String nombreAislamiento(int nivel) {
        return switch (nivel) {
            case Connection.TRANSACTION_NONE -> "Sin transacciones";
            case Connection.TRANSACTION_READ_UNCOMMITTED -> "Lectura no confirmada";
            case Connection.TRANSACTION_READ_COMMITTED -> "Lectura confirmada";
            case Connection.TRANSACTION_REPEATABLE_READ -> "Lectura repetible";
            case Connection.TRANSACTION_SERIALIZABLE -> "Serializable";
            default -> String.valueOf(nivel);
        };
    }
}
