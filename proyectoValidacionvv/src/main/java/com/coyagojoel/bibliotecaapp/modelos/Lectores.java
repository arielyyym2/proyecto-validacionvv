package com.coyagojoel.bibliotecaapp.modelos;

import com.coyagojoel.bibliotecaapp.controladores.GestorPrestamos;

public class Lectores extends Persona {
    private static int contadorID = 0;
    private int id;  // <--- Se quitó 'final' para permitir asignación al cargar
    private int limitePrestamo;
    private boolean deudor;

    public Lectores(String nombre, String apellido, int dni, String direccion, int telefono, String email, String genero) {
        super(nombre, apellido, dni, direccion, telefono, email, genero);
        this.limitePrestamo = 0;
        this.deudor = false;
        this.id = generarID();
    }

    private int generarID() {
        return ++contadorID;
    }

    // Método para asignar ID al cargar desde archivo (sin modificar el contador automáticamente)
    public void setIdForLoading(int id) {
        this.id = id;
        if (id >= contadorID) {
            contadorID = id;
        }
    }

    public static void setContadorID(int maxId) {
        contadorID = maxId;
    }

    // Getters y Setters
    public int getId() { return id; }
    public int getLimitePrestamo() { return limitePrestamo; }
    public void setLimitePrestamo(int limitePrestamo) { this.limitePrestamo = limitePrestamo; }
    public boolean isDeudor() { return deudor; }
    public void setDeudor(boolean deudor) { this.deudor = deudor; }

    /**
     *
     * @return
     */
    @Override
    public String obtenerDatos() {
        // id,nombre,apellido,dni,direccion,telefono,email,genero,limitePrestamo,deudor
        return id + "," + super.obtenerDatos() + "," + limitePrestamo + "," + deudor;
    }

    // Métodos de negocio (pueden requerir GestorPrestamos)
public void verificarEstado(
        GestorPrestamos gestorPrestamos) {

    if (gestorPrestamos
            .obtenerListaPrestamos()
            .isEmpty()) {

        System.out.println(
                "El usuario se encuentra en buen estado."
        );

    } else {

        System.out.println(
                "El usuario tiene préstamos activos."
        );
    }
}

    public void verificarDeudas() {
        if (deudor) {
            System.out.println("El usuario tiene deudas.");
        } else {
            System.out.println("El usuario no tiene deudas.");
        }
    }

    public void establecerDeuda(boolean deudor) {
        this.deudor = deudor;
    }

    public void disminuirLimitePrestamo() {
        if (limitePrestamo > 0) limitePrestamo--;
    }

    public void aumentarLimitePrestamo() {
        limitePrestamo++;
    }
   @Override
public String toString() {
    return getId() + " - " + getNombre() + " " + getApellido();
}
}
