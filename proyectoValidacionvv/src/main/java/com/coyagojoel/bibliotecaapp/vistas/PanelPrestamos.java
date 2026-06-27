// Archivo: PanelPrestamos.java
package com.coyagojoel.bibliotecaapp.vistas;


import com.coyagojoel.bibliotecaapp.controladores.GestorPrestamos;
import com.coyagojoel.bibliotecaapp.controladores.GestorLibros;
import com.coyagojoel.bibliotecaapp.controladores.GestorLectores;

import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
import com.coyagojoel.bibliotecaapp.modelos.Prestamo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class PanelPrestamos extends JPanel {

    private final GestorPrestamos gestorPrestamos;
    private final GestorLectores gestorLectores;
    private final GestorLibros gestorLibros;

    private JTextField txtIdLector;
    private JTextField txtIdLibro;
    private JTextField txtFechaPrestamo;
    private JTextField txtFechaDevolucion;

    private JComboBox<String> cmbEstadoPrestamo;

    private JTable tablaPrestamos;
    private DefaultTableModel modeloTabla;

    private final SimpleDateFormat formato =
            new SimpleDateFormat("dd/MM/yyyy");

    public PanelPrestamos(
            GestorPrestamos gestorPrestamos,
            GestorLectores gestorLectores,
            GestorLibros gestorLibros
    ) {

        this.gestorPrestamos = gestorPrestamos;
        this.gestorLectores = gestorLectores;
        this.gestorLibros = gestorLibros;

        setLayout(new BorderLayout(10,10));
        setBackground(Color.DARK_GRAY);

        // =====================================================
        // FORMULARIO
        // =====================================================

        JPanel panelFormulario =
                new JPanel(new GridBagLayout());

        panelFormulario.setBackground(Color.DARK_GRAY);

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblIdLector =
                crearLabel("ID Lector:");

        JLabel lblIdLibro =
                crearLabel("ID Libro:");

        JLabel lblFechaPrestamo =
                crearLabel("Fecha préstamo:");

        JLabel lblFechaDevolucion =
                crearLabel("Fecha devolución:");

        JLabel lblEstado =
                crearLabel("Estado:");

        txtIdLector = new JTextField(15);
        txtIdLibro = new JTextField(15);
        txtFechaPrestamo = new JTextField(15);
        txtFechaDevolucion = new JTextField(15);

        cmbEstadoPrestamo =
                new JComboBox<>(new String[]{
                        "Pendiente",
                        "Vigente",
                        "Finalizado"
                });

        // =====================================================
        // COMPONENTES
        // =====================================================

        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(lblIdLector, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtIdLector, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panelFormulario.add(lblIdLibro, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtIdLibro, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panelFormulario.add(lblFechaPrestamo, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtFechaPrestamo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panelFormulario.add(lblFechaDevolucion, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtFechaDevolucion, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panelFormulario.add(lblEstado, gbc);

        gbc.gridx = 1;
        panelFormulario.add(cmbEstadoPrestamo, gbc);

        // =====================================================
        // TABLA
        // =====================================================

        String[] columnas = {
                "ID",
                "Libro",
                "Lector",
                "Estado",
                "Fecha préstamo",
                "Fecha devolución"
        };

        modeloTabla =
                new DefaultTableModel(columnas,0){

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ){
                        return false;
                    }
                };

        tablaPrestamos =
                new JTable(modeloTabla);

        tablaPrestamos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollTabla =
                new JScrollPane(tablaPrestamos);

        scrollTabla.setBorder(
                BorderFactory.createTitledBorder(
                        "Lista de préstamos"
                )
        );

        // =====================================================
        // CENTRO
        // =====================================================

        JPanel panelCentro =
                new JPanel(new BorderLayout());

        panelCentro.setBackground(Color.DARK_GRAY);

        panelCentro.add(
                panelFormulario,
                BorderLayout.NORTH
        );

        panelCentro.add(
                scrollTabla,
                BorderLayout.CENTER
        );

        // =====================================================
        // BOTONES
        // =====================================================

        JPanel panelBotones =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                10
                        )
                );

        panelBotones.setBackground(Color.DARK_GRAY);

        JButton btnRegistrar =
                new JButton("Registrar");

        JButton btnEliminar =
                new JButton("Eliminar");

        JButton btnGuardarTXT =
                new JButton("Guardar TXT");

        JButton btnCargarTXT =
                new JButton("Cargar TXT");

        JButton btnGuardarXML =
                new JButton("Guardar XML");

        JButton btnConsultarLector =
                new JButton("Consultar lector");

        JButton btnConsultarTodos =
                new JButton("Consultar todos");

        JButton btnRetraso =
                new JButton("Calcular retraso");

        JButton btnDevolucion =
                new JButton("Registrar devolución");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnGuardarTXT);
        panelBotones.add(btnCargarTXT);
        panelBotones.add(btnGuardarXML);
        panelBotones.add(btnConsultarLector);
        panelBotones.add(btnConsultarTodos);
        panelBotones.add(btnRetraso);
        panelBotones.add(btnDevolucion);

        // =====================================================
        // AGREGAR
        // =====================================================

        add(panelCentro, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        // =====================================================
        // EVENTOS
        // =====================================================

        btnRegistrar.addActionListener(
                e -> registrarPrestamo()
        );

        btnEliminar.addActionListener(
                e -> eliminarPrestamo()
        );

        btnGuardarTXT.addActionListener(
                e -> guardarPrestamosTxt()
        );

        btnCargarTXT.addActionListener(
                e -> cargarPrestamosTxt()
        );

        btnGuardarXML.addActionListener(
                e -> guardarPrestamosXML()
        );

        btnConsultarLector.addActionListener(
                e -> consultarPrestamosLector()
        );

        btnConsultarTodos.addActionListener(
            e -> JOptionPane.showMessageDialog(
                    this,
                    gestorPrestamos.consultarTodosLosPrestamosExistentes()
            )
        );

        btnRetraso.addActionListener(
                e -> calcularRetraso()
        );

        btnDevolucion.addActionListener(
                e -> registrarDevolucion()
        );

        cargarDatosTabla();
    }

    // =====================================================
    // REGISTRAR
    // =====================================================

private void registrarPrestamo() {

    try {

        int idLector =
                Integer.parseInt(
                        txtIdLector.getText().trim()
                );

        int idLibro =
                Integer.parseInt(
                        txtIdLibro.getText().trim()
                );

        java.util.Date fechaPrestamo =
                formato.parse(
                        txtFechaPrestamo
                                .getText()
                                .trim()
                );

        java.util.Date fechaDevolucion =
                null;

        if(!txtFechaDevolucion
                .getText()
                .trim()
                .isEmpty()){

            fechaDevolucion =
                    formato.parse(
                            txtFechaDevolucion
                                    .getText()
                                    .trim()
                    );

            if(fechaDevolucion.before(
                    fechaPrestamo
            )){

                JOptionPane.showMessageDialog(
                        this,
                        "La fecha devolución no puede ser menor."
                );

                return;
            }
        }

        // =====================================================
        // BUSCAR LECTOR
        // =====================================================

        Lectores lector =
                gestorLectores
                        .consultarLector(
                                idLector
                        );

        if(lector == null){

            JOptionPane.showMessageDialog(
                    this,
                    "Lector no encontrado"
            );

            return;
        }

        // =====================================================
        // BUSCAR LIBRO
        // =====================================================

        Libro libro = null;

for (Libro l : gestorLibros.obtenerLibros()) {

    if (l.getId() == idLibro) {

        libro = l;
        break;
    }
}

        if(libro == null){

            JOptionPane.showMessageDialog(
                    this,
                    "Libro no encontrado"
            );

            return;
        }

        // =====================================================
        // CREAR PRÉSTAMO
        // =====================================================

Prestamo prestamo =
        new Prestamo(
                fechaPrestamo,
                fechaDevolucion,
                cmbEstadoPrestamo
                        .getSelectedItem()
                        .toString(),
                Prestamo.generarID(),
                libro,
                lector
        );

        gestorPrestamos
                .registrarPrestamo(
                        lector,
                        prestamo
                );

        System.out.println(
                "TABLA RECARGANDO..."
        );

        System.out.println(
                "TOTAL PRESTAMOS: "
                + gestorPrestamos
                        .obtenerListaPrestamos()
                        .size()
        );

        cargarDatosTabla();

        gestorPrestamos
                .guardarPrestamosEnTxt(
                        "prestamos.txt"
                );

        cargarDatosTabla();

        limpiarCampos();

if(
    gestorPrestamos
            .obtenerListaPrestamos()
            .contains(prestamo)
){

    JOptionPane.showMessageDialog(
            this,
            "Préstamo registrado correctamente"
    );

}else{

    JOptionPane.showMessageDialog(
            this,
            "El préstamo NO se registró"
    );
}

    } catch (NumberFormatException e){

        JOptionPane.showMessageDialog(
                this,
                "Ingrese IDs válidos"
        );

    } catch (ParseException e){

        JOptionPane.showMessageDialog(
                this,
                "Formato correcto: dd/MM/yyyy"
        );

    } catch (Exception e){

        JOptionPane.showMessageDialog(
                this,
                "Error: " + e.getMessage()
        );
    }
}

    // =====================================================
    // ELIMINAR
    // =====================================================

    private void eliminarPrestamo(){

        int fila =
                tablaPrestamos.getSelectedRow();

        if(fila == -1){

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un préstamo"
            );

            return;
        }

        int id =
                (int) modeloTabla.getValueAt(
                        fila,
                        0
                );

        Prestamo prestamo = null;

        for(Prestamo p :
                gestorPrestamos
                        .obtenerListaPrestamos()){

            if(p.getId() == id){

                prestamo = p;
                break;
            }
        }

        if(prestamo != null){

            gestorPrestamos
                    .eliminarPrestamo(prestamo);

            try {

                gestorPrestamos
                        .guardarPrestamosEnTxt(
                                "prestamos.txt"
                        );

            } catch (IOException e){

                e.printStackTrace();
            }

            cargarDatosTabla();

            JOptionPane.showMessageDialog(
                    this,
                    "Préstamo eliminado"
            );
        }
    }

    // =====================================================
    // TABLA
    // =====================================================

    private void cargarDatosTabla(){

        modeloTabla.setRowCount(0);

        for(Prestamo p :
                gestorPrestamos
                        .obtenerListaPrestamos()){

            Object[] fila = {

                    p.getId(),

                    p.getLibro().getTitulo(),

                    p.getLectores().getNombre(),

                    p.getEstado(),

                    formato.format(
                            p.getFechaPrestamo()
                    ),

                    p.getFechaDevolucion() != null
                            ? formato.format(
                                    p.getFechaDevolucion()
                              )
                            : "Sin devolución"
            };

            modeloTabla.addRow(fila);
        }
    }

    // =====================================================
    // GUARDAR TXT
    // =====================================================

    private void guardarPrestamosTxt(){

        try {

            gestorPrestamos
                    .guardarPrestamosEnTxt(
                            "prestamos.txt"
                    );

            JOptionPane.showMessageDialog(
                    this,
                    "TXT guardado correctamente"
            );

        } catch (IOException e){

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage()
            );
        }
    }

    // =====================================================
    // CARGAR TXT
    // =====================================================

private void cargarPrestamosTxt(){

    try {

        gestorPrestamos.cargarPrestamosTxt(
                "prestamos.txt",
                gestorLectores,
                gestorLibros
        );

        cargarDatosTabla();

        JOptionPane.showMessageDialog(
                this,
                "TXT cargado correctamente"
        );

    } catch (Exception e){

        e.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Error al cargar TXT: "
                        + e.getMessage()
        );
    }
}

    // =====================================================
    // XML
    // =====================================================

    private void guardarPrestamosXML(){

        try {

            gestorPrestamos
                    .guardarPrestamosXML(
                            "prestamos.xml"
                    );

            JOptionPane.showMessageDialog(
                    this,
                    "XML guardado"
            );

        } catch (Exception e){

            JOptionPane.showMessageDialog(
                    this,
                    "Error XML"
            );
        }
    }

    // =====================================================
    // CONSULTAR
    // =====================================================

    private void consultarPrestamosLector(){

        try {

            int id =
                    Integer.parseInt(
                            txtIdLector
                                    .getText()
                                    .trim()
                    );

            Lectores lector =
                    gestorLectores
                            .consultarLector(id);

            if(lector != null){

                String datos =
                        gestorPrestamos.consultarPrestamosUsuario(lector);

                JOptionPane.showMessageDialog(
                        this,
                        datos
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Lector no encontrado"
                );
            }

        } catch (Exception e){

            JOptionPane.showMessageDialog(
                    this,
                    "ID inválido"
            );
        }
    }

    // =====================================================
    // RETRASO
    // =====================================================

private void calcularRetraso(){

    int fila = tablaPrestamos.getSelectedRow();

    if(fila == -1){

        JOptionPane.showMessageDialog(
                this,
                "Seleccione un préstamo"
        );

        return;
    }

    int id = (int) modeloTabla.getValueAt(fila, 0);

    for(Prestamo p :
            gestorPrestamos.obtenerListaPrestamos()){

        if(p.getId() == id){

            long dias =
                    p.calcularDiasDeRetraso();

            JOptionPane.showMessageDialog(
                    this,
                    "Días transcurridos: "
                    + dias,
                    "Retraso del préstamo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            break;
        }
    }
}

    // =====================================================
    // DEVOLUCIÓN
    // =====================================================

    private void registrarDevolucion(){

        int fila =
                tablaPrestamos.getSelectedRow();

        if(fila == -1){

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un préstamo"
            );

            return;
        }

        int id =
                (int) modeloTabla.getValueAt(
                        fila,
                        0
                );

        for(Prestamo p :
                gestorPrestamos
                        .obtenerListaPrestamos()){

            if(p.getId() == id){

                gestorPrestamos
                        .registrarDevolucion(p);

                cargarDatosTabla();

                JOptionPane.showMessageDialog(
                        this,
                        "Devolución registrada"
                );

                break;
            }
        }
    }

    // =====================================================
    // LIMPIAR
    // =====================================================

    private void limpiarCampos(){

        txtIdLector.setText("");
        txtIdLibro.setText("");
        txtFechaPrestamo.setText("");
        txtFechaDevolucion.setText("");

        cmbEstadoPrestamo.setSelectedIndex(0);
    }

    // =====================================================
    // LABEL
    // =====================================================

    private JLabel crearLabel(String texto){

        JLabel label =
                new JLabel(texto);

        label.setForeground(Color.WHITE);

        return label;
    }
}