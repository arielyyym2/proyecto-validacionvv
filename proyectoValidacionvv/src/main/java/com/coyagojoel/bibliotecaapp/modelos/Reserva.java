package com.coyagojoel.bibliotecaapp.modelos;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Reserva implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static int contadorID = 0;
    private int id;
    private int idLector;
    private String nombreLector;
    private String isbnLibro;
    private String nombreLibro;
    private LocalDate fechaReserva;
    private LocalDate fechaExpiracion;
    private String estado; // ACTIVA, CANCELADA, COMPLETADA, EXPIRADA
    
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    // Constructor para nueva reserva
    public Reserva(int idLector, String nombreLector, String isbnLibro, String nombreLibro) {
        this.id = generarID();
        this.idLector = idLector;
        this.nombreLector = nombreLector;
        this.isbnLibro = isbnLibro;
        this.nombreLibro = nombreLibro;
        this.fechaReserva = LocalDate.now();
        this.fechaExpiracion = LocalDate.now().plusDays(3); // Expira en 3 días
        this.estado = "ACTIVA";
    }
    
    // Constructor para carga desde archivo
    public Reserva(String linea, boolean fromFile) {
        try {
            String[] datos = linea.split(",");
            if (datos.length < 8) {
                throw new IllegalArgumentException("Formato de datos incompleto: " + linea);
            }
            this.id = Integer.parseInt(datos[0].trim());
            this.idLector = Integer.parseInt(datos[1].trim());
            this.nombreLector = datos[2].trim();
            this.isbnLibro = datos[3].trim();
            this.nombreLibro = datos[4].trim();
            this.fechaReserva = LocalDate.parse(datos[5].trim(), formatter);
            this.fechaExpiracion = LocalDate.parse(datos[6].trim(), formatter);
            this.estado = datos[7].trim();
            
            // Actualizar contador
            if (this.id > contadorID) {
                contadorID = this.id;
            }
        } catch (Exception e) {
            System.out.println("Error al procesar datos de reserva: " + e.getMessage());
        }
    }
    
    private int generarID() {
        return ++contadorID;
    }
    
    public static void setContadorID(int valor) {
        contadorID = valor;
    }
    
    public static int getContadorID() {
        return contadorID;
    }
    
    // Getters y Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getIdLector() {
        return idLector;
    }
    
    public void setIdLector(int idLector) {
        this.idLector = idLector;
    }
    
    public String getNombreLector() {
        return nombreLector;
    }
    
    public void setNombreLector(String nombreLector) {
        this.nombreLector = nombreLector;
    }
    
    public String getIsbnLibro() {
        return isbnLibro;
    }
    
    public void setIsbnLibro(String isbnLibro) {
        this.isbnLibro = isbnLibro;
    }
    
    public String getNombreLibro() {
        return nombreLibro;
    }
    
    public void setNombreLibro(String nombreLibro) {
        this.nombreLibro = nombreLibro;
    }
    
    public LocalDate getFechaReserva() {
        return fechaReserva;
    }
    
    public void setFechaReserva(LocalDate fechaReserva) {
        this.fechaReserva = fechaReserva;
    }
    
    public LocalDate getFechaExpiracion() {
        return fechaExpiracion;
    }
    
    public void setFechaExpiracion(LocalDate fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public boolean isActiva() {
        return "ACTIVA".equals(estado);
    }
    
    public boolean isExpirada() {
        return LocalDate.now().isAfter(fechaExpiracion) && "ACTIVA".equals(estado);
    }
    
    public String obtenerDatos() {
        return id + "," + idLector + "," + nombreLector + "," + isbnLibro + "," + 
               nombreLibro + "," + fechaReserva.format(formatter) + "," + 
               fechaExpiracion.format(formatter) + "," + estado;
    }
    
    @Override
    public String toString() {
        return "Reserva #" + id + " - Lector: " + nombreLector + " - Libro: " + 
               nombreLibro + " - Estado: " + estado;
    }
}


