package org.example.main.vista;

import org.example.main.dao.ClienteDAO;
import org.example.main.model.Cliente;
import org.example.main.MenuPrincipal;  // IMPORTANTE: Importar MenuPrincipal
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.*;

public class VentanaClientes extends JFrame {

    private ClienteDAO clienteDAO = new ClienteDAO();
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBusqueda;
    private JComboBox<String> cbxCriterioBusqueda;
    private JLabel lblContador;
    private JLabel lblCreditoTotal;

    // Provincias de España con códigos postales
    private static final String[][] PROVINCIAS_CON_CODIGO = {
            {"01", "Álava"}, {"02", "Albacete"}, {"03", "Alicante"}, {"04", "Almería"},
            {"05", "Ávila"}, {"06", "Badajoz"}, {"07", "Islas Baleares"}, {"08", "Barcelona"},
            {"09", "Burgos"}, {"10", "Cáceres"}, {"11", "Cádiz"}, {"12", "Castellón"},
            {"13", "Ciudad Real"}, {"14", "Córdoba"}, {"15", "Cuenca"}, {"16", "Gerona"},
            {"17", "Granada"}, {"18", "Guadalajara"}, {"19", "Guipúzcoa"}, {"20", "Huelva"},
            {"21", "Huesca"}, {"22", "Jaén"}, {"23", "La Coruña"}, {"24", "La Rioja"},
            {"25", "Las Palmas"}, {"26", "León"}, {"27", "Lérida"}, {"28", "Lugo"},
            {"29", "Madrid"}, {"30", "Málaga"}, {"31", "Murcia"}, {"32", "Navarra"},
            {"33", "Orense"}, {"34", "Asturias"}, {"35", "Palencia"}, {"36", "Pontevedra"},
            {"37", "Salamanca"}, {"38", "Santa Cruz de Tenerife"}, {"39", "Cantabria"},
            {"40", "Segovia"}, {"41", "Sevilla"}, {"42", "Soria"}, {"43", "Tarragona"},
            {"44", "Teruel"}, {"45", "Toledo"}, {"46", "Valencia"}, {"47", "Valladolid"},
            {"48", "Vizcaya"}, {"49", "Zamora"}, {"50", "Zaragoza"}, {"51", "Ceuta"},
            {"52", "Melilla"}
    };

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

    // Fuentes Calibri
    private Font fuenteTitulo = new Font("Calibri", Font.BOLD, 24);
    private Font fuenteSubtitulo = new Font("Calibri", Font.BOLD, 14);
    private Font fuenteNormal = new Font("Calibri", Font.PLAIN, 12);
    private Font fuenteNegrita = new Font("Calibri", Font.BOLD, 12);

    public VentanaClientes() {
        initComponents();
        cargarDatos();
        actualizarEstadisticas();
    }

    private void initComponents() {
        setTitle("Gestió de Clients - Sistema de Facturació");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);

        JPanel panelTitulo = crearPanelTitulo();
        add(panelTitulo, BorderLayout.NORTH);

        JPanel panelCentral = crearPanelCentral();
        add(panelCentral, BorderLayout.CENTER);

        JPanel panelBotones = crearPanelBotones();
        add(panelBotones, BorderLayout.SOUTH);

        setSize(1200, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 600));
    }

    private JPanel crearPanelTitulo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_PRIMARIO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitulo = new JLabel("GESTIÓ DE CLIENTS - SISTEMA DE FACTURACIÓ");
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(Color.WHITE);

        JPanel panelSubtitulo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelSubtitulo.setOpaque(false);

        JLabel lblSubtitulo1 = new JLabel("Accés a Dades - Bartomeu Segura i Duran");
        lblSubtitulo1.setFont(fuenteSubtitulo);
        lblSubtitulo1.setForeground(new Color(220, 220, 220));

        JLabel lblSubtitulo2 = new JLabel("Exercici Hibernate – Facturació part 1");
        lblSubtitulo2.setFont(new Font("Calibri", Font.ITALIC, 12));
        lblSubtitulo2.setForeground(new Color(200, 200, 200));

        panelSubtitulo.add(lblSubtitulo1);
        panelSubtitulo.add(Box.createHorizontalStrut(20));
        panelSubtitulo.add(lblSubtitulo2);

        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(panelSubtitulo, BorderLayout.EAST);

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

        JLabel lblBuscar = new JLabel("Cerca clients:");
        lblBuscar.setFont(fuenteNegrita);
        lblBuscar.setForeground(Color.BLACK);
        panel.add(lblBuscar);

        cbxCriterioBusqueda = new JComboBox<>(new String[]{
                "Per Nom", "Per DNI", "Per Telèfon", "Per Pàgina Web", "Per Correu", "Per Població"
        });
        cbxCriterioBusqueda.setFont(fuenteNormal);
        cbxCriterioBusqueda.setForeground(Color.BLACK);
        cbxCriterioBusqueda.setBackground(Color.WHITE);
        /// /////////TAMAÑO BOTON////////////////
        cbxCriterioBusqueda.setPreferredSize(new Dimension(140, 35));
        panel.add(cbxCriterioBusqueda);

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
                    buscarClientes();
                }
            }
        });
        panel.add(txtBusqueda);

        panel.add(crearBoton("Buscar", COLOR_SECUNDARIO, 100, 35, e -> buscarClientes()));
        panel.add(crearBoton("Netejar", new Color(108, 117, 125), 100, 35, e -> {
            txtBusqueda.setText("");
            cargarDatos();
        }));

        panel.add(Box.createHorizontalStrut(20));
        panel.add(crearBoton("Ordenar", new Color(40, 167, 69), 120, 35, e -> mostrarOpcionesOrdenacion()));

        return panel;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(5, 5, 5, 5)
        ));

        String[] columnas = {
                "ID", "DNI", "NOM", "POBLACIÓ", "PROVÍNCIA", "TELÈFON",
                "CRÈDIT DISPONIBLE", "FORMA PAGAMENT", "ACTIU"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 8) return Boolean.class;
                return Object.class;
            }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setFont(fuenteNormal);
        tablaClientes.setForeground(COLOR_TEXTO);
        tablaClientes.setRowHeight(40);
        tablaClientes.setSelectionBackground(new Color(220, 237, 253));
        tablaClientes.setSelectionForeground(COLOR_TEXTO);
        tablaClientes.setShowGrid(true);
        tablaClientes.setGridColor(new Color(240, 240, 240));

        JTableHeader header = tablaClientes.getTableHeader();
        header.setFont(fuenteNegrita);
        header.setBackground(COLOR_PRIMARIO);
        header.setForeground(COLOR_TEXTO);
        header.setPreferredSize(new Dimension(header.getWidth(), 45));

        int[] anchos = {60, 120, 200, 120, 120, 110, 130, 120, 70};
        for (int i = 0; i < anchos.length; i++) {
            tablaClientes.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        // Renderer para columna "Actiu"
        tablaClientes.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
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

                    if (isSelected) {
                        label.setBackground(label.getBackground().darker());
                    }

                    label.setFont(fuenteNegrita);
                    return label;
                }

                return c;
            }
        });

        // Renderer para crédito
        tablaClientes.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                ((JLabel) c).setHorizontalAlignment(JLabel.RIGHT);
                ((JLabel) c).setForeground(COLOR_TEXTO);

                if (value instanceof String) {
                    String texto = (String) value;
                    if (texto.contains("€")) {
                        try {
                            String numStr = texto.replace("€", "").replace(",", "").replace(".", "").trim();
                            double credito = Double.parseDouble(numStr) / 100;
                            if (credito <= 0) {
                                c.setForeground(COLOR_PELIGRO);
                            } else if (credito < 1000) {
                                c.setForeground(COLOR_ADVERTENCIA);
                            } else {
                                c.setForeground(new Color(0, 100, 0));
                            }
                        } catch (NumberFormatException e) {
                            c.setForeground(COLOR_TEXTO);
                        }
                    }
                }

                return c;
            }
        });

        // Renderer para DNI
        tablaClientes.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setForeground(COLOR_TEXTO);

                if (value instanceof String) {
                    String dni = (String) value;
                    if (Cliente.validarDNI(dni)) {
                        label.setText(dni);
                        label.setToolTipText("DNI vàlid");
                        label.setForeground(new Color(0, 100, 0));
                    } else {
                        label.setText(dni);
                        label.setToolTipText("DNI invàlid");
                        label.setForeground(COLOR_PELIGRO);
                    }
                }

                return label;
            }
        });

        tablaClientes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarCliente();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaClientes);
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

        panel.add(crearPanelEstadistica("", "Total Clients:", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Crèdit Total:", "0,00 €"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Clients Crèdit:", "0"));
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(crearPanelEstadistica("", "Clients Actius:", "0"));

        Component[] components = panel.getComponents();
        lblContador = obtenerLabelValor((JPanel) components[0]);
        lblCreditoTotal = obtenerLabelValor((JPanel) components[2]);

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

        panel.add(crearBotonAccion("NOU CLIENT", COLOR_EXITO,
                "Afegir un nou client al sistema", e -> mostrarDialogoCliente(null)));

        panel.add(crearBotonAccion("EDITAR CLIENT", COLOR_SECUNDARIO,
                "Modificar les dades del client seleccionat", e -> editarCliente()));

        panel.add(crearBotonAccion("VEURE DETALLS", new Color(155, 89, 182),
                "Veure informació detallada del client", e -> verDetallesCliente()));

        panel.add(crearBotonAccion("ELIMINAR CLIENT", COLOR_PELIGRO,
                "Desactivar client (eliminació lògica)", e -> eliminarCliente()));

        panel.add(crearBotonAccion("ACTUALITZAR LLISTA", new Color(52, 73, 94),
                "Actualitzar la llista de clients", e -> {
                    cargarDatos();
                    actualizarEstadisticas();
                }));

        panel.add(crearBotonAccion("EXPORTAR DADES", new Color(241, 196, 15),
                "Exportar clients a fitxer CSV", e -> exportarDatos()));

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

    private JButton crearBotonAccion(String texto, Color color, String tooltip, ActionListener action) {
        JButton boton = crearBoton(texto, color, 180, 45, action);
        boton.setFont(fuenteNegrita);
        boton.setToolTipText(tooltip);
        return boton;
    }

    // ========== MÉTODOS DE FUNCIONALIDAD ==========

    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Cliente> clientes = clienteDAO.obtenerTodos();

        for (Cliente c : clientes) {
            modeloTabla.addRow(new Object[]{
                    c.getId(),
                    c.getDni(),
                    c.getNombre(),
                    c.getPoblacion(),
                    c.getProvincia(),
                    formatearTelefono(c),
                    String.format("%,.2f €", c.getCreditoDisponible()),
                    formatearFormaPago(c.getFormaPago()),
                    c.isActivo()
            });
        }

        actualizarEstadisticas();
    }

    private String formatearTelefono(Cliente c) {
        if (c.getTelefonoMovil() != null && !c.getTelefonoMovil().isEmpty()) {
            return c.getTelefonoMovil();
        } else if (c.getTelefonoFijo() != null && !c.getTelefonoFijo().isEmpty()) {
            return c.getTelefonoFijo();
        }
        return "---";
    }

    private String formatearFormaPago(Cliente.FormaPago formaPago) {
        return formaPago == Cliente.FormaPago.CREDITO ? "CRÈDIT" : "CONTAT";
    }

    private void actualizarEstadisticas() {
        List<Cliente> clientes = clienteDAO.obtenerTodos();

        int total = clientes.size();
        long activos = clientes.stream().filter(Cliente::isActivo).count();
        long conCredito = clientes.stream()
                .filter(c -> c.getFormaPago() == Cliente.FormaPago.CREDITO)
                .count();

        BigDecimal creditoTotal = clientes.stream()
                .map(Cliente::getCreditoDisponible)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblContador.setText(String.valueOf(total));
        lblCreditoTotal.setText(String.format("%,.2f €", creditoTotal));

        actualizarOtrasEstadisticas(activos, conCredito);
    }

    private void actualizarOtrasEstadisticas(long activos, long conCredito) {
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
                                    lblValor.setText(String.valueOf(conCredito));
                                } else if (i == 6) {
                                    lblValor.setText(String.valueOf(activos));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void buscarClientes() {
        String texto = txtBusqueda.getText().trim();
        String criterio = (String) cbxCriterioBusqueda.getSelectedItem();

        if (texto.isEmpty()) {
            cargarDatos();
            mostrarMensaje("Introdueixi un criteri de cerca", "Cerca", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        modeloTabla.setRowCount(0);
        List<Cliente> resultados = new ArrayList<>();

        switch (criterio) {
            case "Per Nom":
                resultados = clienteDAO.buscarPorNombre(texto);
                break;
            case "Per DNI":
                Cliente cliente = clienteDAO.obtenerPorDNI(texto);
                if (cliente != null) resultados.add(cliente);
                break;
            case "Per Telèfon":
                resultados = buscarPorTelefono(texto);
                break;
            case "Per Pàgina Web":
                resultados = buscarPorWeb(texto);
                break;
            case "Per Correu":
                resultados = buscarPorEmail(texto);
                break;
            case "Per Població":
                resultados = buscarPorPoblacion(texto);
                break;
        }

        if (!resultados.isEmpty()) {
            for (Cliente c : resultados) {
                modeloTabla.addRow(new Object[]{
                        c.getId(),
                        c.getDni(),
                        c.getNombre(),
                        c.getPoblacion(),
                        c.getProvincia(),
                        formatearTelefono(c),
                        String.format("%,.2f €", c.getCreditoDisponible()),
                        formatearFormaPago(c.getFormaPago()),
                        c.isActivo()
                });
            }

            mostrarMensaje("S'han trobat " + resultados.size() + " clients",
                    "Resultats de la cerca", JOptionPane.INFORMATION_MESSAGE);
        } else {
            mostrarMensaje("No s'han trobat clients amb aquest criteri",
                    "Cerca sense resultats", JOptionPane.WARNING_MESSAGE);
        }
    }

    private List<Cliente> buscarPorTelefono(String telefono) {
        List<Cliente> todos = clienteDAO.obtenerTodos();
        List<Cliente> resultados = new ArrayList<>();

        for (Cliente c : todos) {
            if ((c.getTelefonoMovil() != null && c.getTelefonoMovil().contains(telefono)) ||
                    (c.getTelefonoFijo() != null && c.getTelefonoFijo().contains(telefono))) {
                resultados.add(c);
            }
        }

        return resultados;
    }

    private List<Cliente> buscarPorWeb(String web) {
        List<Cliente> todos = clienteDAO.obtenerTodos();
        List<Cliente> resultados = new ArrayList<>();

        for (Cliente c : todos) {
            if (c.getPaginaWeb() != null &&
                    c.getPaginaWeb().toLowerCase().contains(web.toLowerCase())) {
                resultados.add(c);
            }
        }

        return resultados;
    }

    private List<Cliente> buscarPorEmail(String email) {
        List<Cliente> todos = clienteDAO.obtenerTodos();
        List<Cliente> resultados = new ArrayList<>();

        for (Cliente c : todos) {
            if (c.getEmail() != null &&
                    c.getEmail().toLowerCase().contains(email.toLowerCase())) {
                resultados.add(c);
            }
        }

        return resultados;
    }

    private List<Cliente> buscarPorPoblacion(String poblacion) {
        List<Cliente> todos = clienteDAO.obtenerTodos();
        List<Cliente> resultados = new ArrayList<>();

        for (Cliente c : todos) {
            if (c.getPoblacion() != null &&
                    c.getPoblacion().toLowerCase().contains(poblacion.toLowerCase())) {
                resultados.add(c);
            }
        }

        return resultados;
    }

    private void mostrarDialogoCliente(Cliente cliente) {
        DialogoCliente dialogo = new DialogoCliente(this, cliente);
        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            cargarDatos();
            actualizarEstadisticas();
        }
    }

    private void editarCliente() {
        int fila = tablaClientes.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            Cliente cliente = clienteDAO.obtenerPorId(id);
            if (cliente != null) {
                mostrarDialogoCliente(cliente);
            }
        } else {
            mostrarMensaje("Si us plau, seleccioni un client per editar",
                    "Client no seleccionat", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void verDetallesCliente() {
        int fila = tablaClientes.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            Cliente cliente = clienteDAO.obtenerPorId(id);

            if (cliente != null) {
                mostrarDetallesCliente(cliente);
            }
        } else {
            mostrarMensaje("Si us plau, seleccioni un client per veure els detalls",
                    "Client no seleccionat", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void mostrarDetallesCliente(Cliente cliente) {
        StringBuilder detalles = new StringBuilder();
        detalles.append("══════════════════════════════════════════════════\n");
        detalles.append("             DETALLS DEL CLIENT\n");
        detalles.append("══════════════════════════════════════════════════\n\n");

        detalles.append(String.format("%-20s: %s\n", "ID", cliente.getId()));
        detalles.append(String.format("%-20s: %s\n", "DNI", cliente.getDni()));
        detalles.append(String.format("%-20s: %s\n", "Nom", cliente.getNombre()));
        detalles.append(String.format("%-20s: %s\n", "Direcció", cliente.getDireccion()));
        detalles.append(String.format("%-20s: %s\n", "Població", cliente.getPoblacion()));
        detalles.append(String.format("%-20s: %s\n", "Província", cliente.getProvincia()));
        detalles.append(String.format("%-20s: %s\n", "Codi Postal", cliente.getCodigoPostal()));
        detalles.append(String.format("%-20s: %s\n", "Telèfon Fix",
                cliente.getTelefonoFijo() != null ? cliente.getTelefonoFijo() : "---"));
        detalles.append(String.format("%-20s: %s\n", "Telèfon Mòbil",
                cliente.getTelefonoMovil() != null ? cliente.getTelefonoMovil() : "---"));
        detalles.append(String.format("%-20s: %s\n", "Correu",
                cliente.getEmail() != null ? cliente.getEmail() : "---"));
        detalles.append(String.format("%-20s: %s\n", "Pàgina Web",
                cliente.getPaginaWeb() != null ? cliente.getPaginaWeb() : "---"));
        detalles.append(String.format("%-20s: %s\n", "Forma Pagament",
                cliente.getFormaPago() == Cliente.FormaPago.CREDITO ? "CRÈDIT" : "CONTAT"));
        detalles.append(String.format("%-20s: %,.2f €\n", "Límit Crèdit", cliente.getLimiteCredito()));
        detalles.append(String.format("%-20s: %,.2f €\n", "Crèdit Consumit", cliente.getCreditoConsumido()));
        detalles.append(String.format("%-20s: %,.2f €\n", "Crèdit Disponible", cliente.getCreditoDisponible()));
        detalles.append(String.format("%-20s: %s\n", "Compte Bancari",
                cliente.getCuentaBancaria() != null ? cliente.getCuentaBancaria() : "---"));
        detalles.append(String.format("%-20s: %s\n", "Actiu", cliente.isActivo() ? "SÍ" : "NO"));
        detalles.append(String.format("%-20s: %s\n", "Observacions",
                cliente.getObservaciones() != null ? cliente.getObservaciones() : "---"));
        detalles.append(String.format("%-20s: %s\n", "Data Creació", cliente.getFechaCreacion()));
        detalles.append(String.format("%-20s: %s\n", "Última Modificació", cliente.getFechaModificacion()));

        detalles.append("\n══════════════════════════════════════════════════\n");

        JTextArea textArea = new JTextArea(detalles.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        textArea.setBackground(new Color(248, 249, 250));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 500));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Detalls del Client: " + cliente.getNombre(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void eliminarCliente() {
        int fila = tablaClientes.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            String nombre = (String) modeloTabla.getValueAt(fila, 2);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><div style='width: 350px; padding: 10px;'>" +
                            "<h3 style='color: #d32f2f;'>Confirmar Eliminació</h3>" +
                            "<p>Està segur que vol desactivar el client:</p>" +
                            "<p style='text-align: center; font-weight: bold; font-size: 14px;'>" +
                            nombre + "</p>" +
                            "<p><i>Atenció: El client quedarà com INACTIU<br>" +
                            "(eliminació lògica)</i></p>" +
                            "</div></html>",
                    "Confirmar Eliminació",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                clienteDAO.eliminar(id);
                cargarDatos();
                actualizarEstadisticas();
                mostrarMensaje("Client desactivat correctament",
                        "Eliminació Exitosa", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            mostrarMensaje("Si us plau, seleccioni un client per eliminar",
                    "Client no seleccionat", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void mostrarOpcionesOrdenacion() {
        String[] opciones = {"Per ID", "Per Nom", "Per DNI", "Per Província", "Per Crèdit", "Per Població"};

        String seleccion = (String) JOptionPane.showInputDialog(this,
                "<html><div style='width: 250px; padding: 10px;'>" +
                        "<h3 style='color: #1976d2;'>Ordenar Clients</h3>" +
                        "<p>Seleccioni el criteri d'ordenació:</p>" +
                        "</div></html>",
                "Ordenar",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);

        if (seleccion != null) {
            ordenarClientes(seleccion);
        }
    }

    private void ordenarClientes(String criterio) {
        List<Cliente> clientes = clienteDAO.obtenerTodos();

        switch (criterio) {
            case "Per ID":
                clientes.sort(Comparator.comparing(Cliente::getId));
                break;
            case "Per Nom":
                clientes.sort(Comparator.comparing(Cliente::getNombre, String.CASE_INSENSITIVE_ORDER));
                break;
            case "Per DNI":
                clientes.sort(Comparator.comparing(Cliente::getDni));
                break;
            case "Per Província":
                clientes.sort(Comparator.comparing(Cliente::getProvincia, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Cliente::getNombre, String.CASE_INSENSITIVE_ORDER));
                break;
            case "Per Crèdit":
                clientes.sort(Comparator.comparing(Cliente::getCreditoDisponible).reversed());
                break;
            case "Per Població":
                clientes.sort(Comparator.comparing(Cliente::getPoblacion, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Cliente::getNombre, String.CASE_INSENSITIVE_ORDER));
                break;
        }

        modeloTabla.setRowCount(0);
        for (Cliente c : clientes) {
            modeloTabla.addRow(new Object[]{
                    c.getId(),
                    c.getDni(),
                    c.getNombre(),
                    c.getPoblacion(),
                    c.getProvincia(),
                    formatearTelefono(c),
                    String.format("%,.2f €", c.getCreditoDisponible()),
                    formatearFormaPago(c.getFormaPago()),
                    c.isActivo()
            });
        }
    }

    private void exportarDatos() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar Clients");
        fileChooser.setSelectedFile(new java.io.File("clients_exportacio.csv"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Fitxers CSV (*.csv)", "csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }

            try (java.io.PrintWriter writer = new java.io.PrintWriter(file, "UTF-8")) {
                writer.println("ID;DNI;Nom;Direcció;Població;Província;Codi Postal;Telèfon Fix;Telèfon Mòbil;Correu;Pàgina Web;Forma Pagament;Límit Crèdit;Crèdit Consumit;Crèdit Disponible;Compte Bancari;Actiu;Observacions;Data Creació;Data Modificació");

                List<Cliente> clientes = clienteDAO.obtenerTodos();
                for (Cliente c : clientes) {
                    writer.println(String.format("%d;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%.2f;%.2f;%.2f;%s;%s;\"%s\";%s;%s",
                            c.getId(),
                            c.getDni(),
                            c.getNombre(),
                            c.getDireccion(),
                            c.getPoblacion(),
                            c.getProvincia(),
                            c.getCodigoPostal(),
                            c.getTelefonoFijo() != null ? c.getTelefonoFijo() : "",
                            c.getTelefonoMovil() != null ? c.getTelefonoMovil() : "",
                            c.getEmail() != null ? c.getEmail() : "",
                            c.getPaginaWeb() != null ? c.getPaginaWeb() : "",
                            c.getFormaPago().toString(),
                            c.getLimiteCredito(),
                            c.getCreditoConsumido(),
                            c.getCreditoDisponible(),
                            c.getCuentaBancaria() != null ? c.getCuentaBancaria() : "",
                            c.isActivo() ? "Sí" : "No",
                            c.getObservaciones() != null ? c.getObservaciones().replace("\"", "\"\"") : "",
                            c.getFechaCreacion(),
                            c.getFechaModificacion()
                    ));
                }

                mostrarMensaje("S'han exportat " + clientes.size() + " clients a:\n" + file.getAbsolutePath(),
                        "Exportació Exitosa", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception e) {
                mostrarMensaje("Error en exportar: " + e.getMessage(),
                        "Error d'Exportació", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    // ========== CLASE INTERNA PARA EL DIÁLOGO DE CLIENTE ==========

    class DialogoCliente extends JDialog {
        private boolean guardado = false;
        private Cliente cliente;

        private JTextField txtDNI, txtNombre, txtDireccion, txtPoblacion, txtCodigoPostal;
        private JTextField txtTelefonoFijo, txtTelefonoMovil, txtEmail, txtPaginaWeb;
        private JTextField txtLimiteCredito, txtCuentaBancaria;
        private JComboBox<String> cbxProvincia, cbxFormaPago;
        private JTextArea txtObservaciones;
        private JCheckBox chkActivo;
        private JLabel lblEstadoDNI;

        public DialogoCliente(JFrame parent, Cliente cliente) {
            super(parent, cliente == null ? "Nou Client" : "Editar Client", true);
            this.cliente = cliente;
            initComponents();
            pack();
            setSize(650, 750);
            setLocationRelativeTo(parent);
        }

        private void initComponents() {
            setLayout(new BorderLayout());
            getContentPane().setBackground(Color.WHITE);

            JPanel panelPrincipal = new JPanel(new BorderLayout());
            panelPrincipal.setBackground(Color.WHITE);

            JPanel panelFormulario = crearPanelFormulario();
            JScrollPane scrollPane = new JScrollPane(panelFormulario);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);

            panelPrincipal.add(scrollPane, BorderLayout.CENTER);

            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
            panelBotones.setBackground(new Color(240, 242, 245));
            panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE));

            JButton btnGuardar = crearBoton("GUARDAR", COLOR_EXITO, 150, 40, e -> guardarCliente());
            JButton btnCancelar = crearBoton("CANCEL·LAR", COLOR_PELIGRO, 150, 40, e -> dispose());

            panelBotones.add(btnGuardar);
            panelBotones.add(btnCancelar);

            add(panelPrincipal, BorderLayout.CENTER);
            add(panelBotones, BorderLayout.SOUTH);

            if (cliente != null) {
                cargarDatosCliente();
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

            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            JLabel lblTitulo = new JLabel(cliente == null ? "AFEGIR NOU CLIENT" : "MODIFICAR CLIENT");
            lblTitulo.setFont(new Font("Calibri", Font.BOLD, 18));
            lblTitulo.setForeground(COLOR_PRIMARIO);
            panel.add(lblTitulo, gbc);

            gbc.gridwidth = 1;
            int fila = 1;

            JPanel panelDNI = new JPanel(new BorderLayout(5, 0));
            panelDNI.setBackground(Color.WHITE);

            txtDNI = crearCampoTexto(9);
            txtDNI.setToolTipText("Format: 8 números + 1 lletra");
            txtDNI.setForeground(COLOR_TEXTO);
            txtDNI.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { validarDNIEnTiempoReal(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { validarDNIEnTiempoReal(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { validarDNIEnTiempoReal(); }
            });

            lblEstadoDNI = new JLabel(" ");
            lblEstadoDNI.setFont(new Font("Calibri", Font.BOLD, 12));
            lblEstadoDNI.setForeground(COLOR_TEXTO);

            panelDNI.add(txtDNI, BorderLayout.CENTER);
            panelDNI.add(lblEstadoDNI, BorderLayout.EAST);

            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblDNI = new JLabel("DNI *:");
            lblDNI.setFont(fuenteNegrita);
            lblDNI.setForeground(COLOR_PELIGRO);
            panel.add(lblDNI, gbc);

            gbc.gridx = 1;
            panel.add(panelDNI, gbc);
            fila++;

            txtNombre = crearCampoTexto(30);
            txtNombre.setForeground(COLOR_TEXTO);
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblNombre = new JLabel("Nom *:");
            lblNombre.setFont(fuenteNegrita);
            lblNombre.setForeground(COLOR_PELIGRO);
            panel.add(lblNombre, gbc);
            gbc.gridx = 1;
            panel.add(txtNombre, gbc);
            fila++;

            txtDireccion = crearCampoTexto(30);
            txtDireccion.setForeground(COLOR_TEXTO);
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblDireccion = new JLabel("Direcció *:");
            lblDireccion.setFont(fuenteNegrita);
            lblDireccion.setForeground(COLOR_PELIGRO);
            panel.add(lblDireccion, gbc);
            gbc.gridx = 1;
            panel.add(txtDireccion, gbc);
            fila++;

            gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
            JLabel lblSeccion1 = new JLabel("LOCALITZACIÓ");
            lblSeccion1.setFont(new Font("Calibri", Font.BOLD, 14));
            lblSeccion1.setForeground(COLOR_TEXTO);
            lblSeccion1.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));
            panel.add(lblSeccion1, gbc);
            gbc.gridwidth = 1;

            txtPoblacion = crearCampoTexto(20);
            txtPoblacion.setForeground(COLOR_TEXTO);
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblPoblacion = new JLabel("Població *:");
            lblPoblacion.setFont(fuenteNegrita);
            lblPoblacion.setForeground(COLOR_PELIGRO);
            panel.add(lblPoblacion, gbc);
            gbc.gridx = 1;
            panel.add(txtPoblacion, gbc);
            fila++;

            String[] nombresProvincias = Arrays.stream(PROVINCIAS_CON_CODIGO)
                    .map(p -> p[1])
                    .toArray(String[]::new);
            cbxProvincia = new JComboBox<>(nombresProvincias);
            cbxProvincia.setFont(fuenteNormal);
            cbxProvincia.setForeground(COLOR_TEXTO);
            cbxProvincia.setPreferredSize(new Dimension(250, 35));
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblProvincia = new JLabel("Província *:");
            lblProvincia.setFont(fuenteNegrita);
            lblProvincia.setForeground(COLOR_PELIGRO);
            panel.add(lblProvincia, gbc);
            gbc.gridx = 1;
            panel.add(cbxProvincia, gbc);
            fila++;

            txtCodigoPostal = crearCampoTexto(5);
            txtCodigoPostal.setForeground(COLOR_TEXTO);
            txtCodigoPostal.setToolTipText("5 dígits numèrics");
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblCodigoPostal = new JLabel("Codi Postal *:");
            lblCodigoPostal.setFont(fuenteNegrita);
            lblCodigoPostal.setForeground(COLOR_PELIGRO);
            panel.add(lblCodigoPostal, gbc);
            gbc.gridx = 1;
            panel.add(txtCodigoPostal, gbc);
            fila++;

            gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
            JLabel lblSeccion2 = new JLabel("CONTACTE");
            lblSeccion2.setFont(new Font("Calibri", Font.BOLD, 14));
            lblSeccion2.setForeground(COLOR_TEXTO);
            lblSeccion2.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));
            panel.add(lblSeccion2, gbc);
            gbc.gridwidth = 1;

            txtTelefonoFijo = crearCampoTexto(9);
            txtTelefonoFijo.setForeground(COLOR_TEXTO);
            txtTelefonoFijo.setToolTipText("9 dígits");
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblTelefonoFijo = new JLabel("Telèfon Fix:");
            lblTelefonoFijo.setFont(fuenteNegrita);
            lblTelefonoFijo.setForeground(COLOR_TEXTO);
            panel.add(lblTelefonoFijo, gbc);
            gbc.gridx = 1;
            panel.add(txtTelefonoFijo, gbc);
            fila++;

            txtTelefonoMovil = crearCampoTexto(9);
            txtTelefonoMovil.setForeground(COLOR_TEXTO);
            txtTelefonoMovil.setToolTipText("9 dígits");
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblTelefonoMovil = new JLabel("Telèfon Mòbil:");
            lblTelefonoMovil.setFont(fuenteNegrita);
            lblTelefonoMovil.setForeground(COLOR_TEXTO);
            panel.add(lblTelefonoMovil, gbc);
            gbc.gridx = 1;
            panel.add(txtTelefonoMovil, gbc);
            fila++;

            txtEmail = crearCampoTexto(25);
            txtEmail.setForeground(COLOR_TEXTO);
            txtEmail.setToolTipText("exemple@domini.com");
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblEmail = new JLabel("Correu:");
            lblEmail.setFont(fuenteNegrita);
            lblEmail.setForeground(COLOR_TEXTO);
            panel.add(lblEmail, gbc);
            gbc.gridx = 1;
            panel.add(txtEmail, gbc);
            fila++;

            txtPaginaWeb = crearCampoTexto(25);
            txtPaginaWeb.setForeground(COLOR_TEXTO);
            txtPaginaWeb.setToolTipText("www.exemple.com");
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblPaginaWeb = new JLabel("Pàgina Web:");
            lblPaginaWeb.setFont(fuenteNegrita);
            lblPaginaWeb.setForeground(COLOR_TEXTO);
            panel.add(lblPaginaWeb, gbc);
            gbc.gridx = 1;
            panel.add(txtPaginaWeb, gbc);
            fila++;

            gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
            JLabel lblSeccion3 = new JLabel("INFORMACIÓ FINANCERA");
            lblSeccion3.setFont(new Font("Calibri", Font.BOLD, 14));
            lblSeccion3.setForeground(COLOR_TEXTO);
            lblSeccion3.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));
            panel.add(lblSeccion3, gbc);
            gbc.gridwidth = 1;

            cbxFormaPago = new JComboBox<>(new String[]{"CONTAT", "CRÈDIT"});
            cbxFormaPago.setFont(fuenteNormal);
            cbxFormaPago.setForeground(COLOR_TEXTO);
            cbxFormaPago.setPreferredSize(new Dimension(150, 35));
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblFormaPago = new JLabel("Forma Pagament:");
            lblFormaPago.setFont(fuenteNegrita);
            lblFormaPago.setForeground(COLOR_TEXTO);
            panel.add(lblFormaPago, gbc);
            gbc.gridx = 1;
            panel.add(cbxFormaPago, gbc);
            fila++;

            txtLimiteCredito = crearCampoTexto(12);
            txtLimiteCredito.setForeground(COLOR_TEXTO);
            txtLimiteCredito.setToolTipText("Màxim: 1.000.000,00 €");
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblLimiteCredito = new JLabel("Límit Crèdit (€):");
            lblLimiteCredito.setFont(fuenteNegrita);
            lblLimiteCredito.setForeground(COLOR_TEXTO);
            panel.add(lblLimiteCredito, gbc);
            gbc.gridx = 1;
            panel.add(txtLimiteCredito, gbc);
            fila++;

            txtCuentaBancaria = crearCampoTexto(24);
            txtCuentaBancaria.setForeground(COLOR_TEXTO);
            txtCuentaBancaria.setToolTipText("Compte bancari (24 dígits)");
            gbc.gridx = 0; gbc.gridy = fila;
            JLabel lblCuentaBancaria = new JLabel("Compte Bancari:");
            lblCuentaBancaria.setFont(fuenteNegrita);
            lblCuentaBancaria.setForeground(COLOR_TEXTO);
            panel.add(lblCuentaBancaria, gbc);
            gbc.gridx = 1;
            panel.add(txtCuentaBancaria, gbc);
            fila++;

            gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
            JLabel lblSeccion4 = new JLabel("ESTAT I OBSERVACIONS");
            lblSeccion4.setFont(new Font("Calibri", Font.BOLD, 14));
            lblSeccion4.setForeground(COLOR_TEXTO);
            lblSeccion4.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));
            panel.add(lblSeccion4, gbc);
            gbc.gridwidth = 1;

            gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
            chkActivo = new JCheckBox("Client Actiu");
            chkActivo.setFont(fuenteNegrita);
            chkActivo.setForeground(COLOR_TEXTO);
            chkActivo.setSelected(true);
            chkActivo.setBackground(Color.WHITE);
            panel.add(chkActivo, gbc);

            gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
            JLabel lblObs = new JLabel("Observacions (màx. 500 caràcters):");
            lblObs.setFont(fuenteNegrita);
            lblObs.setForeground(COLOR_TEXTO);
            panel.add(lblObs, gbc);

            gbc.gridy = fila++; gbc.fill = GridBagConstraints.BOTH;
            txtObservaciones = new JTextArea(5, 40);
            txtObservaciones.setFont(fuenteNormal);
            txtObservaciones.setForeground(COLOR_TEXTO);
            txtObservaciones.setLineWrap(true);
            txtObservaciones.setWrapStyleWord(true);
            txtObservaciones.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));

            JLabel lblContadorObs = new JLabel("0/500");
            lblContadorObs.setFont(new Font("Calibri", Font.PLAIN, 10));
            lblContadorObs.setForeground(Color.GRAY);
            lblContadorObs.setHorizontalAlignment(JLabel.RIGHT);

            txtObservaciones.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { actualizarContador(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { actualizarContador(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { actualizarContador(); }

                private void actualizarContador() {
                    int longitud = txtObservaciones.getText().length();
                    lblContadorObs.setText(longitud + "/500");
                    lblContadorObs.setForeground(longitud > 500 ? COLOR_PELIGRO : Color.GRAY);
                }
            });

            JPanel panelObservaciones = new JPanel(new BorderLayout());
            panelObservaciones.setBackground(Color.WHITE);

            JScrollPane scrollObs = new JScrollPane(txtObservaciones);
            panelObservaciones.add(scrollObs, BorderLayout.CENTER);
            panelObservaciones.add(lblContadorObs, BorderLayout.SOUTH);

            panel.add(panelObservaciones, gbc);

            gbc.gridy = fila; gbc.weighty = 1.0;
            panel.add(new JLabel(), gbc);

            return panel;
        }

        private JTextField crearCampoTexto(int columnas) {
            JTextField campo = new JTextField(columnas);
            campo.setPreferredSize(new Dimension(columnas * 10, 35));
            campo.setFont(fuenteNormal);
            return campo;
        }

        private void cargarDatosCliente() {
            txtDNI.setText(cliente.getDni());
            txtNombre.setText(cliente.getNombre());
            txtDireccion.setText(cliente.getDireccion());
            txtPoblacion.setText(cliente.getPoblacion());
            txtCodigoPostal.setText(cliente.getCodigoPostal());
            txtTelefonoFijo.setText(cliente.getTelefonoFijo());
            txtTelefonoMovil.setText(cliente.getTelefonoMovil());
            txtEmail.setText(cliente.getEmail());
            txtPaginaWeb.setText(cliente.getPaginaWeb());
            txtLimiteCredito.setText(String.format("%.2f", cliente.getLimiteCredito()));
            txtCuentaBancaria.setText(cliente.getCuentaBancaria());
            txtObservaciones.setText(cliente.getObservaciones());
            chkActivo.setSelected(cliente.isActivo());

            for (int i = 0; i < cbxProvincia.getItemCount(); i++) {
                if (cbxProvincia.getItemAt(i).equalsIgnoreCase(cliente.getProvincia())) {
                    cbxProvincia.setSelectedIndex(i);
                    break;
                }
            }

            String formaPago = cliente.getFormaPago() == Cliente.FormaPago.CREDITO ? "CRÈDIT" : "CONTAT";
            cbxFormaPago.setSelectedItem(formaPago);

            validarDNIEnTiempoReal();
        }

        private void validarDNIEnTiempoReal() {
            String dni = txtDNI.getText().trim();
            if (dni.isEmpty()) {
                lblEstadoDNI.setText(" ");
                lblEstadoDNI.setForeground(Color.GRAY);
                return;
            }

            if (Cliente.validarDNI(dni)) {
                lblEstadoDNI.setText("✓");
                lblEstadoDNI.setForeground(new Color(0, 100, 0));
                lblEstadoDNI.setToolTipText("DNI vàlid");
            } else {
                lblEstadoDNI.setText("✗");
                lblEstadoDNI.setForeground(COLOR_PELIGRO);
                lblEstadoDNI.setToolTipText("DNI invàlid");
            }
        }

        private void guardarCliente() {
            if (!validarCamposObligatorios()) {
                return;
            }

            try {
                Cliente clienteGuardar = cliente != null ? cliente : new Cliente();

                clienteGuardar.setDni(txtDNI.getText().trim().toUpperCase());
                clienteGuardar.setNombre(txtNombre.getText().trim());
                clienteGuardar.setDireccion(txtDireccion.getText().trim());
                clienteGuardar.setPoblacion(txtPoblacion.getText().trim());
                clienteGuardar.setProvincia((String) cbxProvincia.getSelectedItem());
                clienteGuardar.setCodigoPostal(txtCodigoPostal.getText().trim());
                clienteGuardar.setTelefonoFijo(txtTelefonoFijo.getText().trim());
                clienteGuardar.setTelefonoMovil(txtTelefonoMovil.getText().trim());
                clienteGuardar.setEmail(txtEmail.getText().trim());
                clienteGuardar.setPaginaWeb(txtPaginaWeb.getText().trim());

                String formaPago = (String) cbxFormaPago.getSelectedItem();
                clienteGuardar.setFormaPago(formaPago.equals("CRÈDIT") ?
                        Cliente.FormaPago.CREDITO : Cliente.FormaPago.CONTADO);

                try {
                    String limiteStr = txtLimiteCredito.getText().trim().replace(",", ".");
                    BigDecimal limite = new BigDecimal(limiteStr.isEmpty() ? "0" : limiteStr);

                    if (limite.compareTo(new BigDecimal("1000000")) > 0) {
                        mostrarError("El límit de crèdit no pot superar 1.000.000,00 €", txtLimiteCredito);
                        return;
                    }

                    if (limite.compareTo(BigDecimal.ZERO) < 0) {
                        mostrarError("El límit de crèdit no pot ser negatiu", txtLimiteCredito);
                        return;
                    }

                    clienteGuardar.setLimiteCredito(limite);
                } catch (NumberFormatException e) {
                    mostrarError("Format de número invàlid", txtLimiteCredito);
                    return;
                }

                String cuenta = txtCuentaBancaria.getText().trim();
                if (formaPago.equals("CRÈDIT") && cuenta.isEmpty()) {
                    int resp = JOptionPane.showConfirmDialog(this,
                            "El client té forma de pagament a CRÈDIT però no s'ha especificat compte bancari.\n" +
                                    "Vol continuar sense compte bancari?",
                            "Advertència",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);

                    if (resp != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                clienteGuardar.setCuentaBancaria(cuenta);

                clienteGuardar.setActivo(chkActivo.isSelected());
                clienteGuardar.setObservaciones(txtObservaciones.getText().trim());

                if (cliente == null) {
                    clienteDAO.guardar(clienteGuardar);
                    mostrarMensaje("Client creat exitosament", "Èxit", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    clienteDAO.actualizar(clienteGuardar);
                    mostrarMensaje("Client actualitzat exitosament", "Èxit", JOptionPane.INFORMATION_MESSAGE);
                }

                guardado = true;
                dispose();

            } catch (Exception e) {
                mostrarMensaje("Error en guardar: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }

        private boolean validarCamposObligatorios() {
            boolean valido = true;

            String dni = txtDNI.getText().trim();
            if (dni.isEmpty()) {
                mostrarError("El DNI és obligatori", txtDNI);
                valido = false;
            } else if (!Cliente.validarDNI(dni)) {
                mostrarError("DNI invàlid", txtDNI);
                valido = false;
            }

            if (txtNombre.getText().trim().isEmpty()) {
                mostrarError("El nom és obligatori", txtNombre);
                valido = false;
            }

            if (txtDireccion.getText().trim().isEmpty()) {
                mostrarError("La direcció és obligatòria", txtDireccion);
                valido = false;
            }

            if (txtPoblacion.getText().trim().isEmpty()) {
                mostrarError("La població és obligatòria", txtPoblacion);
                valido = false;
            }

            String cp = txtCodigoPostal.getText().trim();
            if (cp.isEmpty()) {
                mostrarError("El codi postal és obligatori", txtCodigoPostal);
                valido = false;
            } else if (!cp.matches("\\d{5}")) {
                mostrarError("Format invàlid (5 dígits)", txtCodigoPostal);
                valido = false;
            }

            String telefonoFijo = txtTelefonoFijo.getText().trim();
            if (!telefonoFijo.isEmpty() && !telefonoFijo.matches("\\d{9}")) {
                mostrarError("Telèfon fix ha de tenir 9 dígits", txtTelefonoFijo);
                valido = false;
            }

            String telefonoMovil = txtTelefonoMovil.getText().trim();
            if (!telefonoMovil.isEmpty() && !telefonoMovil.matches("\\d{9}")) {
                mostrarError("Telèfon mòbil ha de tenir 9 dígits", txtTelefonoMovil);
                valido = false;
            }

            String email = txtEmail.getText().trim();
            if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                mostrarError("Format de correu invàlid", txtEmail);
                valido = false;
            }

            return valido;
        }

        private void mostrarError(String mensaje, JTextField campo) {
            campo.setBorder(BorderFactory.createLineBorder(COLOR_PELIGRO, 2));
            campo.setToolTipText(mensaje);
            campo.requestFocus();
        }

        private void mostrarMensaje(String mensaje, String titulo, int tipo) {
            JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
        }

        public boolean isGuardado() {
            return guardado;
        }
    }
}