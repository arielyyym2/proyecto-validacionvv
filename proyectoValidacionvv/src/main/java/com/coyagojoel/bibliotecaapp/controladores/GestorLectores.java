// Archivo: GestorLectores.java
package com.coyagojoel.bibliotecaapp.controladores;

import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la lista de lectores de la biblioteca.
 */
public class GestorLectores {
    /** Lista que almacena los lectores registrados. */
    private final List<Lectores> listaLectores;

    /**
     * Constructor que inicializa la lista de lectores vacía.
     */
    public GestorLectores() {
        listaLectores = new ArrayList<>();
    }
   /**
 * Agrega un lector a la lista.
 * @param lector el lector a agregar
 */
public final void agregarLector(final Lectores lector) {
    listaLectores.add(lector);
}

    /**
    * Devuelve la lista de lectores.
    * @return lista de lectores (puede estar vacía)
    */
    public final List<Lectores> obtenerListaLectores() {
        return listaLectores;
        }
        /**
        * Registra un nuevo lector en la lista.
        * @param lector el objeto Lectores a agregar
        */
        public final void registrarLector(final Lectores lector) {
        listaLectores.add(lector);
      }

    /**
    * Consulta un lector por su ID.
    * @param id identificador único del lector
    * @return el lector encontrado, o null si no existe
    */
    public final Lectores consultarLector(final int id) {
    for (Lectores l : listaLectores) {
        if (l.getId() == id) {
            return l;
        }
    }
    return null;
    }

        /**
   * Actualiza los datos de un lector existente.
   * @param id identificador del lector a actualizar
   * @param actualizado nuevo objeto Lectores con los datos actualizados
   * @return true si se encontró y actualizó, false si no existe
   */
  public final boolean actualizarLector(
          final int id,
          final Lectores actualizado) {
      for (int i = 0; i < listaLectores.size(); i++) {
          if (listaLectores.get(i).getId() == id) {
              listaLectores.set(i, actualizado);
              return true;
          }
      }
      return false;
  }

    /**
     * Elimina un lector por su ID.
     * @param id identificador del lector a eliminar
     */
    public final void eliminarLector(final int id) {
        listaLectores.removeIf(l -> l.getId() == id);
    }

        /**
     * Guarda la lista de lectores en un archivo de texto.
     * Formato: id,nombre,apellido,dni,direccion,telefono,email,genero,
     * limitePrestamo,deudor
     * @param nombreArchivo ruta del archivo de salida
     * @throws IOException si hay error de E/S
     */
    public final void guardarLectores(final String nombreArchivo)
            throws IOException {
        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (Lectores l : listaLectores) {
                writer.write(l.obtenerDatos());
                writer.newLine();
            }
        }
    }

    /** Número de campos esperados en cada línea del archivo CSV. */
private static final int CAMPOS_ESPERADOS = 10;
    /**
    * Carga los datos de lectores desde un archivo de texto.
    * @param nombreArchivo ruta del archivo a leer
    * @throws IOException si el archivo no existe o hay error de lectura
    */
    public final void cargarDatosLectores(final String nombreArchivo)
    throws IOException {
    File archivo = new File(nombreArchivo);
    if (!archivo.exists()) {
        throw new IOException(
            "El archivo " + nombreArchivo + " no existe.");
    }
    List<Lectores> nuevosLectores = new ArrayList<>();
        int maxId = 0;
        try (BufferedReader reader =
        Files.newBufferedReader(archivo.toPath())) {
            String linea;
            while ((linea = reader.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty()) {
            continue;
        }
            String[] partes = linea.split(",");
                if (partes.length != CAMPOS_ESPERADOS) {
                System.err.println("Línea inválida: " + linea);
                continue;
                }
                try {
                    int id = Integer.parseInt(partes[0]);
                    String nombre = partes[1];
                    String apellido = partes[2];
                    int dni = Integer.parseInt(partes[3]);
                    String direccion = partes[4];
                    int telefono = Integer.parseInt(partes[5]);
                    String email = partes[6];
                    String genero = partes[7];
                    int limitePrestamo = Integer.parseInt(partes[8]);
                    boolean deudor = Boolean.parseBoolean(partes[9]);
                    Lectores l = new Lectores(nombre, apellido, dni, 
                    direccion, telefono, email, genero);
                    l.setIdForLoading(id);
                    l.setLimitePrestamo(limitePrestamo);
                    l.setDeudor(deudor);
                    nuevosLectores.add(l);
                    if (id > maxId) {
                    maxId = id;
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Error numérico en línea: " + linea);
                }
            }
        }

        // Actualizar el contador estático de Lector con el ID máximo encontrado
        Lectores.setContadorID(maxId);
        listaLectores.clear();
        listaLectores.addAll(nuevosLectores);
    }
}