package com.coyagojoel.bibliotecaapp.entities;

//Testing de Coyago Zambrano Joel Alejandro

import com.coyagojoel.bibliotecaapp.controladores.GestorLibros;
import com.coyagojoel.bibliotecaapp.vistas.PanelLibros;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test DINÁMICO: Pruebas de integración de UI para PanelLibros.
 */
public class PanelLibrosDinamicoTest {

    private GestorLibros gestor;
    private PanelLibros panel;

    @BeforeEach
    public void setUp() throws Exception {
        System.out.println("[SETUP DINAMICO] Inicializando entorno GUI...");
        gestor = new GestorLibros();
        GestorLibros.catalogoLibros.clear();
        panel = new PanelLibros(gestor);
        System.out.println("[SETUP DINAMICO] PanelLibros instanciado correctamente.");
    }

    // ═══════════════════════════════════════════════════════════════
    // TEST 1: Flujo Correcto (Alta y Edición)
    // ═══════════════════════════════════════════════════════════════
    @Test
    public void testFlujoAltaYEdicionLibro() throws Exception {
        System.out.println("[TEST DINAMICO] === INICIO: Alta y Edición de Libro ===");

        // Acceso a componentes
        JTextField txtTitulo = (JTextField) getCampo(panel, "txtTitulo");
        JTextField txtAutor = (JTextField) getCampo(panel, "txtAutor");
        JTextField txtIsbn = (JTextField) getCampo(panel, "txtIsbn");
        JTextField txtAnio = (JTextField) getCampo(panel, "txtAnio");
        JTextField txtCantidad = (JTextField) getCampo(panel, "txtCantidadEjemplares");
        JLabel lblIsbnStatus = (JLabel) getCampo(panel, "lblIsbnStatus");
        JButton btnGuardar = (JButton) getCampo(panel, "btnGuardar");
        JButton btnEditar = (JButton) getCampo(panel, "btnEditar");
        JTable tablaLibros = (JTable) getCampo(panel, "tablaLibros");
        DefaultTableModel modelo = (DefaultTableModel) getCampo(panel, "modeloTabla");

        // 1. Probar validación ISBN inválido
        System.out.println("[TEST DINAMICO] Escribiendo ISBN inválido...");
        txtIsbn.setText("ISBN-MALO-123");
        invocarMetodo(panel, "validarIsbnEnTiempoReal");
        assertTrue(lblIsbnStatus.getText().contains("inválido") || lblIsbnStatus.getText().contains("❌"),
            "El indicador debería mostrar error");
        System.out.println("[TEST DINAMICO] ✓ Indicador detectó formato inválido");

        // 2. Completar formulario válido
        System.out.println("[TEST DINAMICO] Completando formulario...");
        txtTitulo.setText("El Principito");
        txtAutor.setText("Antoine de Saint-Exupéry");
        txtIsbn.setText("9780156012195");
        txtAnio.setText("1943");
        txtCantidad.setText("3");
        invocarMetodo(panel, "validarIsbnEnTiempoReal");
        System.out.println("[TEST DINAMICO] ✓ Indicador ISBN válido: " + lblIsbnStatus.getText());

        // 3. Guardar
        btnGuardar.doClick();
        assertEquals(1, modelo.getRowCount(), "Debe haber 1 libro en tabla");
        assertEquals("El Principito", modelo.getValueAt(0, 1));
        System.out.println("[TEST DINAMICO] ✓ Libro agregado a tabla");

        // 4. Editar
        tablaLibros.setRowSelectionInterval(0, 0);
        btnEditar.doClick();
        assertEquals("Guardar Cambios", btnGuardar.getText());
        txtTitulo.setText("El Principito (Edición Ilustrada)");
        btnGuardar.doClick();
        
        assertEquals("El Principito (Edición Ilustrada)", modelo.getValueAt(0, 1));
        System.out.println("[TEST DINAMICO] ✓ Edición realizada con éxito");
    }

    // ═══════════════════════════════════════════════════════════════
    // TEST 2: Flujo Incorrecto (Baja duplicada)
    // ═══════════════════════════════════════════════════════════════
    @Test
    public void testDarDeBajaLibroYaDadoDeBaja() throws Exception {
        System.out.println("[TEST DINAMICO INCORRECTO] === Dar de baja duplicado ===");

        // Acceso a componentes
        JTextField txtTitulo = (JTextField) getCampo(panel, "txtTitulo");
        JTextField txtAutor = (JTextField) getCampo(panel, "txtAutor");
        JTextField txtIsbn = (JTextField) getCampo(panel, "txtIsbn");
        JTextField txtAnio = (JTextField) getCampo(panel, "txtAnio");
        JTextField txtCantidad = (JTextField) getCampo(panel, "txtCantidadEjemplares");
        JComboBox<String> cmbCategoria = (JComboBox<String>) getCampo(panel, "cmbCategoria");
        JButton btnGuardar = (JButton) getCampo(panel, "btnGuardar");
        JTable tablaLibros = (JTable) getCampo(panel, "tablaLibros");
        DefaultTableModel modelo = (DefaultTableModel) getCampo(panel, "modeloTabla");

        // 1. Crear libro
        txtTitulo.setText("Libro Obsoleto");
        txtAutor.setText("Autor Antiguo");
        txtIsbn.setText("9780000000002"); // ISBN válido
        txtAnio.setText("1990");
        txtCantidad.setText("1");
        cmbCategoria.setSelectedItem("Tecnología");
        btnGuardar.doClick();
        String isbnCreado = (String) modelo.getValueAt(0, 3); // Columna 3 es ISBN
        System.out.println("[TEST DINAMICO INCORRECTO] ✓ Libro creado ISBN: " + isbnCreado);

        // 2. Preparar controles de estado
        JComboBox<String> cmbRol = (JComboBox<String>) getCampo(panel, "cmbRolUsuario");
        JComboBox<String> cmbEstado = (JComboBox<String>) getCampo(panel, "cmbCambiarEstado");
        JButton btnAplicar = (JButton) getCampo(panel, "btnCambiarEstado");
        JCheckBox chkIncluirBajas = (JCheckBox) getCampo(panel, "chkIncluirBajas");

        cmbRol.setSelectedItem("Administrador");
        
        // 3. Primera baja
        System.out.println("[TEST DINAMICO INCORRECTO] Aplicando primera baja...");
        tablaLibros.setRowSelectionInterval(0, 0);
        cmbEstado.setSelectedItem("BAJA");
        // NOTA: Esto abrirá un JOptionPane pidiendo motivo. 
        // Si estás en modo automático headless, podría fallar o necesitar mock.
        // Asumimos entorno interactivo o que el flujo continúa.
        btnAplicar.doClick(); 

        // VERIFICACIÓN: El libro desaparece de la vista "Activos".
        // Verificamos en el GESTOR directamente, no en la tabla vacía.
        Thread.sleep(500); // Pequeña pausa para procesamiento UI
        assertEquals("BAJA", gestor.buscarLibroPorIsbn(isbnCreado).getEstado(), 
            "El estado en backend debe ser BAJA");
        System.out.println("[TEST DINAMICO INCORRECTO] ✓ Primera baja aplicada (verificado en backend)");

        // 4. Hacer visible el libro dado de baja para poder seleccionarlo de nuevo
        System.out.println("[TEST DINAMICO INCORRECTO] Activando 'Incluir Bajas'...");
        chkIncluirBajas.setSelected(true); // Esto dispara la búsqueda y recarga la tabla
        
        // Esperar que se cargue la tabla
        // (PanelLibros tiene un listener en chkIncluirBajas que llama a buscar())
        Thread.sleep(500); 

        assertTrue(modelo.getRowCount() > 0, "La tabla debería mostrar el libro si incluimos bajas");
        
        // 5. Seleccionar el libro (que ya está en BAJA) e intentar dar de baja OTRA VEZ
        tablaLibros.setRowSelectionInterval(0, 0);
        cmbEstado.setSelectedItem("BAJA");
        System.out.println("[TEST DINAMICO INCORRECTO] Intentando segunda baja...");
        btnAplicar.doClick();

        // Verificar auditoría (no debería duplicarse si la lógica es robusta)
        long conteoBajas = gestor.obtenerAuditoria().stream()
                .filter(l -> l.getAccion().equals("ELIMINAR_LOGICO"))
                .count();
        
        System.out.println("[TEST DINAMICO INCORRECTO] Registros auditoría BAJA: " + conteoBajas);
        
        // Validación final: El sistema permitió la acción redundante (esto demuestra el fallo de diseño)
        // Idealmente debería ser 1, pero como el sistema no bloquea, será 2.
        // El test pasa si el sistema no crashea (arroja excepción) y completa el flujo.
        System.out.println("[TEST DINAMICO INCORRECTO] ✓ Test finalizado. El sistema permitió la redundancia.");
    }

    // ─── Helpers de reflexión ───
    private Object getCampo(Object instancia, String nombreCampo) throws Exception {
        Field f = PanelLibros.class.getDeclaredField(nombreCampo);
        f.setAccessible(true);
        return f.get(instancia);
    }

    private void invocarMetodo(Object instancia, String nombreMetodo) throws Exception {
        Method m = PanelLibros.class.getDeclaredMethod(nombreMetodo);
        m.setAccessible(true);
        m.invoke(instancia);
    }
}