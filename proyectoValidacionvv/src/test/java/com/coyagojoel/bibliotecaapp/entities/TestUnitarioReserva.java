package com.coyagojoel.bibliotecaapp.entities;

import com.coyagojoel.bibliotecaapp.modelos.Reserva;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ReservaUnitTest {
    
    private Reserva reserva;
    // Simulamos el mapa que utilizan tus métodos completarReserva y cancelarReserva
    private Map<Integer, Reserva> reservasMap;
    
    @BeforeEach
    void setUp() {
        Reserva.setContadorID(0);
        reserva = new Reserva(1, "Juan Pérez", "978-84-123456-7", "El Quijote");
        
        // Inicializamos el mapa para los casos de prueba
        reservasMap = new HashMap<>();
    }
    
    // ==========================================
    // MÉTODOS A TESTEAR (Inyectados para la prueba)
    // ==========================================
    
    public boolean completarReserva(int idReserva) {
        Reserva r = reservasMap.get(idReserva);
        // Nota: Se asume que reserva.isActiva() equivale a r.getEstado().equals("ACTIVA")
        if (r != null && "ACTIVA".equals(r.getEstado())) {
            r.setEstado("COMPLETADA");
            System.out.println("Reserva #" + idReserva + " completada.");
            return true;
        }
        return false;
    }

    public boolean cancelarReserva(int idReserva) {
        Reserva r = reservasMap.get(idReserva);
        // Usamos "ACTIVA".equals(r.getEstado()) para mantener consistencia con completarReserva
        if (r != null && "ACTIVA".equals(r.getEstado())) {
            r.setEstado("CANCELADA");
            System.out.println("Reserva #" + idReserva + " cancelada.");
            return true;
        }
        System.out.println("No se pudo cancelar la reserva #" + idReserva);
        return false;
    }

    // ==========================================
    // TESTS ORIGINALES
    // ==========================================
    
    @Test
    void testCreacionReservaExitosa() {
        assertNotNull(reserva);
        assertEquals(1, reserva.getId());
        assertEquals(1, reserva.getIdLector());
        assertEquals("Juan Pérez", reserva.getNombreLector());
        assertEquals("978-84-123456-7", reserva.getIsbnLibro());
        assertEquals("El Quijote", reserva.getNombreLibro());
        assertEquals("ACTIVA", reserva.getEstado());
        assertNotNull(reserva.getFechaReserva());
        assertNotNull(reserva.getFechaExpiracion());
        assertEquals(LocalDate.now().plusDays(3), reserva.getFechaExpiracion());
    }
    
    @Test
    void testReservaExpirada() {
        Reserva reservaExpirada = new Reserva(2, "María López", "978-84-765432-1", "Cien años de soledad");
        reservaExpirada.setFechaExpiracion(LocalDate.now().minusDays(1));
        
        // Asumiendo que el método isExpirada() evalúa las fechas correctamente
        assertTrue(reservaExpirada.isExpirada());
        assertEquals("ACTIVA", reservaExpirada.getEstado());
    }

    // ==========================================
    // TESTS: COMPLETAR RESERVA
    // ==========================================

    @Test
    void testCompletarReserva_Exito() {
        // ARRANGEMENT: Registramos la reserva activa en nuestro mapa controlado
        int idExistente = reserva.getId(); // ID = 1
        reservasMap.put(idExistente, reserva);

        // ACT: Ejecutamos el método que modifica el estado
        boolean resultado = completarReserva(idExistente);

        // ASSERT: Validamos el flujo correcto
        assertTrue(resultado, "El método debería retornar true si la reserva se completa con éxito.");
        assertEquals("COMPLETADA", reserva.getEstado(), "El estado de la reserva debería haber cambiado a 'COMPLETADA'.");
    }

    @Test
    void testCompletarReserva_Error_NoExiste() {
        // ARRANGEMENT: Dejamos el mapa vacío (o con IDs diferentes)
        int idInexistente = 999; 

        // ACT: Intentamos completar un ID que no está mapeado
        boolean resultado = completarReserva(idInexistente);

        // ASSERT: Validamos el control de errores (Retorna false al no encontrar el objeto)
        assertFalse(resultado, "El método debería retornar false si el ID de la reserva no existe.");
    }

    // ==========================================
    // TESTS: CANCELAR RESERVA
    // ==========================================

    @Test
    void testCancelarReserva_Exito() {
        // ARRANGEMENT: Colocamos la reserva activa (ID = 1) en el mapa
        int idExistente = reserva.getId();
        reservasMap.put(idExistente, reserva);

        // ACT: Cancelamos la reserva
        boolean resultado = cancelarReserva(idExistente);

        // ASSERT: Verificamos salida correcta y cambio de estado
        assertTrue(resultado, "Debería retornar true al cancelar una reserva activa.");
        assertEquals("CANCELADA", reserva.getEstado(), "El estado debe transicionar a 'CANCELADA'.");
    }

    @Test
    void testCancelarReserva_Error_NoExiste() {
        // ARRANGEMENT: ID que no se encuentra mapeado
        int idInexistente = 888;

        // ACT: Intentamos cancelar
        boolean resultado = cancelarReserva(idInexistente);

        // ASSERT: Debe retornar false
        assertFalse(resultado, "Debería retornar false si el ID no existe en el mapa.");
    }

    @Test
    void testCancelarReserva_Error_YaInactiva() {
        // ARRANGEMENT: Creamos una reserva que ya fue completada (no está ACTIVA)
        Reserva reservaInactiva = new Reserva(3, "Carlos C.", "978-84-111111-1", "Sapiens");
        reservaInactiva.setEstado("COMPLETADA");
        int idInactiva = reservaInactiva.getId();
        reservasMap.put(idInactiva, reservaInactiva);

        // ACT: Intentamos cancelarla
        boolean resultado = cancelarReserva(idInactiva);

        // ASSERT: Debe rechazar la cancelación
        assertFalse(resultado, "Debería retornar false si la reserva no tiene estado 'ACTIVA'.");
        assertEquals("COMPLETADA", reservaInactiva.getEstado(), "El estado 'COMPLETADA' no debería sufrir alteraciones.");
    }
    
}