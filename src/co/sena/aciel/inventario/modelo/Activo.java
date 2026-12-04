package co.sena.aciel.inventario.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa un activo fijo del inventario de ACIEL.
 *
 * <p>Los atributos corresponden a las columnas de la tabla
 * {@code activos} utilizadas por el módulo JDBC. El nombre del tipo se
 * conserva solo para presentación y no se persiste en esta clase.</p>
 */
public class Activo {

    private long id;
    private String numeroPlaca;
    private String serial;
    private String modelo;
    private String marca;
    private long idTipo;
    private String nombreTipo;
    private EstadoActivo estado;
    private String ubicacionFisica;
    private LocalDate fechaCompra;
    private LocalDate fechaFinGarantia;
    private BigDecimal valor;
    private String observaciones;
    private boolean activo = true;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNumeroPlaca() {
        return numeroPlaca;
    }

    public void setNumeroPlaca(String numeroPlaca) {
        this.numeroPlaca = numeroPlaca;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public long getIdTipo() {
        return idTipo;
    }

    public void setIdTipo(long idTipo) {
        this.idTipo = idTipo;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    public EstadoActivo getEstado() {
        return estado;
    }

    public void setEstado(EstadoActivo estado) {
        this.estado = estado;
    }

    public String getUbicacionFisica() {
        return ubicacionFisica;
    }

    public void setUbicacionFisica(String ubicacionFisica) {
        this.ubicacionFisica = ubicacionFisica;
    }

    public LocalDate getFechaCompra() {
        return fechaCompra;
    }

    public void setFechaCompra(LocalDate fechaCompra) {
        this.fechaCompra = fechaCompra;
    }

    public LocalDate getFechaFinGarantia() {
        return fechaFinGarantia;
    }

    public void setFechaFinGarantia(LocalDate fechaFinGarantia) {
        this.fechaFinGarantia = fechaFinGarantia;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Devuelve una descripción corta del activo para los listados de consola.
     *
     * @return placa, serial y nombre del tipo
     */
    public String getDescripcionCorta() {
        String tipo = nombreTipo == null ? String.valueOf(idTipo) : nombreTipo;
        return numeroPlaca + " | " + serial + " | " + tipo;
    }

    @Override
    public String toString() {
        return "Activo{"
                + "id=" + id
                + ", numeroPlaca='" + numeroPlaca + '\''
                + ", serial='" + serial + '\''
                + ", tipo=" + (nombreTipo == null ? idTipo : nombreTipo)
                + ", estado=" + estado
                + ", valor=" + valor
                + '}';
    }
}
