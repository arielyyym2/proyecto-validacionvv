package com.coyagojoel.bibliotecaapp.entities;

//Testing de Coyago Zambrano Joel Alejandro

import com.coyagojoel.bibliotecaapp.controladores.GestorLibros;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
import com.coyagojoel.bibliotecaapp.modelos.LogAuditoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test UNITARIO para actualizarLibro() y eliminarLogico()
 * de GestorLibros. Incluye casos correctos e incorrectos.
 * 
 * CORRECCIONES APLICADAS:
 * 1. ISBN válidos según Libro.validarISBN() (checksum correcto)
 * 2. Verificación de auditoría usando último registro, no el primero
 */
public class GestorLibrosActualizarEliminarTest {

    private GestorLibros gestor;

    // ═══════════════════════════════════════════════════════════════
    //  ISBN VÁLIDOS (verificados con algoritmo ISBN-13)
    // ═══════════════════════════════════════════════════════════════
    // 978-0132350884 → Clean Code (Robert C. Martin)
    // 978-0451524935 → 1984 (George Orwell)
    // 978-0743273565 → The Great Gatsby (F. Scott Fitzgerald)
    // 978-0061120084 → To Kill a Mockingbird (Harper Lee)
    // ═══════════════════════════════════════════════════════════════

    @BeforeEach
    public void setUp() {
        gestor = new GestorLibros();
        GestorLibros.catalogoLibros.clear();
        System.out.println("[SETUP] Catálogo limpiado. Listo para pruebas.");
    }

    // ═══════════════════════════════════════════════════════════════
    //  ACTUALIZAR LIBRO — CASO CORRECTO
    // ═══════════════════════════════════════════════════════════════
    @Test
    public void testActualizarLibroCorrecto() {
        System.out.println("[TEST CORRECTO] === actualizarLibro() ===");

        // 1. Registrar libro original
        Libro original = new Libro(
            "Clean Code",
            "Robert C. Martin",
            "978-0132350884",  // ISBN-13 válido
            "Prentice Hall",
            2008,
            "Inglés",
            "Tecnología",
            "Primera",
            "Tecnología",
            10,
            true,
            "ACTIVO"
        );
        gestor.registrarLibro(original);
        System.out.println("[TEST CORRECTO] ✓ Libro original registrado: " + original.getTitulo());
        System.out.println("[TEST CORRECTO]   ISBN válido: " + original.getIsbn());

        // 2. Crear libro actualizado (mismo ISBN, datos nuevos)
        Libro actualizado = new Libro(
            "Clean Code: A Handbook of Agile Software Craftsmanship",
            "Robert C. Martin",
            "978-0132350884",  // Mismo ISBN
            "Prentice Hall Professional",
            2008,
            "Inglés",
            "Tecnología",
            "Primera edición revisada",
            "Tecnología",
            15,               // Cantidad actualizada
            true,
            "ACTIVO"
        );
        actualizado.setId(original.getId());

        // 3. Ejecutar actualización
        gestor.actualizarLibro("978-0132350884", actualizado, "bibliotecario_juan");

        // 4. Verificaciones del libro
        Libro recuperado = gestor.buscarLibroPorIsbn("978-0132350884");
        assertNotNull(recuperado, "El libro debería seguir existiendo");
        assertEquals("Clean Code: A Handbook of Agile Software Craftsmanship", recuperado.getTitulo(),
            "El título debería actualizarse");
        assertEquals(15, recuperado.getCantidadEjemplares(),
            "La cantidad debería actualizarse a 15");
        assertEquals("bibliotecario_juan", recuperado.getUsuarioModificacion(),
            "Debe registrar el usuario que modificó");
        assertNotNull(recuperado.getFechaUltimaModificacion(),
            "Debe registrar fecha de modificación");

        // 5. Verificar auditoría - CORRECCIÓN: Buscar el registro EDITAR, no asumir posición
        List<LogAuditoria> auditoria = gestor.obtenerAuditoria();
        assertFalse(auditoria.isEmpty(), "Debe haber registros de auditoría");
        
        // Filtrar por acción EDITAR
        List<LogAuditoria> ediciones = auditoria.stream()
            .filter(l -> "EDITAR".equals(l.getAccion()))
            .collect(Collectors.toList());
        
        assertFalse(ediciones.isEmpty(), "Debe existir al menos un registro EDITAR");
        
        // Verificar el último registro EDITAR
        LogAuditoria logEdicion = ediciones.get(ediciones.size() - 1);
        assertEquals("EDITAR", logEdicion.getAccion(),
            "La acción de auditoría debe ser EDITAR");
        assertEquals("978-0132350884", logEdicion.getIsbn(),
            "El ISBN en auditoría debe coincidir");

        // También verificar que existe el registro CREAR (del registro inicial)
        boolean existeCrear = auditoria.stream()
            .anyMatch(l -> "CREAR".equals(l.getAccion()));
        assertTrue(existeCrear, "También debe existir el registro CREAR inicial");

        System.out.println("[TEST CORRECTO] ✓ Libro actualizado correctamente:");
        System.out.println("[TEST CORRECTO]   Título nuevo: " + recuperado.getTitulo());
        System.out.println("[TEST CORRECTO]   Cantidad: " + recuperado.getCantidadEjemplares());
        System.out.println("[TEST CORRECTO]   Modificado por: " + recuperado.getUsuarioModificacion());
        System.out.println("[TEST CORRECTO]   Fecha modificación: " + recuperado.getFechaUltimaModificacion());
        System.out.println("[TEST CORRECTO]   Registros auditoría: " + auditoria.size() + " (CREAR + EDITAR)");
    }

    // ═══════════════════════════════════════════════════════════════
    //  ACTUALIZAR LIBRO — CASO INCORRECTO (ISBN nuevo ya existe en OTRO libro)
    // ═══════════════════════════════════════════════════════════════
    @Test
    public void testActualizarLibroIncorrectoIsbnDuplicado() {
        System.out.println("[TEST INCORRECTO] === actualizarLibro() con ISBN duplicado ===");

        // 1. Registrar dos libros distintos con ISBN VÁLIDOS
        Libro libroA = new Libro(
            "1984", 
            "George Orwell", 
            "978-0451524935",  // ISBN-13 válido
            "Signet Classic", 
            1949, 
            "Inglés", 
            "Ficción", 
            "Primera", 
            "Novela", 
            5, 
            true, 
            "ACTIVO"
        );
        
        Libro libroB = new Libro(
            "The Great Gatsby", 
            "F. Scott Fitzgerald", 
            "978-0743273565",  // ISBN-13 válido (distinto)
            "Scribner", 
            1925, 
            "Inglés", 
            "Ficción", 
            "Primera", 
            "Novela", 
            3, 
            true, 
            "ACTIVO"
        );

        gestor.registrarLibro(libroA);
        gestor.registrarLibro(libroB);
        System.out.println("[TEST INCORRECTO] ℹ Dos libros registrados:");
        System.out.println("[TEST INCORRECTO]   A: '1984' → ISBN " + libroA.getIsbn());
        System.out.println("[TEST INCORRECTO]   B: 'The Great Gatsby' → ISBN " + libroB.getIsbn());

        // 2. Intentar actualizar libro A con el ISBN de libro B
        Libro actualizado = new Libro(
            "1984 (Edición Especial)", 
            "George Orwell", 
            "978-0743273565",  // ISBN de libro B (duplicado)
            "Signet Classic", 
            1949, 
            "Inglés", 
            "Ficción", 
            "Especial", 
            "Novela", 
            5, 
            true, 
            "ACTIVO"
        );
        actualizado.setId(libroA.getId());

        // 3. Debe lanzar excepción
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            gestor.actualizarLibro("978-0451524935", actualizado, "admin");
        });

        assertEquals("El nuevo ISBN ya existe en otro libro.", ex.getMessage());

        System.out.println("[TEST INCORRECTO] ✗ Excepción capturada correctamente:");
        System.out.println("[TEST INCORRECTO]   " + ex.getMessage());
        System.out.println("[TEST INCORRECTO]   El ISBN " + libroB.getIsbn() + " ya pertenecía a '" + libroB.getTitulo() + "'.");
        
        // Verificar que los libros originales no fueron modificados
        Libro aRecuperado = gestor.buscarLibroPorIsbn("978-0451524935");
        Libro bRecuperado = gestor.buscarLibroPorIsbn("978-0743273565");
        assertEquals("1984", aRecuperado.getTitulo(), "Libro A no debe modificarse");
        assertEquals("The Great Gatsby", bRecuperado.getTitulo(), "Libro B no debe modificarse");
    }

    // ═══════════════════════════════════════════════════════════════
    //  ELIMINAR LÓGICO — CASO CORRECTO
    // ═══════════════════════════════════════════════════════════════
    @Test
    public void testEliminarLogicoCorrecto() {
        System.out.println("[TEST CORRECTO] === eliminarLogico() ===");

        // 1. Registrar libro con ISBN VÁLIDO
        Libro libro = new Libro(
            "To Kill a Mockingbird",
            "Harper Lee",
            "978-0061120084",  // ISBN-13 válido
            "J.B. Lippincott & Co.",
            1960,
            "Inglés",
            "Ficción",
            "Primera",
            "Novela",
            2,
            true,
            "ACTIVO"
        );
        gestor.registrarLibro(libro);
        System.out.println("[TEST CORRECTO] ✓ Libro registrado en estado ACTIVO");
        System.out.println("[TEST CORRECTO]   ISBN válido: " + libro.getIsbn());

        // 2. Dar de baja
        gestor.eliminarLogico("978-0061120084", "Desgaste físico severo", "admin_biblioteca");

        // 3. Verificaciones
        Libro recuperado = gestor.buscarLibroPorIsbn("978-0061120084");
        assertNotNull(recuperado, "El libro debe seguir existiendo (baja lógica, no física)");
        assertEquals("BAJA", recuperado.getEstado(),
            "El estado debe ser BAJA");
        assertFalse(recuperado.isDisponible(),
            "Debe quedar como no disponible");
        assertTrue(recuperado.getUsuarioModificacion().contains("admin_biblioteca"),
            "Debe registrar el usuario");
        assertTrue(recuperado.getUsuarioModificacion().contains("Desgaste físico severo"),
            "Debe incluir el motivo en usuarioModificacion");
        assertNotNull(recuperado.getFechaUltimaModificacion(),
            "Debe registrar fecha de modificación");

        // 4. Verificar auditoría - CORRECCIÓN: Buscar ELIMINAR_LOGICO
        List<LogAuditoria> auditoria = gestor.obtenerAuditoria();
        assertFalse(auditoria.isEmpty(), "Debe haber registro de auditoría");
        
        // Verificar que existe el registro ELIMINAR_LOGICO
        boolean existeEliminar = auditoria.stream()
            .anyMatch(l -> "ELIMINAR_LOGICO".equals(l.getAccion()));
        assertTrue(existeEliminar, "La acción debe ser ELIMINAR_LOGICO");

        System.out.println("[TEST CORRECTO] ✓ Baja lógica ejecutada correctamente:");
        System.out.println("[TEST CORRECTO]   Estado: " + recuperado.getEstado());
        System.out.println("[TEST CORRECTO]   Disponible: " + recuperado.isDisponible());
        System.out.println("[TEST CORRECTO]   Usuario/Motivo: " + recuperado.getUsuarioModificacion());
        System.out.println("[TEST CORRECTO]   Fecha: " + recuperado.getFechaUltimaModificacion());
    }

    // ═══════════════════════════════════════════════════════════════
    //  ELIMINAR LÓGICO — CASO INCORRECTO (ISBN inexistente)
    // ═══════════════════════════════════════════════════════════════
    @Test
    public void testEliminarLogicoIncorrectoInexistente() {
        System.out.println("[TEST INCORRECTO] === eliminarLogico() con ISBN inexistente ===");

        // Intentar dar de baja un ISBN que nunca existió
        String isbnFantasma = "978-0000000000";  // ISBN con checksum válido pero no registrado

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            gestor.eliminarLogico(isbnFantasma, "Motivo cualquiera", "admin");
        });

        assertEquals("Libro no encontrado.", ex.getMessage());

        System.out.println("[TEST INCORRECTO] ✗ Excepción capturada correctamente:");
        System.out.println("[TEST INCORRECTO]   ISBN '" + isbnFantasma + "' no existe en catálogo");
        System.out.println("[TEST INCORRECTO]   Mensaje: " + ex.getMessage());
    }
    
    // ═══════════════════════════════════════════════════════════════
    //  TEST ADICIONAL: Verificar que ISBN inválido lanza excepción
    // ═══════════════════════════════════════════════════════════════
    @Test
    public void testRegistrarLibroIsbnInvalido() {
        System.out.println("[TEST ADICIONAL] === registrarLibro() con ISBN inválido ===");

        // ISBN con formato incorrecto (no pasa validación checksum)
        Libro libroInvalido = new Libro(
            "Libro con ISBN Falso",
            "Autor Test",
            "1234567890123",  // ISBN-13 inválido (no cumple checksum)
            "Editorial",
            2020,
            "Español",
            "Test",
            "Primera",
            "Test",
            1,
            true,
            "ACTIVO"
        );

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            gestor.registrarLibro(libroInvalido);
        });

        assertEquals("ISBN con formato inválido.", ex.getMessage());
        
        System.out.println("[TEST ADICIONAL] ✗ Excepción capturada correctamente:");
        System.out.println("[TEST ADICIONAL]   ISBN '1234567890123' no cumple validación checksum");
    }
}