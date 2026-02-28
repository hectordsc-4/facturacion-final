package org.example.main.dao;

import org.example.main.config.HibernateUtil;
import org.example.main.model.Albaran;
import org.example.main.model.Cliente;
import org.example.main.model.Factura;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.time.LocalDateTime;
import java.util.List;

public class AlbaranDAO extends GenericDAO<Albaran, Long> {

    private ArticuloDAO articuloDAO = new ArticuloDAO();

    public AlbaranDAO() {
        super(Albaran.class);
    }

    public Albaran obtenerPorNumero(String numeroAlbaran) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Albaran> query = session.createQuery(
                    "FROM Albaran WHERE numeroAlbaran = :numero", Albaran.class);
            query.setParameter("numero", numeroAlbaran.trim().toUpperCase());
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo albarán por número", e);
        }
    }

    public List<Albaran> obtenerPorCliente(Long clienteId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Albaran> query = session.createQuery(
                    "FROM Albaran WHERE cliente.id = :clienteId ORDER BY fechaEmision DESC",
                    Albaran.class);
            query.setParameter("clienteId", clienteId);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo albaranes por cliente", e);
        }
    }

    public List<Albaran> obtenerNoFacturados() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Albaran WHERE facturado = false ORDER BY fechaEmision DESC",
                    Albaran.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo albaranes no facturados", e);
        }
    }

    public List<Albaran> obtenerPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Albaran> query = session.createQuery(
                    "FROM Albaran WHERE fechaEmision BETWEEN :inicio AND :fin ORDER BY fechaEmision DESC",
                    Albaran.class);
            query.setParameter("inicio", inicio);
            query.setParameter("fin", fin);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo albaranes por fecha", e);
        }
    }

    public Long guardarConLineas(Albaran albaran) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            if (albaran.getFechaEmision() == null) {
                albaran.setFechaEmision(LocalDateTime.now());
            }
            albaran.setFechaModificacion(LocalDateTime.now());

            albaran.recalcularTotales();

            if (albaran.getCliente() == null || albaran.getCliente().getId() == null) {
                throw new RuntimeException("El albarán debe tener un cliente asignado");
            }

            Long id = (Long) session.save(albaran);

            for (Albaran.LineaAlbaran linea : albaran.getLineas()) {
                articuloDAO.actualizarStock(
                        linea.getArticulo().getId(),
                        linea.getCantidad(),
                        false
                );
            }

            session.flush();
            tx.commit();

            return id;
        } catch (Exception e) {
            manejarExcepcion("guardarConLineas", e);
            throw new RuntimeException("Error al guardar albarán con líneas: " + e.getMessage(), e);
        }
    }

    public Factura generarFactura(Long albaranId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Albaran albaran = session.get(Albaran.class, albaranId);
            if (albaran == null) {
                throw new RuntimeException("Albarán no encontrado con ID: " + albaranId);
            }

            if (albaran.isFacturado()) {
                throw new RuntimeException("El albarán " + albaran.getNumeroAlbaran() + " ya está facturado");
            }

            Factura factura = new Factura(albaran);

            session.save(factura);

            albaran.setFacturado(true);
            albaran.setFechaModificacion(LocalDateTime.now());
            session.update(albaran);

            Cliente cliente = albaran.getCliente();
            if (cliente.getFormaPago() == Cliente.FormaPago.CREDITO) {
                cliente.setCreditoConsumido(
                        cliente.getCreditoConsumido().add(factura.getTotal())
                );
                session.update(cliente);
            }

            tx.commit();

            System.out.println("✅ Factura " + factura.getNumeroFactura() +
                    " generada desde albarán " + albaran.getNumeroAlbaran());

            return factura;

        } catch (Exception e) {
            manejarExcepcion("generarFactura", e);
            throw new RuntimeException("Error generando factura desde albarán: " + e.getMessage(), e);
        }
    }

    public void anularAlbaran(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Albaran albaran = session.get(Albaran.class, id);
            if (albaran == null) {
                throw new RuntimeException("Albarán no encontrado");
            }

            if (albaran.isFacturado()) {
                throw new RuntimeException("No se puede anular un albarán ya facturado");
            }

            for (Albaran.LineaAlbaran linea : albaran.getLineas()) {
                articuloDAO.actualizarStock(
                        linea.getArticulo().getId(),
                        linea.getCantidad(),
                        true
                );
            }

            session.delete(albaran);
            tx.commit();

            System.out.println("✅ Albarán anulado y stock restaurado");

        } catch (Exception e) {
            manejarExcepcion("anularAlbaran", e);
            throw new RuntimeException("Error anulando albarán: " + e.getMessage(), e);
        }
    }

    // ===== MÉTODOS QUE FALTABAN =====

    /**
     * Prueba la conexión mostrando el total de albaranes
     */
    public void probarConexion() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(id) FROM Albaran", Long.class).uniqueResult();
            System.out.println("✅ Total albaranes en BD: " + (count != null ? count : 0));
        } catch (Exception e) {
            System.err.println("❌ Error en prueba de conexión de Albaranes: " + e.getMessage());
        }
    }

    /**
     * Muestra el estado detallado de los albaranes
     */
    public void mostrarEstadoAlbaranes() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long total = session.createQuery("SELECT COUNT(id) FROM Albaran", Long.class).uniqueResult();
            Long facturados = session.createQuery("SELECT COUNT(id) FROM Albaran WHERE facturado = true", Long.class).uniqueResult();
            Long noFacturados = session.createQuery("SELECT COUNT(id) FROM Albaran WHERE facturado = false", Long.class).uniqueResult();

            System.out.println("\n📊 ESTADO ALBARANES:");
            System.out.println("   Total albaranes: " + (total != null ? total : 0));
            System.out.println("   Facturados: " + (facturados != null ? facturados : 0));
            System.out.println("   Pendientes factura: " + (noFacturados != null ? noFacturados : 0));

            System.out.println("\n   📅 ALBARANES POR MES:");

            List<Object[]> porMes = session.createQuery(
                            "SELECT YEAR(fechaEmision), MONTH(fechaEmision), COUNT(id) " +
                                    "FROM Albaran " +
                                    "GROUP BY YEAR(fechaEmision), MONTH(fechaEmision) " +
                                    "ORDER BY YEAR(fechaEmision) DESC, MONTH(fechaEmision) DESC",
                            Object[].class)
                    .list();

            for (Object[] fila : porMes) {
                System.out.println("      " + fila[0] + "/" + fila[1] + ": " + fila[2] + " albaranes");
            }

        } catch (Exception e) {
            System.err.println("❌ Error obteniendo estado de albaranes: " + e.getMessage());
        }
    }

    public boolean validarStockParaAlbaran(Albaran albaran) {
        for (Albaran.LineaAlbaran linea : albaran.getLineas()) {
            if (!linea.getArticulo().hayStock(linea.getCantidad())) {
                System.err.println("❌ Stock insuficiente para " +
                        linea.getArticulo().getDescripcion() +
                        ". Disponible: " + linea.getArticulo().getStock() +
                        ", requerido: " + linea.getCantidad());
                return false;
            }
        }
        return true;
    }
}