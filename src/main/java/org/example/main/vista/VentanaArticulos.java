package org.example.main.vista;

import org.example.main.dao.ArticuloDAO;
import org.example.main.model.Articulo;
import org.example.main.MenuPrincipal;  // IMPORTANTE: Importar MenuPrincipal
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VentanaArticulos extends JFrame {

    private ArticuloDAO articuloDAO = new ArticuloDAO();
    private JTable tablaArticulos;
    private DefaultTableModel modeloTabla;
    private JTextField txtBusqueda;
    private JLabel lblContador;
    private JLabel lblValorInventario;

    // Colores profesionales (mismos que en VentanaClientes)
    private final Color COLOR_PRIMARIO = new Color(41, 128, 185);
    private final Color COLOR_SECUNDARIO = new Color(52, 152, 219);
    private final Color COLOR_EXITO = new Color(46, 204, 113);
    private final Color COLOR_ADVERTENCIA = new Color(230, 126, 34);
    private final Color COLOR_PELIGRO = new Color(231, 76, 60);
    private final Color COLOR_FONDO = new Color(248, 249, 250);
    private final Color COLOR_BORDE = new Color(206, 212, 218);
    private final Color COLOR_TEXTO = Color.BLACK;
    private final Color COLOR_MENU = new Color(100, 100, 100);  // Gris para botón menú

    // Fuentes Calibri
    private Font fuenteTitulo = new Font("Calibri", Font.BOLD, 24);
    private Font fuenteSubtitulo = new Font("Calibri", Font.BOLD, 14);
    private Font fuenteNormal = new Font("Calibri", Font.PLAIN, 12);
    private Font fuenteNegrita = new Font("Calibri", Font.BOLD, 12);

    public VentanaArticulos() {
        initComponents();
        cargarDatos();
        actualizarEstadisticas();
    }

    private void initComponents() {
        setTitle("Gestió d'Articles - Sistema de Facturació");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);

        // Panel superior (título)
        JPanel panelTitulo = crearPanelTitulo();
        add(panelTitulo, BorderLayout.NORTH);

        // Panel central
        JPanel panelCentral = crearPanelCentral();
        add(panelCentral, BorderLayout.CENTER);

        // Panel inferior (botones)
        JPanel panelBotones = crearPanelBotones();
        add(panelBotones, BorderLayout.SOUTH);

        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelTitulo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_PRIMARIO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitulo = new JLabel("GESTIÓ D'ARTICLES - CATÀLEG DE PRODUCTES");
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Inventari i catàleg de productes/serveis");
        lblSubtitulo.setFont(fuenteSubtitulo);
        lblSubtitulo.setForeground(new Color(220, 220, 220));

        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(lblSubtitulo, BorderLayout.EAST);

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

        JLabel lblBuscar = new JLabel("Cerca articles:");
        lblBuscar.setFont(fuenteNegrita);
        lblBuscar.setForeground(Color.BLACK);
        panel.add(lblBuscar);

        String[] criterios = {"Per Descripció", "Per Codi", "Per Preu", "Per Stock"};
        JComboBox<String> cbxCriterio = new JComboBox<>(criterios);
        cbxCriterio.setFont(fuenteNormal);
        cbxCriterio.setForeground(Color.BLACK);
        cbxCriterio.setBackground(Color.WHITE);
        cbxCriterio.setPreferredSize(new Dimension(140, 35));
        panel.add(cbxCriterio);

        txtBusqueda = new JTextField();
        txtBusqueda.setFont(fuenteNormal);
        txtBusqueda.setForeground(Color.BLACK);
        txtBusqueda.setBackground(Color.WHITE);
        txtBusqueda.setPreferredSize(new Dimension(250, 35));
        txtBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        txtBusqueda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    buscarArticulos((String) cbxCriterio.getSelectedItem());
                }
            }
        });
        panel.add(txtBusqueda);

        JButton btnBuscar = crearBoton("Buscar", COLOR_SECUNDARIO, 100, 35,
                e -> buscarArticulos((String) cbxCriterio.getSelectedItem()));
        panel.add(btnBuscar);

        JButton btnNetejar = crearBoton("Netejar", new Color(108, 117, 125), 100, 35, e -> {
            txtBusqueda.setText("");
            cargarDatos();
        });
        panel.add(btnNetejar);

        return panel;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(5, 5, 5, 5)
        ));

        String[] columnas = {"ID", "Codi", "Descripció", "Preu", "Stock", "IVA", "Actiu"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 6) return Boolean.class;
                return Object.class;
            }
        };

        tablaArticulos = new JTable(modeloTabla);
        tablaArticulos.setFont(fuenteNormal);
        tablaArticulos.setForeground(COLOR_TEXTO);
        tablaArticulos.setRowHeight(40);
        tablaArticulos.setSelectionBackground(new Color(220, 237, 253));
        tablaArticulos.setShowGrid(true);
        tablaArticulos.setGridColor(new Color(240, 240, 240));

        // Personalizar encabezado
        JTableHeader header = tablaArticulos.getTableHeader();
        header.setFont(fuenteNegrita);
        header.setBackground(COLOR_PRIMARIO);
        header.setForeground(COLOR_TEXTO);
        header.setPreferredSize(new Dimension(header.getWidth(), 45));

        // Anchos de columna
        int[] anchos = {60, 100, 300, 100, 80, 60, 70};
        for (int i = 0; i < anchos.length; i++) {
            tablaArticulos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        // Renderer para columna Actiu
        tablaArticulos.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (value instanceof Boolean) {
                    boolean activo = (Boolean) value;
                    JLabel label = new JLabel(activo ? "ACTIU" : "INACTIU");
                    label.setHorizontalAlignment(JLabel.CENTER);
                    label.setOpaque(true);

                    if (activo) {
                        label.setBackground(new Color(220, 255, 220));
                        label.setForeground(new Color(0, 100, 0));
                        label.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 0), 1));
                    } else {
                        label.setBackground(new Color(255, 220, 220));
                        label.setForeground(new Color(150, 0, 0));
                        label.setBorder(BorderFactory.createLineBorder(new Color(200, 0, 0), 1));
                    }

                    if (isSelected) label.setBackground(label.getBackground().darker());
                    label.setFont(fuenteNegrita);
                    return label;
                }
                return c;
            }
        });

        // Renderer para precio (color según valor)
        tablaArticulos.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                ((JLabel) c).setHorizontalAlignment(JLabel.RIGHT);

                if (value instanceof String) {
                    String texto = (String) value;
                    if (texto.contains("€")) {
                        try {
                            String numStr = texto.replace("€", "").replace(",", "").trim();
                            double precio = Double.parseDouble(numStr);
                            if (precio < 10) c.setForeground(COLOR_EXITO);
                            else if (precio < 50) c.setForeground(Color.BLACK);
                            else c.setForeground(COLOR_ADVERTENCIA);
                        } catch (NumberFormatException e) {
                            c.setForeground(COLOR_TEXTO);
                        }
                    }
                }
                return c;
            }
        });

        // Renderer para stock (color según nivel)
        tablaArticulos.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);

                if (value instanceof Integer) {
                    Integer stock = (Integer) value;
                    if (stock <= 0) {
                        c.setForeground(COLOR_PELIGRO);
                        setToolTipText("Sense stock");
                    } else if (stock < 10) {
                        c.setForeground(COLOR_ADVERTENCIA);
                        setToolTipText("Stock baix");
                    } else {
                        c.setForeground(COLOR_EXITO);
                        setToolTipText("Stock correcte");
                    }
                }
                return c;
            }
        });

        // Doble clic para editar
        tablaArticulos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarArticulo();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaArticulos);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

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

        panel.add(crearPanelEstadistica("", "Total Articles:", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Valor Inventari:", "0,00 €"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Stock Baix (<10):", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Articles Actius:", "0"));

        Component[] components = panel.getComponents();
        lblContador = obtenerLabelValor((JPanel) components[0]);
        lblValorInventario = obtenerLabelValor((JPanel) components[2]);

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

        panel.add(crearBotonAccion("NOU ARTICLE", COLOR_EXITO,
                "Afegir un nou article al catàleg", e -> mostrarDialogoArticulo(null)));

        panel.add(crearBotonAccion("EDITAR ARTICLE", COLOR_SECUNDARIO,
                "Modificar les dades de l'article seleccionat", e -> editarArticulo()));

        panel.add(crearBotonAccion("ELIMINAR ARTICLE", COLOR_PELIGRO,
                "Desactivar article (eliminació lògica)", e -> eliminarArticulo()));

        panel.add(crearBotonAccion("ACTUALITZAR", new Color(52, 73, 94),
                "Actualitzar la llista d'articles", e -> {
                    cargarDatos();
                    actualizarEstadisticas();
                }));

        panel.add(crearBotonAccion("AJUSTAR STOCK", COLOR_ADVERTENCIA,
                "Ajustar manualment l'stock d'un article", e -> ajustarStock()));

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
        List<Articulo> articulos = articuloDAO.obtenerTodos();

        for (Articulo a : articulos) {
            modeloTabla.addRow(new Object[]{
                    a.getId(),
                    a.getCodigo(),
                    a.getDescripcion(),
                    String.format("%,.2f €", a.getPrecioUnitario()),
                    a.getStock(),
                    String.format("%.0f%%", a.getIva()),
                    a.isActivo()
            });
        }
    }

    private void actualizarEstadisticas() {
        List<Articulo> articulos = articuloDAO.obtenerTodos();

        int total = articulos.size();
        long activos = articulos.stream().filter(Articulo::isActivo).count();
        long stockBajo = articulos.stream()
                .filter(a -> a.isActivo() && a.getStock() < 10)
                .count();

        BigDecimal valorInventario = articulos.stream()
                .filter(Articulo::isActivo)
                .map(a -> a.getPrecioUnitario().multiply(new BigDecimal(a.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblContador.setText(String.valueOf(total));
        lblValorInventario.setText(String.format("%,.2f €", valorInventario));

        // Actualizar otras estadísticas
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
                                if (i == 4) { // Stock bajo
                                    lblValor.setText(String.valueOf(stockBajo));
                                } else if (i == 6) { // Activos
                                    lblValor.setText(String.valueOf(activos));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void buscarArticulos(String criterio) {
        String texto = txtBusqueda.getText().trim();
        if (texto.isEmpty()) {
            cargarDatos();
            return;
        }

        modeloTabla.setRowCount(0);
        List<Articulo> resultados;

        switch (criterio) {
            case "Per Descripció":
                resultados = articuloDAO.buscarPorDescripcion(texto);
                break;
            case "Per Codi":
                Articulo a = articuloDAO.obtenerPorCodigo(texto);
                resultados = a != null ? List.of(a) : List.of();
                break;
            case "Per Preu":
                try {
                    BigDecimal precio = new BigDecimal(texto.replace(",", "."));
                    resultados = articuloDAO.buscarPorRangoPrecio(
                            precio.subtract(new BigDecimal("10")),
                            precio.add(new BigDecimal("10")));
                } catch (NumberFormatException e) {
                    mostrarMensaje("Introdueixi un preu vàlid", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                break;
            case "Per Stock":
                try {
                    Integer stock = Integer.parseInt(texto);
                    resultados = articuloDAO.obtenerConStockBajo(stock);
                } catch (NumberFormatException e) {
                    mostrarMensaje("Introdueixi un número vàlid", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                break;
            default:
                resultados = List.of();
        }

        for (Articulo art : resultados) {
            modeloTabla.addRow(new Object[]{
                    art.getId(),
                    art.getCodigo(),
                    art.getDescripcion(),
                    String.format("%,.2f €", art.getPrecioUnitario()),
                    art.getStock(),
                    String.format("%.0f%%", art.getIva()),
                    art.isActivo()
            });
        }

        mostrarMensaje("S'han trobat " + resultados.size() + " articles",
                "Resultats", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarDialogoArticulo(Articulo articulo) {
        DialogoArticulo dialogo = new DialogoArticulo(this, articulo);
        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            cargarDatos();
            actualizarEstadisticas();
        }
    }

    private void editarArticulo() {
        int fila = tablaArticulos.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            Articulo articulo = articuloDAO.obtenerPorId(id);
            if (articulo != null) {
                mostrarDialogoArticulo(articulo);
            }
        } else {
            mostrarMensaje("Si us plau, seleccioni un article per editar",
                    "Article no seleccionat", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarArticulo() {
        int fila = tablaArticulos.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            String descripcion = (String) modeloTabla.getValueAt(fila, 2);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><div style='width: 350px; padding: 10px;'>" +
                            "<h3 style='color: #d32f2f;'>Confirmar Eliminació</h3>" +
                            "<p>Està segur que vol desactivar l'article:</p>" +
                            "<p style='text-align: center; font-weight: bold;'>" +
                            descripcion + "</p>" +
                            "<p><i>Atenció: L'article quedarà com INACTIU</i></p>" +
                            "</div></html>",
                    "Confirmar Eliminació",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                articuloDAO.eliminarLogico(id);
                cargarDatos();
                actualizarEstadisticas();
            }
        } else {
            mostrarMensaje("Si us plau, seleccioni un article per eliminar",
                    "Article no seleccionat", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ajustarStock() {
        int fila = tablaArticulos.getSelectedRow();
        if (fila < 0) {
            mostrarMensaje("Seleccioni un article per ajustar l'stock",
                    "Article no seleccionat", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = (Long) modeloTabla.getValueAt(fila, 0);
        Articulo articulo = articuloDAO.obtenerPorId(id);

        String input = JOptionPane.showInputDialog(this,
                "Stock actual: " + articulo.getStock() + "\n" +
                        "Introdueixi el nou stock:",
                "Ajustar Stock",
                JOptionPane.QUESTION_MESSAGE);

        if (input != null && !input.trim().isEmpty()) {
            try {
                int nuevoStock = Integer.parseInt(input.trim());
                int diferencia = nuevoStock - articulo.getStock();
                articuloDAO.actualizarStock(id, Math.abs(diferencia), diferencia > 0);
                cargarDatos();
                actualizarEstadisticas();
                mostrarMensaje("Stock actualitzat correctament", "Èxit", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                mostrarMensaje("Introdueixi un número vàlid", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    // ========== CLASE INTERNA PARA EL DIÁLOGO DE ARTÍCULO ==========

    class DialogoArticulo extends JDialog {
        private boolean guardado = false;
        private Articulo articulo;

        private JTextField txtCodigo, txtDescripcion, txtPrecio, txtStock, txtIva;
        private JTextArea txtObservaciones;
        private JCheckBox chkActivo;
        private JLabel lblEstadoCodigo;

        public DialogoArticulo(JFrame parent, Articulo articulo) {
            super(parent, articulo == null ? "Nou Article" : "Editar Article", true);
            this.articulo = articulo;
            initComponents();
            pack();
            setSize(500, 550);
            setLocationRelativeTo(parent);
        }

        private void initComponents() {
            setLayout(new BorderLayout());
            getContentPane().setBackground(Color.WHITE);

            JPanel panelFormulario = crearPanelFormulario();
            JScrollPane scrollPane = new JScrollPane(panelFormulario);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());

            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
            panelBotones.setBackground(new Color(240, 242, 245));
            panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE));

            JButton btnGuardar = crearBoton("GUARDAR", COLOR_EXITO, 150, 40, e -> guardarArticulo());
            JButton btnCancelar = crearBoton("CANCEL·LAR", COLOR_PELIGRO, 150, 40, e -> dispose());

            panelBotones.add(btnGuardar);
            panelBotones.add(btnCancelar);

            add(scrollPane, BorderLayout.CENTER);
            add(panelBotones, BorderLayout.SOUTH);

            if (articulo != null) {
                cargarDatosArticulo();
            }
        }

        private JPanel crearPanelFormulario() {
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;

            // Título
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            JLabel lblTitulo = new JLabel(articulo == null ? "AFEGIR NOU ARTICLE" : "MODIFICAR ARTICLE");
            lblTitulo.setFont(new Font("Calibri", Font.BOLD, 18));
            lblTitulo.setForeground(COLOR_PRIMARIO);
            panel.add(lblTitulo, gbc);

            gbc.gridwidth = 1;
            int fila = 1;

            // Código con validación
            JPanel panelCodigo = new JPanel(new BorderLayout(5, 0));
            panelCodigo.setBackground(Color.WHITE);

            txtCodigo = new JTextField(15);
            txtCodigo.setPreferredSize(new Dimension(150, 35));
            txtCodigo.setFont(fuenteNormal);
            txtCodigo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { validarCodigo(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { validarCodigo(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { validarCodigo(); }
            });

            lblEstadoCodigo = new JLabel(" ");
            lblEstadoCodigo.setFont(fuenteNegrita);

            panelCodigo.add(txtCodigo, BorderLayout.CENTER);
            panelCodigo.add(lblEstadoCodigo, BorderLayout.EAST);

            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblCodigo = new JLabel("Codi *:");
            lblCodigo.setFont(fuenteNegrita);
            lblCodigo.setForeground(COLOR_PELIGRO);
            panel.add(lblCodigo, gbc);

            gbc.gridx = 1;
            panel.add(panelCodigo, gbc);
            fila++;

            // Descripción
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblDescripcion = new JLabel("Descripció *:");
            lblDescripcion.setFont(fuenteNegrita);
            lblDescripcion.setForeground(COLOR_PELIGRO);
            panel.add(lblDescripcion, gbc);

            txtDescripcion = new JTextField(25);
            txtDescripcion.setPreferredSize(new Dimension(250, 35));
            txtDescripcion.setFont(fuenteNormal);
            gbc.gridx = 1;
            panel.add(txtDescripcion, gbc);
            fila++;

            // Precio
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblPrecio = new JLabel("Preu Unitari (€) *:");
            lblPrecio.setFont(fuenteNegrita);
            lblPrecio.setForeground(COLOR_PELIGRO);
            panel.add(lblPrecio, gbc);

            txtPrecio = new JTextField(10);
            txtPrecio.setPreferredSize(new Dimension(150, 35));
            txtPrecio.setFont(fuenteNormal);
            txtPrecio.setToolTipText("Exemple: 25.50");
            gbc.gridx = 1;
            panel.add(txtPrecio, gbc);
            fila++;

            // Stock
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblStock = new JLabel("Stock:");
            lblStock.setFont(fuenteNegrita);
            lblStock.setForeground(COLOR_TEXTO);
            panel.add(lblStock, gbc);

            txtStock = new JTextField(5);
            txtStock.setText("0");
            txtStock.setPreferredSize(new Dimension(100, 35));
            txtStock.setFont(fuenteNormal);
            gbc.gridx = 1;
            panel.add(txtStock, gbc);
            fila++;

            // IVA
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblIva = new JLabel("IVA (%):");
            lblIva.setFont(fuenteNegrita);
            lblIva.setForeground(COLOR_TEXTO);
            panel.add(lblIva, gbc);

            txtIva = new JTextField(5);
            txtIva.setText("21.00");
            txtIva.setPreferredSize(new Dimension(100, 35));
            txtIva.setFont(fuenteNormal);
            gbc.gridx = 1;
            panel.add(txtIva, gbc);
            fila++;

            // Activo
            gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
            chkActivo = new JCheckBox("Article Actiu");
            chkActivo.setFont(fuenteNegrita);
            chkActivo.setSelected(true);
            chkActivo.setBackground(Color.WHITE);
            panel.add(chkActivo, gbc);
            fila++;

            // Observaciones
            gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
            JLabel lblObs = new JLabel("Observacions:");
            lblObs.setFont(fuenteNegrita);
            panel.add(lblObs, gbc);
            fila++;

            gbc.gridy = fila; gbc.fill = GridBagConstraints.BOTH;
            txtObservaciones = new JTextArea(4, 30);
            txtObservaciones.setFont(fuenteNormal);
            txtObservaciones.setLineWrap(true);
            txtObservaciones.setWrapStyleWord(true);
            txtObservaciones.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));

            JScrollPane scrollObs = new JScrollPane(txtObservaciones);
            panel.add(scrollObs, gbc);

            return panel;
        }

        private void validarCodigo() {
            String codigo = txtCodigo.getText().trim();
            if (codigo.isEmpty()) {
                lblEstadoCodigo.setText(" ");
                return;
            }

            if (Articulo.validarCodigo(codigo)) {
                lblEstadoCodigo.setText("✓");
                lblEstadoCodigo.setForeground(new Color(0, 100, 0));
            } else {
                lblEstadoCodigo.setText("✗");
                lblEstadoCodigo.setForeground(COLOR_PELIGRO);
            }
        }

        private void cargarDatosArticulo() {
            txtCodigo.setText(articulo.getCodigo());
            txtDescripcion.setText(articulo.getDescripcion());
            txtPrecio.setText(String.format("%.2f", articulo.getPrecioUnitario()));
            txtStock.setText(String.valueOf(articulo.getStock()));
            txtIva.setText(String.format("%.2f", articulo.getIva()));
            txtObservaciones.setText(articulo.getObservaciones());
            chkActivo.setSelected(articulo.isActivo());
            validarCodigo();
        }

        private void guardarArticulo() {
            if (!validarCampos()) return;

            try {
                Articulo articuloGuardar = articulo != null ? articulo : new Articulo();

                articuloGuardar.setCodigo(txtCodigo.getText().trim().toUpperCase());
                articuloGuardar.setDescripcion(txtDescripcion.getText().trim());

                String precioStr = txtPrecio.getText().trim().replace(",", ".");
                articuloGuardar.setPrecioUnitario(new BigDecimal(precioStr));

                articuloGuardar.setStock(Integer.parseInt(txtStock.getText().trim()));

                String ivaStr = txtIva.getText().trim().replace(",", ".");
                articuloGuardar.setIva(new BigDecimal(ivaStr));

                articuloGuardar.setObservaciones(txtObservaciones.getText().trim());
                articuloGuardar.setActivo(chkActivo.isSelected());
                articuloGuardar.setFechaModificacion(LocalDateTime.now());

                if (articulo == null) {
                    articuloDAO.guardar(articuloGuardar);
                    mostrarMensaje("Article creat correctament", "Èxit", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    articuloDAO.actualizar(articuloGuardar);
                    mostrarMensaje("Article actualitzat correctament", "Èxit", JOptionPane.INFORMATION_MESSAGE);
                }

                guardado = true;
                dispose();

            } catch (NumberFormatException e) {
                mostrarMensaje("Error en format de número: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                mostrarMensaje("Error en guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }

        private boolean validarCampos() {
            if (txtCodigo.getText().trim().isEmpty()) {
                mostrarError("El codi és obligatori", txtCodigo);
                return false;
            }
            if (!Articulo.validarCodigo(txtCodigo.getText().trim())) {
                mostrarError("Format de codi invàlid (3-20 caràcters, majúscules, números o guions)", txtCodigo);
                return false;
            }
            if (txtDescripcion.getText().trim().isEmpty()) {
                mostrarError("La descripció és obligatòria", txtDescripcion);
                return false;
            }
            try {
                new BigDecimal(txtPrecio.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                mostrarError("Preu invàlid", txtPrecio);
                return false;
            }
            try {
                Integer.parseInt(txtStock.getText().trim());
            } catch (NumberFormatException e) {
                mostrarError("Stock invàlid", txtStock);
                return false;
            }
            try {
                new BigDecimal(txtIva.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                mostrarError("IVA invàlid", txtIva);
                return false;
            }
            return true;
        }

        private void mostrarError(String mensaje, JTextField campo) {
            campo.setBorder(BorderFactory.createLineBorder(COLOR_PELIGRO, 2));
            campo.requestFocus();
            JOptionPane.showMessageDialog(this, mensaje, "Error de validació", JOptionPane.ERROR_MESSAGE);
        }

        public boolean isGuardado() {
            return guardado;
        }
    }
}