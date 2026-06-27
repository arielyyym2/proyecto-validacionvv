package com.coyagojoel.bibliotecaapp;
import javax.swing.*;
import java.awt.*;
import com.coyagojoel.bibliotecaapp.vistas.PanelLibros;
import com.coyagojoel.bibliotecaapp.vistas.PanelPrestamos;
import com.coyagojoel.bibliotecaapp.vistas.PanelLectores;
import com.coyagojoel.bibliotecaapp.vistas.PanelMultas;
import java.awt.CardLayout;
import com.coyagojoel.bibliotecaapp.controladores.GestorLibros;
import com.coyagojoel.bibliotecaapp.controladores.GestorPrestamos;
import com.coyagojoel.bibliotecaapp.controladores.GestorLectores;
import com.coyagojoel.bibliotecaapp.controladores.GestorMultas;
import com.coyagojoel.bibliotecaapp.controladores.GestorReservas;
import com.coyagojoel.bibliotecaapp.vistas.PanelReservas;
import java.awt.event.*;
import java.io.IOException;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.SwingUtilities;

public class BibliotecaApp extends JFrame {    
    //Holaa

    private final JPanel frmPrincipal;
    private final CardLayout cardLayout;
    
    private GestorLibros gestorLibros;
    private GestorLectores gestorLectores;
    private GestorPrestamos gestorPrestamos;
    private GestorMultas gestorMultas;
    private GestorReservas gestorReservas;
    
    public BibliotecaApp(){
        setTitle("Sistema de Gestión de Biblioteca.");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        // Instancias
        gestorLibros = new GestorLibros();
        gestorPrestamos = new GestorPrestamos();
        gestorLectores = new GestorLectores();
        gestorMultas = new GestorMultas();
        gestorReservas = new GestorReservas();
        
        // === Cargar lectores desde archivo al inicio ===
        try {
            gestorLectores.cargarDatosLectores("lectores.txt");
            System.out.println("Lectores cargados exitosamente.");
        } catch (IOException e) {
            System.out.println("No se encontró lectores.txt, se iniciará con lista vacía.");
        }
        // === Cargar reservas al iniciar 
        try {
            gestorReservas.cargarDatosReservas("reservas.txt");
            System.out.println("Reservas cargadas exitosamente.");
        } catch (IOException e) {
            System.out.println("No se encontró reservas.txt, se iniciará con lista vacía.");
        }
        
        cardLayout = new CardLayout();
        frmPrincipal = new JPanel(cardLayout);
        frmPrincipal.setBackground(Color.WHITE);
        
        frmPrincipal.add(new PanelLectores(gestorLectores), "Lectores");
        frmPrincipal.add(new PanelLibros(gestorLibros), "Libros"); 
        frmPrincipal.add(new PanelPrestamos(gestorPrestamos, gestorLectores, gestorLibros), "Préstamos");
        frmPrincipal.add(new PanelMultas(gestorLectores, gestorMultas), "Multas");
        frmPrincipal.add(new PanelReservas(gestorReservas, gestorLectores, gestorLibros), "Reservas");
        
        add(frmPrincipal, BorderLayout.CENTER);
        setJMenuBar(createMenuBar());
        add(createToolBar(), BorderLayout.NORTH);
        
        // Al cerrar la ventana, guardar lectores automáticamente
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int response = JOptionPane.showConfirmDialog(frmPrincipal, 
                        "¿Seguro que quieres salir de la aplicación? Se guardarán los datos.", 
                        "Confirmación de salida", JOptionPane.YES_NO_OPTION);
                if (response == JOptionPane.YES_OPTION) {
                    // Guardar lectores antes de salir
                    try {
                        gestorLectores.guardarLectores("lectores.txt");
                        System.out.println("Lectores guardados.");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frmPrincipal, "Error al guardar lectores: " + ex.getMessage());
                    }
                    dispose();
                }
                    try {
                        gestorReservas.guardarReservas("reservas.txt");
                        System.out.println("Reservas guardadas.");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frmPrincipal, "Error al guardar reservas: " + ex.getMessage());
                    }
            }
        });
    }
       
    // Menú (sin cambios)
    private JMenuBar createMenuBar(){
        JMenuBar menuBar = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo:");
        menuArchivo.setMnemonic(KeyEvent.VK_A);
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.setMnemonic(KeyEvent.VK_S);
        itemSalir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));
        itemSalir.addActionListener(e->System.exit(0));
        menuArchivo.add(itemSalir);
    
        JMenu menuGestion = new JMenu("Gestión");
        menuGestion.setMnemonic(KeyEvent.VK_G);
        JMenuItem itemAgregar = new JMenuItem("Agregar");
        itemAgregar.setMnemonic(KeyEvent.VK_A);
        itemAgregar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
        itemAgregar.addActionListener(e->JOptionPane.showMessageDialog(this, "Agregar"));
                  
        JMenuItem itemEditar = new JMenuItem("Editar");
        itemEditar.setMnemonic(KeyEvent.VK_E);
        itemEditar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.CTRL_MASK));
        itemEditar.addActionListener(e->JOptionPane.showMessageDialog(this, "Editar"));
                  
        JMenuItem itemEliminar = new JMenuItem("Eliminar");
        itemEliminar.setMnemonic(KeyEvent.VK_L);
        itemEliminar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.CTRL_MASK));
        itemEliminar.addActionListener(e->JOptionPane.showMessageDialog(this, "Eliminar"));
                  
        menuGestion.add(itemAgregar);
        menuGestion.add(itemEditar);
        menuGestion.add(itemEliminar);
        
        menuBar.add(menuArchivo);
        menuBar.add(menuGestion);
        return menuBar;      
    }
    
    private JToolBar createToolBar(){
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        
        JButton botonLectores = new JButton("Lectores");
        botonLectores.addActionListener(e-> cardLayout.show(frmPrincipal, "Lectores"));
        toolBar.add(botonLectores);
         
        JButton botonLibros = new JButton("Libros");
        botonLibros.addActionListener(e-> cardLayout.show(frmPrincipal, "Libros"));
        toolBar.add(botonLibros);
        
        JButton botonPrestamos = new JButton("Préstamos");
        botonPrestamos.addActionListener(e-> cardLayout.show(frmPrincipal, "Préstamos"));
        toolBar.add(botonPrestamos);
        
        JButton btnMultas = new JButton("Multas");
        btnMultas.addActionListener(e-> cardLayout.show(frmPrincipal, "Multas"));
        toolBar.add(btnMultas);
        
        JButton botonReservas = new JButton("Reservas");
        botonReservas.addActionListener(e -> cardLayout.show(frmPrincipal, "Reservas"));
        toolBar.add(botonReservas);
        
        return toolBar;
    }

    public static void main(String[] args) throws UnsupportedLookAndFeelException {
        UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
        SwingUtilities.invokeLater(() -> {
            BibliotecaApp app = new BibliotecaApp();
            app.setVisible(true);
        }); 
    }
}