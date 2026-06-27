package com.coyagojoel.bibliotecaapp.modelos;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Multa {
    private String estado;
    private float monto;
    private Lectores lectores;
    private LocalDate fechaRegistro;
    private LocalDate fechaPago;

    // Constructor para nueva multa (sin pagar)
    public Multa(String estado, float monto, Lectores lectores) {
        this.estado = estado;
        this.monto = monto;
        this.lectores = lectores;
        this.fechaRegistro = LocalDate.now();
        this.fechaPago = null;
    }

    // Constructor completo para cargar desde archivo (incluye fechas)
    public Multa(String estado, float monto, Lectores lectores, 
                 LocalDate fechaRegistro, LocalDate fechaPago) {
        this.estado = estado;
        this.monto = monto;
        this.lectores = lectores;
        this.fechaRegistro = fechaRegistro;
        this.fechaPago = fechaPago;
    }

    // Getters y Setters
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public float getMonto() { return monto; }
    public void setMonto(float monto) { this.monto = monto; }
    public Lectores getLectores() { return lectores; }
    public void setLectores(Lectores lectores) { this.lectores = lectores; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("$%.2f - %s", monto, estado));
        if (lectores != null) {
            sb.append(" (").append(lectores.getNombre()).append(" ")
              .append(lectores.getApellido()).append(", ID:").append(lectores.getId()).append(")");
        } else {
            sb.append(" (Sin usuario)");
        }
        if (fechaRegistro != null) {
            sb.append(" - Registro: ").append(fechaRegistro.format(formatter));
        }
        if (fechaPago != null) {
            sb.append(" - Pago: ").append(fechaPago.format(formatter));
        }
        return sb.toString();
    }
}