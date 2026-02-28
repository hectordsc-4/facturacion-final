package org.example.main.config;

import org.example.main.model.Cliente;
import org.example.main.model.Articulo;
import org.example.main.model.Albaran;
import org.example.main.model.Factura;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import java.util.HashMap;
import java.util.Map;

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                System.out.println("🔧 Configurando Hibernate con C3P0...");

                // Configuración COMPLETA con C3P0
                Map<String, String> settings = new HashMap<>();

                // Conexión MySQL CON PARÁMETROS CRÍTICOS
                settings.put("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
                settings.put("hibernate.connection.url", "jdbc:mysql://localhost:3306/facturacionfinal?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true");
                settings.put("hibernate.connection.username", "root");
                settings.put("hibernate.connection.password", "hectorDSCjack200");

                // Dialecto
                settings.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");

                // Configuración DDL - ¡IMPORTANTE!
                settings.put("hibernate.hbm2ddl.auto", "update");

                // MOSTRAR SQL EXTREMO - ACTIVAR TODO
                settings.put("hibernate.show_sql", "true");
                settings.put("hibernate.format_sql", "true");
                settings.put("hibernate.use_sql_comments", "true");
                settings.put("hibernate.generate_statistics", "true");

                // LOGGING DETALLADO DE HIBERNATE
                settings.put("hibernate.type", "trace");

                // **CONFIGURACIONES CRÍTICAS PARA QUE FUNCIONE C3P0:**
                settings.put("hibernate.c3p0.min_size", "5");
                settings.put("hibernate.c3p0.max_size", "20");
                settings.put("hibernate.c3p0.timeout", "300");
                settings.put("hibernate.c3p0.max_statements", "50");
                settings.put("hibernate.c3p0.idle_test_period", "3000");
                settings.put("hibernate.c3p0.acquire_increment", "1");
                settings.put("hibernate.c3p0.testConnectionOnCheckout", "true");
                settings.put("hibernate.c3p0.preferredTestQuery", "SELECT 1");
                settings.put("hibernate.c3p0.testConnectionOnCheckin", "true");
                settings.put("hibernate.c3p0.validate", "true");

                // Transacciones automáticas
                settings.put("hibernate.connection.autocommit", "false");
                settings.put("hibernate.current_session_context_class", "thread");

                // Crear registro
                StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                        .applySettings(settings)
                        .build();

                // ===== ACTUALIZADO: AÑADIDAS TODAS LAS ENTIDADES =====
                Metadata metadata = new MetadataSources(standardRegistry)
                        .addAnnotatedClass(Cliente.class)
                        .addAnnotatedClass(Articulo.class)
                        .addAnnotatedClass(Albaran.class)
                        .addAnnotatedClass(Albaran.LineaAlbaran.class)
                        .addAnnotatedClass(Factura.class)
                        .addAnnotatedClass(Factura.LineaFactura.class)
                        .getMetadataBuilder()
                        .build();

                // Crear SessionFactory
                sessionFactory = metadata.getSessionFactoryBuilder().build();

                System.out.println("✅ Hibernate configurado correctamente con C3P0");
                System.out.println("✅ Entidades registradas: Cliente, Articulo, Albaran, Factura");

            } catch (Exception e) {
                System.err.println("❌ Error configurando Hibernate: " + e.getMessage());
                e.printStackTrace();
                throw new RuntimeException("Error en HibernateUtil", e);
            }
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
            System.out.println("👋 Hibernate cerrado");
        }
    }
}