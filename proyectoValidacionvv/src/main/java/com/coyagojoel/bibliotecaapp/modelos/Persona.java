package com.coyagojoel.bibliotecaapp.modelos;

public class Persona {
    protected String nombre;
    protected String apellido;
    protected int dni;
    protected String direccion;
    protected int telefono;
    protected String email;
    protected String genero;

    public Persona(String nombre, String apellido, int dni, String direccion, int telefono, String email, String genero) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.genero = genero;
    }

    public String obtenerDatos() {
        return nombre + "," + apellido + "," + dni + "," + direccion + "," + telefono + "," + email + "," + genero;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public int getDni() { return dni; }
    public void setDni(int dni) { this.dni = dni; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public int getTelefono() { return telefono; }
    public void setTelefono(int telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
}