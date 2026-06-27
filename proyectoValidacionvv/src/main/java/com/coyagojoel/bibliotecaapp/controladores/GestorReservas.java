package com.coyagojoel.bibliotecaapp.controladores;

import com.coyagojoel.bibliotecaapp.modelos.Reserva;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class GestorReservas {
    
    private HashMap<Integer, Reserva> reservasMap = new HashMap<>(); // Key: idReserva
    private HashMap<String, List<Reserva>> reservasPorIsbn = new HashMap<>(); // Índice por ISBN
    private HashMap<Integer, List<Reserva>> reservasPorLector = new HashMap<>(); // Índice por ID Lector
    
    // Registrar nueva reserva
    public boolean registrarReserva(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula.");
        }
        
        if (!reservasMap.containsKey(reserva.getId())) {
            reservasMap.put(reserva.getId(), reserva);
            
            // Actualizar índices
            reservasPorIsbn.computeIfAbsent(reserva.getIsbnLibro(), k -> new ArrayList<>()).add(reserva);
            reservasPorLector.computeIfAbsent(reserva.getIdLector(), k -> new ArrayList<>()).add(reserva);
            
            System.out.println("Reserva #" + reserva.getId() + " registrada para el libro: " + 
                              reserva.getNombreLibro());
            return true;
        }
        return false;
    }
    
    // Cancelar reserva
    public boolean cancelarReserva(int idReserva) {
        Reserva reserva = reservasMap.get(idReserva);
        if (reserva != null && reserva.isActiva()) {
            reserva.setEstado("CANCELADA");
            System.out.println("Reserva #" + idReserva + " cancelada.");
            return true;
        }
        System.out.println("No se pudo cancelar la reserva #" + idReserva);
        return false;
    }
    
    // Completar reserva (cuando se realiza el préstamo)
    public boolean completarReserva(int idReserva) {
        Reserva reserva = reservasMap.get(idReserva);
        if (reserva != null && reserva.isActiva()) {
            reserva.setEstado("COMPLETADA");
            System.out.println("Reserva #" + idReserva + " completada.");
            return true;
        }
        return false;
    }
    
    // Verificar y actualizar reservas expiradas
    public int actualizarReservasExpiradas() {
        int contador = 0;
        for (Reserva reserva : reservasMap.values()) {
            if (reserva.isActiva() && reserva.isExpirada()) {
                reserva.setEstado("EXPIRADA");
                contador++;
            }
        }
        if (contador > 0) {
            System.out.println(contador + " reserva(s) expirada(s) actualizada(s).");
        }
        return contador;
    }
    
    // Obtener reserva por ID
    public Reserva buscarReservaPorId(int id) {
        return reservasMap.get(id);
    }
    
    // Obtener reservas activas de un libro por ISBN
    public List<Reserva> getReservasActivasPorLibro(String isbn) {
        List<Reserva> reservas = reservasPorIsbn.get(isbn);
        if (reservas == null) return new ArrayList<>();
        return reservas.stream()
                .filter(Reserva::isActiva)
                .collect(Collectors.toList());
    }
    
    // Obtener reservas activas de un lector
    public List<Reserva> getReservasActivasPorLector(int idLector) {
        List<Reserva> reservas = reservasPorLector.get(idLector);
        if (reservas == null) return new ArrayList<>();
        return reservas.stream()
                .filter(Reserva::isActiva)
                .collect(Collectors.toList());
    }
    
    // Obtener todas las reservas de un lector
    public List<Reserva> getReservasPorLector(int idLector) {
        return reservasPorLector.getOrDefault(idLector, new ArrayList<>());
    }
    
    // Verificar si un libro tiene reserva activa
    public boolean tieneReservaActiva(String isbn) {
        return !getReservasActivasPorLibro(isbn).isEmpty();
    }
    
    // Obtener todas las reservas
    public List<Reserva> obtenerTodasReservas() {
        return new ArrayList<>(reservasMap.values());
    }
    
    // Obtener reservas activas
    public List<Reserva> obtenerReservasActivas() {
        return reservasMap.values().stream()
                .filter(Reserva::isActiva)
                .collect(Collectors.toList());
    }
    
    // Guardar reservas en archivo
    public void guardarReservas(String nombreArchivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (Reserva reserva : reservasMap.values()) {
                writer.write(reserva.obtenerDatos());
                writer.newLine();
            }
            System.out.println("Reservas guardadas en: " + nombreArchivo);
        } catch (IOException e) {
            System.out.println("Error al guardar reservas: " + e.getMessage());
            throw e;
        }
    }
    
    // Cargar reservas desde archivo
    public void cargarDatosReservas(String nombreArchivo) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                try {
                    Reserva reserva = new Reserva(linea, true);
                    registrarReserva(reserva);
                } catch (IllegalArgumentException e) {
                    System.out.println("Error al cargar reserva: " + e.getMessage());
                }
            }
            System.out.println("Reservas cargadas desde: " + nombreArchivo);
        } catch (IOException e) {
            System.out.println("Error al cargar reservas: " + e.getMessage());
            throw e;
        }
    }
    
    // Limpiar reservas expiradas (opcional)
    public int limpiarReservasExpiradas() {
        List<Integer> idsAEliminar = new ArrayList<>();
        for (Reserva reserva : reservasMap.values()) {
            if ("EXPIRADA".equals(reserva.getEstado())) {
                idsAEliminar.add(reserva.getId());
            }
        }
        
        for (int id : idsAEliminar) {
            Reserva reserva = reservasMap.remove(id);
            if (reserva != null) {
                // Limpiar índices también sería necesario
                System.out.println("Reserva expirada #" + id + " eliminada.");
            }
        }
        return idsAEliminar.size();
    }
}