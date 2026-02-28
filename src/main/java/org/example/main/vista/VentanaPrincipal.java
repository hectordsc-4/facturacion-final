package org.example.main.vista;

import org.example.main.dao.ClienteDAO;
import org.example.main.model.Cliente;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private ClienteDAO clienteDAO = new ClienteDAO();
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;

    public VentanaPrincipal() {
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setTitle("Gestió de Clients - Sistema de Facturació");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Color para texto negro
        Color colorTexto = Color.BLACK;

        // Configurar fuente Calibri
        Font fuenteCalibri = new Font("Calibri", Font.PLAIN, 12);
        Font fuenteCalibriBold = new Font("Calibri", Font.BOLD, 12);
        Font fuenteTitulo = new Font("Calibri", Font.BOLD, 18);

        // Configurar colores
        Color colorPrimario = new Color(41, 128, 185);
        Color colorExito = new Color(46, 204, 113);
        Color colorSecundario = new Color(52, 152, 219);
        Color colorPeligro = new Color(231, 76, 60);
        Color colorDetalles = new Color(155, 89, 182);
        Color colorActualizar = new Color(52, 73, 94);
        Color colorFondo = new Color(248, 249, 250);

        getContentPane().setBackground(colorFondo);

        // Panel superior
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(Color.BLACK);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Título
        JLabel lblTitulo = new JLabel("GESTIÓ DE CLIENTS - SISTEMA DE FACTURACIÓ", SwingConstants.CENTER);
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(colorTexto);
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelBusqueda.setBackground(Color.BLACK);

        JLabel lblBuscar = new JLabel("Cerca clients:");
        lblBuscar.setFont(fuenteCalibriBold);
        lblBuscar.setForeground(colorTexto);
        panelBusqueda.add(lblBuscar);

        JTextField txtBusqueda = new JTextField(20);
        txtBusqueda.setFont(fuenteCalibri);
        txtBusqueda.setForeground(colorTexto);
        txtBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 212, 218)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        JButton btnBuscar = crearBoton("Buscar", colorSecundario, 100, 35);
        JButton btnLimpiar = crearBoton("Netejar", new Color(108, 117, 125), 100, 35);

        btnBuscar.addActionListener(e -> buscarClientes(txtBusqueda.getText()));
        btnLimpiar.addActionListener(e -> {
            txtBusqueda.setText("");
            cargarDatos();
        });

        panelBusqueda.add(txtBusqueda);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiar);

        panelSuperior.add(panelBusqueda, BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        // Tabla central
        String[] columnas = {"ID", "DNI", "Nom", "Població", "Província", "Telèfon", "Crèdit Disponible", "Actiu"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return Object.class;
            }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setFont(fuenteCalibri);
        tablaClientes.setForeground(colorTexto);
        tablaClientes.setRowHeight(30);
        tablaClientes.setSelectionBackground(new Color(220, 237, 253));
        tablaClientes.setSelectionForeground(colorTexto);
        tablaClientes.setShowGrid(true);
        tablaClientes.setGridColor(new Color(240, 240, 240));

        // Personalizar encabezado de la tabla
        tablaClientes.getTableHeader().setFont(fuenteCalibriBold);
        tablaClientes.getTableHeader().setBackground(colorPrimario);
        tablaClientes.getTableHeader().setForeground(Color.WHITE);

        // Renderer para columna "Actiu" - CORREGIDO
        tablaClientes.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Convertir el componente a JLabel para personalizarlo
                if (c instanceof JLabel) {
                    JLabel label = (JLabel) c;
                    label.setHorizontalAlignment(JLabel.CENTER);

                    if (value instanceof String) {
                        String estado = (String) value;
                        if (estado.equals("ACTIU")) {
                            label.setBackground(new Color(220, 255, 220));
                            label.setForeground(new Color(0, 100, 0));
                            label.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 0), 1));
                        } else {
                            label.setBackground(new Color(255, 220, 220));
                            label.setForeground(new Color(150, 0, 0));
                            label.setBorder(BorderFactory.createLineBorder(new Color(200, 0, 0), 1));
                        }
                        label.setOpaque(true);
                        label.setFont(fuenteCalibriBold);
                    }

                    // Manejar selección
                    if (isSelected) {
                        Color currentBackground = label.getBackground();
                        label.setBackground(currentBackground.darker());
                    }
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaClientes);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(206, 212, 218)));
        add(scrollPane, BorderLayout.CENTER);

        // Panel inferior de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panelBotones.setBackground(new Color(240, 242, 245));
        panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(206, 212, 218)));

        JButton btnNuevo = crearBoton("NOU CLIENT", colorExito, 150, 40);
        JButton btnEditar = crearBoton("EDITAR CLIENT", colorSecundario, 150, 40);
        JButton btnEliminar = crearBoton("ELIMINAR CLIENT", colorPeligro, 150, 40);
        JButton btnVer = crearBoton("VEURE DETALLS", colorDetalles, 150, 40);
        JButton btnActualizar = crearBoton("ACTUALITZAR", colorActualizar, 150, 40);

        btnNuevo.addActionListener(e -> mostrarDialogoCliente(null));
        btnEditar.addActionListener(e -> editarCliente());
        btnEliminar.addActionListener(e -> eliminarCliente());
        btnVer.addActionListener(e -> verDetallesCliente());
        btnActualizar.addActionListener(e -> cargarDatos());

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVer);
        panelBotones.add(btnActualizar);

        add(panelBotones, BorderLayout.SOUTH);

        // Configurar ventana
        setSize(1200, 700);
        setLocationRelativeTo(null);
    }

    private JButton crearBoton(String texto, Color color, int ancho, int alto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Calibri", Font.BOLD, 12));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(true);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(ancho, alto));

        // Efecto hover
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                boton.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                boton.setBackground(color.BLACK);
            }
        });

        return boton;
    }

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
                    c.isActivo() ? "ACTIU" : "INACTIU"
            });
        }
    }

    private String formatearTelefono(Cliente c) {
        if (c.getTelefonoMovil() != null && !c.getTelefonoMovil().isEmpty()) {
            return c.getTelefonoMovil();
        } else if (c.getTelefonoFijo() != null && !c.getTelefonoFijo().isEmpty()) {
            return c.getTelefonoFijo();
        }
        return "---";
    }

    private void buscarClientes(String texto) {
        if (texto.trim().isEmpty()) {
            cargarDatos();
            return;
        }

        modeloTabla.setRowCount(0);
        List<Cliente> resultados = clienteDAO.buscarPorNombre(texto);

        for (Cliente c : resultados) {
            modeloTabla.addRow(new Object[]{
                    c.getId(),
                    c.getDni(),
                    c.getNombre(),
                    c.getPoblacion(),
                    c.getProvincia(),
                    formatearTelefono(c),
                    String.format("%,.2f €", c.getCreditoDisponible()),
                    c.isActivo() ? "ACTIU" : "INACTIU"
            });
        }

        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No s'han trobat clients amb aquest criteri",
                    "Cerca sense resultats",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void mostrarDialogoCliente(Cliente cliente) {
        JDialog dialogo = new JDialog(this, cliente == null ? "Nou Client" : "Editar Client", true);
        dialogo.setLayout(new BorderLayout());
        dialogo.getContentPane().setBackground(Color.WHITE);

        // Panel del formulario
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Font fuenteLabel = new Font("Calibri", Font.BOLD, 12);
        Font fuenteCampo = new Font("Calibri", Font.PLAIN, 12);
        Color colorTexto = Color.BLACK;

        // Campos del formulario
        JTextField txtDNI = crearCampoTexto(20, fuenteCampo, colorTexto);
        JTextField txtNombre = crearCampoTexto(30, fuenteCampo, colorTexto);
        JTextField txtDireccion = crearCampoTexto(30, fuenteCampo, colorTexto);
        JTextField txtPoblacion = crearCampoTexto(20, fuenteCampo, colorTexto);
        JTextField txtProvincia = crearCampoTexto(20, fuenteCampo, colorTexto);
        JTextField txtCodigoPostal = crearCampoTexto(5, fuenteCampo, colorTexto);
        JTextField txtTelefono = crearCampoTexto(10, fuenteCampo, colorTexto);
        JTextField txtEmail = crearCampoTexto(30, fuenteCampo, colorTexto);
        JTextField txtLimiteCredito = crearCampoTexto(10, fuenteCampo, colorTexto);
        JCheckBox chkActivo = new JCheckBox("Client Actiu");
        chkActivo.setFont(fuenteLabel);
        chkActivo.setForeground(colorTexto);
        chkActivo.setSelected(true);
        chkActivo.setBackground(Color.WHITE);

        if (cliente != null) {
            txtDNI.setText(cliente.getDni());
            txtNombre.setText(cliente.getNombre());
            txtDireccion.setText(cliente.getDireccion());
            txtPoblacion.setText(cliente.getPoblacion());
            txtProvincia.setText(cliente.getProvincia());
            txtCodigoPostal.setText(cliente.getCodigoPostal());
            txtTelefono.setText(cliente.getTelefonoMovil() != null ? cliente.getTelefonoMovil() : "");
            txtEmail.setText(cliente.getEmail() != null ? cliente.getEmail() : "");
            txtLimiteCredito.setText(String.format("%.2f", cliente.getLimiteCredito()));
            chkActivo.setSelected(cliente.isActivo());
        }

        int fila = 0;

        // DNI
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblDNI = new JLabel("DNI *:");
        lblDNI.setFont(fuenteLabel);
        lblDNI.setForeground(Color.BLACK);
        panelFormulario.add(lblDNI, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtDNI, gbc);
        fila++;

        // Nombre
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblNombre = new JLabel("Nom *:");
        lblNombre.setFont(fuenteLabel);
        lblNombre.setForeground(Color.BLACK);
        panelFormulario.add(lblNombre, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtNombre, gbc);
        fila++;

        // Dirección
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblDireccion = new JLabel("Direcció *:");
        lblDireccion.setFont(fuenteLabel);
        lblDireccion.setForeground(Color.BLACK);
        panelFormulario.add(lblDireccion, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtDireccion, gbc);
        fila++;

        // Población
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblPoblacion = new JLabel("Població *:");
        lblPoblacion.setFont(fuenteLabel);
        lblPoblacion.setForeground(Color.BLACK);
        panelFormulario.add(lblPoblacion, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtPoblacion, gbc);
        fila++;

        // Provincia
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblProvincia = new JLabel("Província *:");
        lblProvincia.setFont(fuenteLabel);
        lblProvincia.setForeground(Color.BLACK);
        panelFormulario.add(lblProvincia, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtProvincia, gbc);
        fila++;

        // Código Postal
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblCP = new JLabel("Codi Postal *:");
        lblCP.setFont(fuenteLabel);
        lblCP.setForeground(Color.BLACK);
        panelFormulario.add(lblCP, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtCodigoPostal, gbc);
        fila++;

        // Teléfono
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblTelefono = new JLabel("Telèfon:");
        lblTelefono.setFont(fuenteLabel);
        lblTelefono.setForeground(Color.BLACK);
        panelFormulario.add(lblTelefono, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtTelefono, gbc);
        fila++;

        // Email
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblEmail = new JLabel("Correu:");
        lblEmail.setFont(fuenteLabel);
        lblEmail.setForeground(Color.BLACK);
        panelFormulario.add(lblEmail, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtEmail, gbc);
        fila++;

        // Límite Crédito
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lblLimite = new JLabel("Límit Crèdit (€):");
        lblLimite.setFont(fuenteLabel);
        lblLimite.setForeground(Color.BLACK);
        panelFormulario.add(lblLimite, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtLimiteCredito, gbc);
        fila++;

        // Activo
        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
        panelFormulario.add(chkActivo, gbc);
        fila++;

        // Botones
        JPanel panelBotonesDialogo = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotonesDialogo.setBackground(new Color(240, 242, 245));

        JButton btnGuardar = crearBoton("GUARDAR", new Color(46, 204, 113), 120, 35);
        JButton btnCancelar = crearBoton("CANCEL·LAR", new Color(231, 76, 60), 120, 35);

        btnGuardar.addActionListener(e -> {
            if (validarCampos(txtDNI, txtNombre, txtDireccion, txtPoblacion, txtProvincia, txtCodigoPostal)) {
                guardarCliente(cliente, txtDNI, txtNombre, txtDireccion, txtPoblacion, txtProvincia,
                        txtCodigoPostal, txtTelefono, txtEmail, txtLimiteCredito, chkActivo);
                dialogo.dispose();
            }
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());

        panelBotonesDialogo.add(btnGuardar);
        panelBotonesDialogo.add(btnCancelar);

        dialogo.add(panelFormulario, BorderLayout.CENTER);
        dialogo.add(panelBotonesDialogo, BorderLayout.SOUTH);

        dialogo.pack();
        dialogo.setSize(500, 550);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private JTextField crearCampoTexto(int columnas, Font fuente, Color colorTexto) {
        JTextField campo = new JTextField(columnas);
        campo.setFont(fuente);
        campo.setForeground(colorTexto);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(206, 212, 218)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return campo;
    }

    private boolean validarCampos(JTextField... campos) {
        for (int i = 0; i < 6; i++) { // Validar los 6 campos obligatorios
            if (campos[i].getText().trim().isEmpty()) {
                campos[i].setBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 2));
                JOptionPane.showMessageDialog(this,
                        "Tots els camps marcats amb * són obligatoris",
                        "Error de Validació",
                        JOptionPane.ERROR_MESSAGE);
                campos[i].requestFocus();
                return false;
            }
        }
        return true;
    }

    private void guardarCliente(Cliente cliente, JTextField txtDNI, JTextField txtNombre,
                                JTextField txtDireccion, JTextField txtPoblacion, JTextField txtProvincia,
                                JTextField txtCodigoPostal, JTextField txtTelefono, JTextField txtEmail,
                                JTextField txtLimiteCredito, JCheckBox chkActivo) {
        try {
            Cliente clienteGuardar = cliente != null ? cliente : new Cliente();
            clienteGuardar.setDni(txtDNI.getText().trim());
            clienteGuardar.setNombre(txtNombre.getText().trim());
            clienteGuardar.setDireccion(txtDireccion.getText().trim());
            clienteGuardar.setPoblacion(txtPoblacion.getText().trim());
            clienteGuardar.setProvincia(txtProvincia.getText().trim());
            clienteGuardar.setCodigoPostal(txtCodigoPostal.getText().trim());
            clienteGuardar.setTelefonoMovil(txtTelefono.getText().trim());
            clienteGuardar.setEmail(txtEmail.getText().trim());

            // CORRECCIÓN: Usar BigDecimal en lugar de double
            String limiteStr = txtLimiteCredito.getText().trim();
            if (!limiteStr.isEmpty()) {
                try {
                    BigDecimal limite = new BigDecimal(limiteStr.replace(",", "."));
                    clienteGuardar.setLimiteCredito(limite);
                } catch (NumberFormatException e) {
                    clienteGuardar.setLimiteCredito(BigDecimal.ZERO);
                }
            } else {
                clienteGuardar.setLimiteCredito(BigDecimal.ZERO);
            }

            clienteGuardar.setActivo(chkActivo.isSelected());

            if (cliente == null) {
                clienteDAO.guardar(clienteGuardar);
                JOptionPane.showMessageDialog(this,
                        "Client creat exitosament",
                        "Èxit",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                clienteDAO.actualizar(clienteGuardar);
                JOptionPane.showMessageDialog(this,
                        "Client actualitzat exitosament",
                        "Èxit",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            cargarDatos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error en guardar: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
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
            JOptionPane.showMessageDialog(this,
                    "Si us plau, seleccioni un client per editar",
                    "Client no seleccionat",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarCliente() {
        int fila = tablaClientes.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            String nombre = (String) modeloTabla.getValueAt(fila, 2);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><b>¿Està segur que vol eliminar el client?</b><br><br>" +
                            "Nom: " + nombre + "<br>" +
                            "Atenció: Aquesta acció no es pot desfer.</html>",
                    "Confirmar Eliminació",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                clienteDAO.eliminar(id);
                cargarDatos();
                JOptionPane.showMessageDialog(this,
                        "Client eliminat correctament",
                        "Eliminació Exitosa",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Si us plau, seleccioni un client per eliminar",
                    "Client no seleccionat",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void verDetallesCliente() {
        int fila = tablaClientes.getSelectedRow();
        if (fila >= 0) {
            Long id = (Long) modeloTabla.getValueAt(fila, 0);
            Cliente cliente = clienteDAO.obtenerPorId(id);

            if (cliente != null) {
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
                detalles.append(String.format("%-20s: %s\n", "Telèfon Mòbil",
                        cliente.getTelefonoMovil() != null ? cliente.getTelefonoMovil() : "---"));
                detalles.append(String.format("%-20s: %s\n", "Telèfon Fix",
                        cliente.getTelefonoFijo() != null ? cliente.getTelefonoFijo() : "---"));
                detalles.append(String.format("%-20s: %s\n", "Correu",
                        cliente.getEmail() != null ? cliente.getEmail() : "---"));
                detalles.append(String.format("%-20s: %s\n", "Forma Pagament",
                        cliente.getFormaPago() != null ? cliente.getFormaPago().toString() : "---"));
                detalles.append(String.format("%-20s: %,.2f €\n", "Límit Crèdit", cliente.getLimiteCredito()));
                detalles.append(String.format("%-20s: %,.2f €\n", "Crèdit Consumit", cliente.getCreditoConsumido()));
                detalles.append(String.format("%-20s: %,.2f €\n", "Crèdit Disponible", cliente.getCreditoDisponible()));
                detalles.append(String.format("%-20s: %s\n", "Compte Bancari",
                        cliente.getCuentaBancaria() != null ? cliente.getCuentaBancaria() : "---"));
                detalles.append(String.format("%-20s: %s\n", "Actiu", cliente.isActivo() ? "SÍ" : "NO"));
                detalles.append(String.format("%-20s: %s\n", "Observacions",
                        cliente.getObservaciones() != null ? cliente.getObservaciones() : "---"));
                detalles.append(String.format("%-20s: %s\n", "Data Creació",
                        cliente.getFechaCreacion() != null ? cliente.getFechaCreacion().toString() : "---"));
                detalles.append(String.format("%-20s: %s\n", "Última Modificació",
                        cliente.getFechaModificacion() != null ? cliente.getFechaModificacion().toString() : "---"));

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
        } else {
            JOptionPane.showMessageDialog(this,
                    "Si us plau, seleccioni un client per veure els detalls",
                    "Client no seleccionat",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}