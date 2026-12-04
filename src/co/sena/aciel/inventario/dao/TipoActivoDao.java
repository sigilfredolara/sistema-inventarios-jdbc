package co.sena.aciel.inventario.dao;

import co.sena.aciel.inventario.modelo.TipoActivo;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para los tipos de activo.
 */
public interface TipoActivoDao {

    /**
     * Lista los tipos de activo habilitados.
     *
     * @return tipos ordenados por nombre
     */
    List<TipoActivo> listarActivos();

    /**
     * Busca un tipo de activo por su identificador.
     *
     * @param id identificador del tipo
     * @return tipo encontrado, o vacío si no existe
     */
    Optional<TipoActivo> buscarPorId(long id);
}
