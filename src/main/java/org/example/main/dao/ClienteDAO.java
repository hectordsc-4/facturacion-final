package org.example.main.dao;

import org.example.main.config.HibernateUtil;
import org.example.main.model.Cliente;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.time.LocalDateTime;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> obtenerTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Cliente WHERE activo = true ORDER BY id", Cliente.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo clientes", e);
        }
    }

    public Cliente obtenerPorId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Cliente.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo cliente por ID", e);
        }
    }

    public Cliente obtenerPorDNI(String dni) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Cliente> query = session.createQuery("FROM Cliente WHERE dni = :dni", Cliente.class);
            query.setParameter("dni", dni.trim().toUpperCase());
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo cliente por DNI", e);
        }
    }

    public List<Cliente> buscarPorNombre(String nombre) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Cliente> query = session.createQuery(
                    "FROM Cliente WHERE LOWER(nombre) LIKE LOWER(:nombre) AND activo = true", Cliente.class);
            query.setParameter("nombre", "%" + nombre + "%");
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error buscando clientes por nombre", e);
        }
    }

    public Long guardar(Cliente cliente) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            establecerValoresPorDefecto(cliente);
            validarDNI(cliente);
            verificarDNIDuplicado(session, cliente);

            Long id = (Long) session.save(cliente);
            session.flush();
            tx.commit();

            return id;
        } catch (Exception e) {
            manejarExcepcion("guardar", e);
            throw new RuntimeException("Error al guardar cliente: " + e.getMessage(), e);
        }
    }

    public void actualizar(Cliente clienteModificado) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            validarClienteParaActualizar(clienteModificado);
            Cliente clienteExistente = session.get(Cliente.class, clienteModificado.getId());
            validarExistenciaCliente(clienteExistente, clienteModificado.getId());

            actualizarCamposCliente(clienteExistente, clienteModificado);
            clienteExistente.setFechaModificacion(LocalDateTime.now());

            session.merge(clienteExistente);
            tx.commit();
        } catch (Exception e) {
            manejarExcepcion("actualizar", e);
            throw new RuntimeException("Error al actualizar cliente: " + e.getMessage(), e);
        }
    }

    public void eliminar(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Cliente cliente = session.get(Cliente.class, id);
            if (cliente != null) {
                cliente.setActivo(false);
                cliente.setFechaModificacion(LocalDateTime.now());
                session.update(cliente);
                tx.commit();
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al eliminar cliente: " + e.getMessage(), e);
        }
    }

    public List<Cliente> buscarPorTelefono(String telefono) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Cliente> query = session.createQuery(
                    "FROM Cliente WHERE (telefonoFijo LIKE :tel OR telefonoMovil LIKE :tel) AND activo = true", Cliente.class);
            query.setParameter("tel", "%" + telefono + "%");
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error buscando por teléfono", e);
        }
    }

    public List<Cliente> buscarPorEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Cliente> query = session.createQuery(
                    "FROM Cliente WHERE LOWER(email) LIKE LOWER(:email) AND activo = true", Cliente.class);
            query.setParameter("email", "%" + email + "%");
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error buscando por email", e);
        }
    }

    public void probarConexion() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(id) FROM Cliente", Long.class).uniqueResult();
            System.out.println("✅ Total clientes en BD: " + (count != null ? count : 0));
        } catch (Exception e) {
            System.err.println("❌ Error en prueba de conexión: " + e.getMessage());
        }
    }

    public void mostrarEstadoBD() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long total = session.createQuery("SELECT COUNT(id) FROM Cliente", Long.class).uniqueResult();
            Long activos = session.createQuery("SELECT COUNT(id) FROM Cliente WHERE activo = true", Long.class).uniqueResult();
            System.out.println("\n📊 ESTADO BASE DE DATOS:");
            System.out.println("   Total clientes: " + (total != null ? total : 0));
            System.out.println("   Clientes activos: " + (activos != null ? activos : 0));
            System.out.println("   Clientes inactivos: " + ((total != null && activos != null) ? (total - activos) : "N/A"));
        } catch (Exception e) {
            System.err.println("❌ Error obteniendo estado de BD: " + e.getMessage());
        }
    }

    private void establecerValoresPorDefecto(Cliente cliente) {
        cliente.setFechaCreacion(LocalDateTime.now());
        cliente.setFechaModificacion(LocalDateTime.now());
        if (cliente.isActivo() == null) cliente.setActivo(true);
        if (cliente.getLimiteCredito() == null) cliente.setLimiteCredito(java.math.BigDecimal.ZERO);
        if (cliente.getCreditoConsumido() == null) cliente.setCreditoConsumido(java.math.BigDecimal.ZERO);
        if (cliente.getFormaPago() == null) cliente.setFormaPago(Cliente.FormaPago.CONTADO);
    }

    private void validarDNI(Cliente cliente) {
        if (cliente.getDni() == null || cliente.getDni().trim().isEmpty()) {
            throw new RuntimeException("El DNI es obligatorio");
        }
        String dni = cliente.getDni().trim().toUpperCase();
        if (!Cliente.validarDNI(dni)) {
            throw new RuntimeException("DNI inválido: " + dni);
        }
        cliente.setDni(dni);
    }

    private void verificarDNIDuplicado(Session session, Cliente cliente) {
        Query<Cliente> query = session.createQuery("FROM Cliente WHERE dni = :dni", Cliente.class);
        query.setParameter("dni", cliente.getDni());
        if (!query.list().isEmpty()) {
            throw new RuntimeException("El DNI " + cliente.getDni() + " ya existe para otro cliente");
        }
    }

    private void validarClienteParaActualizar(Cliente cliente) {
        if (cliente.getId() == null) {
            throw new RuntimeException("El cliente no tiene ID asignado");
        }
        if (cliente.getDni() == null || cliente.getDni().trim().isEmpty()) {
            throw new RuntimeException("El DNI es obligatorio");
        }
        if (cliente.getNombre() == null || cliente.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre es obligatorio");
        }
    }

    private void validarExistenciaCliente(Cliente cliente, Long id) {
        if (cliente == null) {
            throw new RuntimeException("Cliente no encontrado en BD con ID: " + id);
        }
    }

    private void actualizarCamposCliente(Cliente existente, Cliente modificado) {
        String dniNuevo = modificado.getDni().trim().toUpperCase();

        if (!existente.getDni().equals(dniNuevo)) {
            if (!Cliente.validarDNI(dniNuevo)) {
                throw new RuntimeException("DNI inválido: " + dniNuevo);
            }
            existente.setDni(dniNuevo);
        }

        existente.setNombre(modificado.getNombre().trim());
        existente.setDireccion(modificado.getDireccion() != null ? modificado.getDireccion().trim() : existente.getDireccion());
        existente.setPoblacion(modificado.getPoblacion() != null ? modificado.getPoblacion().trim() : existente.getPoblacion());
        existente.setProvincia(modificado.getProvincia() != null ? modificado.getProvincia().trim() : existente.getProvincia());
        existente.setCodigoPostal(modificado.getCodigoPostal() != null ? modificado.getCodigoPostal().trim() : existente.getCodigoPostal());
        existente.setTelefonoFijo(modificado.getTelefonoFijo() != null ? modificado.getTelefonoFijo().trim() : existente.getTelefonoFijo());
        existente.setTelefonoMovil(modificado.getTelefonoMovil() != null ? modificado.getTelefonoMovil().trim() : existente.getTelefonoMovil());
        existente.setEmail(modificado.getEmail() != null ? modificado.getEmail().trim().toLowerCase() : existente.getEmail());
        existente.setPaginaWeb(modificado.getPaginaWeb() != null ? modificado.getPaginaWeb().trim() : existente.getPaginaWeb());

        if (modificado.getFormaPago() != null) existente.setFormaPago(modificado.getFormaPago());
        if (modificado.getLimiteCredito() != null) existente.setLimiteCredito(modificado.getLimiteCredito());
        if (modificado.getCreditoConsumido() != null) existente.setCreditoConsumido(modificado.getCreditoConsumido());
        if (modificado.getCuentaBancaria() != null) existente.setCuentaBancaria(modificado.getCuentaBancaria().trim());
        if (modificado.isActivo() != null) existente.setActivo(modificado.isActivo());
        if (modificado.getObservaciones() != null) existente.setObservaciones(modificado.getObservaciones().trim());
    }

    private void manejarExcepcion(String metodo, Exception e) {
        System.err.println("\n❌❌❌ ERROR CRÍTICO en " + metodo + "():");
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