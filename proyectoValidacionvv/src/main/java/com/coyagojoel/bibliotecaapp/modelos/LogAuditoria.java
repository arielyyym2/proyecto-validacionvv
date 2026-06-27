package com.coyagojoel.bibliotecaapp.modelos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogAuditoria {
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LocalDateTime fecha;
    private String usuario;
    private String accion;
    private String isbn;
    private String titulo;
    private String detalles;

    public LogAuditoria(String usuario, String accion, String isbn, String titulo, String detalles) {
        this.fecha = LocalDateTime.now();
        this.usuario = usuario;
        this.accion = accion;
        this.isbn = isbn;
        this.titulo = titulo;
        this.detalles = detalles;
    }

    public LogAuditoria(String linea) {
        String[] datos = linea.split(",", -1);
        if (datos.length < 5) throw new IllegalArgumentException("Formato CSV de auditoría incompleto.");
        this.fecha = LocalDateTime.parse(datos[0].trim(), DTF);
        this.usuario = datos[1].trim();
        this.accion = datos[2].trim();
        this.isbn = datos[3].trim();
        this.titulo = datos[4].trim();
        this.detalles = datos.length > 5 ? datos[5].trim() : "";
    }

    public String toCSV() {
        return String.format("%s,%s,%s,%s,%s,%s",
            fecha.format(DTF),
            escapar(usuario),
            escapar(accion),
            escapar(isbn),
            escapar(titulo),
            escapar(detalles));
    }

    private String escapar(String campo) {
        if (campo == null) return "";
        return campo.replace(",", "\\,").replace("\n", " | ").replace("\r", "");
    }

    // Getters
    public LocalDateTime getFecha() { return fecha; }
    public String getUsuario() { return usuario; }
    public String getAccion() { return accion; }
    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getDetalles() { return detalles; }
}