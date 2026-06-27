package com.coyagojoel.bibliotecaapp.vistas;

import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.modelos.Multa;
import com.coyagojoel.bibliotecaapp.controladores.GestorMultas;
import com.coyagojoel.bibliotecaapp.controladores.GestorLectores;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class PanelMultas extends JPanel {
    private JTextField txtMonto;
    private JList<Multa> listaMultas;
    private DefaultListModel<Multa> mdlListaMultas;
    private JButton btnRegistrarMulta, btnPagarMulta, btnGuardarMultasTxt;
    private JButton btnEliminarMulta, btnEditarMonto;
    private JComboBox<String> cmbFiltro;
    private JComboBox<Lectores> cmbLector;
    private GestorLectores gestorLectores;
    private GestorMultas gestorMultas;

    public PanelMultas(GestorLectores gestorLectores, GestorMultas gestorMultas) {
        this.gestorLectores = gestorLectores;
        this.gestorMultas = gestorMultas;
        initUI();
        cargarMultasAlInicio();
        cargarLectoresEnCombo();
    }

    public PanelMultas() {
        this(null, null);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        mdlListaMultas = new DefaultListModel<>();
        listaMultas = new JList<>(mdlListaMultas);
        listaMultas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollLista = new JScrollPane(listaMultas);

        JPanel panelSuperior = new JPanel(new GridLayout(3, 2, 5, 5));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Registrar multa"));

        panelSuperior.add(new JLabel("Lector:"));
        cmbLector = new JComboBox<>();
        panelSuperior.add(cmbLector);

        panelSuperior.add(new JLabel("Monto:"));
        txtMonto = new JTextField();
        panelSuperior.add(txtMonto);

        panelSuperior.add(new JLabel("Filtro:"));
        cmbFiltro = new JComboBox<>(new String[]{"Todas", "Pendiente", "Pagada"});
        panelSuperior.add(cmbFiltro);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnRegistrarMulta = new JButton("Registrar multa");
        btnPagarMulta = new JButton("Pagar multa");
        btnEliminarMulta = new JButton("Eliminar multa");
        btnEditarMonto = new JButton("Editar monto");
        btnGuardarMultasTxt = new JButton("Guardar en TXT");
        JButton btnCargarMultasTxt = new JButton("Cargar desde TXT");

        panelBotones.add(btnRegistrarMulta);
        panelBotones.add(btnPagarMulta);
        panelBotones.add(btnEliminarMulta);
        panelBotones.add(btnEditarMonto);
        panelBotones.add(btnGuardarMultasTxt);
        panelBotones.add(btnCargarMultasTxt);

        add(panelSuperior, BorderLayout.NORTH);
        add(scrollLista, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        btnRegistrarMulta.addActionListener(e -> registrarMulta());
        btnPagarMulta.addActionListener(e -> pagarMulta());
        btnEliminarMulta.addActionListener(e -> eliminarMulta());
        btnEditarMonto.addActionListener(e -> editarMonto());
        btnCargarMultasTxt.addActionListener(e -> cargarMultasDesdeArchivo());
        btnGuardarMultasTxt.addActionListener(e -> guardarMultasTxt());
        cmbFiltro.addActionListener(e -> filtrarMultas());
    }

    private void cargarLectoresEnCombo() {
        if (gestorLectores == null) return;
        cmbLector.removeAllItems();
        cmbLector.addItem(null);
        for (Lectores l : gestorLectores.obtenerListaLectores()) {
            cmbLector.addItem(l);
        }
    }

    private void cargarMultasAlInicio() {
        if (gestorMultas == null) return;
        if (gestorLectores == null) {
            System.out.println("GestorLectores no disponible para cargar multas.");
            return;
        }
        try {
            gestorMultas.cargarMultas("multas.txt", gestorLectores);
        } catch (IOException e) {
            System.out.println("No se encontró multas.txt, se inicia vacío.");
        }
        cmbFiltro.setSelectedItem("Todas");
        cargarMultas();
    }

private void cargarMultasDesdeArchivo() {
    if (gestorMultas == null) {
        JOptionPane.showMessageDialog(this, "Gestor de multas no disponible.");
        return;
    }
    if (gestorLectores == null) {
        JOptionPane.showMessageDialog(this, "Gestor de lectores no disponible para vincular multas.");
        return;
    }
    try {
        // Guardamos el tamaño actual de la lista
        int tamañoAntes = gestorMultas.obtenerListaMultas().size();
        gestorMultas.cargarMultas("multas.txt", gestorLectores);
        int tamañoDespues = gestorMultas.obtenerListaMultas().size();
        int cargados = tamañoDespues - tamañoAntes;
        cargarMultas(); // refresca la vista
        JOptionPane.showMessageDialog(this, 
            """
            Multas cargadas correctamente desde multas.txt
            Registros cargados: """ + cargados + " (total en memoria: " + tamañoDespues + ")");
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this, "Error al cargar: " + e.getMessage());
    }
}

    private void registrarMulta() {
        if (txtMonto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El monto no puede estar vacío");
            return;
        }

        float monto;
        try {
            monto = Float.parseFloat(txtMonto.getText().trim());
            if (monto <= 0) {
                throw new NumberFormatException();
            }
            if (monto > 10000) {
                JOptionPane.showMessageDialog(this, "El monto no puede superar los $10,000");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto válido (mayor a 0)");
            return;
        }

        Lectores lector = (Lectores) cmbLector.getSelectedItem();
        if (lector == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un lector");
            return;
        }

        Multa multa = new Multa("Pendiente", monto, lector);
        gestorMultas.registrarMulta(multa);
        cargarMultas();
        JOptionPane.showMessageDialog(this, "Multa registrada correctamente");
        txtMonto.setText("");
        cargarLectoresEnCombo();
    }

    private void pagarMulta() {
        Multa seleccionada = listaMultas.getSelectedValue();
        if (seleccionada == null || !seleccionada.getEstado().equals("Pendiente")) {
            JOptionPane.showMessageDialog(this, "Seleccione una multa pendiente");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Pagar multa de $" + seleccionada.getMonto() + "?",
                "Confirmar pago", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            gestorMultas.pagarMulta(seleccionada);
            cargarMultas();
            JOptionPane.showMessageDialog(this, "Multa pagada");
        }
    }

    private void cargarMultas() {
        filtrarMultas();
    }

    private void filtrarMultas() {
        if (gestorMultas == null) return;
        if (cmbFiltro.getSelectedItem() == null) return;

        mdlListaMultas.clear();
        String filtro = (String) cmbFiltro.getSelectedItem();
        for (Multa m : gestorMultas.obtenerListaMultas()) {
            if (filtro.equals("Todas") || m.getEstado().equals(filtro)) {
                mdlListaMultas.addElement(m);
            }
        }
    }

    private void guardarMultasTxt() {
        if (gestorMultas == null) {
            JOptionPane.showMessageDialog(this, "Gestor de multas no disponible");
            return;
        }
        try {
            gestorMultas.guardarMultas("multas.txt");
            JOptionPane.showMessageDialog(this, "Multas guardadas correctamente");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
        }
    }

    private void eliminarMulta() {
        Multa seleccionada = listaMultas.getSelectedValue();
        if (seleccionada == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una multa");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar multa de $" + seleccionada.getMonto() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            gestorMultas.eliminarMulta(seleccionada);
            cargarMultas();
            JOptionPane.showMessageDialog(this, "Multa eliminada");
        }
    }

    private void editarMonto() {
        Multa seleccionada = listaMultas.getSelectedValue();
        if (seleccionada == null || !seleccionada.getEstado().equals("Pendiente")) {
            JOptionPane.showMessageDialog(this, "Seleccione una multa pendiente");
            return;
        }

        String nuevoMontoStr = JOptionPane.showInputDialog(this,
                "Nuevo monto para la multa (actual: $" + seleccionada.getMonto() + "):",
                seleccionada.getMonto());
        if (nuevoMontoStr == null || nuevoMontoStr.trim().isEmpty()) {
            return;
        }

        try {
            float nuevoMonto = Float.parseFloat(nuevoMontoStr.trim());
            if (nuevoMonto <= 0) {
                JOptionPane.showMessageDialog(this, "El monto debe ser mayor a 0");
                return;
            }
            if (nuevoMonto > 10000) {
                JOptionPane.showMessageDialog(this, "El monto no puede superar los $10,000");
                return;
            }
            seleccionada.setMonto(nuevoMonto);
            cargarMultas();
            JOptionPane.showMessageDialog(this, "Monto actualizado correctamente");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Monto inválido. Use solo números.");
        }
    }
}