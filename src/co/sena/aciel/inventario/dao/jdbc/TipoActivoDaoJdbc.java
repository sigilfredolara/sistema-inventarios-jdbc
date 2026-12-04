package co.sena.aciel.inventario.dao.jdbc;

import co.sena.aciel.inventario.config.ConexionBD;
import co.sena.aciel.inventario.dao.TipoActivoDao;
import co.sena.aciel.inventario.excepcion.AccesoDatosException;
import co.sena.aciel.inventario.modelo.TipoActivo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del catálogo de tipos de activo.
 */
public class TipoActivoDaoJdbc implements TipoActivoDao {

    private static final String SQL_LISTAR =
            "SELECT id, nombre, activo FROM tipos_activo WHERE activo = 1 ORDER BY nombre";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, nombre, activo FROM tipos_activo WHERE id = ?";

    @Override
    public List<TipoActivo> listarActivos() {
        List<TipoActivo> tipos = new ArrayList<>();
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                tipos.add(new TipoActivo(
                        resultado.getLong("id"),
                        resultado.getString("nombre"),
                        resultado.getBoolean("activo")));
            }
            return tipos;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al listar los tipos de activo.", excepcion);
        }
    }

    @Override
    public Optional<TipoActivo> buscarPorId(long id) {
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {

            sentencia.setLong(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(new TipoActivo(
                            resultado.getLong("id"),
                            resultado.getString("nombre"),
                            resultado.getBoolean("activo")));
                }
                return Optional.empty();
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al consultar el tipo de activo con id " + id + ".", excepcion);
        }
    }
}
