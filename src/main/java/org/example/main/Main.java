package org.example.main;

import org.example.main.config.HibernateUtil;
import org.example.main.dao.*;
import org.example.main.vista.*;
import org.example.main.config.ComparadorPersistencia;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("══════════════════════════════════════════════════════════════════");
        System.out.println("          SISTEMA DE FACTURACIÓ - GESTIÓ COMPLETA");
        System.out.println("          Accés a Dades - Exercici Hibernate");
        System.out.println("          Desenvolupat per: [El teu nom]");
        System.out.println("══════════════════════════════════════════════════════════════════\n");

        // Configurar aparença professional
        configurarLookAndFeel();

        // Mostrar pantalla de càrrega
        mostrarPantallaCarrega();

        try {
            System.out.println("🔧 Inicialitzant sistema...");
            System.out.println("🔗 Connectant amb base de dades MySQL...");

            // Inicialitzar Hibernate (crea les taules si no existeixen)
            HibernateUtil.getSessionFactory();

            System.out.println("✅ Base de dades connectada correctament");
            System.out.println("✅ Taules verificades/creades: clientes, articulos, albaranes, facturas");
            System.out.println("✅ Sistema Hibernate inicialitzat\n");

            // ========== PRUEBAS DE DIAGNÓSTICO COMPLETAS ==========
            System.out.println("\n🔍 EJECUTANT PROVES DE DIAGNÒSTIC...");

            // Crear instancias de todos los DAOs
            ClienteDAO clienteDAO = new ClienteDAO();
            ArticuloDAO articuloDAO = new ArticuloDAO();
            AlbaranDAO albaranDAO = new AlbaranDAO();
            FacturaDAO facturaDAO = new FacturaDAO();

            // 1. Probar conexión a la base de datos
            System.out.println("\n📊 ESTAT DE LES TAULES:");
            clienteDAO.probarConexion();
            articuloDAO.probarConexion();
            albaranDAO.probarConexion();
            facturaDAO.probarConexion();

            // 2. Mostrar estado detallado
            clienteDAO.mostrarEstadoBD();
            articuloDAO.mostrarEstadoInventario();
            albaranDAO.mostrarEstadoAlbaranes();
            facturaDAO.mostrarEstadoFacturas();

            System.out.println("\n✅ DIAGNÒSTIC COMPLETAT\n");

            // ========== COMPARATIVA OPCIONAL (RA04) ==========
            System.out.println("\n📊 COMPARATIVA JDBC vs HIBERNATE (RA04):");
            System.out.println("   Per veure la comparativa completa, executeu:");
            System.out.println("   ComparadorPersistencia.ejecutarComparativa();\n");

            // ========== INICIAR MENÚ PRINCIPAL ==========
            System.out.println("🖥️  Iniciant menú principal...");
            SwingUtilities.invokeLater(() -> {
                try {
                    new MenuPrincipal().setVisible(true);
                    System.out.println("✅ Menú principal iniciat correctament");
                } catch (Exception e) {
                    System.err.println("❌ Error al iniciar el menú principal: " + e.getMessage());
                    e.printStackTrace();
                    mostrarErrorInterfaz(e.getMessage());
                }
            });

        } catch (Exception e) {
            System.err.println("\n❌ ERROR CRÍTIC DURANT LA INICIALITZACIÓ:");
            System.err.println("   Missatge: " + e.getMessage());
            System.err.println("\n🔧 CAUSES COMUNS I SOLUCIONS:");
            System.err.println("   1. MySQL no està en marxa");
            System.err.println("   2. Base de dades 'facturacion' no existeix");
            System.err.println("   3. Credencials incorrectes (usuari/contrassenya)");
            System.err.println("   4. Port 3306 bloquejat per firewall");
            System.err.println("\n💡 SOLUCIÓ RÀPIDA:");
            System.err.println("   - Executa MySQL Workbench o XAMPP");
            System.err.println("   - Crea la base de dades: CREATE DATABASE facturacion;");
            System.err.println("   - Verifica les credencials a HibernateUtil.java");

            mostrarErrorConexio(e.getMessage());
            System.exit(1);
        }
    }

    private static void configurarLookAndFeel() {
        try {

            // Configurar fonts Calibri
            UIManager.put("Button.font", new Font("Calibri", Font.PLAIN, 12));
            UIManager.put("Label.font", new Font("Calibri", Font.PLAIN, 12));
            UIManager.put("TextField.font", new Font("Calibri", Font.PLAIN, 12));
            UIManager.put("TextArea.font", new Font("Calibri", Font.PLAIN, 12));
            UIManager.put("ComboBox.font", new Font("Calibri", Font.PLAIN, 12));
            UIManager.put("Table.font", new Font("Calibri", Font.PLAIN, 12));
            UIManager.put("TableHeader.font", new Font("Calibri", Font.BOLD, 12));
            UIManager.put("TitledBorder.font", new Font("Calibri", Font.BOLD, 12));
            UIManager.put("OptionPane.messageFont", new Font("Calibri", Font.PLAIN, 12));
            UIManager.put("OptionPane.buttonFont", new Font("Calibri", Font.BOLD, 12));

            // Colors personalitzats
            UIManager.put("OptionPane.background", new Color(248, 249, 250));
            UIManager.put("Panel.background", new Color(248, 249, 250));

        } catch (Exception e) {
            System.out.println("⚠️  No s'ha pogut configurar l'aparença del sistema");
        }
    }

    private static void mostrarPantallaCarrega() {
        JWindow splash = new JWindow();
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(41, 128, 185));

        JLabel lblIcono = new JLabel("🏢", JLabel.CENTER);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        lblIcono.setForeground(Color.WHITE);
        lblIcono.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));

        JLabel lblTitol = new JLabel("SISTEMA DE FACTURACIÓ", JLabel.CENTER);
        lblTitol.setFont(new Font("Calibri", Font.BOLD, 32));
        lblTitol.setForeground(Color.WHITE);

        JLabel lblSubtitol = new JLabel("Gestió de Clients · Articles · Albarans · Factures", JLabel.CENTER);
        lblSubtitol.setFont(new Font("Calibri", Font.PLAIN, 16));
        lblSubtitol.setForeground(new Color(220, 220, 220));

        JLabel lblCarrega = new JLabel("Inicialitzant sistema...", JLabel.CENTER);
        lblCarrega.setFont(new Font("Calibri", Font.ITALIC, 12));
        lblCarrega.setForeground(new Color(200, 200, 200));
        lblCarrega.setBorder(BorderFactory.createEmptyBorder(30, 0, 40, 0));

        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBorder(BorderFactory.createEmptyBorder(0, 50, 30, 50));
        progressBar.setBackground(new Color(30, 100, 160));
        progressBar.setForeground(Color.WHITE);

        JLabel lblPeu = new JLabel("Versió 2.0 | Java + Hibernate + MySQL + Swing", JLabel.CENTER);
        lblPeu.setFont(new Font("Calibri", Font.PLAIN, 10));
        lblPeu.setForeground(new Color(180, 180, 180));
        lblPeu.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel panelCentre = new JPanel(new GridLayout(4, 1, 0, 5));
        panelCentre.setBackground(new Color(41, 128, 185));
        panelCentre.add(lblIcono);
        panelCentre.add(lblTitol);
        panelCentre.add(lblSubtitol);
        panelCentre.add(lblCarrega);

        content.add(panelCentre, BorderLayout.CENTER);
        content.add(progressBar, BorderLayout.SOUTH);
        content.add(lblPeu, BorderLayout.PAGE_END);

        splash.setContentPane(content);
        splash.setSize(600, 400);
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);

        new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            splash.dispose();
        }).start();
    }

    private static void mostrarErrorConexio(String errorDetall) {
        String missatge = "<html><div style='width: 500px; padding: 20px; font-family: Calibri;'>" +
                "<h2 style='color: #d32f2f; margin-top: 0;'>❌ Error de Connexió amb MySQL</h2>" +
                "<div style='background: #ffebee; padding: 15px; border-radius: 5px; margin: 15px 0;'>" +
                "<b>Detall tècnic:</b><br>" + errorDetall + "</div>" +
                "<h3 style='color: #1976d2;'>🛠️ Com solucionar-ho:</h3>" +
                "<ol style='line-height: 1.8;'>" +
                "<li><b>Assegura't que MySQL estigui en marxa</b><br>" +
                "   - Obre XAMPP/WAMP i inicia MySQL</li>" +
                "<li><b>Crea la base de dades si no existeix</b><br>" +
                "<pre style='background: #f5f5f5; padding: 10px; border: 1px solid #ddd; margin: 5px 0;'>" +
                "CREATE DATABASE facturacion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;</pre></li>" +
                "<li><b>Verifica les credencials</b><br>" +
                "   - Usuari: root<br>" +
                "   - Contrassenya: hectorDSCjack200<br>" +
                "   - Port: 3306</li>" +
                "</ol>" +
                "<hr>" +
                "<p style='color: #666; font-size: 11px;'>" +
                "<b>Sistema de Facturació - Gestió Completa</b><br>" +
                "Tecnologies: Java 11, Hibernate 5.6, MySQL 8.0, Swing<br>" +
                "Exercici Accés a Dades - Facturació part 2" +
                "</p>" +
                "</div></html>";

        JOptionPane.showMessageDialog(null, missatge,
                "Error de Sistema - Gestió de Facturació",
                JOptionPane.ERROR_MESSAGE);
    }

    private static void mostrarErrorInterfaz(String errorDetall) {
        String missatge = "<html><div style='width: 500px; padding: 20px; font-family: Calibri;'>" +
                "<h2 style='color: #d32f2f; margin-top: 0;'>❌ Error en Interfície Gràfica</h2>" +
                "<div style='background: #ffebee; padding: 15px; border-radius: 5px; margin: 15px 0;'>" +
                "<b>Detall tècnic:</b><br>" + errorDetall + "</div>" +
                "<h3 style='color: #1976d2;'>🛠️ Com solucionar-ho:</h3>" +
                "<ol style='line-height: 1.8;'>" +
                "<li><b>Verifica la configuración de Swing</b><br>" +
                "   - Java version 11 o superior</li>" +
                "<li><b>Revisa los permisos del sistema</b><br>" +
                "   - Permisos de escritura/lectura</li>" +
                "<li><b>Reinicia la aplicación</b></li>" +
                "</ol>" +
                "</div></html>";

        JOptionPane.showMessageDialog(null, missatge,
                "Error de Interfaz - Gestió de Facturació",
                JOptionPane.ERROR_MESSAGE);
    }
}

