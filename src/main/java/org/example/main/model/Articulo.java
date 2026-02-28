package org.example.main.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "articulos")
public class Articulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "codigo", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "descripcion", nullable = false, length = 100)
    private String descripcion;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "iva", nullable = false, precision = 5, scale = 2)
    private BigDecimal iva = new BigDecimal("21.00");

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion = LocalDateTime.now();

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    // Constructores
    public Articulo() {}

    public Articulo(String codigo, String descripcion, BigDecimal precioUnitario) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.stock = 0;
        this.activo = true;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaModificacion = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo != null) {
            this.codigo = codigo.trim().toUpperCase();
        }
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario != null ? precioUnitario : BigDecimal.ZERO;
    }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) {
        this.stock = stock != null ? stock : 0;
    }

    public BigDecimal getIva() { return iva; }
    public void setIva(BigDecimal iva) {
        this.iva = iva != null ? iva : new BigDecimal("21.00");
    }

    public Boolean isActivo() { return activo != null ? activo : true; }
    public void setActivo(Boolean activo) { this.activo = activo != null ? activo : true; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    // Métodos de negocio
    public BigDecimal getPrecioConIva() {
        return precioUnitario.multiply(BigDecimal.ONE.add(iva.divide(new BigDecimal(100))));
    }

    public boolean hayStock(Integer cantidad) {
        return this.stock >= cantidad;
    }

    public void reducirStock(Integer cantidad) {
        if (hayStock(cantidad)) {
            this.stock -= cantidad;
            this.fechaModificacion = LocalDateTime.now();
        } else {
            throw new RuntimeException("Stock insuficiente. Disponible: " + stock + ", solicitado: " + cantidad);
        }
    }

    public void aumentarStock(Integer cantidad) {
        this.stock += cantidad;
        this.fechaModificacion = LocalDateTime.now();
    }

    public static boolean validarCodigo(String codigo) {
        return codigo != null && !codigo.trim().isEmpty() && codigo.matches("^[A-Z0-9-]{3,20}$");
    }

    @Override
    public String toString() {
        return String.format("Artículo [id=%d, código=%s, descripción=%s, precio=%.2f€, stock=%d, activo=%s]",
                id, codigo, descripcion, precioUnitario, stock, activo ? "Sí" : "No");
    }
}
