package org.example.main.vista;

import org.example.main.dao.ClienteDAO;
import org.example.main.dao.FacturaDAO;
import org.example.main.model.Cliente;
import org.example.main.model.Factura;
import org.example.main.config.XMLUtil;
import org.example.main.MenuPrincipal;  // IMPORTANTE: Importar MenuPrincipal
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class VentanaFacturas extends JFrame {

    private FacturaDAO facturaDAO = new FacturaDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();

    private JTable tablaFacturas;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> cbxFiltro;
    private JTextField txtBusqueda;
    private JLabel lblContador;
    private JLabel lblTotalImporte;
    private JLabel lblPendientes;

    // Colores profesionales
    private final Color COLOR_PRIMARIO = new Color(41, 128, 185);
    private final Color COLOR_SECUNDARIO = new Color(52, 152, 219);
    private final Color COLOR_EXITO = new Color(46, 204, 113);
    private final Color COLOR_ADVERTENCIA = new Color(230, 126, 34);
    private final Color COLOR_PELIGRO = new Color(231, 76, 60);
    private final Color COLOR_FONDO = new Color(248, 249, 250);
    private final Color COLOR_BORDE = new Color(206, 212, 218);
    private final Color COLOR_TEXTO = Color.BLACK;
    private final Color COLOR_MENU = new Color(100, 100, 100);  // Gris para botón menú

    private Font fuenteTitulo = new Font("Calibri", Font.BOLD, 24);
    private Font fuenteSubtitulo = new Font("Calibri", Font.BOLD, 14);
    private Font fuenteNormal = new Font("Calibri", Font.PLAIN, 12);
    private Font fuenteNegrita = new Font("Calibri", Font.BOLD, 12);

    public VentanaFacturas() {
        initComponents();
        cargarDatos();
        actualizarEstadisticas();
    }

    private void initComponents() {
        setTitle("Gestió de Factures - Sistema de Facturació");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);

        JPanel panelTitulo = crearPanelTitulo();
        add(panelTitulo, BorderLayout.NORTH);

        JPanel panelCentral = crearPanelCentral();
        add(panelCentral, BorderLayout.CENTER);

        JPanel panelBotones = crearPanelBotones();
        add(panelBotones, BorderLayout.SOUTH);

        setSize(1200, 700);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelTitulo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_PRIMARIO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitulo = new JLabel("GESTIÓ DE FACTURES - DOCUMENTS DE COBRAMENT");
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(Color.WHITE);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        JLabel lblFecha = new JLabel("Data: " + LocalDateTime.now().format(formatter));
        lblFecha.setFont(fuenteSubtitulo);
        lblFecha.setForeground(new Color(220, 220, 220));

        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(lblFecha, BorderLayout.EAST);

        return panel;
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(crearPanelBusqueda(), BorderLayout.NORTH);
        panel.add(crearPanelTabla(), BorderLayout.CENTER);
        panel.add(crearPanelEstadisticas(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblFiltrar = new JLabel("Filtrar per:");
        lblFiltrar.setFont(fuenteNegrita);
        lblFiltrar.setForeground(Color.BLACK);
        panel.add(lblFiltrar);

        String[] filtros = {"Totes", "Pendents de pagament", "Pagades", "Per Client", "Per Data"};
        cbxFiltro = new JComboBox<>(filtros);
        cbxFiltro.setFont(fuenteNormal);
        cbxFiltro.setForeground(Color.BLACK);
        cbxFiltro.setBackground(Color.WHITE);
        cbxFiltro.setPreferredSize(new Dimension(160, 35));
        panel.add(cbxFiltro);

        txtBusqueda = new JTextField();
        txtBusqueda.setFont(fuenteNormal);
        txtBusqueda.setForeground(Color.BLACK);
        txtBusqueda.setBackground(Color.WHITE);
        txtBusqueda.setPreferredSize(new Dimension(250, 35));
        txtBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        txtBusqueda.setEnabled(false);
        panel.add(txtBusqueda);

        JButton btnBuscar = crearBoton("Aplicar", COLOR_SECUNDARIO, 100, 35, e -> aplicarFiltro());
        panel.add(btnBuscar);

        JButton btnNetejar = crearBoton("Mostrar Totes", new Color(108, 117, 125), 120, 35, e -> {
            cbxFiltro.setSelectedIndex(0);
            txtBusqueda.setText("");
            txtBusqueda.setEnabled(false);
            cargarDatos();
        });
        panel.add(btnNetejar);

        cbxFiltro.addActionListener(e -> {
            txtBusqueda.setEnabled(cbxFiltro.getSelectedIndex() >= 3);
            if (cbxFiltro.getSelectedIndex() < 3) {
                txtBusqueda.setText("");
            }
        });

        return panel;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(5, 5, 5, 5)
        ));

        String[] columnas = {"ID", "Número Factura", "Client", "Data Emissió", "Venciment", "Base", "IVA", "Total", "Estat"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaFacturas = new JTable(modeloTabla);
        tablaFacturas.setFont(fuenteNormal);
        tablaFacturas.setForeground(COLOR_TEXTO);
        tablaFacturas.setRowHeight(40);
        tablaFacturas.setSelectionBackground(new Color(220, 237, 253));
        tablaFacturas.setShowGrid(true);
        tablaFacturas.setGridColor(new Color(240, 240, 240));

        JTableHeader header = tablaFacturas.getTableHeader();
        header.setFont(fuenteNegrita);
        header.setBackground(COLOR_PRIMARIO);
        header.setForeground(COLOR_TEXTO);
        header.setPreferredSize(new Dimension(header.getWidth(), 45));

        int[] anchos = {60, 130, 200, 90, 90, 90, 70, 100, 80};
        for (int i = 0; i < anchos.length; i++) {
            tablaFacturas.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        // Renderer para columna Estado
        tablaFacturas.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (value instanceof String) {
                    JLabel label = new JLabel((String) value);
                    label.setHorizontalAlignment(JLabel.CENTER);
                    label.setOpaque(true);

                    if ("PENDENT".equals(value)) {
                        label.setBackground(new Color(255, 243, 205));
                        label.setForeground(new Color(133, 100, 4));
                        label.setBorder(BorderFactory.createLineBorder(new Color(255, 193, 7), 1));
                    } else if ("PAGADA".equals(value)) {
                        label.setBackground(new Color(220, 255, 220));
                        label.setForeground(new Color(0, 100, 0));
                        label.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 0), 1));
                    } else if ("VENCUDA".equals(value)) {
                        label.setBackground(new Color(255, 220, 220));
                        label.setForeground(COLOR_PELIGRO);
                        label.setBorder(BorderFactory.createLineBorder(COLOR_PELIGRO, 1));
                    }

                    if (isSelected) label.setBackground(label.getBackground().darker());
                    label.setFont(fuenteNegrita);
                    return label;
                }
                return c;
            }
        });

        // Doble clic para ver detalles
        tablaFacturas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mostrarDetallesFactura();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaFacturas);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, COLOR_BORDE),
                new EmptyBorder(10, 20, 10, 20)
        ));

        panel.add(crearPanelEstadistica("", "Total Factures:", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Import Total:", "0,00 €"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Pendents:", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Pagades:", "0"));

        Component[] components = panel.getComponents();
        lblContador = obtenerLabelValor((JPanel) components[0]);
        lblTotalImporte = obtenerLabelValor((JPanel) components[2]);
        lblPendientes = obtenerLabelValor((JPanel) components[4]);

        return panel;
    }

    private JPanel crearPanelEstadistica(String icono, String titulo, String valor) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Color.WHITE);

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JPanel panelTexto = new JPanel(new BorderLayout());
        panelTexto.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Calibri", Font.PLAIN, 11));
        lblTitulo.setForeground(COLOR_TEXTO);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Calibri", Font.BOLD, 16));
        lblValor.setForeground(COLOR_TEXTO);

        panelTexto.add(lblTitulo, BorderLayout.NORTH);
        panelTexto.add(lblValor, BorderLayout.CENTER);

        panel.add(lblIcono, BorderLayout.WEST);
        panel.add(panelTexto, BorderLayout.CENTER);

        return panel;
    }

    private JLabel obtenerLabelValor(JPanel panelEstadistica) {
        JPanel panelTexto = (JPanel) panelEstadistica.getComponent(1);
        return (JLabel) panelTexto.getComponent(1);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        panel.setBackground(new Color(240, 242, 245));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE));

        panel.add(crearBotonAccion("VEURE DETALLS", COLOR_SECUNDARIO,
                "Veure detalls de la factura", e -> mostrarDetallesFactura()));

        panel.add(crearBotonAccion("MARCAR COM PAGADA", COLOR_EXITO,
                "Marcar factura com a pagada", e -> marcarPagada()));

        panel.add(crearBotonAccion("EXPORTAR XML", new Color(155, 89, 182),
                "Exportar factura a XML (RA05)", e -> exportarXML()));

        panel.add(crearBotonAccion("IMPORTAR XML", new Color(241, 196, 15),
                "Importar factura des de XML", e -> importarXML()));

        panel.add(crearBotonAccion("ACTUALITZAR", new Color(52, 73, 94),
                "Actualitzar llista", e -> {
                    cargarDatos();
                    actualizarEstadisticas();
                }));

        // ===== BOTÓN MENÚ PRINCIPAL =====
        panel.add(crearBotonAccion("MENÚ PRINCIPAL", COLOR_MENU,
                "Tornar al menú principal", e -> volverAlMenuPrincipal()));

        return panel;
    }

    // ===== MÉTODO PARA VOLVER AL MENÚ PRINCIPAL =====
    private void volverAlMenuPrincipal() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='width: 300px; padding: 10px;'>" +
                        "<h3 style='color: #1976d2;'>Tornar al menú principal?</h3>" +
                        "<p>Es tancarà la finestra actual</p>" +
                        "</div></html>",
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new MenuPrincipal().setVisible(true);
            this.dispose();
        }
    }

    private JButton crearBoton(String texto, Color color, int ancho, int alto, ActionListener action) {
        JButton boton = new JButton(texto);
        boton.setFont(fuenteNormal);
        boton.setBackground(color);
        boton.setForeground(Color.BLACK);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(ancho, alto));
        boton.addActionListener(action);

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { boton.setBackground(color.darker()); }
            @Override
            public void mouseExited(MouseEvent e) { boton.setBackground(color); }
        });

        return boton;
    }

    private JButton crearBotonAccion(String texto, Color color, String tooltip, ActionListener action) {
        JButton boton = crearBoton(texto, color, 150, 45, action);
        boton.setFont(fuenteNegrita);
        boton.setToolTipText(tooltip);
        return boton;
    }

    // ========== MÉTODOS DE FUNCIONALIDAD ==========

    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Factura> facturas = facturaDAO.obtenerTodos();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Factura f : facturas) {
            String estado = determinarEstado(f);
            modeloTabla.addRow(new Object[]{
                    f.getId(),
                    f.getNumeroFactura(),
                    f.getCliente() != null ? f.getCliente().getNombre() : "N/A",
                    f.getFechaEmision().format(formatter),
                    f.getFechaVencimiento().format(formatter),
                    String.format("%,.2f €", f.getBaseImponible()),
                    String.format("%,.2f €", f.getTotalIva()),
                    String.format("%,.2f €", f.getTotal()),
                    estado
            });
        }
    }

    private String determinarEstado(Factura f) {
        if (f.isPagada()) return "PAGADA";
        if (f.getFechaVencimiento().isBefore(LocalDateTime.now())) return "VENCUDA";
        return "PENDENT";
    }

    private void actualizarEstadisticas() {
        List<Factura> facturas = facturaDAO.obtenerTodos();

        int total = facturas.size();
        long pendientes = facturas.stream().filter(f -> !f.isPagada()).count();
        long pagadas = facturas.stream().filter(Factura::isPagada).count();

        BigDecimal importeTotal = facturas.stream()
                .map(Factura::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblContador.setText(String.valueOf(total));
        lblTotalImporte.setText(String.format("%,.2f €", importeTotal));
        lblPendientes.setText(String.valueOf(pendientes));

        // Actualizar etiqueta de pagadas
        Component[] componentes = ((JPanel)getContentPane().getComponent(1)).getComponents();
        for (Component comp : componentes) {
            if (comp instanceof JPanel) {
                Component[] subComps = ((JPanel) comp).getComponents();
                for (int i = 0; i < subComps.length; i++) {
                    if (subComps[i] instanceof JPanel) {
                        JPanel panelStat = (JPanel) subComps[i];
                        Component[] statComps = panelStat.getComponents();
                        if (statComps.length > 1 && statComps[1] instanceof JPanel) {
                            JPanel panelTexto = (JPanel) statComps[1];
                            Component[] textoComps = panelTexto.getComponents();
                            if (textoComps.length > 1 && textoComps[1] instanceof JLabel) {
                                JLabel lblValor = (JLabel) textoComps[1];
                                if (i == 6) { // Pagadas
                                    lblValor.setText(String.valueOf(pagadas));
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void aplicarFiltro() {
        String filtro = (String) cbxFiltro.getSelectedItem();
        String busqueda = txtBusqueda.getText().trim();

        List<Factura> todas = facturaDAO.obtenerTodos();
        List<Factura> resultados = new ArrayList<>();

        switch (filtro) {
            case "Totes":
                resultados = todas;
                break;
            case "Pendents de pagament":
                resultados = facturaDAO.obtenerPendientes();
                break;
            case "Pagades":
                resultados = todas.stream()
                        .filter(Factura::isPagada)
                        .collect(Collectors.toList());
                break;
            case "Per Client":
                if (busqueda.isEmpty()) {
                    mostrarMensaje("Introdueixi nom de client", "Atenció", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                List<Cliente> clientes = clienteDAO.buscarPorNombre(busqueda);
                resultados = todas.stream()
                        .filter(f -> clientes.contains(f.getCliente()))
                        .collect(Collectors.toList());
                break;
            case "Per Data":
                if (busqueda.isEmpty()) {
                    mostrarMensaje("Introdueixi data (dd/mm/aaaa)", "Atenció", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    LocalDate fecha = LocalDate.parse(busqueda, formatter);
                    resultados = todas.stream()
                            .filter(f -> f.getFechaEmision().toLocalDate().equals(fecha))
                            .collect(Collectors.toList());
                } catch (Exception e) {
                    mostrarMensaje("Format de data incorrecte", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                break;
            default:
                resultados = todas;
        }

        modeloTabla.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Factura f : resultados) {
            String estado = determinarEstado(f);
            modeloTabla.addRow(new Object[]{
                    f.getId(),
                    f.getNumeroFactura(),
                    f.getCliente().getNombre(),
                    f.getFechaEmision().format(formatter),
                    f.getFechaVencimiento().format(formatter),
                    String.format("%,.2f €", f.getBaseImponible()),
                    String.format("%,.2f €", f.getTotalIva()),
                    String.format("%,.2f €", f.getTotal()),
                    estado
            });
        }

        mostrarMensaje("S'han trobat " + resultados.size() + " factures",
                "Resultats", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarDetallesFactura() {
        int fila = tablaFacturas.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            Factura factura = facturaDAO.obtenerPorId(id);
            if (factura != null) {
                new DetallesFacturaDialog(this, factura).setVisible(true);
            }
        } else {
            mostrarMensaje("Seleccioni una factura", "Atenció", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void marcarPagada() {
        int fila = tablaFacturas.getSelectedRow();
        if (fila < 0) {
            mostrarMensaje("Seleccioni una factura", "Atenció", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = (Long) modeloTabla.getValueAt(fila, 0);
        Factura factura = facturaDAO.obtenerPorId(id);

        if (factura.isPagada()) {
            mostrarMensaje("La factura ja està pagada", "Informació", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Marcar factura " + factura.getNumeroFactura() + " com a pagada?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            facturaDAO.marcarComoPagada(id);
            cargarDatos();
            actualizarEstadisticas();
            mostrarMensaje("Factura marcada com a pagada", "Èxit", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportarXML() {
        int fila = tablaFacturas.getSelectedRow();
        if (fila < 0) {
            mostrarMensaje("Seleccioni una factura", "Atenció", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = (Long) modeloTabla.getValueAt(fila, 0);
        Factura factura = facturaDAO.obtenerPorId(id);

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar Factura a XML");
        fileChooser.setSelectedFile(new java.io.File("factura_" + factura.getNumeroFactura() + ".xml"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                XMLUtil.exportarFactura(factura, fileChooser.getSelectedFile());
                mostrarMensaje("Factura exportada correctament a XML",
                        "Èxit", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                mostrarMensaje("Error exportant: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importarXML() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Importar Factura des de XML");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Fitxers XML (*.xml)", "xml"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Factura factura = XMLUtil.importarFactura(fileChooser.getSelectedFile());

                // Verificar si ya existe por número de factura
                Factura existente = facturaDAO.obtenerPorNumero(factura.getNumeroFactura());

                if (existente != null) {
                    int resp = JOptionPane.showConfirmDialog(this,
                            "La factura " + factura.getNumeroFactura() + " ja existeix. Vol sobreescriure?",
                            "Confirmar", JOptionPane.YES_NO_OPTION);
                    if (resp == JOptionPane.YES_OPTION) {
                        factura.setId(existente.getId());
                        facturaDAO.actualizar(factura);
                    }
                } else {
                    facturaDAO.guardar(factura);
                }

                cargarDatos();
                actualizarEstadisticas();
                mostrarMensaje("Factura importada correctament",
                        "Èxit", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception e) {
                mostrarMensaje("Error important: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    // ========== CLASE INTERNA PARA DETALLES ==========

    class DetallesFacturaDialog extends JDialog {
        public DetallesFacturaDialog(JFrame parent, Factura factura) {
            super(parent, "Detalls de la Factura", true);

            StringBuilder detalles = new StringBuilder();
            detalles.append("══════════════════════════════════════════════════\n");
            detalles.append("             DETALLS DE LA FACTURA\n");
            detalles.append("══════════════════════════════════════════════════\n\n");

            detalles.append(String.format("%-20s: %s\n", "Número", factura.getNumeroFactura()));
            detalles.append(String.format("%-20s: %s\n", "Client", factura.getCliente().getNombre()));
            detalles.append(String.format("%-20s: %s\n", "Data Emissió", factura.getFechaEmision()));
            detalles.append(String.format("%-20s: %s\n", "Data Venciment", factura.getFechaVencimiento()));
            detalles.append(String.format("%-20s: %s\n", "Estat", factura.isPagada() ? "PAGADA" : "PENDENT"));

            if (factura.getAlbaran() != null) {
                detalles.append(String.format("%-20s: %s\n", "Albarà origen", factura.getAlbaran().getNumeroAlbaran()));
            }

            detalles.append("\nLÍNIES DE LA FACTURA:\n");
            detalles.append("-------------------\n");
            for (Factura.LineaFactura linea : factura.getLineas()) {
                String desc = linea.getArticulo().getDescripcion();
                if (desc.length() > 30) desc = desc.substring(0, 27) + "...";

                detalles.append(String.format("  %-30s %3d x %8.2f€ = %10.2f€ (IVA: %.0f%%)\n",
                        desc,
                        linea.getCantidad(),
                        linea.getPrecioUnitario(),
                        linea.getImporteLinea(),
                        linea.getIvaAplicado()));
            }

            detalles.append("\n-------------------\n");
            detalles.append(String.format("BASE IMPOSABLE: %,.2f €\n", factura.getBaseImponible()));
            detalles.append(String.format("TOTAL IVA: %,.2f €\n", factura.getTotalIva()));
            detalles.append(String.format("TOTAL FACTURA: %,.2f €\n", factura.getTotal()));

            if (factura.getObservaciones() != null && !factura.getObservaciones().isEmpty()) {
                detalles.append("\nOBSERVACIONS:\n");
                detalles.append(factura.getObservaciones()).append("\n");
            }

            detalles.append("\n══════════════════════════════════════════════════\n");

            JTextArea textArea = new JTextArea(detalles.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Courier New", Font.PLAIN, 12));
            textArea.setBackground(new Color(248, 249, 250));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(700, 600));

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Detalls Factura: " + factura.getNumeroFactura(),
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}