package com.coyagojoel.bibliotecaapp.entities;

import com.coyagojoel.bibliotecaapp.modelos.Reserva;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ReservaStaticTest {
    
    // TEST BUENO: Verificar persistencia de datos
    @Test
    void testGuardarYCargarReservaDesdeArchivo() throws IOException {
        Reserva.setContadorID(0);
        String testFile = "test_reserva_temp.txt";
        
        // Crear y guardar reserva
        Reserva original = new Reserva(1, "Carlos Ruiz", "978-84-987654-3", "La sombra del viento");
        String datosOriginal = original.obtenerDatos();
        
        // Escribir archivo
        Files.write(Paths.get(testFile), datosOriginal.getBytes());
        
        // Leer y reconstruir reserva
        String lineaLeida = Files.readString(Paths.get(testFile)).trim();
        Reserva reconstruida = new Reserva(lineaLeida, true);
        
        // Verificar integridad
        assertEquals(original.getId(), reconstruida.getId());
        assertEquals(original.getIdLector(), reconstruida.getIdLector());
        assertEquals(original.getNombreLector(), reconstruida.getNombreLector());
        assertEquals(original.getIsbnLibro(), reconstruida.getIsbnLibro());
        assertEquals(original.getNombreLibro(), reconstruida.getNombreLibro());
        assertEquals(original.getEstado(), reconstruida.getEstado());
        assertEquals(original.getFechaReserva(), reconstruida.getFechaReserva());
        assertEquals(original.getFechaExpiracion(), reconstruida.getFechaExpiracion());
        
        // Limpiar
        Files.deleteIfExists(Paths.get(testFile));
    }
    
    // TEST DE ERROR: Verificar formato inválido en archivo
    @Test
    void testCargaReservaConFormatoInvalido() {
        // Datos incompletos (solo 6 campos en lugar de 8)
        String lineaInvalida = "1,100,Juan,ISBN123,Libro,2024-01-01";
        
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Reserva(lineaInvalida, true);
        });
        
        assertTrue(exception.getMessage().contains("Formato de datos incompleto"));
    }
}