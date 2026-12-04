package co.sena.aciel.inventario.config;

import co.sena.aciel.inventario.excepcion.AccesoDatosException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexiones JDBC para la base de datos MySQL del sistema ACIEL.
 *
 * <p>La configuración se resuelve en este orden: variable de entorno,
 * archivo {@code config/db.properties} y valor predeterminado. De esta forma
 * las credenciales no se escriben en el código fuente ni se versionan.</p>
 */
public final class ConexionBD {

    private static final String RUTA_CONFIGURACION = "config/db.properties";
    private static final String URL_PREDETERMINADA =
            "jdbc:mysql://127.0.0.1:3306/sistema_inventarios"
                    + "?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=America/Bogota&characterEncoding=UTF-8";
    private static final String USUARIO_PREDETERMINADO = "inventario";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException excepcion) {
            throw new ExceptionInInitializerError(
                    "No se encontró el driver JDBC de MySQL. "
                            + "Verifique que mysql-connector-j esté en la carpeta lib.");
        }
    }

    private ConexionBD() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * Abre una conexión nueva con la base de datos.
     *
     * @return conexión JDBC activa
     * @throws AccesoDatosException si no es posible conectar
     */
    public static Connection abrir() {
        Properties propiedades = cargarPropiedades();
        String url = obtener("ACIEL_DB_URL", propiedades.getProperty("db.url"), URL_PREDETERMINADA);
        String usuario = obtener("ACIEL_DB_USUARIO", propiedades.getProperty("db.usuario"), USUARIO_PREDETERMINADO);
        String clave = obtener("ACIEL_DB_CLAVE", propiedades.getProperty("db.clave"), null);

        try {
            DriverManager.setLoginTimeout(5);
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException excepcion) {
            throw new AccesoDatosException(
                    "No fue posible conectar con la base de datos. "
                            + "Revise el archivo config/db.properties y que MySQL esté en ejecución.",
                    excepcion);
        }
    }

    /**
     * Comprueba que la conexión sea válida y la cierra de inmediato.
     */
    public static void probarConexion() {
        try (Connection conexion = abrir()) {
            if (!conexion.isValid(5)) {
                throw new AccesoDatosException("La conexión JDBC no es válida.");
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No fue posible validar la conexión JDBC.", excepcion);
        }
    }

    private static Properties cargarPropiedades() {
        Properties propiedades = new Properties();
        Path ruta = Path.of(RUTA_CONFIGURACION);
        if (!Files.isRegularFile(ruta)) {
            return propiedades;
        }
        try (Reader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            propiedades.load(lector);
            return propiedades;
        } catch (IOException excepcion) {
            throw new AccesoDatosException(
                    "No fue posible leer el archivo de configuración " + RUTA_CONFIGURACION,
                    excepcion);
        }
    }

    private static String obtener(String variableEntorno, String valorPropiedad, String valorPredeterminado) {
        String variable = System.getenv(variableEntorno);
        if (variable != null && !variable.isBlank()) {
            return variable;
        }
        if (valorPropiedad != null && !valorPropiedad.isBlank()) {
            return valorPropiedad;
        }
        if (valorPredeterminado != null && !valorPredeterminado.isBlank()) {
            return valorPredeterminado;
        }
        throw new AccesoDatosException(
                "Falta la credencial " + variableEntorno
                        + ". Configúrela en config/db.properties o en una variable de entorno.");
    }
}
