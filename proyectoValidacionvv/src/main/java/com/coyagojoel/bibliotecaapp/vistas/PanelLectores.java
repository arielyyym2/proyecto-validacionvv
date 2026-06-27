// Archivo: PanelLectores.java (corregido)
package com.coyagojoel.bibliotecaapp.vistas;

import com.coyagojoel.bibliotecaapp.controladores.GestorLectores;
import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PanelLectores extends JPanel {
    private GestorLectores gestorLectores;
    private JTextField txtNombre, txtApellido, txtDNI, txtDireccion, txtTelefono, txtEmail;
    private JComboBox<String> cbGenero;
    private JTable tablaLectores;
    private DefaultTableModel modeloTabla;
    private JButton btnGuardar, btnEditar, btnEliminar, btnCargarTXT;
    private JTextField txtBuscar;
    private JButton btnBuscar, btnLimpiarBusqueda;
    private boolean editMode = false;
    private int currentEditId = -1;

    public PanelLectores(GestorLectores gestorLectores) {
        this.gestorLectores = gestorLectores;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.DARK_GRAY);

        // ========== PANEL FORMULARIO (ARRIBA) ==========
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.DARK_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        String[] etiquetas = {"Nombre:", "Apellido:", "DNI:", "Dirección:", "Teléfono:", "Email:", "Género:"};
        // Campos de texto (6 primeros)
        txtNombre = new JTextField(15);
        txtApellido = new JTextField(15);
        txtDNI = new JTextField(15);
        txtDireccion = new JTextField(15);
        txtTelefono = new JTextField(15);
        txtEmail = new JTextField(15);
        JTextField[] camposTexto = {txtNombre, txtApellido, txtDNI, txtDireccion, txtTelefono, txtEmail};

        for (int i = 0; i < 6; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            JLabel lbl = new JLabel(etiquetas[i]);
            lbl.setForeground(Color.WHITE);
            panelFormulario.add(lbl, gbc);
            gbc.gridx = 1;
            panelFormulario.add(camposTexto[i], gbc);
        }
        // Género (ComboBox)
        gbc.gridx = 0; gbc.gridy = 6;
        JLabel lblGenero = new JLabel(etiquetas[6]);
        lblGenero.setForeground(Color.WHITE);
        panelFormulario.add(lblGenero, gbc);
        cbGenero = new JComboBox<>(new String[]{"Masculino", "Femenino"});
        gbc.gridx = 1;
        panelFormulario.add(cbGenero, gbc);

        // ========== PANEL BÚSQUEDA (ENCIMA DE LA TABLA) ==========
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBusqueda.setBackground(Color.DARK_GRAY);
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Buscar lector"));
        txtBuscar = new JTextField(20);
        btnBuscar = new JButton("Buscar");
        btnLimpiarBusqueda = new JButton("Limpiar");
        panelBusqueda.add(new JLabel("Nombre o cédula:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiarBusqueda);

        // ========== TABLA DE LECTORES ==========
        String[] columnas = {"ID", "Nombre", "Apellido", "DNI", "Dirección", "Teléfono", "Email", "Género"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaLectores = new JTable(modeloTabla);
        tablaLectores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tablaLectores);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Lista de Lectores"));

        // Contenedor para búsqueda + tabla (ambos ocupan el CENTRO del panel principal)
        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.setBackground(Color.DARK_GRAY);
        panelCentro.add(panelBusqueda, BorderLayout.NORTH);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        // ========== PANEL BOTONES (ABAJO) ==========
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.DARK_GRAY);
        btnCargarTXT = new JButton("Cargar TXT");
        btnGuardar = new JButton("Agregar Lector");
        btnEditar = new JButton("Editar Lector");
        btnEliminar = new JButton("Eliminar Lector");
        panelBotones.add(btnCargarTXT);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);

        // Ensamblado final del panel principal
        add(panelFormulario, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        refrescarTabla(gestorLectores.obtenerListaLectores());

        // ========== EVENTOS ==========
        btnCargarTXT.addActionListener(e -> cargarDesdeTXT());
        btnGuardar.addActionListener(e -> guardarLector());
        btnEditar.addActionListener(e -> cargarParaEditar());
        btnEliminar.addActionListener(e -> eliminarLector());
        btnBuscar.addActionListener(e -> buscarLectores());
        btnLimpiarBusqueda.addActionListener(e -> limpiarBusqueda());
    }

    private void refrescarTabla(List<Lectores> lectores) {
        modeloTabla.setRowCount(0);
        for (Lectores l : lectores) {
            Object[] fila = {
                l.getId(), l.getNombre(), l.getApellido(), l.getDni(),
                l.getDireccion(), l.getTelefono(), l.getEmail(), l.getGenero()
            };
            modeloTabla.addRow(fila);
        }
    }

    private void buscarLectores() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        if (texto.isEmpty()) {
            refrescarTabla(gestorLectores.obtenerListaLectores());
            return;
        }
        List<Lectores> todos = gestorLectores.obtenerListaLectores();
        List<Lectores> filtrados = new ArrayList<>();
        for (Lectores l : todos) {
            String nombreCompleto = (l.getNombre() + " " + l.getApellido()).toLowerCase();
            String dniStr = String.valueOf(l.getDni());
            if (nombreCompleto.contains(texto) || dniStr.contains(texto)) {
                filtrados.add(l);
            }
        }
        refrescarTabla(filtrados);
        if (filtrados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontraron lectores con ese criterio.");
        }
    }

    private void limpiarBusqueda() {
        txtBuscar.setText("");
        refrescarTabla(gestorLectores.obtenerListaLectores());
    }

    private void guardarLector() {
    try {
        // --- OBTENER Y LIMPIAR DATOS ---
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String dniStr = txtDNI.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String telefonoStr = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        String genero = (String) cbGenero.getSelectedItem();

        // --- VALIDACIONES ---
        // Nombre
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.");
            return;
        }
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{1,15}$")) {
            JOptionPane.showMessageDialog(this, "Nombre: solo letras y espacios, máximo 15 caracteres.");
            return;
        }

        // Apellido
        if (apellido.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El apellido es obligatorio.");
            return;
        }
        if (!apellido.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{1,15}$")) {
            JOptionPane.showMessageDialog(this, "Apellido: solo letras y espacios, máximo 15 caracteres.");
            return;
        }

        // DNI (cadena de 9 o 10 dígitos)
        if (dniStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El DNI es obligatorio.");
            return;
        }
        if (!dniStr.matches("\\d{9,10}")) {
            JOptionPane.showMessageDialog(this, "DNI debe contener solo dígitos (9 o 10 dígitos).");
            return;
        }
        int dni = Integer.parseInt(dniStr); // se pierde cero inicial si lo hubiera

        // Dirección
        if (direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "La dirección es obligatoria.");
            return;
        }
        if (direccion.length() > 100) {
            JOptionPane.showMessageDialog(this, "La dirección no puede superar los 100 caracteres.");
            return;
        }

        // Teléfono (cadena de 10 dígitos)
        if (telefonoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El teléfono es obligatorio.");
            return;
        }
        if (!telefonoStr.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Teléfono debe contener exactamente 10 dígitos.");
            return;
        }
        int telefono = Integer.parseInt(telefonoStr);

        // Email
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El email es obligatorio.");
            return;
        }
        // Regex simple: usuario@dominio.algo (sin espacios, con un punto después del @)
        if (!email.matches("^[^\\s@]+@([^\\s@]+\\.)+[^\\s@]+$")) {
            JOptionPane.showMessageDialog(this, "Email inválido. Debe tener formato usuario@dominio.com");
            return;
        }

        // --- OPERACIÓN (guardar o editar) ---
        if (editMode && currentEditId != -1) {
            // Edición
            Lectores original = gestorLectores.consultarLector(currentEditId);
            if (original == null) {
                JOptionPane.showMessageDialog(this, "Lector no encontrado.");
                salirModoEdicion();
                return;
            }
            Lectores actualizado = new Lectores(nombre, apellido, dni, direccion, telefono, email, genero);
            actualizado.setIdForLoading(currentEditId);
            actualizado.setLimitePrestamo(original.getLimitePrestamo());
            actualizado.setDeudor(original.isDeudor());
            if (gestorLectores.actualizarLector(currentEditId, actualizado)) {
                guardarListaEnTxt();
                limpiarBusqueda();
                JOptionPane.showMessageDialog(this, "Lector actualizado.");
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar.");
            }
        } else {
            // Nuevo lector
            Lectores nuevo = new Lectores(nombre, apellido, dni, direccion, telefono, email, genero);
            gestorLectores.registrarLector(nuevo);
            guardarListaEnTxt();
            limpiarBusqueda();
            JOptionPane.showMessageDialog(this, "Lector agregado.");
        }
        limpiarFormularioYCancelarEdicion();

    } catch (NumberFormatException ex) {
        // Esto ya no debería ocurrir porque el regex asegura dígitos, pero se deja por seguridad
        JOptionPane.showMessageDialog(this, "DNI o Teléfono no son números válidos.");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }
}

    private void cargarParaEditar() {
        int fila = tablaLectores.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un lector.");
            return;
        }
        currentEditId = (int) modeloTabla.getValueAt(fila, 0);
        txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
        txtApellido.setText(modeloTabla.getValueAt(fila, 2).toString());
        txtDNI.setText(modeloTabla.getValueAt(fila, 3).toString());
        txtDireccion.setText(modeloTabla.getValueAt(fila, 4).toString());
        txtTelefono.setText(modeloTabla.getValueAt(fila, 5).toString());
        txtEmail.setText(modeloTabla.getValueAt(fila, 6).toString());
        cbGenero.setSelectedItem(modeloTabla.getValueAt(fila, 7).toString());
        editMode = true;
        btnGuardar.setText("Guardar Cambios");
    }

    private void eliminarLector() {
        int fila = tablaLectores.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un lector.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar lector?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            gestorLectores.eliminarLector(id);
            guardarListaEnTxt();
            limpiarBusqueda();
            JOptionPane.showMessageDialog(this, "Lector eliminado.");
        }
    }

    private void cargarDesdeTXT() {
        try {
            gestorLectores.cargarDatosLectores("lectores.txt");
            limpiarBusqueda();
            limpiarFormularioYCancelarEdicion();
            JOptionPane.showMessageDialog(this, "Datos cargados desde lectores.txt");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarListaEnTxt() {
        try {
            gestorLectores.guardarLectores("lectores.txt");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
        }
    }

    private void limpiarFormularioYCancelarEdicion() {
        txtNombre.setText("");
        txtApellido.setText("");
        txtDNI.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        cbGenero.setSelectedIndex(0);
        salirModoEdicion();
    }

    private void salirModoEdicion() {
        editMode = false;
        currentEditId = -1;
        btnGuardar.setText("Agregar Lector");
    }
}