package org.example.main.dao;

import org.example.main.config.HibernateUtil;
import org.example.main.model.Factura;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class FacturaDAO extends GenericDAO<Factura, Long> {

    public FacturaDAO() {
        super(Factura.class);
    }

    public Factura obtenerPorNumero(String numeroFactura) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Factura> query = session.createQuery(
                    "FROM Factura WHERE numeroFactura = :numero", Factura.class);
            query.setParameter("numero", numeroFactura.trim().toUpperCase());
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo factura por número", e);
        }
    }

    public List<Factura> obtenerPorCliente(Long clienteId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Factura> query = session.createQuery(
                    "FROM Factura WHERE cliente.id = :clienteId ORDER BY fechaEmision DESC",
                    Factura.class);
            query.setParameter("clienteId", clienteId);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo facturas por cliente", e);
        }
    }

    public List<Factura> obtenerPendientes() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Factura WHERE pagada = false ORDER BY fechaVencimiento",
                    Factura.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo facturas pendientes", e);
        }
    }

    public List<Factura> obtenerVencidas() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Factura WHERE pagada = false AND fechaVencimiento < CURRENT_DATE ORDER BY fechaVencimiento",
                    Factura.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo facturas vencidas", e);
        }
    }

    public List<Factura> obtenerPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Factura> query = session.createQuery(
                    "FROM Factura WHERE fechaEmision BETWEEN :inicio AND :fin ORDER BY fechaEmision DESC",
                    Factura.class);
            query.setParameter("inicio", inicio);
            query.setParameter("fin", fin);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo facturas por fecha", e);
        }
    }

    public BigDecimal calcularTotalFacturado(LocalDateTime inicio, LocalDateTime fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<BigDecimal> query = session.createQuery(
                    "SELECT SUM(total) FROM Factura WHERE fechaEmision BETWEEN :inicio AND :fin",
                    BigDecimal.class);
            query.setParameter("inicio", inicio);
            query.setParameter("fin", fin);
            BigDecimal resultado = query.uniqueResult();
            return resultado != null ? resultado : BigDecimal.ZERO;
        } catch (Exception e) {
            throw new RuntimeException("Error calculando total facturado", e);
        }
    }

    public void marcarComoPagada(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Factura factura = session.get(Factura.class, id);
            if (factura != null && !factura.isPagada()) {
                factura.marcarComoPagada();
                session.update(factura);
                tx.commit();
                System.out.println("✅ Factura " + factura.getNumeroFactura() + " marcada como pagada");
            }
        } catch (Exception e) {
            manejarExcepcion("marcarComoPagada", e);
            throw new RuntimeException("Error marcando factura como pagada: " + e.getMessage(), e);
        }
    }

    // ===== MÉTODOS QUE FALTABAN =====

    /**
     * Prueba la conexión mostrando el total de facturas
     */
    public void probarConexion() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(id) FROM Factura", Long.class).uniqueResult();
            System.out.println("✅ Total facturas en BD: " + (count != null ? count : 0));
        } catch (Exception e) {
            System.err.println("❌ Error en prueba de conexión de Facturas: " + e.getMessage());
        }
    }

    /**
     * Muestra el estado detallado de las facturas
     */
    public void mostrarEstadoFacturas() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long total = session.createQuery("SELECT COUNT(id) FROM Factura", Long.class).uniqueResult();
            Long pagadas = session.createQuery("SELECT COUNT(id) FROM Factura WHERE pagada = true", Long.class).uniqueResult();
            Long pendientes = session.createQuery("SELECT COUNT(id) FROM Factura WHERE pagada = false", Long.class).uniqueResult();
            Long vencidas = session.createQuery("SELECT COUNT(id) FROM Factura WHERE pagada = false AND fechaVencimiento < CURRENT_DATE", Long.class).uniqueResult();

            BigDecimal importeTotal = session.createQuery("SELECT SUM(total) FROM Factura", BigDecimal.class).uniqueResult();
            BigDecimal importePendiente = session.createQuery("SELECT SUM(total) FROM Factura WHERE pagada = false", BigDecimal.class).uniqueResult();

            System.out.println("\n📊 ESTADO FACTURAS:");
            System.out.println("   Total facturas: " + (total != null ? total : 0));
            System.out.println("   Pagadas: " + (pagadas != null ? pagadas : 0));
            System.out.println("   Pendientes: " + (pendientes != null ? pendientes : 0));
            System.out.println("   Vencidas: " + (vencidas != null ? vencidas : 0));
            System.out.println("   Importe total: " + String.format("%,.2f €", importeTotal != null ? importeTotal : BigDecimal.ZERO));
            System.out.println("   Importe pendiente: " + String.format("%,.2f €", importePendiente != null ? importePendiente : BigDecimal.ZERO));

            System.out.println("\n   📅 FACTURAS POR MES:");

            List<Object[]> porMes = session.createQuery(
                            "SELECT YEAR(fechaEmision), MONTH(fechaEmision), COUNT(id), SUM(total) " +
                                    "FROM Factura " +
                                    "GROUP BY YEAR(fechaEmision), MONTH(fechaEmision) " +
                                    "ORDER BY YEAR(fechaEmision) DESC, MONTH(fechaEmision) DESC",
                            Object[].class)
                    .list();

            for (Object[] fila : porMes) {
                System.out.println("      " + fila[0] + "/" + fila[1] +
                        ": " + fila[2] + " facturas - " +
                        String.format("%,.2f €", (BigDecimal) fila[3]));
            }

        } catch (Exception e) {
            System.err.println("❌ Error obteniendo estado de facturas: " + e.getMessage());
        }
    }
}