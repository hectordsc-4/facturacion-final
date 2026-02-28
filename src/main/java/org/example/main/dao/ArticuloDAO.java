package org.example.main.dao;

import org.example.main.config.HibernateUtil;
import org.example.main.model.Articulo;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ArticuloDAO extends GenericDAO<Articulo, Long> {

    public ArticuloDAO() {
        super(Articulo.class);
    }

    public Articulo obtenerPorCodigo(String codigo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Articulo> query = session.createQuery(
                    "FROM Articulo WHERE codigo = :codigo", Articulo.class);
            query.setParameter("codigo", codigo.trim().toUpperCase());
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo artículo por código", e);
        }
    }

    public List<Articulo> buscarPorDescripcion(String descripcion) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Articulo> query = session.createQuery(
                    "FROM Articulo WHERE LOWER(descripcion) LIKE LOWER(:descripcion) AND activo = true",
                    Articulo.class);
            query.setParameter("descripcion", "%" + descripcion + "%");
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error buscando artículos por descripción", e);
        }
    }

    public List<Articulo> obtenerConStockBajo(Integer minimo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Articulo> query = session.createQuery(
                    "FROM Articulo WHERE stock <= :minimo AND activo = true ORDER BY stock ASC",
                    Articulo.class);
            query.setParameter("minimo", minimo);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo artículos con stock bajo", e);
        }
    }

    public List<Articulo> obtenerActivos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Articulo WHERE activo = true ORDER BY codigo", Articulo.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo artículos activos", e);
        }
    }

    public void actualizarStock(Long articuloId, Integer cantidad, boolean esEntrada) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Articulo articulo = session.get(Articulo.class, articuloId);
            if (articulo != null) {
                if (esEntrada) {
                    articulo.aumentarStock(cantidad);
                } else {
                    if (!articulo.hayStock(cantidad)) {
                        throw new RuntimeException("Stock insuficiente. Disponible: " +
                                articulo.getStock() + ", requerido: " + cantidad);
                    }
                    articulo.reducirStock(cantidad);
                }
                articulo.setFechaModificacion(LocalDateTime.now());
                session.update(articulo);
            }

            tx.commit();
        } catch (Exception e) {
            manejarExcepcion("actualizarStock", e);
            throw new RuntimeException("Error actualizando stock: " + e.getMessage(), e);
        }
    }

    public void actualizarPrecio(Long articuloId, BigDecimal nuevoPrecio) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Articulo articulo = session.get(Articulo.class, articuloId);
            if (articulo != null) {
                articulo.setPrecioUnitario(nuevoPrecio);
                articulo.setFechaModificacion(LocalDateTime.now());
                session.update(articulo);
            }

            tx.commit();
        } catch (Exception e) {
            manejarExcepcion("actualizarPrecio", e);
            throw new RuntimeException("Error actualizando precio: " + e.getMessage(), e);
        }
    }

    public List<Articulo> buscarPorRangoPrecio(BigDecimal min, BigDecimal max) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Articulo> query = session.createQuery(
                    "FROM Articulo WHERE precioUnitario BETWEEN :min AND :max AND activo = true ORDER BY precioUnitario",
                    Articulo.class);
            query.setParameter("min", min);
            query.setParameter("max", max);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error buscando artículos por rango de precio", e);
        }
    }

    public void eliminarLogico(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Articulo articulo = session.get(Articulo.class, id);
            if (articulo != null) {
                articulo.setActivo(false);
                articulo.setFechaModificacion(LocalDateTime.now());
                session.update(articulo);
                tx.commit();
            }
        } catch (Exception e) {
            manejarExcepcion("eliminarLogico", e);
            throw new RuntimeException("Error en eliminación lógica de artículo: " + e.getMessage(), e);
        }
    }

    public void probarConexion() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // CORREGIDO: COUNT(id) en lugar de COUNT(*)
            Long count = session.createQuery("SELECT COUNT(id) FROM Articulo", Long.class).uniqueResult();
            System.out.println("✅ Total artículos en BD: " + (count != null ? count : 0));
        } catch (Exception e) {
            System.err.println("❌ Error en prueba de conexión: " + e.getMessage());
        }
    }

    public void mostrarEstadoInventario() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // CORREGIDO: COUNT(id) en lugar de COUNT(*)
            Long total = session.createQuery("SELECT COUNT(id) FROM Articulo", Long.class).uniqueResult();
            Long activos = session.createQuery("SELECT COUNT(id) FROM Articulo WHERE activo = true", Long.class).uniqueResult();
            Long stockBajo = session.createQuery("SELECT COUNT(id) FROM Articulo WHERE stock < 10 AND activo = true", Long.class).uniqueResult();

            System.out.println("\n📊 ESTADO INVENTARIO:");
            System.out.println("   Total artículos: " + (total != null ? total : 0));
            System.out.println("   Artículos activos: " + (activos != null ? activos : 0));
            System.out.println("   Artículos con stock bajo (<10): " + (stockBajo != null ? stockBajo : 0));
        } catch (Exception e) {
            System.err.println("❌ Error obteniendo estado de inventario: " + e.getMessage());
        }
    }
}