package org.example.main.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Entity
@Table(name = "facturas")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_factura", nullable = false, unique = true, length = 20)
    private String numeroFactura;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @OneToOne
    @JoinColumn(name = "albaran_id", unique = true)
    private Albaran albaran;  // Null si es factura directa

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision = LocalDateTime.now();

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDateTime fechaVencimiento;

    @Column(name = "fecha_modificacion", nullable = false)
    private LocalDateTime fechaModificacion = LocalDateTime.now();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "factura_id")
    private List<LineaFactura> lineas = new ArrayList<>();

    @Column(name = "base_imponible", precision = 12, scale = 2)
    private BigDecimal baseImponible = BigDecimal.ZERO;

    @Column(name = "total_iva", precision = 12, scale = 2)
    private BigDecimal totalIva = BigDecimal.ZERO;

    @Column(name = "total", precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "pagada", nullable = false)
    private Boolean pagada = false;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    // Constructores
    public Factura() {
        this.numeroFactura = generarNumeroFactura();
        this.fechaVencimiento = LocalDateTime.now().plusDays(30);
    }

    public Factura(Cliente cliente) {
        this();
        this.cliente = cliente;
    }

    // Constructor desde albarán
    public Factura(Albaran albaran) {
        this();
        this.albaran = albaran;
        this.cliente = albaran.getCliente();
        this.fechaVencimiento = cliente.getFormaPago() == Cliente.FormaPago.CREDITO ?
                LocalDateTime.now().plusDays(30) : LocalDateTime.now();

        // Copiar líneas del albarán
        for (Albaran.LineaAlbaran lineaAlbaran : albaran.getLineas()) {
            LineaFactura linea = new LineaFactura(
                    lineaAlbaran.getArticulo(),
                    lineaAlbaran.getCantidad(),
                    lineaAlbaran.getPrecioUnitario(),
                    lineaAlbaran.getDescuento()
            );
            linea.setFactura(this);
            lineas.add(linea);
        }

        recalcularTotales();

        // Marcar albarán como facturado
        albaran.setFacturado(true);

        // Actualizar crédito del cliente si es necesario
        if (cliente.getFormaPago() == Cliente.FormaPago.CREDITO) {
            cliente.setCreditoConsumido(cliente.getCreditoConsumido().add(this.total));
        }
    }

    // Método privado para generar número único
    private String generarNumeroFactura() {
        return "F-" + Year.now().getValue() + "-" +
                String.format("%05d", new Random().nextInt(99999));
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Albaran getAlbaran() { return albaran; }
    public void setAlbaran(Albaran albaran) { this.albaran = albaran; }

    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }

    public LocalDateTime getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDateTime fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public List<LineaFactura> getLineas() { return lineas; }
    public void setLineas(List<LineaFactura> lineas) { this.lineas = lineas; }

    public BigDecimal getBaseImponible() { return baseImponible; }
    public void setBaseImponible(BigDecimal baseImponible) { this.baseImponible = baseImponible; }

    public BigDecimal getTotalIva() { return totalIva; }
    public void setTotalIva(BigDecimal totalIva) { this.totalIva = totalIva; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public Boolean isPagada() { return pagada != null ? pagada : false; }
    public void setPagada(Boolean pagada) { this.pagada = pagada; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    // Métodos de negocio
    public void addLinea(LineaFactura linea) {
        linea.setFactura(this);
        linea.setOrden(lineas.size() + 1);
        lineas.add(linea);
        recalcularTotales();
        this.fechaModificacion = LocalDateTime.now();
    }

    public void recalcularTotales() {
        this.baseImponible = lineas.stream()
                .map(LineaFactura::getImporteLinea)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calcular IVA por línea (cada artículo puede tener su propio %)
        this.totalIva = lineas.stream()
                .map(l -> {
                    BigDecimal ivaArticulo = l.getArticulo().getIva();
                    return l.getImporteLinea().multiply(ivaArticulo).divide(new BigDecimal(100));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.total = baseImponible.add(totalIva);
    }

    public void marcarComoPagada() {
        this.pagada = true;
        this.fechaModificacion = LocalDateTime.now();

        // Si estaba a crédito, actualizar crédito consumido
        if (cliente.getFormaPago() == Cliente.FormaPago.CREDITO) {
            cliente.setCreditoConsumido(cliente.getCreditoConsumido().subtract(this.total));
        }
    }

    @Override
    public String toString() {
        return String.format("Factura [id=%d, número=%s, cliente=%s, total=%.2f€, pagada=%s]",
                id, numeroFactura, cliente != null ? cliente.getNombre() : "N/A",
                total, pagada ? "Sí" : "No");
    }

    // Clase interna para Línea de Factura
    @Entity
    @Table(name = "lineas_factura")
    public static class LineaFactura {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id")
        private Long id;

        @ManyToOne
        @JoinColumn(name = "factura_id", nullable = false)
        private Factura factura;

        @ManyToOne
        @JoinColumn(name = "articulo_id", nullable = false)
        private Articulo articulo;

        @Column(name = "cantidad", nullable = false)
        private Integer cantidad;

        @Column(name = "precio_unitario", precision = 10, scale = 2)
        private BigDecimal precioUnitario;

        @Column(name = "descuento", precision = 5, scale = 2)
        private BigDecimal descuento = BigDecimal.ZERO;

        @Column(name = "iva_aplicado", precision = 5, scale = 2)
        private BigDecimal ivaAplicado;

        @Column(name = "importe_linea", precision = 12, scale = 2)
        private BigDecimal importeLinea;

        @Column(name = "orden")
        private Integer orden;

        // Constructores
        public LineaFactura() {}

        public LineaFactura(Articulo articulo, Integer cantidad) {
            this.articulo = articulo;
            this.cantidad = cantidad;
            this.precioUnitario = articulo.getPrecioUnitario();
            this.ivaAplicado = articulo.getIva();
            calcularImporte();
        }

        public LineaFactura(Articulo articulo, Integer cantidad, BigDecimal precioUnitario, BigDecimal descuento) {
            this.articulo = articulo;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.descuento = descuento;
            this.ivaAplicado = articulo.getIva();
            calcularImporte();
        }

        // Getters y Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Factura getFactura() { return factura; }
        public void setFactura(Factura factura) { this.factura = factura; }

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

        public BigDecimal getIvaAplicado() { return ivaAplicado; }
        public void setIvaAplicado(BigDecimal ivaAplicado) { this.ivaAplicado = ivaAplicado; }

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
