package co.sena.aciel.inventario.dao.jdbc;

import co.sena.aciel.inventario.config.ConexionBD;
import co.sena.aciel.inventario.dao.ActivoDao;
import co.sena.aciel.inventario.excepcion.AccesoDatosException;
import co.sena.aciel.inventario.modelo.Activo;
import co.sena.aciel.inventario.modelo.EstadoActivo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del acceso a datos de los activos.
 *
 * <p>Todas las sentencias usan {@link PreparedStatement} para evitar
 * inyección SQL y los recursos se cierran con try-with-resources.</p>
 */
public class ActivoDaoJdbc implements ActivoDao {

    private static final String COLUMNAS = """
            a.id,
            a.numero_placa,
            a.serial,
            a.modelo,
            a.marca,
            a.id_tipo,
            t.nombre AS nombre_tipo,
            a.estado,
            a.ubicacion_fisica,
            a.fecha_compra,
            a.fecha_fin_garantia,
            a.valor,
            a.observaciones,
            a.activo
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO activos (
                numero_placa, serial, modelo, marca, id_tipo, estado,
                ubicacion_fisica, fecha_compra, fecha_fin_garantia, valor,
                observaciones, activo, created_at, updated_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
            """;

    private static final String SQL_BUSCAR_POR_ID = """
            SELECT %s
            FROM activos a
            INNER JOIN tipos_activo t ON t.id = a.id_tipo
            WHERE a.id = ?
            """.formatted(COLUMNAS);

    private static final String SQL_BUSCAR_POR_SERIAL = """
            SELECT %s
            FROM activos a
            INNER JOIN tipos_activo t ON t.id = a.id_tipo
            WHERE a.serial = ?
            LIMIT 1
            """.formatted(COLUMNAS);

    private static final String SQL_LISTAR = """
            SELECT %s
            FROM activos a
            INNER JOIN tipos_activo t ON t.id = a.id_tipo
            ORDER BY a.id
            """.formatted(COLUMNAS);

    private static final String SQL_LISTAR_POR_ESTADO = """
            SELECT %s
            FROM activos a
            INNER JOIN tipos_activo t ON t.id = a.id_tipo
            WHERE a.estado = ?
            ORDER BY a.id
            """.formatted(COLUMNAS);

    private static final String SQL_ACTUALIZAR = """
            UPDATE activos
               SET numero_placa = ?,
                   serial = ?,
                   modelo = ?,
                   marca = ?,
                   id_tipo = ?,
                   estado = ?,
                   ubicacion_fisica = ?,
                   fecha_compra = ?,
                   fecha_fin_garantia = ?,
                   valor = ?,
                   observaciones = ?,
                   activo = ?,
                   updated_at = NOW()
             WHERE id = ?
            """;

    private static final String SQL_ELIMINAR = "DELETE FROM activos WHERE id = ?";

    @Override
    public Activo insertar(Activo activo) {
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(sentencia, activo);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se insertó el activo.");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    activo.setId(claves.getLong(1));
                }
            }
            return activo;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al insertar el activo.", excepcion);
        }
    }

    @Override
    public Optional<Activo> buscarPorId(long id) {
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {

            sentencia.setLong(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al consultar el activo con id " + id + ".", excepcion);
        }
    }

    @Override
    public Optional<Activo> buscarPorSerial(String serial) {
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_SERIAL)) {

            sentencia.setString(1, serial);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al consultar el activo con serial " + serial + ".", excepcion);
        }
    }

    @Override
    public List<Activo> listar() {
        List<Activo> activos = new ArrayList<>();
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                activos.add(mapear(resultado));
            }
            return activos;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al listar los activos.", excepcion);
        }
    }

    @Override
    public List<Activo> listarPorEstado(EstadoActivo estado) {
        List<Activo> activos = new ArrayList<>();
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_POR_ESTADO)) {

            sentencia.setString(1, estado.getEtiqueta());
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    activos.add(mapear(resultado));
                }
            }
            return activos;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al listar los activos por estado.", excepcion);
        }
    }

    @Override
    public boolean actualizar(Activo activo) {
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            asignarParametros(sentencia, activo);
            sentencia.setLong(13, activo.getId());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("Error al actualizar el activo.", excepcion);
        }
    }

    @Override
    public boolean eliminar(long id) {
        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setLong(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException(
                    "No fue posible eliminar el activo. Verifique si tiene asignaciones, "
                            + "mantenimientos o fotografías asociadas.",
                    excepcion);
        }
    }

    private void asignarParametros(PreparedStatement sentencia, Activo activo) throws SQLException {
        sentencia.setString(1, activo.getNumeroPlaca());
        sentencia.setString(2, activo.getSerial());
        asignarTexto(sentencia, 3, activo.getModelo());
        asignarTexto(sentencia, 4, activo.getMarca());
        sentencia.setLong(5, activo.getIdTipo());
        sentencia.setString(6, activo.getEstado().getEtiqueta());
        asignarTexto(sentencia, 7, activo.getUbicacionFisica());
        asignarFecha(sentencia, 8, activo.getFechaCompra());
        asignarFecha(sentencia, 9, activo.getFechaFinGarantia());
        if (activo.getValor() != null) {
            sentencia.setBigDecimal(10, activo.getValor());
        } else {
            sentencia.setNull(10, Types.DECIMAL);
        }
        asignarTexto(sentencia, 11, activo.getObservaciones());
        sentencia.setBoolean(12, activo.isActivo());
    }

    private void asignarTexto(PreparedStatement sentencia, int indice, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            sentencia.setNull(indice, Types.VARCHAR);
        } else {
            sentencia.setString(indice, valor);
        }
    }

    private void asignarFecha(PreparedStatement sentencia, int indice, LocalDate fecha) throws SQLException {
        if (fecha == null) {
            sentencia.setNull(indice, Types.DATE);
        } else {
            sentencia.setDate(indice, Date.valueOf(fecha));
        }
    }

    private Activo mapear(ResultSet resultado) throws SQLException {
        Activo activo = new Activo();
        activo.setId(resultado.getLong("id"));
        activo.setNumeroPlaca(resultado.getString("numero_placa"));
        activo.setSerial(resultado.getString("serial"));
        activo.setModelo(resultado.getString("modelo"));
        activo.setMarca(resultado.getString("marca"));
        activo.setIdTipo(resultado.getLong("id_tipo"));
        activo.setNombreTipo(resultado.getString("nombre_tipo"));
        activo.setEstado(EstadoActivo.desdeEtiqueta(resultado.getString("estado")));
        activo.setUbicacionFisica(resultado.getString("ubicacion_fisica"));

        Date fechaCompra = resultado.getDate("fecha_compra");
        if (fechaCompra != null) {
            activo.setFechaCompra(fechaCompra.toLocalDate());
        }
        Date fechaFinGarantia = resultado.getDate("fecha_fin_garantia");
        if (fechaFinGarantia != null) {
            activo.setFechaFinGarantia(fechaFinGarantia.toLocalDate());
        }

        BigDecimal valor = resultado.getBigDecimal("valor");
        activo.setValor(valor);
        activo.setObservaciones(resultado.getString("observaciones"));
        activo.setActivo(resultado.getBoolean("activo"));
        return activo;
    }
}
