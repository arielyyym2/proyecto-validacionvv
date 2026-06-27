package com.coyagojoel.bibliotecaapp.controladores;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import java.text.ParseException;
import java.text.SimpleDateFormat;

import java.util.Date;
import java.util.LinkedList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;

import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.coyagojoel.bibliotecaapp.modelos.Prestamo;
import com.coyagojoel.bibliotecaapp.modelos.Lectores;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
public class GestorPrestamos {

    private LinkedList<Prestamo> listaPrestamos;

    private static final SimpleDateFormat formato =
            new SimpleDateFormat("dd/MM/yyyy");

    public GestorPrestamos() {

        listaPrestamos = new LinkedList<>();
    }

    // =====================================================
    // REGISTRAR PRÉSTAMO
    // =====================================================

    public void registrarPrestamo(
            Lectores lector,
            Prestamo prestamo
    ) {

        if (lector.getLimitePrestamo() > 0
                && !lector.isDeudor()) {

            listaPrestamos.add(prestamo);
            System.out.println(
                    "LISTA SIZE: "
                    + listaPrestamos.size()
            );
            lector.disminuirLimitePrestamo();

            System.out.println(
                    "Préstamo registrado para: "
                    + lector.getNombre()
            );

        } else if (lector.isDeudor()) {

            System.out.println(
                    "El lector tiene deudas"
            );

        } else {

            System.out.println(
                    "El lector alcanzó el límite"
            );
        }
        
    }
    

    // =====================================================
    // REGISTRAR DEVOLUCIÓN
    // =====================================================

    public void registrarDevolucion(
            Prestamo prestamo
    ) {

        prestamo.registrarDevolucion();

        Lectores lector =
                prestamo.getLectores();

        lector.aumentarLimitePrestamo();

        System.out.println(
                "Devolución registrada"
        );
    }

    // =====================================================
    // ELIMINAR PRÉSTAMO
    // =====================================================

    public void eliminarPrestamo(
            Prestamo prestamo
    ) {

        if (listaPrestamos.remove(prestamo)) {

            prestamo
                    .getLectores()
                    .aumentarLimitePrestamo();

            System.out.println(
                    "Préstamo eliminado"
            );

        } else {

            System.out.println(
                    "No se encontró el préstamo"
            );
        }
    }

    // =====================================================
    // CONSULTAR PRÉSTAMOS DE UN LECTOR
    // =====================================================

public String consultarPrestamosUsuario(Lectores lector) {

    StringBuilder datos = new StringBuilder();

    for(Prestamo p : listaPrestamos){

        if(p.getLectores().getId() == lector.getId()){

            datos.append(
                    "Prestamo ID: "
                    + p.getId()
                    + "\nLibro: "
                    + p.getLibro().getTitulo()
                    + "\nFecha préstamo: "
                    + p.getFechaPrestamo()
                    + "\nFecha devolución: "
                    + p.getFechaDevolucion()
                    + "\nEstado: "
                    + p.getEstado()
                    + "\n\n"
            );
        }
    }

    if(datos.length() == 0){
        return "El lector no tiene préstamos.";
    }

    return datos.toString();
}

    // =====================================================
    // CONSULTAR TODOS
    // =====================================================

public String consultarTodosLosPrestamosExistentes() {

    if(listaPrestamos.isEmpty()) {
        return "No hay préstamos registrados.";
    }

    StringBuilder datos = new StringBuilder();

    for(Prestamo p : listaPrestamos){

        datos.append(
                "Prestamo ID: "
                + p.getId()
                + "\nLibro: "
                + p.getLibro().getTitulo()
                + "\nLector: "
                + p.getLectores().getNombre()
                + "\nFecha préstamo: "
                + p.getFechaPrestamo()
                + "\nFecha devolución: "
                + p.getFechaDevolucion()
                + "\nEstado: "
                + p.getEstado()
                + "\n\n"
        );
    }

    return datos.toString();
}

    // =====================================================
    // OBTENER LISTA
    // =====================================================

    public LinkedList<Prestamo>
    obtenerListaPrestamos() {

        return listaPrestamos;
    }

    // =====================================================
    // GUARDAR TXT
    // =====================================================

public void guardarPrestamosEnTxt(
        String nombreArchivo
) throws IOException {

    BufferedWriter writer =
            new BufferedWriter(
                    new FileWriter(nombreArchivo)
            );

    System.out.println(
            "Cantidad préstamos: "
            + listaPrestamos.size()
    );

    for (Prestamo p : listaPrestamos) {

        String linea =

                p.getId()

                + ","

                + formato.format(
                        p.getFechaPrestamo()
                )

                + ","

                + (
                p.getFechaDevolucion() != null
                        ?
                        formato.format(
                                p.getFechaDevolucion()
                        )
                        :
                        ""
        )

                + ","

                + p.getEstado()

                + ","

                + p.getLibro().getId()

                + ","

                + p.getLibro().getTitulo()

                + ","

                + p.getLectores().getId()

                + ","

                + p.getLectores().getNombre();

        writer.write(linea);

        writer.newLine();
    }

    writer.close();

    System.out.println(
            "Préstamos guardados correctamente"
    );
}

    // =====================================================
    // CARGAR TXT
    // =====================================================

   public void cargarPrestamosTxt(
        String nombreArchivo,
        GestorLectores gestorLectores,
        GestorLibros gestorLibros
) throws IOException {

    listaPrestamos.clear();

    try (
            BufferedReader reader =
                    new BufferedReader(
                            new FileReader(nombreArchivo)
                    )
    ) {

        String linea;

        while ((linea = reader.readLine()) != null) {

            linea = linea.trim();

            if (linea.isEmpty()) {
                continue;
            }

            try {

                String[] datos = linea.split(",");

                int id =
                        Integer.parseInt(datos[0]);

                Date fechaPrestamo =
                        formato.parse(datos[1]);

                Date fechaDevolucion =
                        datos[2].isEmpty()
                        ? null
                        : formato.parse(datos[2]);

                String estado =
                        datos[3];

                int idLibro =
                        Integer.parseInt(datos[4]);

                int idLector =
                        Integer.parseInt(datos[6]);

                // ====================================
                // BUSCAR LIBRO
                // ====================================

                Libro libro = null;

                for (Libro l :
                        gestorLibros.obtenerLibros()) {

                    if (l.getId() == idLibro) {

                        libro = l;
                        break;
                    }
                }

                // ====================================
                // BUSCAR LECTOR
                // ====================================

                Lectores lector =
                        gestorLectores
                                .consultarLector(idLector);

                // ====================================
                // CREAR PRÉSTAMO
                // ====================================

                if (libro != null && lector != null) {

                    Prestamo prestamo =
                            new Prestamo(
                                    fechaPrestamo,
                                    fechaDevolucion,
                                    estado,
                                    id,
                                    libro,
                                    lector
                            );

                    listaPrestamos.add(prestamo);

                    Prestamo.actualizarContador(id);

                    System.out.println(
                            "Prestamo cargado: " + id
                    );

                } else {

                    System.out.println(
                            "No existe libro o lector para línea: "
                                    + linea
                    );
                }

            } catch (Exception e) {

                System.out.println(
                        "Error leyendo línea: "
                                + linea
                );

                e.printStackTrace();
            }
        }

        System.out.println(
                "Préstamos cargados correctamente"
        );
    }
}

    // =====================================================
    // GUARDAR XML
    // =====================================================

    public void guardarPrestamosXML(
            String nombreArchivo
    ) throws Exception {

        try {

            DocumentBuilderFactory dbFactory =
                    DocumentBuilderFactory
                            .newInstance();

            DocumentBuilder dBuilder =
                    dbFactory.newDocumentBuilder();

            Document doc =
                    dBuilder.newDocument();

            Element root =
                    doc.createElement(
                            "prestamos"
                    );

            doc.appendChild(root);

            for (Prestamo p : listaPrestamos) {

                Element prestamoElement =
                        doc.createElement(
                                "prestamo"
                        );

                prestamoElement.appendChild(
                        createElement(
                                doc,
                                "id",
                                String.valueOf(
                                        p.getId()
                                )
                        )
                );

                prestamoElement.appendChild(
                        createElement(
                                doc,
                                "lectorId",
                                String.valueOf(
                                        p.getLectores().getId()
                                )
                        )
                );

                prestamoElement.appendChild(
                        createElement(
                                doc,
                                "lectorNombre",
                                p.getLectores()
                                        .getNombre()
                        )
                );

                prestamoElement.appendChild(
                        createElement(
                                doc,
                                "libroId",
                                String.valueOf(
                                        p.getLibro().getId()
                                )
                        )
                );

                prestamoElement.appendChild(
                        createElement(
                                doc,
                                "libroNombre",
                                p.getLibro()
                                        .getTitulo()
                        )
                );

                prestamoElement.appendChild(
                        createElement(
                                doc,
                                "estado",
                                p.getEstado()
                        )
                );

                prestamoElement.appendChild(
                        createElement(
                                doc,
                                "fechaPrestamo",
                                formato.format(
                                        p.getFechaPrestamo()
                                )
                        )
                );

                if (p.getFechaDevolucion()
                        != null) {

                    prestamoElement.appendChild(
                            createElement(
                                    doc,
                                    "fechaDevolucion",
                                    formato.format(
                                            p.getFechaDevolucion()
                                    )
                            )
                    );
                }

                root.appendChild(
                        prestamoElement
                );
            }

            TransformerFactory transformerFactory =
                    TransformerFactory.newInstance();

            Transformer transformer =
                    transformerFactory.newTransformer();

            DOMSource source =
                    new DOMSource(doc);

            StreamResult result =
                    new StreamResult(
                            new File(nombreArchivo)
                    );

            transformer.transform(
                    source,
                    result
            );

            System.out.println(
                    "XML guardado correctamente"
            );

        } catch (
                ParserConfigurationException
                | TransformerException
                | DOMException e
        ) {

            System.out.println(
                    "Error XML: "
                    + e.getMessage()
            );
        }
    }

    // =====================================================
    // CREAR ELEMENTOS XML
    // =====================================================

    private Element createElement(
            Document doc,
            String tagName,
            String textContent
    ) {

        Element element =
                doc.createElement(tagName);

        element.setTextContent(
                textContent
        );

        return element;
    }
}