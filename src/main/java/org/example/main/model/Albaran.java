package org.example.main.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Entity
@Table(name = "albaranes")
public class Albaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_albaran", nullable = false, unique = true, length = 20)
    private String numeroAlbaran;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision = LocalDateTime.now();

    @Column(name = "fecha_modificacion", nullable = false)
    private LocalDateTime fechaModificacion = LocalDateTime.now();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "albaran_id")
    private List<LineaAlbaran> lineas = new ArrayList<>();

    @Column(name = "base_imponible", precision = 12, scale = 2)
    private BigDecimal baseImponible = BigDecimal.ZERO;

    @Column(name = "total_iva", precision = 12, scale = 2)
    private BigDecimal totalIva = BigDecimal.ZERO;

    @Column(name = "total", precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "facturado", nullable = false)
    private Boolean facturado = false;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    // Constructores
    public Albaran() {
        this.numeroAlbaran = generarNumeroAlbaran();
    }

    public Albaran(Cliente cliente) {
        this();
        this.cliente = cliente;
    }

    // Método privado para generar número único
    private String generarNumeroAlbaran() {
        return "AL-" + Year.now().getValue() + "-" +
                String.format("%05d", new Random().nextInt(99999));
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroAlbaran() { return numeroAlbaran; }
    public void setNumeroAlbaran(String numeroAlbaran) { this.numeroAlbaran = numeroAlbaran; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }

    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public List<LineaAlbaran> getLineas() { return lineas; }
    public void setLineas(List<LineaAlbaran> lineas) { this.lineas = lineas; }

    public BigDecimal getBaseImponible() { return baseImponible; }
    public void setBaseImponible(BigDecimal baseImponible) { this.baseImponible = baseImponible; }

    public BigDecimal getTotalIva() { return totalIva; }
    public void setTotalIva(BigDecimal totalIva) { this.totalIva = totalIva; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public Boolean isFacturado() { return facturado != null ? facturado : false; }
    public void setFacturado(Boolean facturado) { this.facturado = facturado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    // Métodos de negocio
    public void addLinea(LineaAlbaran linea) {
        linea.setAlbaran(this);
        linea.setOrden(lineas.size() + 1);
        lineas.add(linea);
        recalcularTotales();
        this.fechaModificacion = LocalDateTime.now();
    }

    public void removeLinea(LineaAlbaran linea) {
        lineas.remove(linea);
        // Reordenar
        for (int i = 0; i < lineas.size(); i++) {
            lineas.get(i).setOrden(i + 1);
        }
        recalcularTotales();
        this.fechaModificacion = LocalDateTime.now();
    }

    public void recalcularTotales() {
        this.baseImponible = lineas.stream()
                .map(LineaAlbaran::getImporteLinea)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Simplificación: IVA 21% sobre base
        this.totalIva = baseImponible.multiply(new BigDecimal("0.21"));
        this.total = baseImponible.add(totalIva);
    }

    @Override
    public String toString() {
        return String.format("Albarán [id=%d, número=%s, cliente=%s, total=%.2f€, facturado=%s]",
                id, numeroAlbaran, cliente != null ? cliente.getNombre() : "N/A",
                total, facturado ? "Sí" : "No");
    }

    // Clase interna para Línea de Albarán
    @Entity
    @Table(name = "lineas_albaran")
    public static class LineaAlbaran {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id")
        private Long id;

        @ManyToOne
        @JoinColumn(name = "albaran_id", nullable = false)
        private Albaran albaran;

        @ManyToOne
        @JoinColumn(name = "articulo_id", nullable = false)
        private Articulo articulo;

        @Column(name = "cantidad", nullable = false)
        private Integer cantidad;

        @Column(name = "precio_unitario", precision = 10, scale = 2)
        private BigDecimal precioUnitario;

        @Column(name = "descuento", precision = 5, scale = 2)
        private BigDecimal descuento = BigDecimal.ZERO;

        @Column(name = "importe_linea", precision = 12, scale = 2)
        private BigDecimal importeLinea;

        @Column(name = "orden")
        private Integer orden;

        // Constructores
        public LineaAlbaran() {}

        public LineaAlbaran(Articulo articulo, Integer cantidad) {
            this.articulo = articulo;
            this.cantidad = cantidad;
            this.precioUnitario = articulo.getPrecioUnitario();
            calcularImporte();
        }

        // Getters y Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Albaran getAlbaran() { return albaran; }
        public void setAlbaran(Albaran albaran) { this.albaran = albaran; }

        public Articulo getArticulo() { return articulo; }
        public void setArticulo(Articulo articulo) { this.articulo = articulo; }

        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
            calcularImporte();
        }

        public BigDecimal getPrecioUnitario() { return precioUnitario; }
        public void setPrecioUnitario(BigDecimal precioUnitario) {
            this.precioUnitario = precioUnitario;
            calcularImporte();
        }

        public BigDecimal getDescuento() { return descuento; }
        public void setDescuento(BigDecimal descuento) {
            this.descuento = descuento != null ? descuento : BigDecimal.ZERO;
            calcularImporte();
        }

        public BigDecimal getImporteLinea() { return importeLinea; }
        public void setImporteLinea(BigDecimal importeLinea) { this.importeLinea = importeLinea; }

        public Integer getOrden() { return orden; }
        public void setOrden(Integer orden) { this.orden = orden; }

        // Método de negocio
        private void calcularImporte() {
            if (cantidad != null && precioUnitario != null) {
                BigDecimal subtotal = precioUnitario.multiply(new BigDecimal(cantidad));
                BigDecimal descuentoAplicado = subtotal.multiply(descuento).divide(new BigDecimal(100));
                this.importeLinea = subtotal.subtract(descuentoAplicado);
            }
        }

        @Override
        public String toString() {
            return String.format("Línea [%d x %s = %.2f€]",
                    cantidad, articulo != null ? articulo.getDescripcion() : "?", importeLinea);
        }
    }
}
