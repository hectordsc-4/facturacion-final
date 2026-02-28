package org.example.main.vista;

import org.example.main.dao.AlbaranDAO;
import org.example.main.dao.ArticuloDAO;
import org.example.main.dao.ClienteDAO;
import org.example.main.model.Albaran;
import org.example.main.model.Articulo;
import org.example.main.model.Cliente;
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

public class VentanaAlbaranes extends JFrame {

    private AlbaranDAO albaranDAO = new AlbaranDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();
    private ArticuloDAO articuloDAO = new ArticuloDAO();

    private JTable tablaAlbaranes;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> cbxFiltro;
    private JTextField txtBusqueda;
    private JLabel lblContador;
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

    public VentanaAlbaranes() {
        initComponents();
        cargarDatos();
        actualizarEstadisticas();
    }

    private void initComponents() {
        setTitle("Gestió d'Albarans - Sistema de Facturació");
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

        JLabel lblTitulo = new JLabel("GESTIÓ D'ALBARANS - DOCUMENTS D'ENTREGA");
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

        String[] filtros = {"Tots", "Pendents Factura", "Facturats", "Per Client", "Per Data"};
        cbxFiltro = new JComboBox<>(filtros);
        cbxFiltro.setFont(fuenteNormal);
        cbxFiltro.setForeground(Color.BLACK);
        cbxFiltro.setBackground(Color.WHITE);
        cbxFiltro.setPreferredSize(new Dimension(140, 35));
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

        JButton btnNetejar = crearBoton("Mostrar Tots", new Color(108, 117, 125), 120, 35, e -> {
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

        String[] columnas = {"ID", "Número Albarà", "Client", "Data", "Total", "Estat", "Factura"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaAlbaranes = new JTable(modeloTabla);
        tablaAlbaranes.setFont(fuenteNormal);
        tablaAlbaranes.setForeground(COLOR_TEXTO);
        tablaAlbaranes.setRowHeight(40);
        tablaAlbaranes.setSelectionBackground(new Color(220, 237, 253));
        tablaAlbaranes.setShowGrid(true);
        tablaAlbaranes.setGridColor(new Color(240, 240, 240));

        JTableHeader header = tablaAlbaranes.getTableHeader();
        header.setFont(fuenteNegrita);
        header.setBackground(COLOR_PRIMARIO);
        header.setForeground(COLOR_TEXTO);
        header.setPreferredSize(new Dimension(header.getWidth(), 45));

        int[] anchos = {60, 150, 250, 100, 120, 100, 120};
        for (int i = 0; i < anchos.length; i++) {
            tablaAlbaranes.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        // Renderer para columna Estado
        tablaAlbaranes.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (value instanceof String) {
                    JLabel label = new JLabel((String) value);
                    label.setHorizontalAlignment(JLabel.CENTER);
                    label.setOpaque(true);

                    if ("PENDENT FACTURA".equals(value)) {
                        label.setBackground(new Color(255, 243, 205));
                        label.setForeground(new Color(133, 100, 4));
                        label.setBorder(BorderFactory.createLineBorder(new Color(255, 193, 7), 1));
                    } else if ("FACTURAT".equals(value)) {
                        label.setBackground(new Color(220, 255, 220));
                        label.setForeground(new Color(0, 100, 0));
                        label.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 0), 1));
                    }

                    if (isSelected) label.setBackground(label.getBackground().darker());
                    label.setFont(fuenteNegrita);
                    return label;
                }
                return c;
            }
        });

        // Doble clic para ver detalles
        tablaAlbaranes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mostrarDetallesAlbaran();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaAlbaranes);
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

        panel.add(crearPanelEstadistica("", "Total Albarans:", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Pendents Factura:", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Import Total:", "0,00 €"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Facturats:", "0"));

        Component[] components = panel.getComponents();
        lblContador = obtenerLabelValor((JPanel) components[0]);
        lblPendientes = obtenerLabelValor((JPanel) components[2]);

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

        panel.add(crearBotonAccion("NOU ALBARÀ", COLOR_EXITO,
                "Crear un nou albarà", e -> mostrarEditorAlbaran(null)));

        panel.add(crearBotonAccion("VEURE LÍNIES", COLOR_SECUNDARIO,
                "Veure les línies de l'albarà seleccionat", e -> mostrarDetallesAlbaran()));

        panel.add(crearBotonAccion("GENERAR FACTURA", new Color(155, 89, 182),
                "Generar factura des d'aquest albarà", e -> generarFactura()));

        panel.add(crearBotonAccion("ANULAR ALBARÀ", COLOR_PELIGRO,
                "Anular l'albarà i retornar stock", e -> anularAlbaran()));

        panel.add(crearBotonAccion("ACTUALITZAR", new Color(52, 73, 94),
                "Actualitzar la llista", e -> {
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
        JButton boton = crearBoton(texto, color, 160, 45, action);
        boton.setFont(fuenteNegrita);
        boton.setToolTipText(tooltip);
        return boton;
    }

    // ========== MÉTODOS DE FUNCIONALIDAD ==========

    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Albaran> albaranes = albaranDAO.obtenerTodos();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Albaran a : albaranes) {
            modeloTabla.addRow(new Object[]{
                    a.getId(),
                    a.getNumeroAlbaran(),
                    a.getCliente() != null ? a.getCliente().getNombre() : "N/A",
                    a.getFechaEmision().format(formatter),
                    String.format("%,.2f €", a.getTotal()),
                    a.isFacturado() ? "FACTURAT" : "PENDENT FACTURA",
                    a.isFacturado() ? "Sí" : "No"
            });
        }
    }

    private void actualizarEstadisticas() {
        List<Albaran> albaranes = albaranDAO.obtenerTodos();

        int total = albaranes.size();
        long pendientes = albaranes.stream().filter(a -> !a.isFacturado()).count();
        long facturados = albaranes.stream().filter(Albaran::isFacturado).count();

        BigDecimal importeTotal = albaranes.stream()
                .map(Albaran::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblContador.setText(String.valueOf(total));
        lblPendientes.setText(String.valueOf(pendientes));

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
                                if (i == 4) {
                                    lblValor.setText(String.format("%,.2f €", importeTotal));
                                } else if (i == 6) {
                                    lblValor.setText(String.valueOf(facturados));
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

        modeloTabla.setRowCount(0);
        List<Albaran> resultados = new ArrayList<>();

        switch (filtro) {
            case "Tots":
                resultados = albaranDAO.obtenerTodos();
                break;
            case "Pendents Factura":
                resultados = albaranDAO.obtenerNoFacturados();
                break;
            case "Facturats":
                resultados = albaranDAO.obtenerTodos().stream()
                        .filter(Albaran::isFacturado)
                        .toList();
                break;
            case "Per Client":
                if (busqueda.isEmpty()) {
                    mostrarMensaje("Introdueixi nom de client", "Atenció", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                List<Cliente> clientes = clienteDAO.buscarPorNombre(busqueda);
                for (Cliente c : clientes) {
                    resultados.addAll(albaranDAO.obtenerPorCliente(c.getId()));
                }
                break;
            case "Per Data":
                if (busqueda.isEmpty()) {
                    mostrarMensaje("Introdueixi data (dd/mm/aaaa)", "Atenció", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    LocalDate fecha = LocalDate.parse(busqueda, formatter);
                    LocalDateTime inicio = fecha.atStartOfDay();
                    LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
                    resultados = albaranDAO.obtenerPorFecha(inicio, fin);
                } catch (Exception e) {
                    mostrarMensaje("Format de data incorrecte", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                break;
            default:
                resultados = albaranDAO.obtenerTodos();
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Albaran a : resultados) {
            modeloTabla.addRow(new Object[]{
                    a.getId(),
                    a.getNumeroAlbaran(),
                    a.getCliente().getNombre(),
                    a.getFechaEmision().format(formatter),
                    String.format("%,.2f €", a.getTotal()),
                    a.isFacturado() ? "FACTURAT" : "PENDENT FACTURA",
                    a.isFacturado() ? "Sí" : "No"
            });
        }

        mostrarMensaje("S'han trobat " + resultados.size() + " albarans",
                "Resultats", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarEditorAlbaran(Albaran albaran) {
        EditorAlbaranDialog dialogo = new EditorAlbaranDialog(this, albaran);
        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            cargarDatos();
            actualizarEstadisticas();
        }
    }

    private void mostrarDetallesAlbaran() {
        int fila = tablaAlbaranes.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            Albaran albaran = albaranDAO.obtenerPorId(id);
            if (albaran != null) {
                new DetallesAlbaranDialog(this, albaran).setVisible(true);
            }
        } else {
            mostrarMensaje("Seleccioni un albarà", "Atenció", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void generarFactura() {
        int fila = tablaAlbaranes.getSelectedRow();
        if (fila < 0) {
            mostrarMensaje("Seleccioni un albarà", "Atenció", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = (Long) modeloTabla.getValueAt(fila, 0);
        String estado = (String) modeloTabla.getValueAt(fila, 5);

        if ("FACTURAT".equals(estado)) {
            mostrarMensaje("Aquest albarà ja està facturat", "Atenció", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Vol generar una factura per aquest albarà?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                org.example.main.model.Factura factura = albaranDAO.generarFactura(id);
                mostrarMensaje("Factura " + factura.getNumeroFactura() + " generada correctament",
                        "Èxit", JOptionPane.INFORMATION_MESSAGE);
                cargarDatos();
                actualizarEstadisticas();
            } catch (Exception e) {
                mostrarMensaje("Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void anularAlbaran() {
        int fila = tablaAlbaranes.getSelectedRow();
        if (fila < 0) {
            mostrarMensaje("Seleccioni un albarà", "Atenció", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = (Long) modeloTabla.getValueAt(fila, 0);
        String numero = (String) modeloTabla.getValueAt(fila, 1);
        String estado = (String) modeloTabla.getValueAt(fila, 5);

        if ("FACTURAT".equals(estado)) {
            mostrarMensaje("No es pot anular un albarà facturat", "Atenció", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='width: 300px;'>" +
                        "<h3 style='color: #d32f2f;'>Anular Albarà</h3>" +
                        "<p>Està segur que vol anular l'albarà <b>" + numero + "</b>?</p>" +
                        "<p><i>Es retornarà l'stock dels articles</i></p>" +
                        "</div></html>",
                "Confirmar Anul·lació",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                albaranDAO.anularAlbaran(id);
                mostrarMensaje("Albarà anulat correctament", "Èxit", JOptionPane.INFORMATION_MESSAGE);
                cargarDatos();
                actualizarEstadisticas();
            } catch (Exception e) {
                mostrarMensaje("Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    // ========== CLASES INTERNAS ==========

    class EditorAlbaranDialog extends JDialog {
        private boolean guardado = false;
        private Albaran albaran;
        private List<Albaran.LineaAlbaran> lineasTemp = new ArrayList<>();

        private JComboBox<Cliente> cbxCliente;
        private JTable tablaLineas;
        private DefaultTableModel modeloLineas;
        private JLabel lblTotal;
        private JTextArea txtObservaciones;

        public EditorAlbaranDialog(JFrame parent, Albaran albaran) {
            super(parent, albaran == null ? "Nou Albarà" : "Editar Albarà", true);
            this.albaran = albaran;
            if (albaran != null) {
                lineasTemp.addAll(albaran.getLineas());
            }
            initComponents();
            pack();
            setSize(900, 600);
            setLocationRelativeTo(parent);
        }

        private void initComponents() {
            setLayout(new BorderLayout());
            getContentPane().setBackground(Color.WHITE);

            JPanel panelDatos = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
            panelDatos.setBackground(new Color(240, 242, 245));
            panelDatos.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE));

            JLabel lblCliente = new JLabel("Client:");
            lblCliente.setFont(fuenteNegrita);
            panelDatos.add(lblCliente);

            cbxCliente = new JComboBox<>();
            cbxCliente.setFont(fuenteNormal);
            cbxCliente.setPreferredSize(new Dimension(300, 35));
            clienteDAO.obtenerTodos().forEach(cbxCliente::addItem);
            panelDatos.add(cbxCliente);

            if (albaran != null && albaran.getCliente() != null) {
                cbxCliente.setSelectedItem(albaran.getCliente());
            }

            JLabel lblNumero = new JLabel(albaran != null ?
                    "Albarà: " + albaran.getNumeroAlbaran() :
                    "Nou albarà (número automàtic)");
            lblNumero.setFont(fuenteNormal);
            lblNumero.setForeground(COLOR_SECUNDARIO);
            panelDatos.add(lblNumero);

            add(panelDatos, BorderLayout.NORTH);

            JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
            panelCentral.setBackground(Color.WHITE);
            panelCentral.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JPanel panelBotonesLineas = new JPanel(new FlowLayout(FlowLayout.LEFT));
            panelBotonesLineas.setBackground(Color.WHITE);

            JButton btnAddLinea = crearBoton("Afegir Article", COLOR_EXITO, 150, 35,
                    e -> agregarLinea());
            JButton btnRemoveLinea = crearBoton("Eliminar Línia", COLOR_PELIGRO, 150, 35,
                    e -> eliminarLinea());

            panelBotonesLineas.add(btnAddLinea);
            panelBotonesLineas.add(btnRemoveLinea);

            panelCentral.add(panelBotonesLineas, BorderLayout.NORTH);

            String[] columnasLineas = {"Article", "Quantitat", "Preu", "Descompte %", "Import"};
            modeloLineas = new DefaultTableModel(columnasLineas, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };

            tablaLineas = new JTable(modeloLineas);
            tablaLineas.setFont(fuenteNormal);
            tablaLineas.setRowHeight(35);
            tablaLineas.getTableHeader().setFont(fuenteNegrita);

            JScrollPane scrollLineas = new JScrollPane(tablaLineas);
            scrollLineas.setPreferredSize(new Dimension(800, 300));
            panelCentral.add(scrollLineas, BorderLayout.CENTER);

            JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            panelTotal.setBackground(Color.WHITE);

            lblTotal = new JLabel("TOTAL: 0,00 €");
            lblTotal.setFont(new Font("Calibri", Font.BOLD, 18));
            lblTotal.setForeground(COLOR_PRIMARIO);
            panelTotal.add(lblTotal);

            panelCentral.add(panelTotal, BorderLayout.SOUTH);

            add(panelCentral, BorderLayout.CENTER);

            JPanel panelInferior = new JPanel(new BorderLayout());
            panelInferior.setBackground(new Color(240, 242, 245));
            panelInferior.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE));

            JPanel panelObs = new JPanel(new BorderLayout());
            panelObs.setBackground(new Color(240, 242, 245));
            panelObs.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

            JLabel lblObs = new JLabel("Observacions:");
            lblObs.setFont(fuenteNegrita);
            panelObs.add(lblObs, BorderLayout.NORTH);

            txtObservaciones = new JTextArea(3, 50);
            txtObservaciones.setFont(fuenteNormal);
            txtObservaciones.setLineWrap(true);
            JScrollPane scrollObs = new JScrollPane(txtObservaciones);
            panelObs.add(scrollObs, BorderLayout.CENTER);

            panelInferior.add(panelObs, BorderLayout.CENTER);

            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
            panelBotones.setBackground(new Color(240, 242, 245));

            JButton btnGuardar = crearBoton("GUARDAR ALBARÀ", COLOR_EXITO, 180, 40,
                    e -> guardarAlbaran());
            JButton btnCancelar = crearBoton("CANCEL·LAR", COLOR_PELIGRO, 150, 40,
                    e -> dispose());

            panelBotones.add(btnGuardar);
            panelBotones.add(btnCancelar);
            panelInferior.add(panelBotones, BorderLayout.SOUTH);

            add(panelInferior, BorderLayout.SOUTH);

            if (albaran != null) {
                txtObservaciones.setText(albaran.getObservaciones());
                for (Albaran.LineaAlbaran linea : albaran.getLineas()) {
                    modeloLineas.addRow(new Object[]{
                            linea.getArticulo().getDescripcion(),
                            linea.getCantidad(),
                            String.format("%.2f €", linea.getPrecioUnitario()),
                            linea.getDescuento() + "%",
                            String.format("%.2f €", linea.getImporteLinea())
                    });
                }
                actualizarTotal();
            }
        }

        private void agregarLinea() {
            String codigo = JOptionPane.showInputDialog(this,
                    "Introdueixi codi de l'article:", "Seleccionar Article",
                    JOptionPane.QUESTION_MESSAGE);

            if (codigo != null && !codigo.trim().isEmpty()) {
                Articulo articulo = articuloDAO.obtenerPorCodigo(codigo.trim());
                if (articulo == null) {
                    mostrarMensaje("Article no trobat", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String cantStr = JOptionPane.showInputDialog(this,
                        "Quantitat (stock disponible: " + articulo.getStock() + "):",
                        "Quantitat", JOptionPane.QUESTION_MESSAGE);

                if (cantStr != null && !cantStr.trim().isEmpty()) {
                    try {
                        int cantidad = Integer.parseInt(cantStr.trim());
                        if (!articulo.hayStock(cantidad)) {
                            mostrarMensaje("Stock insuficient", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        Albaran.LineaAlbaran linea = new Albaran.LineaAlbaran(articulo, cantidad);

                        modeloLineas.addRow(new Object[]{
                                articulo.getDescripcion(),
                                cantidad,
                                String.format("%.2f €", articulo.getPrecioUnitario()),
                                "0%",
                                String.format("%.2f €", linea.getImporteLinea())
                        });

                        lineasTemp.add(linea);
                        actualizarTotal();

                    } catch (NumberFormatException e) {
                        mostrarMensaje("Quantitat invàlida", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }

        private void eliminarLinea() {
            int fila = tablaLineas.getSelectedRow();
            if (fila >= 0) {
                modeloLineas.removeRow(fila);
                lineasTemp.remove(fila);
                actualizarTotal();
            }
        }

        private void actualizarTotal() {
            BigDecimal total = lineasTemp.stream()
                    .map(Albaran.LineaAlbaran::getImporteLinea)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            lblTotal.setText("TOTAL: " + String.format("%,.2f €", total));
        }

        private void guardarAlbaran() {
            if (cbxCliente.getSelectedItem() == null) {
                mostrarMensaje("Seleccioni un client", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (lineasTemp.isEmpty()) {
                mostrarMensaje("L'albarà ha de tenir almenys una línia", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (Albaran.LineaAlbaran linea : lineasTemp) {
                if (!linea.getArticulo().hayStock(linea.getCantidad())) {
                    mostrarMensaje("Stock insuficient per a " + linea.getArticulo().getDescripcion(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            try {
                Albaran albaranGuardar = albaran != null ? albaran : new Albaran();

                albaranGuardar.setCliente((Cliente) cbxCliente.getSelectedItem());

                albaranGuardar.getLineas().clear();
                for (Albaran.LineaAlbaran linea : lineasTemp) {
                    linea.setAlbaran(albaranGuardar);
                    albaranGuardar.getLineas().add(linea);
                }

                albaranGuardar.setObservaciones(txtObservaciones.getText().trim());
                albaranGuardar.recalcularTotales();

                if (albaran == null) {
                    albaranDAO.guardarConLineas(albaranGuardar);
                    mostrarMensaje("Albarà creat correctament", "Èxit", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    albaranDAO.actualizar(albaranGuardar);
                    mostrarMensaje("Albarà actualitzat", "Èxit", JOptionPane.INFORMATION_MESSAGE);
                }

                guardado = true;
                dispose();

            } catch (Exception e) {
                mostrarMensaje("Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }

        public boolean isGuardado() {
            return guardado;
        }
    }

    class DetallesAlbaranDialog extends JDialog {
        public DetallesAlbaranDialog(JFrame parent, Albaran albaran) {
            super(parent, "Detalls de l'Albarà", true);

            StringBuilder detalles = new StringBuilder();
            detalles.append("══════════════════════════════════════════════════\n");
            detalles.append("             DETALLS DE L'ALBARÀ\n");
            detalles.append("══════════════════════════════════════════════════\n\n");

            detalles.append(String.format("%-20s: %s\n", "Número", albaran.getNumeroAlbaran()));
            detalles.append(String.format("%-20s: %s\n", "Client", albaran.getCliente().getNombre()));
            detalles.append(String.format("%-20s: %s\n", "Data", albaran.getFechaEmision()));
            detalles.append(String.format("%-20s: %s\n", "Estat", albaran.isFacturado() ? "FACTURAT" : "PENDENT"));
            detalles.append(String.format("%-20s: %s\n\n", "Observacions",
                    albaran.getObservaciones() != null ? albaran.getObservaciones() : "---"));

            detalles.append("LÍNIES DE L'ALBARÀ:\n");
            detalles.append("-------------------\n");
            for (Albaran.LineaAlbaran linea : albaran.getLineas()) {
                String desc = linea.getArticulo().getDescripcion();
                if (desc.length() > 30) desc = desc.substring(0, 27) + "...";

                detalles.append(String.format("  %-30s %3d x %8.2f€ = %10.2f€\n",
                        desc,
                        linea.getCantidad(),
                        linea.getPrecioUnitario(),
                        linea.getImporteLinea()));
            }

            detalles.append("\n-------------------\n");
            detalles.append(String.format("TOTAL: %,.2f €\n", albaran.getTotal()));
            detalles.append("══════════════════════════════════════════════════\n");

            JTextArea textArea = new JTextArea(detalles.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Courier New", Font.PLAIN, 12));
            textArea.setBackground(new Color(248, 249, 250));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 500));

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Detalls Albarà: " + albaran.getNumeroAlbaran(),
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}