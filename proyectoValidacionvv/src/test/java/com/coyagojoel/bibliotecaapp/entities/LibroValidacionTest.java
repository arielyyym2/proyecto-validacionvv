package com.coyagojoel.bibliotecaapp.entities;
//Testing de Coyago Zambrano Joel Alejandro

import com.coyagojoel.bibliotecaapp.modelos.Libro;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test exclusivo para validar reglas del modelo Libro:
 * ISBN, edición limitada y disponibilidad para préstamo.
 */
public class LibroValidacionTest {

    @Test
    public void testLibroCorrecto() {
        System.out.println("[TEST CORRECTO] Creando libro con ISBN-13 válido y condiciones normales...");

        Libro libro = new Libro(
            "El ingenioso hidalgo Don Quijote de la Mancha",
            "Miguel de Cervantes",
            "9780306406157",          // ISBN-13 válido
            "Editorial Clásicos",
            1605,
            "Español",
            "Clásico",
            "Primera edición",
            "Ficción",
            5,
            true,                     // disponible
            "ACTIVO"
        );

        assertTrue(Libro.validarISBN(libro.getIsbn()),
                   "El ISBN debería ser reconocido como válido");
        assertTrue(libro.puedePrestarse(),
                   "Un libro activo, disponible y sin edición limitada debe poder prestarse");
        assertFalse(libro.esEdicionLimitada(),
                   "No debe marcarse como edición limitada");

        System.out.println("[TEST CORRECTO] ✓ Libro creado exitosamente. ISBN válido y disponible para préstamo.");
    }

    @Test
    public void testLibroIncorrecto() {
        System.out.println("[TEST INCORRECTO] Probando ISBN inválido y edición limitada...");

        // 1. ISBN con formato incorrecto
        String isbnInvalido = "123-INVALID-ISBN";
        assertFalse(Libro.validarISBN(isbnInvalido),
                    "El ISBN debería ser rechado por el validador");

        // 2. Libro con edición limitada: no puede prestarse aunque esté "disponible" y "ACTIVO"
        Libro libroLimitado = new Libro(
            "Atlas de anatomía artística",
            "Autor Anónimo",
            "9780306406157",          // ISBN válido, pero edición limitada
            "Editorial Arte",
            2023,
            "Español",
            "Arte",
            "Edición Limitada - 500 ejemplares",  // ← contiene "limitada"
            "Arte",
            1,
            true,
            "ACTIVO"
        );

        assertTrue(libroLimitado.esEdicionLimitada(),
                   "Debe detectarse como edición limitada");
        assertFalse(libroLimitado.puedePrestarse(),
                   "Edición limitada NO debe poder prestarse aunque esté disponible");
        assertTrue(libroLimitado.esSoloConsultaEnSala(),
                   "Debe quedar marcado como solo consulta en sala");

        System.out.println("[TEST INCORRECTO] ✗ Validación capturada correctamente: ISBN inválido rechazado y edición limitada bloqueada para préstamo.");
    }
}