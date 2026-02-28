package org.example.main.model;

import org.hibernate.annotations.Type;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "dni", nullable = false, unique = true, length = 9)
    private String dni;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "direccion", nullable = false, length = 50)
    private String direccion;

    @Column(name = "poblacion", nullable = false, length = 30)
    private String poblacion;

    @Column(name = "provincia", nullable = false, length = 30)
    private String provincia;

    @Column(name = "codigo_postal", nullable = false, length = 5)
    private String codigoPostal;

    @Column(name = "telefono_fijo", length = 9)
    private String telefonoFijo;

    @Column(name = "telefono_movil", length = 9)
    private String telefonoMovil;

    @Column(name = "email", length = 80)
    private String email;

    @Column(name = "pagina_web", length = 50)
    private String paginaWeb;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pago", length = 20)
    private FormaPago formaPago = FormaPago.CONTADO;

    @Column(name = "limite_credito", precision = 12, scale = 2)
    private BigDecimal limiteCredito = BigDecimal.ZERO;

    @Column(name = "credito_consumido", precision = 12, scale = 2)
    private BigDecimal creditoConsumido = BigDecimal.ZERO;

    @Column(name = "cuenta_bancaria", length = 24)
    private String cuentaBancaria;

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Lob
    @Column(name = "imagen")
    @Type(type = "org.hibernate.type.BinaryType")
    private byte[] imagen;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion = LocalDateTime.now();

    // Enumerado
    public enum FormaPago {
        CONTADO, CREDITO
    }

    // Constructores
    public Cliente() {}

    public Cliente(String dni, String nombre, String direccion, String poblacion,
                   String provincia, String codigoPostal) {
        this.dni = dni;
        this.nombre = nombre;
        this.direccion = direccion;
        this.poblacion = poblacion;
        this.provincia = provincia;
        this.codigoPostal = codigoPostal;
        this.limiteCredito = BigDecimal.ZERO;
        this.creditoConsumido = BigDecimal.ZERO;
        this.activo = true;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaModificacion = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDni() { return dni; }
    public void setDni(String dni) {
        // Limpiar el DNI al guardarlo
        if (dni != null) {
            this.dni = dni.trim().toUpperCase().replaceAll("[\\s-]", "");
        } else {
            this.dni = null;
        }
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getPoblacion() { return poblacion; }
    public void setPoblacion(String poblacion) { this.poblacion = poblacion; }

    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }

    public String getTelefonoFijo() { return telefonoFijo; }
    public void setTelefonoFijo(String telefonoFijo) { this.telefonoFijo = telefonoFijo; }

    public String getTelefonoMovil() { return telefonoMovil; }
    public void setTelefonoMovil(String telefonoMovil) { this.telefonoMovil = telefonoMovil; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPaginaWeb() { return paginaWeb; }
    public void setPaginaWeb(String paginaWeb) { this.paginaWeb = paginaWeb; }

    public FormaPago getFormaPago() { return formaPago; }
    public void setFormaPago(FormaPago formaPago) { this.formaPago = formaPago; }

    public BigDecimal getLimiteCredito() { return limiteCredito; }
    public void setLimiteCredito(BigDecimal limiteCredito) {
        this.limiteCredito = limiteCredito != null ? limiteCredito : BigDecimal.ZERO;
    }

    public BigDecimal getCreditoConsumido() { return creditoConsumido; }
    public void setCreditoConsumido(BigDecimal creditoConsumido) {
        this.creditoConsumido = creditoConsumido != null ? creditoConsumido : BigDecimal.ZERO;
    }

    public String getCuentaBancaria() { return cuentaBancaria; }
    public void setCuentaBancaria(String cuentaBancaria) { this.cuentaBancaria = cuentaBancaria; }

    public Boolean isActivo() { return activo != null ? activo : true; }
    public void setActivo(Boolean activo) { this.activo = activo != null ? activo : true; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public byte[] getImagen() { return imagen; }
    public void setImagen(byte[] imagen) { this.imagen = imagen; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    // Método calculado
    public BigDecimal getCreditoDisponible() {
        BigDecimal limite = limiteCredito != null ? limiteCredito : BigDecimal.ZERO;
        BigDecimal consumido = creditoConsumido != null ? creditoConsumido : BigDecimal.ZERO;
        return limite.subtract(consumido);
    }


    public static boolean validarDNI(String dni) {
        if (dni == null || dni.trim().isEmpty()) {
            return false;
        }

        // Limpiar y formatear
        String dniLimpio = dni.trim().toUpperCase()
                .replaceAll(" ", "")
                .replaceAll("\\.", "")
                .replaceAll("-", "");

        // Verificar formato básico: 8 números + 1 letra
        if (!dniLimpio.matches("^\\d{8}[A-Z]$")) {
            return false;
        }

        return true; // Solo verifica formato básico
    }

    @Override
    public String toString() {
        return String.format("Cliente [id=%d, dni=%s, nombre=%s, activo=%s]",
                id, dni, nombre, activo ? "Sí" : "No");
    }
}