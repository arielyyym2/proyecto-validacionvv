package com.coyagojoel.bibliotecaapp.controladores;

import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.modelos.Multa;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GestorMultas {
    private final List<Multa> listaMultas = new ArrayList<>();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    // Registrar multa (asigna fecha actual y estado Pendiente)
    public void registrarMulta(Multa multa) {
        listaMultas.add(multa);
        System.out.println("Multa registrada: $" + multa.getMonto() + " - Estado: " + multa.getEstado());
    }

    // Pagar multa (cambia estado y asigna fecha de pago actual)
    public void pagarMulta(Multa multa) {
        if (multa.getEstado().equals("Pendiente")) {
            multa.setEstado("Pagada");
            multa.setFechaPago(LocalDate.now());
            System.out.println("Multa pagada el " + LocalDate.now());
        } else {
            System.out.println("La multa ya estaba pagada.");
        }
    }

    // Eliminar multa
    public void eliminarMulta(Multa multa) {
        if (listaMultas.remove(multa)) {
            System.out.println("Multa eliminada.");
        }
    }

    // Obtener todas las multas
    public List<Multa> obtenerListaMultas() {
        return listaMultas;
    }

    // ---------------------- NUEVO MÉTODO: cargarLector ----------------------
    /**
     * Carga un lector a partir de su ID utilizando el gestor de lectores.
     * Si el ID es -1 o no se encuentra el lector, retorna null.
     * @param id ID del lector (puede ser -1 si la multa no tiene lector)
     * @param gestorLectores Gestor que contiene la lista de lectores
     * @return Objeto Lectores o null si no existe o id = -1
     */
    private Lectores cargarLector(int id, GestorLectores gestorLectores) {
        if (id == -1 || gestorLectores == null) return null;
        return gestorLectores.consultarLector(id);
    }
    // -----------------------------------------------------------------------

    // Guardar en archivo TXT con formato: estado,monto,idLector,fechaRegistro,fechaPago
    public void guardarMultas(String nombreArchivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (Multa m : listaMultas) {
                int idLector = (m.getLectores() != null) ? m.getLectores().getId() : -1;
                String fechaReg = (m.getFechaRegistro() != null) ? m.getFechaRegistro().format(DATE_FORMATTER) : "";
                String fechaPag = (m.getFechaPago() != null) ? m.getFechaPago().format(DATE_FORMATTER) : "";
                String linea = String.join(",",
                        m.getEstado(),
                        String.valueOf(m.getMonto()),
                        String.valueOf(idLector),
                        fechaReg,
                        fechaPag
                );
                writer.write(linea);
                writer.newLine();
            }
            System.out.println("Multas guardadas en: " + nombreArchivo);
        }
    }

    // Cargar desde archivo TXT usando el método auxiliar cargarLector
    public void cargarMultas(String nombreArchivo, GestorLectores gestorLectores) throws IOException {
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            System.out.println("Archivo " + nombreArchivo + " no existe. Se inicia vacío.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length >= 5) {
                    try {
                        String estado = datos[0];
                        float monto = Float.parseFloat(datos[1]);
                        int idLector = Integer.parseInt(datos[2]);
                        LocalDate fechaRegistro = (datos[3].isEmpty() ? null : LocalDate.parse(datos[3], DATE_FORMATTER));
                        LocalDate fechaPago = (datos[4].isEmpty() ? null : LocalDate.parse(datos[4], DATE_FORMATTER));

                        // Uso del nuevo método cargarLector
                        Lectores lector = cargarLector(idLector, gestorLectores);
                        if (idLector != -1 && lector == null) {
                            System.out.println("Advertencia: Lector con ID " + idLector + " no encontrado. Multa sin lector.");
                        }

                        Multa multa = new Multa(estado, monto, lector, fechaRegistro, fechaPago);
                        listaMultas.add(multa);
                    } catch (Exception e) {
                        System.err.println("Error al parsear línea: " + linea + " - " + e.getMessage());
                    }
                } else {
                    System.err.println("Formato incorrecto (se esperaban 5 campos): " + linea);
                }
            }
            System.out.println("Multas cargadas desde: " + nombreArchivo + " (" + listaMultas.size() + " registros)");
        }
    }

    // Método de depuración
    public void imprimirMultas() {
        System.out.println("=== Lista de multas ===");
        for (Multa m : listaMultas) {
            System.out.println(m);
        }
    }
}