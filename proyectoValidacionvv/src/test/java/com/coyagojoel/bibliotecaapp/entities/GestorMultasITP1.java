import com.coyagojoel.bibliotecaapp.controladores.GestorMultas;
import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.modelos.Multa;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

class GestorMultasTestPagar {

    @Test
void testPagarMulta_Correcto_CambiaEstadoYFecha() {
    System.out.println("\n===== CASO DE PRUEBA 1 =====");
    System.out.println("Pago de Multa Correcto - Cambia Estado y Fecha");
    
    // Preparación
    Lectores lector = new Lectores("Juan", "Perez", 12345678, "Calle Falsa 123", 5555555, "juan@mail.com", "M");
    Multa multa = new Multa("Pendiente", 50.0f, lector);
    GestorMultas gestor = new GestorMultas();
    
    // Ejecución
    gestor.pagarMulta(multa);
    
    // Verificación
    assertEquals("Pagada", multa.getEstado());
    assertNotNull(multa.getFechaPago());
    assertEquals(LocalDate.now(), multa.getFechaPago());
    
    // Impresión de resultados
    System.out.println("Campo: Estado");
    System.out.println("Dato: Pagada");
    System.out.println("Salida Esperada: El estado debe cambiar a 'Pagada'");
    System.out.println("Salida Observada: " + multa.getEstado());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");
    
    System.out.println("Campo: Fecha de pago");
    System.out.println("Dato: " + LocalDate.now());
    System.out.println("Salida Esperada: La fecha de pago debe ser la fecha actual");
    System.out.println("Salida Observada: " + multa.getFechaPago());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");
    
    System.out.println("Campo: Metodo");
    System.out.println("Dato: pagarMulta()");
    System.out.println("Salida Esperada: Debe actualizar estado y fecha sin errores");
    System.out.println("Salida Observada: Multa pagada el " + multa.getFechaPago());
    System.out.println("Estado: CORRECTO");
}
    @Test
void testPagarMulta_Error_MultaYaPagada_NoCambiaFecha() {
    System.out.println("\n===== CASO DE PRUEBA 2 =====");
    System.out.println("Pago de Multa con Error - Multa ya pagada, no cambia fecha");
    
    // Preparación
    Lectores lector = new Lectores("Ana", "Gomez", 87654321, "Av. Siempreviva 742", 5555555, "ana@mail.com", "F");
    Multa multa = new Multa("Pagada", 30.0f, lector);
    LocalDate fechaOriginal = LocalDate.of(2025, 1, 1);
    multa.setFechaPago(fechaOriginal);
    GestorMultas gestor = new GestorMultas();
    
    // Ejecución
    gestor.pagarMulta(multa);
    
    // Verificación
    assertEquals("Pagada", multa.getEstado());
    assertEquals(fechaOriginal, multa.getFechaPago());
    
    // Impresión de resultados
    System.out.println("Campo: Estado");
    System.out.println("Dato: Pagada (original)");
    System.out.println("Salida Esperada: El estado debe seguir siendo 'Pagada'");
    System.out.println("Salida Observada: " + multa.getEstado());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");
    
    System.out.println("Campo: Fecha de pago");
    System.out.println("Dato: " + fechaOriginal);
    System.out.println("Salida Esperada: La fecha de pago no debe modificarse");
    System.out.println("Salida Observada: " + multa.getFechaPago());
    System.out.println("Estado: CORRECTO");
    System.out.println("--------------------------------");
    
    System.out.println("Campo: Metodo");
    System.out.println("Dato: pagarMulta()");
    System.out.println("Salida Esperada: No debe modificar estado ni fecha (multa ya pagada)");
    System.out.println("Salida Observada: Estado = " + multa.getEstado() + ", Fecha = " + multa.getFechaPago());
    System.out.println("Estado: CORRECTO");
}
}
 
    