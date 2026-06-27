package com.coyagojoel.bibliotecaapp.entities;

import com.coyagojoel.bibliotecaapp.controladores.GestorPrestamos;
import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
import com.coyagojoel.bibliotecaapp.modelos.Prestamo;

import java.util.Date;

import org.junit.Test;
import static org.junit.Assert.*;

public class GestorPrestamosTest {

    @Test
        public void testRegistrarPrestamoCorrecto() {

        GestorPrestamos gestor =
                new GestorPrestamos();

        Lectores lector =
                new Lectores(
                        "Steven",
                        "Iniga",
                        123456789,
                        "Guayaquil",
                        999999999,
                        "steven@gmail.com",
                        "Masculino"
                );

        lector.setLimitePrestamo(3);
        lector.setDeudor(false);

        Libro libro =
                new Libro(
                        "Java",
                        "Autor",
                        "1234567890",
                        "Editorial",
                        2024,
                        "Español",
                        "Programación",
                        "Primera",
                        "Tecnología",
                        5,
                        true,
                        "ACTIVO"
                );

        Prestamo prestamo =
                new Prestamo(
                        new Date(),
                        null,
                        "Pendiente",
                        1,
                        libro,
                        lector
                );

        gestor.registrarPrestamo(
                lector,
                prestamo
        );

        assertEquals(
                1,
                gestor.obtenerListaPrestamos().size()
        );
    }

    @Test
    public void testRegistrarPrestamoError() {

        GestorPrestamos gestor =
                new GestorPrestamos();

        Lectores lector =
                new Lectores(
                        "Steven",
                        "Iniga",
                        123456789,
                        "Guayaquil",
                        999999999,
                        "steven@gmail.com",
                        "Masculino"
                );

        lector.setLimitePrestamo(0);
        lector.setDeudor(true);

        Libro libro =
                new Libro(
                        "Java",
                        "Autor",
                        "1234567890",
                        "Editorial",
                        2024,
                        "Español",
                        "Programación",
                        "Primera",
                        "Tecnología",
                        5,
                        true,
                        "ACTIVO"
                );

        Prestamo prestamo =
                new Prestamo(
                        new Date(),
                        null,
                        "Pendiente",
                        1,
                        libro,
                        lector
                );

        gestor.registrarPrestamo(
                lector,
                prestamo
        );

        assertEquals(
                0,
                gestor.obtenerListaPrestamos().size()
        );
    }

    @Test
    public void testEliminarPrestamoCorrecto() {

        GestorPrestamos gestor =
                new GestorPrestamos();

        Lectores lector =
                new Lectores(
                        "Steven",
                        "Iniga",
                        123456789,
                        "Guayaquil",
                        999999999,
                        "steven@gmail.com",
                        "Masculino"
                );

        Libro libro =
                new Libro(
                        "Java",
                        "Autor",
                        "1234567890",
                        "Editorial",
                        2024,
                        "Español",
                        "Programación",
                        "Primera",
                        "Tecnología",
                        5,
                        true,
                        "ACTIVO"
                );

        Prestamo prestamo =
                new Prestamo(
                        new Date(),
                        null,
                        "Pendiente",
                        1,
                        libro,
                        lector
                );

        gestor.obtenerListaPrestamos().add(
                prestamo
        );

        gestor.eliminarPrestamo(prestamo);

        assertEquals(
                0,
                gestor.obtenerListaPrestamos().size()
        );
    }

    @Test
    public void testEliminarPrestamoError() {

        GestorPrestamos gestor =
                new GestorPrestamos();

        Lectores lector =
                new Lectores(
                        "Steven",
                        "Iniga",
                        123456789,
                        "Guayaquil",
                        999999999,
                        "steven@gmail.com",
                        "Masculino"
                );

        Libro libro =
                new Libro(
                        "Java",
                        "Autor",
                        "1234567890",
                        "Editorial",
                        2024,
                        "Español",
                        "Programación",
                        "Primera",
                        "Tecnología",
                        5,
                        true,
                        "ACTIVO"
                );

        Prestamo prestamo =
                new Prestamo(
                        new Date(),
                        null,
                        "Pendiente",
                        1,
                        libro,
                        lector
                );

        gestor.eliminarPrestamo(prestamo);

        assertEquals(
                0,
                gestor.obtenerListaPrestamos().size()
        );
    }
}