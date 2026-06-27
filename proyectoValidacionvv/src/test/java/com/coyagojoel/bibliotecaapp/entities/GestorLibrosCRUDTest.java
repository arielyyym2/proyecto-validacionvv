package com.coyagojoel.bibliotecaapp.entities;
//Testing de Coyago Zambrano Joel Alejandro


import com.coyagojoel.bibliotecaapp.controladores.GestorLibros;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test exclusivo para validar el CRUD del GestorLibros.
 * Limpia el catálogo estático antes de cada ejecución para evitar contaminación.
 */
public class GestorLibrosCRUDTest {

    private GestorLibros gestor;

    @BeforeEach
    public void setUp() {
        gestor = new GestorLibros();
        // Limpieza obligatoria porque catalogoLibros es static
        GestorLibros.catalogoLibros.clear();
    }

    @Test
    public void testRegistroCorrecto() {
        System.out.println("[TEST CORRECTO] Registrando nuevo libro en catálogo...");

        Libro libro = new Libro(
            "Clean Code",
            "Robert C. Martin",
            "9780132350884",   // ISBN-13 válido único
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

        gestor.registrarLibro(libro);

        Libro recuperado = gestor.buscarLibroPorIsbn("9780132350884");
        assertNotNull(recuperado, "El libro debería existir en el catálogo");
        assertEquals("Clean Code", recuperado.getTitulo());
        assertEquals("ACTIVO", recuperado.getEstado());
        assertEquals(10, recuperado.getCantidadEjemplares());

        System.out.println("[TEST CORRECTO] ✓ Libro registrado y recuperado exitosamente del catálogo.");
    }

    @Test
    public void testRegistroIncorrectoDuplicado() {
        System.out.println("[TEST INCORRECTO] Intentando registrar un ISBN duplicado...");

        Libro libroOriginal = new Libro(
            "Libro Original",
            "Autor A",
            "9780132350884",
            "Editorial A",
            2020,
            "Español",
            "Género",
            "Primera",
            "Categoría",
            5,
            true,
            "ACTIVO"
        );
        gestor.registrarLibro(libroOriginal);

        Libro libroDuplicado = new Libro(
            "Libro Duplicado",
            "Autor B",
            "9780132350884",   // Mismo ISBN
            "Editorial B",
            2021,
            "Español",
            "Género",
            "Segunda",
            "Categoría",
            3,
            true,
            "ACTIVO"
        );

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            gestor.registrarLibro(libroDuplicado);
        });

        assertEquals("El ISBN ya existe en el catálogo.", ex.getMessage());

        System.out.println("[TEST INCORRECTO] ✗ Excepción capturada: " + ex.getMessage());
    }
}