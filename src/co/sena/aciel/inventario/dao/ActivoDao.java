package co.sena.aciel.inventario.dao;

import co.sena.aciel.inventario.modelo.Activo;
import co.sena.aciel.inventario.modelo.EstadoActivo;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad {@link Activo}.
 */
public interface ActivoDao {

    /**
     * Inserta un activo y devuelve el objeto con el identificador generado.
     *
     * @param activo datos del activo
     * @return activo insertado
     */
    Activo insertar(Activo activo);

    /**
     * Busca un activo por su identificador.
     *
     * @param id identificador del activo
     * @return activo encontrado, o vacío si no existe
     */
    Optional<Activo> buscarPorId(long id);

    /**
     * Busca un activo por su número de serial.
     *
     * @param serial serial del activo
     * @return activo encontrado, o vacío si no existe
     */
    Optional<Activo> buscarPorSerial(String serial);

    /**
     * Lista todos los activos ordenados por identificador.
     *
     * @return lista de activos
     */
    List<Activo> listar();

    /**
     * Lista los activos que se encuentran en un estado determinado.
     *
     * @param estado estado del activo
     * @return lista de activos
     */
    List<Activo> listarPorEstado(EstadoActivo estado);

    /**
     * Actualiza los datos de un activo existente.
     *
     * @param activo activo con los nuevos datos
     * @return {@code true} si se actualizó al menos una fila
     */
    boolean actualizar(Activo activo);

    /**
     * Elimina físicamente un activo por su identificador.
     *
     * @param id identificador del activo
     * @return {@code true} si se eliminó al menos una fila
     */
    boolean eliminar(long id);
}
