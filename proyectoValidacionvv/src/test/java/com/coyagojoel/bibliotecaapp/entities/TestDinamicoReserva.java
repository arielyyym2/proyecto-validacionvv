package com.coyagojoel.bibliotecaapp.entities;

import com.coyagojoel.bibliotecaapp.controladores.GestorReservas;
import com.coyagojoel.bibliotecaapp.modelos.Reserva;

import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)

class GestorReservasDynamicTest {

    private GestorReservas gestor;
    private String testFile;

    // =========================================================
    // CONFIGURACIÓN INICIAL
    // =========================================================
    @BeforeEach
    void setUp() {

        Reserva.setContadorID(0);

        gestor = new GestorReservas();

        testFile = "test_reservas_dinamico.txt";
    }

    // =========================================================
    // LIMPIEZA DESPUÉS DE CADA TEST
    // =========================================================
    @AfterEach
    void tearDown() throws IOException {

        Files.deleteIfExists(Paths.get(testFile));
    }

    // =========================================================
    // TEST DINÁMICO GENERAL DE RESERVAS
    // =========================================================
    @TestFactory
    Stream<DynamicTest> testReservasCompletas() {

        return Stream.of(

                // =====================================================
                // TEST 1: COMPLETAR RESERVA CORRECTAMENTE
                // =====================================================
                DynamicTest.dynamicTest(
                        "TEST COMPLETAR RESERVA CORRECTAMENTE",
                        () -> {

                            Reserva reserva = new Reserva(
                                    1,
                                    "Ana García",
                                    "ISBN001",
                                    "Libro A"
                            );

                            gestor.registrarReserva(reserva);

                            boolean resultado =
                                    gestor.completarReserva(
                                            reserva.getId()
                                    );

                            assertTrue(resultado);

                            Reserva recuperada =
                                    gestor.buscarReservaPorId(
                                            reserva.getId()
                                    );

                            assertEquals(
                                    "COMPLETADA",
                                    recuperada.getEstado()
                            );
                        }
                ),

                // =====================================================
                // TEST 2: ERROR AL COMPLETAR RESERVA INEXISTENTE
                // =====================================================
                DynamicTest.dynamicTest(
                        "ERROR AL COMPLETAR RESERVA INEXISTENTE",
                        () -> {

                            boolean resultado =
                                    gestor.completarReserva(999);

                            assertFalse(resultado);
                        }
                ),

                // =====================================================
                // TEST 3: CANCELAR RESERVA CORRECTAMENTE
                // =====================================================
                DynamicTest.dynamicTest(
                        "TEST CANCELAR RESERVA CORRECTAMENTE",
                        () -> {

                            Reserva reserva = new Reserva(
                                    2,
                                    "Luis Martínez",
                                    "ISBN002",
                                    "Libro B"
                            );

                            gestor.registrarReserva(reserva);

                            boolean resultado =
                                    gestor.cancelarReserva(
                                            reserva.getId()
                                    );

                            assertTrue(resultado);

                            Reserva recuperada =
                                    gestor.buscarReservaPorId(
                                            reserva.getId()
                                    );

                            assertEquals(
                                    "CANCELADA",
                                    recuperada.getEstado()
                            );
                        }
                ),

                // =====================================================
                // TEST 4: ERROR AL CANCELAR RESERVA INEXISTENTE
                // =====================================================
                DynamicTest.dynamicTest(
                        "ERROR AL CANCELAR RESERVA INEXISTENTE",
                        () -> {

                            boolean resultado =
                                    gestor.cancelarReserva(888);

                            assertFalse(resultado);
                        }
                )
        );
    }
}