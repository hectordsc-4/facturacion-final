package org.example.main;

import org.example.main.vista.VentanaAlbaranes;
import org.example.main.vista.VentanaArticulos;
import org.example.main.vista.VentanaClientes;
import org.example.main.vista.VentanaFacturas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent; /**
 * Classe interna per al Menú Principal
 */
public class MenuPrincipal extends JFrame {

    private final Color COLOR_PRIMARIO = new Color(41, 128, 185);
    private final Color COLOR_EXITO = new Color(46, 204, 113);
    private final Color COLOR_SECUNDARIO = new Color(52, 152, 219);
    private final Color COLOR_INFO = new Color(155, 89, 182);

    private Font fuenteTitulo = new Font("Calibri", Font.BOLD, 28);
    private Font fuenteSubtitulo = new Font("Calibri", Font.BOLD, 16);
    private Font fuenteNormal = new Font("Calibri", Font.PLAIN, 14);

    public MenuPrincipal() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistema de Facturació - Menú Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Panel superior
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(COLOR_PRIMARIO);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblTitulo = new JLabel("SISTEMA DE FACTURACIÓ", JLabel.CENTER);
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Seleccioneu el mòdul que voleu gestionar", JLabel.CENTER);
        lblSubtitulo.setFont(fuenteSubtitulo);
        lblSubtitulo.setForeground(new Color(220, 220, 220));

        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(lblSubtitulo, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);

        // Panel central con botones
        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setBackground(Color.WHITE);
        panelCentral.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Botón Clientes
        gbc.gridx = 0; gbc.gridy = 0;
        JButton btnClientes = crearBotonMenu(
                "👥 GESTIÓ DE CLIENTS",
                "Alta, baixa, modificació i consulta de clients",
                COLOR_EXITO,
                e -> {
                    new VentanaClientes().setVisible(true);
                    dispose();
                }
        );
        panelCentral.add(btnClientes, gbc);

        // Botón Artículos
        gbc.gridx = 1; gbc.gridy = 0;
        JButton btnArticulos = crearBotonMenu(
                "📦 GESTIÓ D'ARTICLES",
                "Catàleg de productes, stock i preus",
                COLOR_SECUNDARIO,
                e -> {
                    new VentanaArticulos().setVisible(true);
                    dispose();
                }
        );
        panelCentral.add(btnArticulos, gbc);

        // Botón Albaranes
        gbc.gridx = 0; gbc.gridy = 1;
        JButton btnAlbaranes = crearBotonMenu(
                "📋 GESTIÓ D'ALBARANS",
                "Creació d'albarans i línies, control de stock",
                COLOR_INFO,
                e -> {
                    new VentanaAlbaranes().setVisible(true);
                    dispose();
                }
        );
        panelCentral.add(btnAlbaranes, gbc);

        // Botón Facturas
        gbc.gridx = 1; gbc.gridy = 1;
        JButton btnFacturas = crearBotonMenu(
                "💰 GESTIÓ DE FACTURES",
                "Generació de factures, pagaments i exportació XML",
                new Color(241, 196, 15),
                e -> {
                    new VentanaFacturas().setVisible(true);
                    dispose();
                }
        );
        panelCentral.add(btnFacturas, gbc);

        add(panelCentral, BorderLayout.CENTER);

        // Panel inferior
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panelInferior.setBackground(new Color(240, 242, 245));
        panelInferior.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(206, 212, 218)));

        JLabel lblInfo = new JLabel("Accés a Dades - Exercici Hibernate - Facturació part 2");
        lblInfo.setFont(new Font("Calibri", Font.ITALIC, 12));
        lblInfo.setForeground(Color.DARK_GRAY);

        JButton btnSortir = new JButton("SORTIR");
        btnSortir.setFont(new Font("Calibri", Font.BOLD, 12));
        btnSortir.setBackground(new Color(231, 76, 60));
        btnSortir.setForeground(Color.WHITE);
        btnSortir.setFocusPainted(false);
        btnSortir.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 50, 50), 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        btnSortir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSortir.addActionListener(e -> System.exit(0));

        panelInferior.add(lblInfo);
        panelInferior.add(btnSortir);

        add(panelInferior, BorderLayout.SOUTH);

        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    private JButton crearBotonMenu(String titulo, String descripcion, Color color, ActionListener action) {
        JButton boton = new JButton();
        boton.setLayout(new BorderLayout(10, 5));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblTitulo = new JLabel(titulo, JLabel.CENTER);
        lblTitulo.setFont(new Font("Calibri", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblDesc = new JLabel(descripcion, JLabel.CENTER);
        lblDesc.setFont(new Font("Calibri", Font.PLAIN, 12));
        lblDesc.setForeground(new Color(240, 240, 240));

        boton.add(lblTitulo, BorderLayout.NORTH);
        boton.add(lblDesc, BorderLayout.CENTER);

        boton.addActionListener(action);

        // Efecto hover
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(color.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(color);
            }
        });

        return boton;
    }
}
