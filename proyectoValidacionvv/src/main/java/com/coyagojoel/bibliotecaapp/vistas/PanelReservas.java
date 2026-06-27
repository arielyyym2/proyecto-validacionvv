package com.coyagojoel.bibliotecaapp.vistas;

import com.coyagojoel.bibliotecaapp.controladores.GestorLibros;
import com.coyagojoel.bibliotecaapp.controladores.GestorLectores;
import com.coyagojoel.bibliotecaapp.controladores.GestorReservas;
import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
import com.coyagojoel.bibliotecaapp.modelos.Reserva;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PanelReservas extends JPanel {

    private GestorReservas gestorReservas;
    private GestorLectores gestorLectores;
    private GestorLibros gestorLibros;

    // Componentes del formulario
    private JComboBox<String> cmbLectores;
    private JComboBox<String> cmbLibrosDisponibles;
    private JTextField txtIdReserva;

    // Tablas
    private JTable tablaReservasActivas;
    private JTable tablaHistorialReservas;
    private DefaultTableModel modeloTablaActivas;
    private DefaultTableModel modeloTablaHistorial;

    // Botones
    private JButton btnNuevaReserva;
    private JButton btnCancelarReserva;
    private JButton btnCompletarReserva;
    private JButton btnActualizarEstado;
    private JButton btnGuardarReservas;
    private JButton btnCargarReservas;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PanelReservas(GestorReservas gestorReservas, GestorLectores gestorLectores, GestorLibros gestorLibros) {
        this.gestorReservas = gestorReservas;
        this.gestorLectores = gestorLectores;
        this.gestorLibros = gestorLibros;

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.DARK_GRAY);

        // Paneles de la interfaz
        JPanel panelNuevaReserva = crearPanelNuevaReserva();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);
        splitPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel panelActivas = crearPanelReservasActivas();
        JPanel panelHistorial = crearPanelHistorial();

        splitPane.setTopComponent(panelActivas);
        splitPane.setBottomComponent(panelHistorial);

        JPanel panelBotones = crearPanelBotonesInferior();

        add(panelNuevaReserva, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        // Cargar datos iniciales
        cargarCombos();
        cargarTablas();

        // =========================================================
        // EVENTOS
        // =========================================================
        
        // RECARGAR LIBROS AL HACER CLIC EN EL COMBO
        cmbLibrosDisponibles.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                actualizarComboLibros();
            }
            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });

        btnNuevaReserva.addActionListener(e -> crearNuevaReserva());
        btnCancelarReserva.addActionListener(e -> cancelarReserva());
        btnCompletarReserva.addActionListener(e -> completarReserva());
        btnActualizarEstado.addActionListener(e -> actualizarEstadoReservas());
        btnGuardarReservas.addActionListener(e -> guardarReservasArchivo());
        btnCargarReservas.addActionListener(e -> cargarReservasArchivo());

        tablaReservasActivas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tablaReservasActivas.getSelectedRow();
                if (fila != -1) {
                    txtIdReserva.setText(modeloTablaActivas.getValueAt(fila, 0).toString());
                }
            }
        });
    }

    private JPanel crearPanelNuevaReserva() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.DARK_GRAY);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            "Nueva Reserva",
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblLector = new JLabel("Lector:");
        lblLector.setForeground(Color.WHITE);
        panel.add(lblLector, gbc);

        gbc.gridx = 1;
        cmbLectores = new JComboBox<>();
        cmbLectores.setPreferredSize(new Dimension(250, 25));
        panel.add(cmbLectores, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblLibro = new JLabel("Libro:");
        lblLibro.setForeground(Color.WHITE);
        panel.add(lblLibro, gbc);

        gbc.gridx = 1;
        cmbLibrosDisponibles = new JComboBox<>();
        cmbLibrosDisponibles.setPreferredSize(new Dimension(250, 25));
        panel.add(cmbLibrosDisponibles, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        btnNuevaReserva = new JButton("Crear Reserva");
        panel.add(btnNuevaReserva, gbc);

        return panel;
    }

    private JPanel crearPanelReservasActivas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            "Reservas Activas",
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));

        String[] columnas = {"ID", "Lector", "Libro", "ISBN", "Fecha Reserva", "Expira", "Estado"};
        modeloTablaActivas = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaReservasActivas = new JTable(modeloTablaActivas);
        panel.add(new JScrollPane(tablaReservasActivas), BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelAcciones.setBackground(Color.DARK_GRAY);
        txtIdReserva = new JTextField(5);
        txtIdReserva.setEditable(false);
        btnCancelarReserva = new JButton("Cancelar Reserva");
        btnCompletarReserva = new JButton("Completar (Préstamo)");

        panelAcciones.add(new JLabel("ID Seleccionado:") {{ setForeground(Color.WHITE); }});
        panelAcciones.add(txtIdReserva);
        panelAcciones.add(btnCancelarReserva);
        panelAcciones.add(btnCompletarReserva);
        panel.add(panelAcciones, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            "Historial de Reservas",
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));

        String[] columnas = {"ID", "Lector", "Libro", "Fecha Reserva", "Expiración", "Estado"};
        modeloTablaHistorial = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaHistorialReservas = new JTable(modeloTablaHistorial);
        panel.add(new JScrollPane(tablaHistorialReservas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelBotonesInferior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(Color.DARK_GRAY);
        btnActualizarEstado = new JButton("Verificar Reservas Expiradas");
        btnGuardarReservas = new JButton("Guardar Reservas (TXT)");
        btnCargarReservas = new JButton("Cargar Reservas (TXT)");
        panel.add(btnActualizarEstado); panel.add(btnGuardarReservas); panel.add(btnCargarReservas);
        return panel;
    }

    private void cargarCombos() {
        cmbLectores.removeAllItems();
        if (gestorLectores != null) {
            List<Lectores> lectores = gestorLectores.obtenerListaLectores();
            for (Lectores l : lectores) {
                cmbLectores.addItem(l.getId() + " - " + l.getNombre());
            }
        }
        actualizarComboLibros();
    }

    private void actualizarComboLibros() {
        cmbLibrosDisponibles.removeAllItems();
        if (gestorLibros != null) {
            List<Libro> listaLibros = gestorLibros.obtenerLibros();
            for (Libro libro : listaLibros) {
                if (libro.isDisponible()) {
                    cmbLibrosDisponibles.addItem(libro.getIsbn() + " - " + libro.getTitulo());
                }
            }
        }
        cmbLibrosDisponibles.setSelectedIndex(-1);
    }

    private void cargarTablas() {
        if (gestorReservas == null) return;
        gestorReservas.actualizarReservasExpiradas();
        modeloTablaActivas.setRowCount(0);
        modeloTablaHistorial.setRowCount(0);

        for (Reserva r : gestorReservas.obtenerTodasReservas()) {
            Object[] fila = {r.getId(), r.getNombreLector(), r.getNombreLibro(), r.getIsbnLibro(), 
                             r.getFechaReserva().format(formatter), r.getFechaExpiracion().format(formatter), r.getEstado()};
            if (r.isActiva()) modeloTablaActivas.addRow(fila);
            else modeloTablaHistorial.addRow(fila);
        }
    }

    private void crearNuevaReserva() {
        try {
            if (cmbLectores.getSelectedIndex() == -1 || cmbLibrosDisponibles.getSelectedIndex() == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un lector y un libro.");
                return;
            }

            String lectorSel = (String) cmbLectores.getSelectedItem();
            String libroSel = (String) cmbLibrosDisponibles.getSelectedItem();

            int idLector = Integer.parseInt(lectorSel.split(" - ")[0]);
            String isbnLibro = libroSel.split(" - ")[0];

            Libro libro = gestorLibros.buscarLibroPorIsbn(isbnLibro);
            if (libro == null || !libro.isDisponible()) {
                JOptionPane.showMessageDialog(this, "El libro no está disponible.");
                return;
            }

            if (gestorReservas.tieneReservaActiva(isbnLibro)) {
                JOptionPane.showMessageDialog(this, "Este libro ya tiene una reserva activa.");
                return;
            }

            Lectores lector = gestorLectores.consultarLector(idLector);
            if (lector == null) {
                JOptionPane.showMessageDialog(this, "Lector no encontrado.");
                return;
            }

            Reserva nueva = new Reserva(idLector, lector.getNombre(), isbnLibro, libro.getTitulo());
            gestorReservas.registrarReserva(nueva);
            
            cargarTablas();
            actualizarComboLibros();
            JOptionPane.showMessageDialog(this, "Reserva creada. Expira: " + nueva.getFechaExpiracion().format(formatter));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void cancelarReserva() {
        try {
            if (txtIdReserva.getText().isEmpty()) return;
            int id = Integer.parseInt(txtIdReserva.getText());
            gestorReservas.cancelarReserva(id);
            cargarTablas();
            actualizarComboLibros();
            txtIdReserva.setText("");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }

    private void completarReserva() {
        try {
            if (txtIdReserva.getText().isEmpty()) return;
            int id = Integer.parseInt(txtIdReserva.getText());
            gestorReservas.completarReserva(id);
            cargarTablas();
            actualizarComboLibros();
            txtIdReserva.setText("");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }

    private void actualizarEstadoReservas() {
        int exp = gestorReservas.actualizarReservasExpiradas();
        cargarTablas();
        JOptionPane.showMessageDialog(this, "Proceso completado. Reservas expiradas: " + exp);
    }

    private void guardarReservasArchivo() {
        try {
            gestorReservas.guardarReservas("reservas.txt");
            JOptionPane.showMessageDialog(this, "Guardado exitoso.");
        } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }

    private void cargarReservasArchivo() {
        try {
            gestorReservas.cargarDatosReservas("reservas.txt");
            cargarTablas();
            JOptionPane.showMessageDialog(this, "Carga exitosa.");
        } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }
}