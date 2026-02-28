package org.example.main.dao;

import org.example.main.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.io.Serializable;
import java.util.List;

public abstract class GenericDAO<T, ID extends Serializable> {

    protected Class<T> entityClass;

    public GenericDAO(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T obtenerPorId(ID id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(entityClass, id);
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo " + entityClass.getSimpleName() + " por ID", e);
        }
    }

    public List<T> obtenerTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM " + entityClass.getSimpleName(), entityClass).list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo todos los " + entityClass.getSimpleName(), e);
        }
    }

    public ID guardar(T entidad) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            ID id = (ID) session.save(entidad);
            session.flush();
            tx.commit();
            return id;
        } catch (Exception e) {
            manejarExcepcion("guardar", e);
            throw new RuntimeException("Error al guardar " + entityClass.getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    public void actualizar(T entidad) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(entidad);
            tx.commit();
        } catch (Exception e) {
            manejarExcepcion("actualizar", e);
            throw new RuntimeException("Error al actualizar " + entityClass.getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    public void eliminar(ID id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            T entidad = session.get(entityClass, id);
            if (entidad != null) {
                session.delete(entidad);
                tx.commit();
            }
        } catch (Exception e) {
            manejarExcepcion("eliminar", e);
            throw new RuntimeException("Error al eliminar " + entityClass.getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    public long contar() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // CORREGIDO: COUNT(id) en lugar de COUNT(*)
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(id) FROM " + entityClass.getSimpleName(), Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error contando " + entityClass.getSimpleName(), e);
        }
    }

    public List<T> buscarPorCampo(String campo, String valor) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM " + entityClass.getSimpleName() + " WHERE LOWER(" + campo + ") LIKE LOWER(:valor)";
            Query<T> query = session.createQuery(hql, entityClass);
            query.setParameter("valor", "%" + valor + "%");
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error buscando " + entityClass.getSimpleName() + " por " + campo, e);
        }
    }

    protected void manejarExcepcion(String metodo, Exception e) {
        System.err.println("\n❌❌❌ ERROR CRÍTICO en " + metodo + "() de " + entityClass.getSimpleName() + "DAO:");
        System.err.println("   Tipo: " + e.getClass().getName());
        System.err.println("   Mensaje: " + e.getMessage());

        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof java.sql.SQLException) {
                java.sql.SQLException sqlEx = (java.sql.SQLException) cause;
                System.err.println("   SQLState MySQL: " + sqlEx.getSQLState());
                System.err.println("   Error Code MySQL: " + sqlEx.getErrorCode());
                break;
            }
            cause = cause.getCause();
        }
    }
}