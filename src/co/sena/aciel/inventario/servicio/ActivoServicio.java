package co.sena.aciel.inventario.servicio;

import co.sena.aciel.inventario.dao.ActivoDao;
import co.sena.aciel.inventario.dao.TipoActivoDao;
import co.sena.aciel.inventario.dao.jdbc.ActivoDaoJdbc;
import co.sena.aciel.inventario.dao.jdbc.TipoActivoDaoJdbc;
import co.sena.aciel.inventario.excepcion.AccesoDatosException;
import co.sena.aciel.inventario.excepcion.ValidacionException;
import co.sena.aciel.inventario.modelo.Activo;
import co.sena.aciel.inventario.modelo.EstadoActivo;
import co.sena.aciel.inventario.modelo.TipoActivo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio del módulo de activos.
 *
 * <p>La capa de servicio valida los datos antes de llegar a la capa JDBC y
 * concentra las comprobaciones de unicidad y existencia.</p>
 */
public class ActivoServicio {

    private static final int LONGITUD_MAXIMA_PLACA = 50;
    private static final int LONGITUD_MAXIMA_SERIAL = 100;
    private static final int LONGITUD_MAXIMA_MODELO = 100;
    private static final int LONGITUD_MAXIMA_MARCA = 100;
    private static final int LONGITUD_MAXIMA_UBICACION = 200;
    private static final int LONGITUD_MAXIMA_OBSERVACIONES = 500;

    private final ActivoDao activoDao;
    private final TipoActivoDao tipoActivoDao;

    public ActivoServicio() {
        this(new ActivoDaoJdbc(), new TipoActivoDaoJdbc());
    }

    public ActivoServicio(ActivoDao activoDao, TipoActivoDao tipoActivoDao) {
        this.activoDao = activoDao;
        this.tipoActivoDao = tipoActivoDao;
    }

    /**
     * Registra un activo nuevo.
     *
     * @param activo datos del activo
     * @return activo con el identificador asignado
     */
    public Activo registrar(Activo activo) {
        validarDatos(activo, false);
        if (activoDao.buscarPorSerial(activo.getSerial()).isPresent()) {
            throw new ValidacionException(
                    "Ya existe un activo con el serial " + activo.getSerial() + ".");
        }
        return activoDao.insertar(activo);
    }

    /**
     * Actualiza un activo existente.
     *
     * @param activo activo con los nuevos datos
     * @return activo actualizado
     */
    public Activo actualizar(Activo activo) {
        validarDatos(activo, true);
        if (activoDao.buscarPorId(activo.getId()).isEmpty()) {
            throw new ValidacionException("No existe un activo con el id " + activo.getId() + ".");
        }
        Optional<Activo> activoConSerial = activoDao.buscarPorSerial(activo.getSerial());
        if (activoConSerial.isPresent() && activoConSerial.get().getId() != activo.getId()) {
            throw new ValidacionException(
                    "El serial " + activo.getSerial() + " ya está asignado a otro activo.");
        }
        if (!activoDao.actualizar(activo)) {
            throw new AccesoDatosException("No fue posible actualizar el activo.");
        }
        return activo;
    }

    /**
     * Elimina un activo por su identificador.
     *
     * @param id identificador del activo
     */
    public void eliminar(long id) {
        if (id <= 0) {
            throw new ValidacionException("El id del activo debe ser mayor que cero.");
        }
        if (activoDao.buscarPorId(id).isEmpty()) {
            throw new ValidacionException("No existe un activo con el id " + id + ".");
        }
        if (!activoDao.eliminar(id)) {
            throw new AccesoDatosException("No fue posible eliminar el activo con id " + id + ".");
        }
    }

    public Optional<Activo> buscarPorId(long id) {
        if (id <= 0) {
            throw new ValidacionException("El id del activo debe ser mayor que cero.");
        }
        return activoDao.buscarPorId(id);
    }

    public Optional<Activo> buscarPorSerial(String serial) {
        if (serial == null || serial.isBlank()) {
            throw new ValidacionException("El serial es obligatorio para la búsqueda.");
        }
        return activoDao.buscarPorSerial(serial.trim());
    }

    public List<Activo> listar() {
        return activoDao.listar();
    }

    public List<Activo> listarPorEstado(EstadoActivo estado) {
        if (estado == null) {
            throw new ValidacionException("El estado es obligatorio para el filtro.");
        }
        return activoDao.listarPorEstado(estado);
    }

    public List<TipoActivo> listarTipos() {
        return tipoActivoDao.listarActivos();
    }

    private void validarDatos(Activo activo, boolean exigirId) {
        if (activo == null) {
            throw new ValidacionException("Los datos del activo son obligatorios.");
        }
        if (exigirId && activo.getId() <= 0) {
            throw new ValidacionException("El id del activo debe ser mayor que cero.");
        }

        activo.setNumeroPlaca(normalizarPlaca(activo.getNumeroPlaca()));
        activo.setSerial(normalizarTexto(activo.getSerial()));
        validarLongitud(activo.getNumeroPlaca(), LONGITUD_MAXIMA_PLACA, "número de placa");
        validarLongitud(activo.getSerial(), LONGITUD_MAXIMA_SERIAL, "serial");

        if (!activo.getNumeroPlaca().matches("[A-Z0-9-]+")) {
            throw new ValidacionException(
                    "El número de placa solo admite letras mayúsculas, números y guiones.");
        }
        if (activo.getIdTipo() <= 0) {
            throw new ValidacionException("Debe seleccionar un tipo de activo válido.");
        }
        if (tipoActivoDao.buscarPorId(activo.getIdTipo()).isEmpty()) {
            throw new ValidacionException(
                    "El tipo de activo con id " + activo.getIdTipo() + " no existe.");
        }
        if (activo.getEstado() == null) {
            throw new ValidacionException("El estado del activo es obligatorio.");
        }
        if (activo.getValor() != null) {
            if (activo.getValor().signum() < 0) {
                throw new ValidacionException("El valor del activo no puede ser negativo.");
            }
            activo.setValor(activo.getValor().setScale(2, RoundingMode.HALF_UP));
        }
        if (activo.getFechaCompra() != null
                && activo.getFechaFinGarantia() != null
                && activo.getFechaFinGarantia().isBefore(activo.getFechaCompra())) {
            throw new ValidacionException(
                    "La fecha de fin de garantía no puede ser anterior a la fecha de compra.");
        }

        activo.setModelo(normalizarOpcional(activo.getModelo(), LONGITUD_MAXIMA_MODELO, "modelo"));
        activo.setMarca(normalizarOpcional(activo.getMarca(), LONGITUD_MAXIMA_MARCA, "marca"));
        activo.setUbicacionFisica(normalizarOpcional(
                activo.getUbicacionFisica(), LONGITUD_MAXIMA_UBICACION, "ubicación física"));
        activo.setObservaciones(normalizarOpcional(
                activo.getObservaciones(), LONGITUD_MAXIMA_OBSERVACIONES, "observaciones"));
    }

    private String normalizarPlaca(String valor) {
        String texto = normalizarTexto(valor);
        if (texto.isEmpty()) {
            throw new ValidacionException("El número de placa es obligatorio.");
        }
        return texto.toUpperCase();
    }

    private String normalizarTexto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarOpcional(String valor, int longitudMaxima, String campo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String texto = valor.trim();
        if (texto.length() > longitudMaxima) {
            throw new ValidacionException(
                    "El campo " + campo + " supera la longitud máxima de " + longitudMaxima + " caracteres.");
        }
        return texto;
    }

    private void validarLongitud(String valor, int longitudMaxima, String campo) {
        if (valor == null || valor.isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        if (valor.length() > longitudMaxima) {
            throw new ValidacionException(
                    "El campo " + campo + " supera la longitud máxima de " + longitudMaxima + " caracteres.");
        }
    }
}
