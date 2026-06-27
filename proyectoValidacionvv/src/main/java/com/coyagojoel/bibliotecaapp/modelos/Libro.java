package com.coyagojoel.bibliotecaapp.modelos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Libro {

    private static int contadorID = 0;
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private int id;
    private String titulo;
    private String autor;
    private String isbn;
    private String editorial;
    private int anioPublicacion;
    private String idioma;
    private String genero;
    private String edicion;
    private String categoria;
    private int cantidadEjemplares;
    private boolean disponible;
    private String estado;
    private LocalDateTime fechaUltimaModificacion;
    private String usuarioModificacion;
    private LocalDateTime fechaRegistro;

    // Constructor completo
    public Libro(String titulo, String autor, String isbn, String editorial,
                 int anioPublicacion, String idioma, String genero,
                 String edicion, String categoria, int cantidadEjemplares,
                 boolean disponible, String estado) {
        this.id = generarID();
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
        this.idioma = idioma;
        this.genero = genero;
        this.edicion = edicion;
        this.categoria = categoria;
        this.cantidadEjemplares = cantidadEjemplares;
        this.disponible = disponible;
        this.estado = (estado == null || estado.isEmpty()) ? "ACTIVO" : estado;
        this.fechaRegistro = LocalDateTime.now();
    }

    // Constructor desde archivo (CSV)
    public Libro(String linea, boolean fromFile) {
        String[] datos = parsearCSV(linea);
        if (datos.length < 13) throw new IllegalArgumentException("Formato CSV incompleto.");
        try {
            this.id = Integer.parseInt(datos[0].trim());
            this.titulo = desescapar(datos[1]);
            this.autor = desescapar(datos[2]);
            this.isbn = desescapar(datos[3]);
            this.editorial = desescapar(datos[4]);
            this.anioPublicacion = Integer.parseInt(datos[5].trim());
            this.idioma = desescapar(datos[6]);
            this.genero = desescapar(datos[7]);
            this.edicion = desescapar(datos[8]);
            this.categoria = desescapar(datos[9]);
            this.cantidadEjemplares = Integer.parseInt(datos[10].trim());
            this.disponible = Boolean.parseBoolean(datos[11].trim());
            this.estado = datos[12].trim().isEmpty() ? "ACTIVO" : desescapar(datos[12]);

            this.fechaUltimaModificacion = parsearFecha(datos, 13);
            this.usuarioModificacion = desescapar(safeGet(datos, 14));
            this.fechaRegistro = parsearFecha(datos, 15);
            if (this.fechaRegistro == null) {
                this.fechaRegistro = this.fechaUltimaModificacion != null ? this.fechaUltimaModificacion : LocalDateTime.now();
            }
            if (this.id > contadorID) contadorID = this.id;
        } catch (Exception e) {
            throw new IllegalArgumentException("Error al parsear línea: " + e.getMessage());
        }
    }

    private int generarID() { return ++contadorID; }

    public static void setContadorID(int valor) { contadorID = valor; }
    public static int getContadorID() { return contadorID; }

    // ============ Validación ISBN ============
    public static boolean validarISBN(String isbn) {
        if (isbn == null) return false;
        String limpio = isbn.replace("-", "").replace(" ", "").toUpperCase();
        if (limpio.matches("^\\d{9}[\\dX]$")) return validarISBN10(limpio);
        if (limpio.matches("^\\d{13}$")) return validarISBN13(limpio);
        return false;
    }

    private static boolean validarISBN10(String isbn) {
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            char c = isbn.charAt(i);
            int valor = (c == 'X') ? 10 : (c - '0');
            suma += (i + 1) * valor;
        }
        return suma % 11 == 0;
    }

    private static boolean validarISBN13(String isbn) {
        int suma = 0;
        for (int i = 0; i < 13; i++) {
            int digito = isbn.charAt(i) - '0';
            suma += (i % 2 == 0) ? digito : digito * 3;
        }
        return suma % 10 == 0;
    }

    // ============ Reglas de negocio ============
    public boolean esEdicionLimitada() {
        return edicion != null && edicion.toLowerCase().contains("limitada");
    }

    public boolean puedePrestarse() {
        return !esEdicionLimitada() && disponible && "ACTIVO".equalsIgnoreCase(estado);
    }

    // === RF-LIB-017 : Consulta en sala para ediciones limitadas ===
    public boolean esSoloConsultaEnSala() {
        return esEdicionLimitada() && "ACTIVO".equalsIgnoreCase(estado);
    }

    public boolean puedeConsultarEnSala() {
        return "ACTIVO".equalsIgnoreCase(estado) || "NO_DISPONIBLE".equalsIgnoreCase(estado);
    }
    // === FIN RF-LIB-017 ===

    // ============ Serialización CSV ============
    public String obtenerDatos() {
        return String.join(",",
            String.valueOf(id),
            escapar(titulo),
            escapar(autor),
            escapar(isbn),
            escapar(editorial),
            String.valueOf(anioPublicacion),
            escapar(idioma),
            escapar(genero),
            escapar(edicion),
            escapar(categoria),
            String.valueOf(cantidadEjemplares),
            String.valueOf(disponible),
            escapar(estado),
            formatear(fechaUltimaModificacion),
            escapar(usuarioModificacion),
            formatear(fechaRegistro));
    }

    private String formatear(LocalDateTime fecha) {
        return fecha != null ? fecha.format(DTF) : "";
    }

    // ============ Escape / Unescape CSV ============
    private String escapar(String campo) {
        if (campo == null) return "";
        if (requiereEscape(campo)) {
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        }
        return campo;
    }

    private boolean requiereEscape(String campo) {
        return campo.contains(",") || campo.contains("\"") || campo.contains("\n") || campo.contains("\r");
    }

    private String desescapar(String campo) {
        if (campo == null) return "";
        String t = campo.trim();
        if (t.startsWith("\"") && t.endsWith("\"") && t.length() > 1) {
            return t.substring(1, t.length() - 1).replace("\"\"", "\"");
        }
        return t;
    }

    private String[] parsearCSV(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                entreComillas = !entreComillas;
                campo.append(c);
            } else if (c == ',' && !entreComillas) {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(c);
            }
        }
        campos.add(campo.toString());
        return campos.toArray(new String[0]);
    }

    private String safeGet(String[] arr, int idx) {
        return idx < arr.length ? arr[idx] : "";
    }

    private LocalDateTime parsearFecha(String[] datos, int idx) {
        String raw = safeGet(datos, idx).trim();
        return raw.isEmpty() ? null : LocalDateTime.parse(raw, DTF);
    }

    // ============ Getters & Setters ============
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public int getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(int anioPublicacion) { this.anioPublicacion = anioPublicacion; }

    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getEdicion() { return edicion; }
    public void setEdicion(String edicion) { this.edicion = edicion; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getCantidadEjemplares() { return cantidadEjemplares; }
    public void setCantidadEjemplares(int cantidadEjemplares) { this.cantidadEjemplares = cantidadEjemplares; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaUltimaModificacion() { return fechaUltimaModificacion; }
    public void setFechaUltimaModificacion(LocalDateTime fecha) { this.fechaUltimaModificacion = fecha; }

    public String getUsuarioModificacion() { return usuarioModificacion; }
    public void setUsuarioModificacion(String usuario) { this.usuarioModificacion = usuario; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}