import com.coyagojoel.bibliotecaapp.controladores.GestorLectores;
import com.coyagojoel.bibliotecaapp.controladores.GestorMultas;
import com.coyagojoel.bibliotecaapp.modelos.Multa;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.time.LocalDate;

class GestorMultasTestCargar {

@Test
void testCargarMultas_Correcto_DesdeArchivoValido_SinLectores() throws IOException {
    System.out.println("\n===== CASO DE PRUEBA 3 =====");
    System.out.println("Carga de Multas Correcta - Archivo válido sin lectores asociados");

    // Crear archivo temporal
    File archivo = File.createTempFile("multas", ".txt");
    archivo.deleteOnExit();
    try (BufferedWriter w = new BufferedWriter(new FileWriter(archivo))) {
        w.write("Pendiente,50.0,-1,2025-03-01,1970-01-01");
        w.newLine();
        w.write("Pagada,30.0,-1,2025-02-01,2025-02-10");
        w.newLine();
    }

    GestorLectores gestorLectores = new GestorLectores(); // vacío
    GestorMultas gestor = new GestorMultas();

    // Ejecución
    gestor.cargarMultas(archivo.getAbsolutePath(), gestorLectores);

    // Verificaciones
    assertEquals(2, gestor.obtenerListaMultas().size());
    Multa primera = gestor.obtenerListaMultas().get(0);
    Multa segunda = gestor.obtenerListaMultas().get(1);
    assertEquals("Pendiente", primera.getEstado());
    assertEquals(50.0f, primera.getMonto());
    assertNull(primera.getLectores());
    assertEquals(LocalDate.parse("1970-01-01"), primera.getFechaPago());
    assertEquals("Pagada", segunda.getEstado());
    assertEquals(30.0f, segunda.getMonto());
    assertNull(segunda.getLectores());
    assertEquals(LocalDate.parse("2025-02-10"), segunda.getFechaPago());

    // Salida concreta
    System.out.println("Campo: Cantidad de multas");
    System.out.println("Dato: 2");
    System.out.println("Salida Esperada: 2");
    System.out.println("Salida Observada: " + gestor.obtenerListaMultas().size());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");

    System.out.println("Campo: Primera multa (Pendiente)");
    System.out.println("Dato: Estado, Monto, FechaPago");
    System.out.println("Salida Esperada: Pendiente, 50.0, 1970-01-01");
    System.out.println("Salida Observada: " + primera.getEstado() + ", " + primera.getMonto() + ", " + primera.getFechaPago());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");

    System.out.println("Campo: Segunda multa (Pagada)");
    System.out.println("Dato: Estado, Monto, FechaPago");
    System.out.println("Salida Esperada: Pagada, 30.0, 2025-02-10");
    System.out.println("Salida Observada: " + segunda.getEstado() + ", " + segunda.getMonto() + ", " + segunda.getFechaPago());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");

    System.out.println("Campo: Metodo");
    System.out.println("Dato: cargarMultas()");
    System.out.println("Salida Esperada: Cargar todas las líneas sin errores");
    System.out.println("Salida Observada: Carga exitosa de 2 multas");
    System.out.println("Estado: CORRECTO");
}
   @Test
void testCargarMultas_Error_ArchivoInexistente() throws IOException {
    System.out.println("\n===== CASO DE PRUEBA 4 =====");
    System.out.println("Carga de Multas con Error - Archivo inexistente");

    GestorMultas gestor = new GestorMultas();
    File inexistente = new File("archivo_que_no_existe_123456.txt");

    // Ejecución y verificación
    assertDoesNotThrow(() -> gestor.cargarMultas(inexistente.getAbsolutePath(), null));
    assertEquals(0, gestor.obtenerListaMultas().size());

    // Salida concreta
    System.out.println("Campo: Comportamiento del método");
    System.out.println("Dato: cargarMultas(archivoInexistente)");
    System.out.println("Salida Esperada: No debe lanzar excepción y la lista debe quedar vacía");
    System.out.println("Salida Observada: No se lanzó excepción, tamaño lista = " + gestor.obtenerListaMultas().size());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");

    System.out.println("Campo: Método");
    System.out.println("Dato: cargarMultas()");
    System.out.println("Salida Esperada: Manejar el error silenciosamente sin afectar estado previo");
    System.out.println("Salida Observada: Ejecución sin errores, lista permanece con 0 elementos");
    System.out.println("Estado: CORRECTO");
  }
}