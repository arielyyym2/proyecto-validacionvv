package com.coyagojoel.bibliotecaapp.vistas;

import com.coyagojoel.bibliotecaapp.modelos.ReporteInventario;
import com.coyagojoel.bibliotecaapp.controladores.GestorLibros;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
import com.coyagojoel.bibliotecaapp.modelos.LogAuditoria;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class PanelLibros extends JPanel {

    private static final int REGISTROS_POR_PAGINA = 50;
    private static final String[] COLUMNAS = {
        "ID", "Título", "Autor", "ISBN", "Editorial", "Año", "Idioma",
        "Género", "Edición", "Categoría", "Cant.", "Disp.", "Estado"
    };
    private static final String[] CRITERIOS = {
        "Todos", "Título", "Autor", "ISBN", "Género", "Categoría", "Editorial", "Año"
    };
    private static final String[] ROLES = {"Lector", "Bibliotecario", "Administrador"};
    private static final String[] ESTADOS = {"ACTIVO", "NO_DISPONIBLE", "REPARACION", "BAJA"};
    private static final String[] CATEGORIAS = {
        "Ficción", "Ciencia", "Historia", "Poética", "Didáctico",
        "Juvenil", "Tecnología", "Arte", "Filosofía", "Biografía"
    };

    // === RF-LIB-015 : Colores para indicador ISBN ===
    private static final Color COLOR_OK = new Color(0, 200, 0);
    private static final Color COLOR_WARN = new Color(255, 140, 0);
    private static final Color COLOR_ERROR = new Color(220, 0, 0);
    // === FIN RF-LIB-015 ===

    private final GestorLibros gestorLibros;
    private List<Libro> listaFiltrada = new ArrayList<>();
    private int paginaActual = 0;
    private int columnaOrden = -1;
    private boolean ordenAscendente = true;

    // Formulario
    private JTextField txtTitulo, txtAutor, txtIsbn, txtEditorial, txtAnio;
    private JTextField txtIdioma, txtGenero, txtEdicion, txtCantidadEjemplares, txtUsuario;
    private JComboBox<String> cmbCategoria;
    private JCheckBox chkDisponible;

    // === RF-LIB-015 : Indicador visual de ISBN ===
    private JLabel lblIsbnStatus;
    // === FIN RF-LIB-015 ===

    // Búsqueda
    private JTextField txtBusqueda;
    private JComboBox<String> cmbCriterioBusqueda;
    private JCheckBox chkIncluirBajas;
    private JButton btnBuscar, btnBusquedaAvanzada, btnLimpiarBusqueda, btnVerDetalle;

    // Paginación
    private JButton btnPrimera, btnAnterior, btnSiguiente, btnUltima;
    private JLabel lblPaginacion;

    // Roles y Estado
    private JComboBox<String> cmbRolUsuario;
    private JComboBox<String> cmbCambiarEstado;
    private JButton btnCambiarEstado;

    // Tabla
    private JTable tablaLibros;
    private DefaultTableModel modeloTabla;

    // CRUD
    private JButton btnGuardar, btnEditar, btnEliminar, btnBajaLogica;
    private JButton btnGuardarLibros, btnCargarLibros;

    // Avanzados
    private JButton btnExportarXML, btnGenerarReporte, btnVerAuditoria;

    private boolean editMode = false;
    private String isbnOriginal = null;
    private int currentEditId = -1;

    public PanelLibros(GestorLibros gestorLibros) {
        this.gestorLibros = gestorLibros;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.DARK_GRAY);

        cargarAuditoriaInicial();
        listaFiltrada = gestorLibros.obtenerLibrosActivos();

        add(crearPanelNorte(), BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);
        add(crearPanelSur(), BorderLayout.SOUTH);

        cargarTabla();
        vincularEventos();
    }

    // ============ Inicialización de componentes ============

    private JPanel crearPanelNorte() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY);
        panel.add(crearPanelBusquedaRol(), BorderLayout.NORTH);
        panel.add(crearPanelFormulario(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelBusquedaRol() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.DARK_GRAY);
        p.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), "Búsqueda y Gestión de Estado",
            0, 0, null, Color.WHITE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 5, 3, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 0
        txtBusqueda = new JTextField(20);
        cmbCriterioBusqueda = new JComboBox<>(CRITERIOS);
        btnBuscar = new JButton("Buscar");
        btnBusquedaAvanzada = new JButton("Búsqueda Avanzada");
        btnLimpiarBusqueda = new JButton("Limpiar");
        btnVerDetalle = new JButton("Ver Detalle");

        agregarFila(p, gbc, 0,
            label("Buscar:"), txtBusqueda,
            cmbCriterioBusqueda, btnBuscar,
            btnBusquedaAvanzada, btnLimpiarBusqueda,
            btnVerDetalle);

        // Fila 1
        chkIncluirBajas = new JCheckBox("Incluir dados de baja");
        chkIncluirBajas.setBackground(Color.DARK_GRAY);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        p.add(chkIncluirBajas, gbc);

        // Fila 2
        cmbRolUsuario = new JComboBox<>(ROLES);
        cmbCambiarEstado = new JComboBox<>(ESTADOS);
        btnCambiarEstado = new JButton("Aplicar Estado");

        gbc.gridwidth = 1;
        agregarFila(p, gbc, 2,
            label("Rol usuario:"), cmbRolUsuario,
            label("Cambiar estado:"), cmbCambiarEstado,
            btnCambiarEstado);

        return p;
    }

    private JPanel crearPanelFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.DARK_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 5, 3, 5);
        gbc.anchor = GridBagConstraints.WEST;

        String[] labels = {
            "Título:", "Autor:", "ISBN:", "Editorial:", "Año Pub.:",
            "Idioma:", "Género:", "Edición:", "Cant. Ejemplares:", "Usuario (auditoría):", "Categoría:"
        };

        txtTitulo = new JTextField(15);
        txtAutor = new JTextField(15);
        txtIsbn = new JTextField(15);
        txtEditorial = new JTextField(15);
        txtAnio = new JTextField(15);
        txtIdioma = new JTextField(15);
        txtGenero = new JTextField(15);
        txtEdicion = new JTextField(15);
        txtCantidadEjemplares = new JTextField(15);
        txtUsuario = new JTextField(15);
        txtUsuario.setText(System.getProperty("user.name"));
        cmbCategoria = new JComboBox<>(CATEGORIAS);
        chkDisponible = new JCheckBox("Sí");
        chkDisponible.setBackground(Color.DARK_GRAY);
        chkDisponible.setForeground(Color.WHITE);
        chkDisponible.setSelected(true);

        // === RF-LIB-015 : Indicador de estado ISBN ===
        lblIsbnStatus = new JLabel(" ");
        lblIsbnStatus.setForeground(Color.WHITE);
        lblIsbnStatus.setFont(lblIsbnStatus.getFont().deriveFont(Font.BOLD, 11f));
        // === FIN RF-LIB-015 ===

        JTextField[] campos = {txtTitulo, txtAutor, txtIsbn, txtEditorial, txtAnio,
                               txtIdioma, txtGenero, txtEdicion, txtCantidadEjemplares, txtUsuario};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            p.add(label(labels[i]), gbc);
            gbc.gridx = 1;
            p.add(i == 10 ? cmbCategoria : campos[i], gbc);

            // === RF-LIB-015 : Mostrar indicador al lado del campo ISBN (fila 2) ===
            if (i == 2) {
                gbc.gridx = 2;
                gbc.gridwidth = 2;
                p.add(lblIsbnStatus, gbc);
                gbc.gridwidth = 1;
            }
            // === FIN RF-LIB-015 ===
        }

        gbc.gridx = 0; gbc.gridy = labels.length;
        p.add(label("Disponible:"), gbc);
        gbc.gridx = 1;
        p.add(chkDisponible, gbc);

        return p;
    }

    private JScrollPane crearPanelTabla() {
        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaLibros = new JTable(modeloTabla);
        tablaLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaLibros.setAutoCreateRowSorter(false);
        JScrollPane scroll = new JScrollPane(tablaLibros);
        scroll.setBorder(BorderFactory.createTitledBorder("Catálogo de Libros"));
        return scroll;
    }

    private JPanel crearPanelSur() {
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.setBackground(Color.DARK_GRAY);

        // Paginación
        JPanel panelPaginacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelPaginacion.setBackground(Color.DARK_GRAY);
        btnPrimera = new JButton("<< Primera");
        btnAnterior = new JButton("< Anterior");
        lblPaginacion = new JLabel("Página 1 de 1");
        lblPaginacion.setForeground(Color.WHITE);
        btnSiguiente = new JButton("Siguiente >");
        btnUltima = new JButton("Última >>");
        panelPaginacion.add(btnPrimera);
        panelPaginacion.add(btnAnterior);
        panelPaginacion.add(lblPaginacion);
        panelPaginacion.add(btnSiguiente);
        panelPaginacion.add(btnUltima);
        panelSur.add(panelPaginacion, BorderLayout.NORTH);

        // CRUD
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.DARK_GRAY);
        btnGuardar = new JButton("Agregar Libro");
        btnEditar = new JButton("Editar Libro");
        btnEliminar = new JButton("Eliminar Físico");
        btnBajaLogica = new JButton("Dar de Baja");
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnBajaLogica);
        panelSur.add(panelBotones, BorderLayout.CENTER);

        // Botones avanzados + archivo
        JPanel panelSurFinal = new JPanel(new BorderLayout());
        panelSurFinal.setBackground(Color.DARK_GRAY);

        JPanel panelAvanzados = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelAvanzados.setBackground(Color.DARK_GRAY);
        panelAvanzados.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), "Herramientas Avanzadas", 0, 0, null));

        btnExportarXML = new JButton("Exportar XML");
        btnExportarXML.setForeground(Color.WHITE);

        btnGenerarReporte = new JButton("Reporte Inventario");
        btnGenerarReporte.setForeground(Color.WHITE);

        btnVerAuditoria = new JButton("Ver Auditoría");
        btnVerAuditoria.setForeground(Color.WHITE);

        panelAvanzados.add(btnExportarXML);
        panelAvanzados.add(btnGenerarReporte);
        panelAvanzados.add(btnVerAuditoria);

        JPanel panelArchivo = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelArchivo.setBackground(Color.DARK_GRAY);
        btnGuardarLibros = new JButton("Guardar libros (TXT)");
        btnCargarLibros = new JButton("Cargar libros (TXT)");
        panelArchivo.add(btnGuardarLibros);
        panelArchivo.add(btnCargarLibros);

        panelSurFinal.add(panelAvanzados, BorderLayout.NORTH);
        panelSurFinal.add(panelArchivo, BorderLayout.SOUTH);
        panelSur.add(panelSurFinal, BorderLayout.SOUTH);

        return panelSur;
    }

    // ============ Eventos ============

    private void vincularEventos() {
        btnGuardar.addActionListener(e -> guardarLibro());
        btnEditar.addActionListener(e -> cargarParaEditar());
        btnEliminar.addActionListener(e -> eliminarFisico());
        btnBajaLogica.addActionListener(e -> darDeBaja());
        btnGuardarLibros.addActionListener(e -> guardarListaTxt());
        btnCargarLibros.addActionListener(e -> cargarListaTxt());

        btnBuscar.addActionListener(e -> buscar());
        btnLimpiarBusqueda.addActionListener(e -> limpiarBusqueda());
        btnBusquedaAvanzada.addActionListener(e -> mostrarBusquedaAvanzada());
        btnVerDetalle.addActionListener(e -> verDetalle());
        btnCambiarEstado.addActionListener(e -> cambiarEstado());

        btnExportarXML.addActionListener(e -> exportarXML());
        btnGenerarReporte.addActionListener(e -> generarReporte());
        btnVerAuditoria.addActionListener(e -> verAuditoria());
        chkIncluirBajas.addActionListener(e -> buscar());

        btnPrimera.addActionListener(e -> irAPagina(0));
        btnAnterior.addActionListener(e -> irAPagina(paginaActual - 1));
        btnSiguiente.addActionListener(e -> irAPagina(paginaActual + 1));
        btnUltima.addActionListener(e -> irAPagina(ultimaPagina()));

        tablaLibros.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int col = tablaLibros.columnAtPoint(e.getPoint());
                ordenAscendente = (col == columnaOrden) ? !ordenAscendente : true;
                columnaOrden = col;
                ordenarPorColumna(col);
            }
        });

        tablaLibros.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) verDetalle();
            }
        });

        txtBusqueda.addActionListener(e -> buscar());

        // === RF-LIB-015 : Activar validación ISBN en tiempo real ===
        configurarValidacionIsbnTiempoReal();
        // === FIN RF-LIB-015 ===
    }

    // === RF-LIB-015 : Validación ISBN en tiempo real ===
    private void configurarValidacionIsbnTiempoReal() {
        txtIsbn.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { validarIsbnEnTiempoReal(); }
            @Override public void removeUpdate(DocumentEvent e) { validarIsbnEnTiempoReal(); }
            @Override public void changedUpdate(DocumentEvent e) { validarIsbnEnTiempoReal(); }
        });
    }

    private void validarIsbnEnTiempoReal() {
        String isbn = txtIsbn.getText().trim();

        if (isbn.isEmpty()) {
            lblIsbnStatus.setText(" ");
            return;
        }

        // Validar formato
        if (!Libro.validarISBN(isbn)) {
            lblIsbnStatus.setText("❌ Formato ISBN inválido");
            lblIsbnStatus.setForeground(COLOR_ERROR);
            return;
        }

        // En modo edición, el ISBN original no se considera duplicado
        if (editMode && isbn.equalsIgnoreCase(isbnOriginal)) {
            lblIsbnStatus.setText("✅ ISBN actual (sin cambios)");
            lblIsbnStatus.setForeground(COLOR_OK);
            return;
        }

        // Verificar duplicado en catálogo
        Libro existente = gestorLibros.buscarLibroPorIsbn(isbn);
        if (existente != null) {
            lblIsbnStatus.setText("⚠️ ISBN ya existe (ID: " + existente.getId() + ")");
            lblIsbnStatus.setForeground(COLOR_WARN);
        } else {
            lblIsbnStatus.setText("✅ ISBN válido y disponible");
            lblIsbnStatus.setForeground(COLOR_OK);
        }
    }
    // === FIN RF-LIB-015 ===

    // ============ Tabla y paginación ============

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        int total = listaFiltrada.size();
        int totalPaginas = Math.max(1, (int) Math.ceil((double) total / REGISTROS_POR_PAGINA));

        int inicio = paginaActual * REGISTROS_POR_PAGINA;
        int fin = Math.min(inicio + REGISTROS_POR_PAGINA, total);

        for (int i = inicio; i < fin; i++) {
            modeloTabla.addRow(filaDesdeLibro(listaFiltrada.get(i)));
        }

        lblPaginacion.setText(String.format("Página %d de %d | Mostrando %d-%d de %d",
            paginaActual + 1, totalPaginas, total > 0 ? inicio + 1 : 0, fin, total));

        btnPrimera.setEnabled(paginaActual > 0);
        btnAnterior.setEnabled(paginaActual > 0);
        btnSiguiente.setEnabled(fin < total);
        btnUltima.setEnabled(fin < total);
    }

    private Object[] filaDesdeLibro(Libro libro) {
        return new Object[]{
            libro.getId(), libro.getTitulo(), libro.getAutor(), libro.getIsbn(),
            libro.getEditorial(), libro.getAnioPublicacion(), libro.getIdioma(),
            libro.getGenero(), libro.getEdicion(), libro.getCategoria(),
            libro.getCantidadEjemplares(), libro.isDisponible() ? "Sí" : "No",
            libro.getEstado()
        };
    }

    private void irAPagina(int pagina) {
        int max = Math.max(0, (int) Math.ceil((double) listaFiltrada.size() / REGISTROS_POR_PAGINA) - 1);
        paginaActual = Math.max(0, Math.min(pagina, max));
        cargarTabla();
    }

    private int ultimaPagina() {
        return Math.max(0, (int) Math.ceil((double) listaFiltrada.size() / REGISTROS_POR_PAGINA) - 1);
    }

    private void ordenarPorColumna(int col) {
        Comparator<Libro> cmp = comparadorPorColumna(col);
        if (cmp != null) {
            if (!ordenAscendente) cmp = cmp.reversed();
            listaFiltrada.sort(cmp);
            cargarTabla();
        }
    }

    private Comparator<Libro> comparadorPorColumna(int col) {
        return switch (col) {
            case 0 -> Comparator.comparingInt(Libro::getId);
            case 1 -> Comparator.comparing(Libro::getTitulo, String.CASE_INSENSITIVE_ORDER);
            case 2 -> Comparator.comparing(Libro::getAutor, String.CASE_INSENSITIVE_ORDER);
            case 3 -> Comparator.comparing(Libro::getIsbn, String.CASE_INSENSITIVE_ORDER);
            case 4 -> Comparator.comparing(Libro::getEditorial, String.CASE_INSENSITIVE_ORDER);
            case 5 -> Comparator.comparingInt(Libro::getAnioPublicacion);
            case 6 -> Comparator.comparing(Libro::getIdioma, String.CASE_INSENSITIVE_ORDER);
            case 7 -> Comparator.comparing(Libro::getGenero, String.CASE_INSENSITIVE_ORDER);
            case 8 -> Comparator.comparing(Libro::getEdicion, String.CASE_INSENSITIVE_ORDER);
            case 9 -> Comparator.comparing(Libro::getCategoria, String.CASE_INSENSITIVE_ORDER);
            case 10 -> Comparator.comparingInt(Libro::getCantidadEjemplares);
            case 11 -> Comparator.comparing(Libro::isDisponible);
            case 12 -> Comparator.comparing(Libro::getEstado, String.CASE_INSENSITIVE_ORDER);
            default -> null;
        };
    }

    // ============ Búsqueda ============

    private void buscar() {
        String texto = txtBusqueda.getText().trim();
        String criterio = (String) cmbCriterioBusqueda.getSelectedItem();
        boolean incluirBajas = chkIncluirBajas.isSelected();

        if (texto.isEmpty()) {
            listaFiltrada = incluirBajas ? gestorLibros.obtenerLibros() : gestorLibros.obtenerLibrosActivos();
        } else {
            listaFiltrada = gestorLibros.buscarPorCriterio(texto, criterio, incluirBajas);
            gestorLibros.ordenarPorRelevancia(listaFiltrada, texto);
        }
        irAPagina(0);
    }

    private void limpiarBusqueda() {
        txtBusqueda.setText("");
        chkIncluirBajas.setSelected(false);
        listaFiltrada = gestorLibros.obtenerLibrosActivos();
        columnaOrden = -1;
        irAPagina(0);
    }

    private void mostrarBusquedaAvanzada() {
        JTextField txtTituloB = new JTextField(15);
        JTextField txtAutorB = new JTextField(15);
        JTextField txtIsbnB = new JTextField(15);
        JTextField txtGeneroB = new JTextField(15);
        JTextField txtCategoriaB = new JTextField(15);
        JTextField txtEditorialB = new JTextField(15);
        JTextField txtAnioB = new JTextField(15);
        JCheckBox chkBajasB = new JCheckBox("Incluir dados de baja");

        int opcion = JOptionPane.showConfirmDialog(this, new Object[]{
            "Título:", txtTituloB, "Autor:", txtAutorB, "ISBN:", txtIsbnB,
            "Género:", txtGeneroB, "Categoría:", txtCategoriaB,
            "Editorial:", txtEditorialB, "Año:", txtAnioB, chkBajasB
        }, "Búsqueda Avanzada", JOptionPane.OK_CANCEL_OPTION);

        if (opcion != JOptionPane.OK_OPTION) return;

        Integer anio = parsearEnteroOpcional(txtAnioB.getText().trim());
        if (anio == null && !txtAnioB.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Año inválido, se ignorará.");
        }

        listaFiltrada = gestorLibros.buscarCombinada(
            txtTituloB.getText().trim(), txtAutorB.getText().trim(), txtIsbnB.getText().trim(),
            txtGeneroB.getText().trim(), txtCategoriaB.getText().trim(),
            txtEditorialB.getText().trim(), anio, chkBajasB.isSelected());
        irAPagina(0);
    }

    // ============ Detalle ============

    private void verDetalle() {
        Libro libro = libroSeleccionado();
        if (libro == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro para ver el detalle.");
            return;
        }

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Información", crearPestanaInfo(libro));
        tabs.addTab("Auditoría", crearPestanaAuditoria(libro));
        tabs.addTab("Préstamos", crearPestanaPrestamos());

        JOptionPane.showMessageDialog(this, tabs, "Detalle del Libro", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel crearPestanaInfo(Libro libro) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setPreferredSize(new Dimension(500, 480));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 5, 3, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // === RF-LIB-017 : Agregar indicador de consulta en sala ===
        String consultaSala;
        if (libro.esSoloConsultaEnSala()) {
            consultaSala = "Sí - Solo consulta en sala (No préstamo)";
        } else if (libro.puedeConsultarEnSala()) {
            consultaSala = "Sí";
        } else {
            consultaSala = "No";
        }

        String[][] datos = {
            {"ID:", String.valueOf(libro.getId())},
            {"Título:", libro.getTitulo()},
            {"Autor:", libro.getAutor()},
            {"ISBN:", libro.getIsbn()},
            {"Editorial:", libro.getEditorial()},
            {"Año Publicación:", String.valueOf(libro.getAnioPublicacion())},
            {"Idioma:", libro.getIdioma()},
            {"Género:", libro.getGenero()},
            {"Edición:", libro.getEdicion()},
            {"Categoría:", libro.getCategoria()},
            {"Cant. Ejemplares:", String.valueOf(libro.getCantidadEjemplares())},
            {"Disponible:", libro.isDisponible() ? "Sí" : "No"},
            {"Estado:", libro.getEstado()},
            {"Edición Limitada:", libro.esEdicionLimitada() ? "Sí (No se presta)" : "No"},
            {"Consulta en sala:", consultaSala},  // <-- RF-LIB-017
            {"Fecha Registro:", formatFecha(libro.getFechaRegistro())},
            {"Última Modificación:", formatFecha(libro.getFechaUltimaModificacion())},
            {"Usuario Modificación:", nvl(libro.getUsuarioModificacion(), "N/A")}
        };
        // === FIN RF-LIB-017 ===

        for (int i = 0; i < datos.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.gridwidth = 1;
            JLabel lbl = new JLabel(datos[i][0]);
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
            p.add(lbl, gbc);
            gbc.gridx = 1;
            p.add(new JLabel(datos[i][1]), gbc);
        }
        return p;
    }

    private JPanel crearPestanaAuditoria(Libro libro) {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = {"Fecha", "Usuario", "Acción", "Detalles"};
        DefaultTableModel m = new DefaultTableModel(cols, 0);
        JTable t = new JTable(m);
        t.setEnabled(false);

        List<LogAuditoria> logs = gestorLibros.obtenerAuditoriaPorLibro(libro.getIsbn());
        if (logs.isEmpty()) {
            m.addRow(new Object[]{"N/A", "SISTEMA", "SIN_DATOS", "No hay registros de auditoría"});
        } else {
            logs.forEach(l -> m.addRow(new Object[]{
                formatFecha(l.getFecha()), l.getUsuario(), l.getAccion(), l.getDetalles()
            }));
        }
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private JPanel crearPestanaPrestamos() {
        JPanel p = new JPanel(new BorderLayout());
        JTextArea area = new JTextArea("[Integración con módulo de Préstamos]\nNo hay datos disponibles.");
        area.setEditable(false);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }

    // ============ Cambio de estado ============

    private void cambiarEstado() {
        String rol = (String) cmbRolUsuario.getSelectedItem();
        if (!"Administrador".equals(rol) && !"Bibliotecario".equals(rol)) {
            advertencia("Solo usuarios con rol Bibliotecario o Administrador pueden modificar el estado.", "Permiso denegado");
            return;
        }

        Libro libro = libroSeleccionado();
        if (libro == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro de la tabla.");
            return;
        }

        String nuevoEstado = (String) cmbCambiarEstado.getSelectedItem();
        String usuario = obtenerUsuarioActual();

        if ("BAJA".equals(nuevoEstado)) {
            String motivo = JOptionPane.showInputDialog(this, "Ingrese el motivo de baja:");
            if (motivo == null || motivo.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Debe ingresar un motivo para dar de baja.");
                return;
            }
            gestorLibros.eliminarLogico(libro.getIsbn(), motivo, usuario);
        } else {
            libro.setEstado(nuevoEstado);
            libro.setFechaUltimaModificacion(LocalDateTime.now());
            libro.setUsuarioModificacion(usuario);
            if ("ACTIVO".equals(nuevoEstado) && !libro.isDisponible()) {
                libro.setDisponible(true);
            } else if ("NO_DISPONIBLE".equals(nuevoEstado) || "REPARACION".equals(nuevoEstado)) {
                libro.setDisponible(false);
            }
            gestorLibros.registrarAuditoria(usuario, "CAMBIO_ESTADO", libro.getIsbn(), libro.getTitulo(),
                "Estado cambiado a: " + nuevoEstado + " por " + usuario);
        }

        persistirTodo();
        listaFiltrada = gestorLibros.obtenerLibrosActivos();
        cargarTabla();
        JOptionPane.showMessageDialog(this, "Estado actualizado a: " + nuevoEstado);
    }

    // ============ Guardar / Editar ============

    private void guardarLibro() {
        if (!validarCamposObligatorios()) return;

        try {
            String titulo = txtTitulo.getText().trim();
            String autor = txtAutor.getText().trim();
            String isbn = txtIsbn.getText().trim();
            String editorial = txtEditorial.getText().trim();
            int anio = parsearEntero(txtAnio.getText().trim(), 0);
            String idioma = txtIdioma.getText().trim();
            String genero = txtGenero.getText().trim();
            String edicion = txtEdicion.getText().trim();
            String categoria = (String) cmbCategoria.getSelectedItem();
            int cantidad = parsearEntero(txtCantidadEjemplares.getText().trim(), 1);
            boolean disponible = chkDisponible.isSelected();
            String usuario = obtenerUsuarioActual();

            if (editMode && currentEditId != -1) {
                if (!isbn.equalsIgnoreCase(isbnOriginal) && gestorLibros.buscarLibroPorIsbn(isbn) != null) {
                    JOptionPane.showMessageDialog(this, "El ISBN ya existe en otro libro.");
                    return;
                }
                Libro original = gestorLibros.buscarLibroPorIsbn(isbnOriginal);
                LocalDateTime fechaReg = original != null ? original.getFechaRegistro() : LocalDateTime.now();
                String estadoOrig = original != null ? original.getEstado() : "ACTIVO";

                Libro actualizado = new Libro(titulo, autor, isbn, editorial, anio, idioma, genero,
                                              edicion, categoria, cantidad, disponible, estadoOrig);
                actualizado.setId(currentEditId);
                actualizado.setFechaRegistro(fechaReg);

                gestorLibros.actualizarLibro(isbnOriginal, actualizado, usuario);

                // === RF-LIB-017 : Advertir si quedó como edición limitada ===
                if (actualizado.esEdicionLimitada()) {
                    JOptionPane.showMessageDialog(this,
                        "Este libro tiene edición limitada. Queda marcado como 'Solo consulta en sala' y no podrá ser prestado.",
                        "Edición Limitada", JOptionPane.INFORMATION_MESSAGE);
                }


                info("Libro actualizado. Auditado por: " + usuario);
            } else {
                if (gestorLibros.buscarLibroPorIsbn(isbn) != null) {
                    JOptionPane.showMessageDialog(this, "El ISBN ya existe.");
                    return;
                }
                Libro nuevo = new Libro(titulo, autor, isbn, editorial, anio, idioma, genero,
                                        edicion, categoria, cantidad, disponible, "ACTIVO");
                gestorLibros.registrarLibro(nuevo);

                // === RF-LIB-017 : Advertir si es edición limitada ===
                if (nuevo.esEdicionLimitada()) {
                    JOptionPane.showMessageDialog(this,
                        "Este libro tiene edición limitada. Será marcado como 'Solo consulta en sala' y no podrá ser prestado.",
                        "Edición Limitada", JOptionPane.INFORMATION_MESSAGE);
                }
                // === FIN RF-LIB-017 ===

                info("Libro registrado correctamente.");
            }

            persistirTodo();
            listaFiltrada = gestorLibros.obtenerLibrosActivos();
            cargarTabla();
            limpiarFormulario();

        } catch (Exception ex) {
            error("Error: " + ex.getMessage());
        }
    }

    private void cargarParaEditar() {
        Libro libro = libroSeleccionado();
        if (libro == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro para editar.");
            return;
        }
        currentEditId = libro.getId();
        txtTitulo.setText(libro.getTitulo());
        txtAutor.setText(libro.getAutor());
        txtIsbn.setText(libro.getIsbn());
        txtEditorial.setText(libro.getEditorial());
        txtAnio.setText(String.valueOf(libro.getAnioPublicacion()));
        txtIdioma.setText(libro.getIdioma());
        txtGenero.setText(libro.getGenero());
        txtEdicion.setText(libro.getEdicion());
        cmbCategoria.setSelectedItem(libro.getCategoria());
        txtCantidadEjemplares.setText(String.valueOf(libro.getCantidadEjemplares()));
        chkDisponible.setSelected(libro.isDisponible());

        isbnOriginal = libro.getIsbn();
        editMode = true;
        btnGuardar.setText("Guardar Cambios");

        // === RF-LIB-015 : Actualizar indicador al cargar para editar ===
        validarIsbnEnTiempoReal();
        // === FIN RF-LIB-015 ===
    }

    // ============ Eliminaciones ============

    private void eliminarFisico() {
        Libro libro = libroSeleccionado();
        if (libro == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro.");
            return;
        }

        String confirm = JOptionPane.showInputDialog(this,
            "Para eliminar permanentemente \"" + libro.getTitulo() + "\", escriba ELIMINAR:");
        if (!"ELIMINAR".equals(confirm)) {
            info("Eliminación cancelada.");
            return;
        }

        String rol = (String) cmbRolUsuario.getSelectedItem();
        if (!"Administrador".equals(rol)) {
            advertencia("Solo el Administrador puede eliminar físicamente.", "Permiso denegado");
            return;
        }

        try {
            gestorLibros.eliminarFisico(libro.getIsbn(), obtenerUsuarioActual());
            persistirTodo();
            listaFiltrada = gestorLibros.obtenerLibrosActivos();
            cargarTabla();
            limpiarFormulario();
            info("Libro eliminado permanentemente.");
        } catch (IllegalArgumentException ex) {
            advertencia(ex.getMessage(), "No se puede eliminar");
        } catch (Exception ex) {
            error("Error: " + ex.getMessage());
        }
    }

    private void darDeBaja() {
        Libro libro = libroSeleccionado();
        if (libro == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro.");
            return;
        }
        String motivo = JOptionPane.showInputDialog(this, "Ingrese el motivo de baja:");
        if (motivo == null || motivo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar un motivo.");
            return;
        }
        gestorLibros.eliminarLogico(libro.getIsbn(), motivo, obtenerUsuarioActual());
        persistirTodo();
        listaFiltrada = gestorLibros.obtenerLibrosActivos();
        cargarTabla();
        info("Libro dado de baja correctamente.");
    }

    // ============ Herramientas avanzadas ============

    private void exportarXML() {
        try {
            String nombre = JOptionPane.showInputDialog(this, "Nombre del archivo XML:", "libros.xml");
            if (nombre == null) return;
            gestorLibros.exportarXML(defaultIfBlank(nombre, "libros.xml"));
            info("Catálogo exportado a XML exitosamente.");
        } catch (IOException ex) {
            error("Error al exportar XML: " + ex.getMessage());
        }
    }

    private void generarReporte() {
        ReporteInventario reporte = gestorLibros.generarReporteInventario();
        JTabbedPane tabs = new JTabbedPane();

        JTextArea txtReporte = new JTextArea(reporte.generarTexto());
        txtReporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtReporte.setEditable(false);
        tabs.addTab("Vista Texto", new JScrollPane(txtReporte));

        tabs.addTab("Por Categoría", new JScrollPane(crearTablaMapa(
            reporte.getLibrosPorCategoria(), "Categoría", "Cantidad")));
        tabs.addTab("Por Estado", new JScrollPane(crearTablaMapa(
            reporte.getLibrosPorEstado(), "Estado", "Cantidad")));

        JPanel panelBotones = new JPanel(new FlowLayout());

        JButton btnExportarCSV = new JButton("Exportar a CSV");
        btnExportarCSV.addActionListener(ev -> exportarReporteCSV(reporte));
        panelBotones.add(btnExportarCSV);

        // === RF-LIB-018 : Botones Excel y PDF ===
        JButton btnExportarExcel = new JButton("Exportar Excel");
        btnExportarExcel.setBackground(new Color(0, 128, 0));
        btnExportarExcel.setForeground(Color.WHITE);
        btnExportarExcel.addActionListener(ev -> exportarReporteExcel(reporte));
        panelBotones.add(btnExportarExcel);

        JButton btnExportarPDF = new JButton("Exportar PDF");
        btnExportarPDF.setBackground(new Color(180, 0, 0));
        btnExportarPDF.setForeground(Color.WHITE);
        btnExportarPDF.addActionListener(ev -> exportarReportePDF(reporte));
        panelBotones.add(btnExportarPDF);
        // === FIN RF-LIB-018 ===

        JPanel panelCompleto = new JPanel(new BorderLayout());
        panelCompleto.add(tabs, BorderLayout.CENTER);
        panelCompleto.add(panelBotones, BorderLayout.SOUTH);
        panelCompleto.setPreferredSize(new Dimension(650, 520));

        JOptionPane.showMessageDialog(this, panelCompleto, "Reporte de Inventario", JOptionPane.PLAIN_MESSAGE);
    }

    private JTable crearTablaMapa(Map<String, Integer> mapa, String col1, String col2) {
        DefaultTableModel m = new DefaultTableModel(new String[]{col1, col2}, 0);
        mapa.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(e -> m.addRow(new Object[]{e.getKey(), e.getValue()}));
        return new JTable(m);
    }

    private void exportarReporteCSV(ReporteInventario reporte) {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter fw = new FileWriter(fc.getSelectedFile())) {
            fw.write(reporte.generarCSV());
            info("Reporte exportado a CSV.");
        } catch (IOException ex) {
            error("Error: " + ex.getMessage());
        }
    }

    // === RF-LIB-018 : Exportar Reporte a Excel ===
    private void exportarReporteExcel(ReporteInventario reporte) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("reporte_inventario.xlsx"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            reporte.generarExcel(fc.getSelectedFile().getAbsolutePath());
            info("Reporte exportado a Excel exitosamente.");
        } catch (NoClassDefFoundError ex) {
            error("Error: No se encontró Apache POI en el classpath.\n" +
                  "Descargue poi-ooxml-5.2.5.jar y sus dependencias, agréguelas al proyecto y recompile.");
        } catch (Exception ex) {
            error("Error al exportar Excel: " + ex.getMessage());
        }
    }

    // === RF-LIB-018 : Exportar Reporte a PDF ===
    private void exportarReportePDF(ReporteInventario reporte) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("reporte_inventario.pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            reporte.generarPDF(fc.getSelectedFile().getAbsolutePath());
            info("Reporte exportado a PDF exitosamente.");
        } catch (NoClassDefFoundError ex) {
            error("Error: No se encontró OpenPDF en el classpath.\n" +
                  "Descargue openpdf-1.3.39.jar, agréguelo al proyecto y recompile.");
        } catch (Exception ex) {
            error("Error al exportar PDF: " + ex.getMessage());
        }
    }
    // === FIN RF-LIB-018 ===

    private void verAuditoria() {
        List<LogAuditoria> logs = gestorLibros.obtenerAuditoria();
        String[] cols = {"Fecha", "Usuario", "Acción", "ISBN", "Título", "Detalles"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        logs.forEach(l -> m.addRow(new Object[]{
            formatFecha(l.getFecha()), l.getUsuario(), l.getAccion(),
            l.getIsbn(), l.getTitulo(), l.getDetalles()
        }));

        JTable tabla = new JTable(m);
        tabla.setAutoCreateRowSorter(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Total de registros: " + logs.size()), BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(800, 400));

        JOptionPane.showMessageDialog(this, panel, "Log de Auditoría Completo", JOptionPane.PLAIN_MESSAGE);
    }

    // ============ Persistencia ============

    private void guardarListaTxt() {
        try { gestorLibros.guardarLibros("libros.txt"); }
        catch (IOException ex) { error("Error al guardar: " + ex.getMessage()); }
    }

    private void cargarListaTxt() {
        try {
            gestorLibros.cargarDatosLibros("libros.txt");
            listaFiltrada = gestorLibros.obtenerLibrosActivos();
            columnaOrden = -1;
            irAPagina(0);
            info("Libros cargados correctamente.");
        } catch (IOException ex) { error("Error al cargar: " + ex.getMessage()); }
    }

    private void persistirTodo() {
        guardarListaTxt();
        try { gestorLibros.guardarAuditoria(); }
        catch (IOException ex) { System.err.println("Advertencia: No se pudo guardar auditoría: " + ex.getMessage()); }
    }

    // ============ Validaciones ============

    private boolean validarCamposObligatorios() {
        StringBuilder errores = new StringBuilder();
        StringBuilder advertencias = new StringBuilder();

        if (txtTitulo.getText().trim().isEmpty()) errores.append("- Título (OBLIGATORIO)\n");
        if (txtIsbn.getText().trim().isEmpty()) errores.append("- ISBN (OBLIGATORIO)\n");
        if (txtAutor.getText().trim().isEmpty()) advertencias.append("- Autor (recomendado)\n");

        if (!txtIsbn.getText().trim().isEmpty() && !Libro.validarISBN(txtIsbn.getText().trim())) {
            error("ISBN inválido. Debe ser ISBN-10 o ISBN-13 correcto.");
            return false;
        }

        int anioActual = LocalDateTime.now().getYear();
        validarRangoAnio(advertencias, anioActual);
        validarEntero(advertencias, txtCantidadEjemplares.getText().trim(), "Cantidad de ejemplares");

        if (errores.length() > 0) {
            error("Campos OBLIGATORIOS faltantes:\n" + errores);
            return false;
        }
        if (advertencias.length() > 0) {
            int r = JOptionPane.showConfirmDialog(this,
                "Campos recomendados vacíos o con valores atípicos:\n" + advertencias +
                "\n¿Desea continuar de todos modos?", "Advertencia", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            return r == JOptionPane.YES_OPTION;
        }
        return true;
    }

    private void validarRangoAnio(StringBuilder sb, int anioActual) {
        if (txtAnio.getText().trim().isEmpty()) return;
        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (anio < 1450 || anio > anioActual + 1) {
                sb.append("- Año fuera de rango lógico (1450-").append(anioActual + 1).append(")\n");
            }
        } catch (NumberFormatException e) {
            sb.append("- Año no numérico\n");
        }
    }

    private void validarEntero(StringBuilder sb, String valor, String campo) {
        if (valor.isEmpty()) return;
        try { Integer.parseInt(valor); }
        catch (NumberFormatException e) { sb.append("- ").append(campo).append(" no numérica\n"); }
    }

    // ============ Utilidades de UI ============

    private JLabel label(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Color.WHITE);
        return l;
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, JComponent... comps) {
        for (int i = 0; i < comps.length; i++) {
            gbc.gridx = i;
            gbc.gridy = fila;
            panel.add(comps[i], gbc);
        }
    }

    private Libro libroSeleccionado() {
        int fila = tablaLibros.getSelectedRow();
        if (fila == -1) return null;
        String isbn = (String) modeloTabla.getValueAt(fila, 3);
        return gestorLibros.buscarLibroPorIsbn(isbn);
    }

    private String obtenerUsuarioActual() {
        String usuario = txtUsuario.getText().trim();
        return usuario.isEmpty() ? (String) cmbRolUsuario.getSelectedItem() : usuario;
    }

    private void limpiarFormulario() {
        txtTitulo.setText("");
        txtAutor.setText("");
        txtIsbn.setText("");
        txtEditorial.setText("");
        txtAnio.setText("");
        txtIdioma.setText("");
        txtGenero.setText("");
        txtEdicion.setText("");
        txtCantidadEjemplares.setText("");
        cmbCategoria.setSelectedIndex(0);
        chkDisponible.setSelected(true);
        editMode = false;
        isbnOriginal = null;
        currentEditId = -1;
        btnGuardar.setText("Agregar Libro");

        // === RF-LIB-015 : Limpiar indicador ISBN ===
        lblIsbnStatus.setText(" ");
        // === FIN RF-LIB-015 ===
    }

    private void cargarAuditoriaInicial() {
        try { gestorLibros.cargarAuditoria(); }
        catch (IOException e) { System.out.println("No hay archivo de auditoría previo."); }
    }

    // ============ Helpers de mensajes ============

    private void info(String msg) { JOptionPane.showMessageDialog(this, msg); }
    private void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void advertencia(String msg, String titulo) { JOptionPane.showMessageDialog(this, msg, titulo, JOptionPane.WARNING_MESSAGE); }

    // ============ Helpers de parseo ============

    private Integer parsearEnteroOpcional(String texto) {
        if (texto.isEmpty()) return null;
        try { return Integer.parseInt(texto); }
        catch (NumberFormatException e) { return null; }
    }

    private int parsearEntero(String texto, int defecto) {
        if (texto.isEmpty()) return defecto;
        try { return Integer.parseInt(texto); }
        catch (NumberFormatException e) { return defecto; }
    }

    private String formatFecha(LocalDateTime fecha) {
        return fecha != null ? fecha.toString() : "N/A";
    }

    private String nvl(String valor, String defecto) {
        return valor != null ? valor : defecto;
    }

    private String defaultIfBlank(String valor, String defecto) {
        return (valor == null || valor.trim().isEmpty()) ? defecto : valor.trim();
    }
}