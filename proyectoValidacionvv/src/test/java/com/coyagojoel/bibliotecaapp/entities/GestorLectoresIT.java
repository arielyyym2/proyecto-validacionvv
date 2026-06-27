package com.coyagojoel.bibliotecaapp.entities;

import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.controladores.GestorLectores;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class GestorLectoresIT {

    // =========================
    // TEST actualizarLector()
    // =========================

    @Test
    public void testActualizarLector_Correcto() {
        System.out.println("\n===== CASO DE PRUEBA 1 =====");
        System.out.println("Actualizacion Correcta de Lector");
        GestorLectores gestor = new GestorLectores();
        Lectores original = new Lectores("Juan","Perez",123,"Calle A",555,"j@mail.com","M");
        gestor.registrarLector(original);
        int idOriginal = original.getId();
        Lectores actualizado = new Lectores("Juan Carlos","Perez",123,"Calle B",555,"j@mail.com","M" );
        actualizado.setIdForLoading(idOriginal);
        boolean resultado = gestor.actualizarLector(idOriginal, actualizado);
        assertTrue(resultado);
        Lectores lectorActualizado = gestor.consultarLector(idOriginal);
        assertNotNull(lectorActualizado);
        assertEquals("Juan Carlos",lectorActualizado.getNombre() );
        System.out.println("Campo: ID");
        System.out.println("Dato: " + idOriginal);
        System.out.println("Salida Esperada: El lector debe existir");
        System.out.println("Salida Observada: El lector fue encontrado");
        System.out.println("Estado: CORRECTO");
        System.out.println("--------------------------------");
        System.out.println("Campo: Nombre");
        System.out.println("Dato: Juan Carlos");
        System.out.println("Salida Esperada: El nombre debe actualizarse");
        System.out.println("Salida Observada: El nombre se actualiz0 correctamente");
        System.out.println("Estado: CORRECTO");
        System.out.println("--------------------------------");
        System.out.println("Campo: Metodo");
        System.out.println("Dato: actualizarLector()");
        System.out.println("Salida Esperada: Debe retornar true");
        System.out.println("Salida Observada: Retorno " + resultado);
        System.out.println("Estado: CORRECTO");
    }
    

    
    @Test
    public void testActualizarLector_Error() {
        System.out.println("\n===== CASO DE PRUEBA 2 =====");
        System.out.println("Actualizacion con ID inexistente");
        GestorLectores gestor = new GestorLectores();
        Lectores actualizado = new Lectores("Error","Error",0,"N/A", 0, "e@mail.com","M" );
        boolean resultado = gestor.actualizarLector(999, actualizado);
        assertFalse(resultado);
        System.out.println("Campo: ID");
        System.out.println("Dato: 999");
        System.out.println("Salida Esperada: El lector no debe existir");
        System.out.println("Salida Observada: El lector no fue encontrado");
        System.out.println("Estado: CORRECTO");
        System.out.println("--------------------------------");
        System.out.println("Campo: Metodo");
        System.out.println("Dato: actualizarLector()");
        System.out.println("Salida Esperada: Debe retornar false");
        System.out.println("Salida Observada: Retorno " + resultado);
        System.out.println("Estado: CORRECTO");
    }

    
    
    // ===============================
    // TEST cargarDatosLectores()
    // ===============================

    @Test
    public void testCargarDatosLectores_Correcto() throws IOException {
        System.out.println("\n===== CASO DE PRUEBA 3 =====");
        System.out.println("Carga Correcta de Archivo TXT");
        String archivo = "Lectores.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("1,Juan,Perez,12345678,Calle A,5551234,juan@mail.com,Masculino,3,false");
            writer.newLine();
            writer.write("2,Ana,Gomez,87654321,Calle B,5555678,ana@mail.com,Femenino,2,true");
            writer.newLine();
        }
        GestorLectores gestor = new GestorLectores();
        gestor.cargarDatosLectores(archivo);
        assertEquals(2, gestor.obtenerListaLectores().size());
        Lectores lector1 = gestor.consultarLector(1);
        assertNotNull(lector1);
        assertEquals("Juan", lector1.getNombre());
        System.out.println("Campo: Archivo");
        System.out.println("Dato: Lectores.txt");
        System.out.println("Salida Esperada: El archivo debe cargarse");
        System.out.println("Salida Observada: El archivo se cargo correctamente");
        System.out.println("Estado: CORRECTO");
        System.out.println("--------------------------------");
        System.out.println("Campo: Cantidad de lectores");
        System.out.println("Dato: 2 lectores");
        System.out.println("Salida Esperada: Deben cargarse 2 registros");
        System.out.println("Salida Observada: Se cargaron "
                + gestor.obtenerListaLectores().size()
                + " registros");
        System.out.println("Estado: CORRECTO");
        System.out.println("--------------------------------");
        System.out.println("Campo: Metodo");
        System.out.println("Dato: cargarDatosLectores()");
        System.out.println("Salida Esperada: No debe generar errores");
        System.out.println("Salida Observada: No presento errores");
        System.out.println("Estado: CORRECTO");
    }

    @Test
    public void testCargarDatosLectores_Incorrecto_ArchivoNoExiste() {
        System.out.println("\n===== CASO DE PRUEBA 4 =====");
        System.out.println("Archivo inexistente");
        GestorLectores gestor = new GestorLectores();
        IOException exception = assertThrows(IOException.class, () -> {
            gestor.cargarDatosLectores("ArchivoQueNoExiste.txt");
        });
        assertTrue(exception.getMessage().contains("no existe"));
        System.out.println("Campo: Archivo");
        System.out.println("Dato: ArchivoQueNoExiste.txt");
        System.out.println("Salida Esperada: Debe lanzar excepcion");
        System.out.println("Salida Observada: Se lanzo IOException");
        System.out.println("Estado: CORRECTO");
        System.out.println("--------------------------------");
        System.out.println("Campo: Metodo");
        System.out.println("Dato: cargarDatosLectores()");
        System.out.println("Salida Esperada: Mostrar mensaje de error");
        System.out.println("Salida Observada: Se mostro error correctamente");
        System.out.println("Estado: CORRECTO");
    }
}