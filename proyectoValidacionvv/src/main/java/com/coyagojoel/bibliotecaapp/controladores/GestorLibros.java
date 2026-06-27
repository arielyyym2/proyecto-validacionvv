package com.coyagojoel.bibliotecaapp.controladores;

import com.coyagojoel.bibliotecaapp.modelos.ReporteInventario;
import com.coyagojoel.bibliotecaapp.modelos.Libro;
import com.coyagojoel.bibliotecaapp.modelos.LogAuditoria;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class GestorLibros {
    public static HashMap<String, Libro> catalogoLibros = new HashMap<>();

    private List<LogAuditoria> logsAuditoria = new ArrayList<>();
    private static final String ARCHIVO_AUDITORIA = "auditoria.csv";

    private PrestamoService prestamoService = new PrestamoService();

    // ============ Getters / Setters de servicios ============
    public void setPrestamoService(PrestamoService service) { this.prestamoService = service; }
    public PrestamoService getPrestamoService() { return prestamoService; }

    // ============ CRUD ============
    public void registrarLibro(Libro libro) {
        validarLibroNuevo(libro);
        catalogoLibros.put(libro.getIsbn(), libro);
        registrarAuditoria("SISTEMA", "CREAR", libro.getIsbn(), libro.getTitulo(),
            "Libro registrado por primera vez");
    }

    public void actualizarLibro(String isbnOriginal, Libro libroActualizado, String usuario) {
        validarLibroActualizado(isbnOriginal, libroActualizado);
        if (!isbnOriginal.equalsIgnoreCase(libroActualizado.getIsbn())) {
            catalogoLibros.remove(isbnOriginal);
        }
        libroActualizado.setFechaUltimaModificacion(LocalDateTime.now());
        libroActualizado.setUsuarioModificacion(usuario);
        catalogoLibros.put(libroActualizado.getIsbn(), libroActualizado);

        String detalles = String.format("ISBN original: %s -> Nuevo ISBN: %s | Modificado por: %s",
            isbnOriginal, libroActualizado.getIsbn(), usuario);
        registrarAuditoria(usuario, "EDITAR", libroActualizado.getIsbn(), libroActualizado.getTitulo(), detalles);
    }

    public void eliminarLogico(String isbn, String motivo, String usuario) {
        Libro libro = catalogoLibros.get(isbn);
        if (libro == null) throw new IllegalArgumentException("Libro no encontrado.");
        libro.setEstado("BAJA");
        libro.setDisponible(false);
        libro.setFechaUltimaModificacion(LocalDateTime.now());
        libro.setUsuarioModificacion(usuario + " | Motivo: " + motivo);
        registrarAuditoria(usuario, "ELIMINAR_LOGICO", isbn, libro.getTitulo(), "Motivo de baja: " + motivo);
    }

    public void eliminarFisico(String isbn, String usuario) {
        if (prestamoService.tienePrestamosActivosOHistoricos(isbn)) {
            throw new IllegalArgumentException(
                "No se puede eliminar: el libro tiene préstamos activos o históricos registrados.");
        }
        Libro libro = catalogoLibros.remove(isbn);
        if (libro == null) {
            throw new IllegalArgumentException("El libro con ISBN: " + isbn + " no se encontró.");
        }
        registrarAuditoria(usuario, "ELIMINAR_FISICO", isbn, libro.getTitulo(),
            "Eliminación permanente del catálogo");
        guardarAuditoriaSilencioso();
    }

    // ============ Consultas ============
    public Libro buscarLibroPorIsbn(String isbn) { return catalogoLibros.get(isbn); }

    public Libro buscarLibroPorId(int id) {
        return catalogoLibros.values().stream()
            .filter(l -> l.getId() == id)
            .findFirst().orElse(null);
    }

    public List<Libro> obtenerLibros() { return new ArrayList<>(catalogoLibros.values()); }
    public List<Libro> obtenerLibrosActivos() { return filtrarPorEstado("BAJA", true); }
    public List<Libro> obtenerLibrosDadosDeBaja() { return filtrarPorEstado("BAJA", false); }

    private List<Libro> filtrarPorEstado(String estado, boolean excluir) {
        return catalogoLibros.values().stream()
            .filter(l -> excluir ^ estado.equals(l.getEstado()))
            .collect(Collectors.toList());
    }

    // ============ Persistencia TXT ============
    public void guardarLibros(String nombreArchivo) throws IOException {
        String archivo = defaultIfBlank(nombreArchivo, "libros.txt");
        try (BufferedWriter w = newWriter(archivo)) {
            for (Libro libro : catalogoLibros.values()) {
                w.write(libro.obtenerDatos());
                w.newLine();
            }
        }
    }

    public void cargarDatosLibros(String nombreArchivo) throws IOException {
        int maxId = 0;
        int omitidos = 0;
        try (BufferedReader r = newReader(nombreArchivo)) {
            String linea;
            while ((linea = r.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                try {
                    Libro libro = new Libro(linea, true);
                    if (catalogoLibros.putIfAbsent(libro.getIsbn(), libro) != null) {
                        omitidos++;
                    } else if (libro.getId() > maxId) {
                        maxId = libro.getId();
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Línea omitida: " + e.getMessage());
                }
            }
        }
        if (maxId > 0) Libro.setContadorID(maxId);
        if (omitidos > 0) {
            System.out.println("Advertencia: " + omitidos + " registro(s) omitido(s) por ISBN duplicado.");
        }
    }

    // ============ Exportación XML (refactorizado) ============
    public void exportarXML(String nombreArchivo) throws IOException {
        String archivo = defaultIfBlank(nombreArchivo, "libros.xml");
        try (BufferedWriter w = newWriter(archivo)) {
            w.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            w.write("<libros>\n");
            for (Libro libro : catalogoLibros.values()) {
                escribirLibroXML(w, libro);
            }
            w.write("</libros>\n");
        }
    }

    private void escribirLibroXML(BufferedWriter w, Libro libro) throws IOException {
        w.write("  <libro>\n");
        escribirTagXML(w, "id", libro.getId());
        escribirTagXML(w, "titulo", libro.getTitulo());
        escribirTagXML(w, "autor", libro.getAutor());
        escribirTagXML(w, "isbn", libro.getIsbn());
        escribirTagXML(w, "editorial", libro.getEditorial());
        escribirTagXML(w, "anioPublicacion", libro.getAnioPublicacion());
        escribirTagXML(w, "idioma", libro.getIdioma());
        escribirTagXML(w, "genero", libro.getGenero());
        escribirTagXML(w, "edicion", libro.getEdicion());
        escribirTagXML(w, "categoria", libro.getCategoria());
        escribirTagXML(w, "cantidadEjemplares", libro.getCantidadEjemplares());
        escribirTagXML(w, "disponible", libro.isDisponible());
        escribirTagXML(w, "estado", libro.getEstado());
        escribirTagXML(w, "fechaRegistro", libro.getFechaRegistro());
        escribirTagXML(w, "fechaUltimaModificacion", libro.getFechaUltimaModificacion());
        escribirTagXML(w, "usuarioModificacion", libro.getUsuarioModificacion());
        escribirTagXML(w, "edicionLimitada", libro.esEdicionLimitada());
        w.write("  </libro>\n");
    }

    private void escribirTagXML(BufferedWriter w, String tag, Object valor) throws IOException {
        String str = valor == null ? "" : valor.toString();
        w.write(xmlTag(tag, str));
    }

    private String xmlTag(String tag, String valor) {
        String escapado = (valor == null ? "" : valor)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
        return String.format("    <%s>%s</%s>%n", tag, escapado, tag);
    }

    // ============ Reportes ============
    public ReporteInventario generarReporteInventario() {
        return new ReporteInventario(new ArrayList<>(catalogoLibros.values()));
    }

    // ============ Auditoría ============
    public void registrarAuditoria(String usuario, String accion, String isbn, String titulo, String detalles) {
        logsAuditoria.add(new LogAuditoria(usuario, accion, isbn, titulo, detalles));
    }

    public List<LogAuditoria> obtenerAuditoria() { return new ArrayList<>(logsAuditoria); }

    public List<LogAuditoria> obtenerAuditoriaPorLibro(String isbn) {
        return logsAuditoria.stream()
            .filter(l -> l.getIsbn().equalsIgnoreCase(isbn))
            .collect(Collectors.toList());
    }

    public void guardarAuditoria() throws IOException {
        try (BufferedWriter w = newWriter(ARCHIVO_AUDITORIA)) {
            for (LogAuditoria log : logsAuditoria) {
                w.write(log.toCSV());
                w.newLine();
            }
        }
    }

    public void cargarAuditoria() throws IOException {
        logsAuditoria.clear();
        File archivo = new File(ARCHIVO_AUDITORIA);
        if (!archivo.exists()) return;
        try (BufferedReader r = newReader(ARCHIVO_AUDITORIA)) {
            String linea;
            while ((linea = r.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                try {
                    logsAuditoria.add(new LogAuditoria(linea));
                } catch (Exception e) {
                    System.err.println("Línea de auditoría omitida: " + e.getMessage());
                }
            }
        }
    }

    private void guardarAuditoriaSilencioso() {
        try { guardarAuditoria(); }
        catch (IOException e) { System.err.println("Advertencia: No se pudo guardar auditoría: " + e.getMessage()); }
    }

    // ============ Búsqueda (refactorizada con Map de extractores) ============
    private static final Map<String, Function<Libro, String>> EXTRACTORES = Map.of(
        "Título", Libro::getTitulo,
        "Autor", Libro::getAutor,
        "ISBN", Libro::getIsbn,
        "Género", Libro::getGenero,
        "Categoría", Libro::getCategoria,
        "Editorial", Libro::getEditorial
    );

    public List<Libro> buscarPorCriterio(String texto, String campo) {
        return buscarPorCriterio(texto, campo, false);
    }

    public List<Libro> buscarPorCriterio(String texto, String campo, boolean incluirBajas) {
        if (texto == null || texto.trim().isEmpty()) {
            return incluirBajas ? obtenerLibros() : obtenerLibrosActivos();
        }
        String busqueda = texto.toLowerCase();
        Predicate<Libro> filtroBajas = l -> incluirBajas || !"BAJA".equals(l.getEstado());
        Predicate<Libro> filtroCampo = construirFiltro(campo, busqueda);

        return catalogoLibros.values().stream()
            .filter(filtroBajas.and(filtroCampo))
            .collect(Collectors.toList());
    }

    private Predicate<Libro> construirFiltro(String campo, String busqueda) {
        if ("Todos".equals(campo)) {
            return l -> EXTRACTORES.values().stream().anyMatch(ex -> contiene(ex.apply(l), busqueda))
                     || String.valueOf(l.getAnioPublicacion()).contains(busqueda);
        }
        Function<Libro, String> extractor = EXTRACTORES.get(campo);
        if (extractor != null) return l -> contiene(extractor.apply(l), busqueda);
        if ("Año".equals(campo)) return l -> String.valueOf(l.getAnioPublicacion()).contains(busqueda);
        return l -> false;
    }

    public List<Libro> buscarCombinada(String titulo, String autor, String isbn,
                                        String genero, String categoria, String editorial, Integer anio) {
        return buscarCombinada(titulo, autor, isbn, genero, categoria, editorial, anio, false);
    }

    public List<Libro> buscarCombinada(String titulo, String autor, String isbn,
                                        String genero, String categoria, String editorial, Integer anio, boolean incluirBajas) {
        return catalogoLibros.values().stream()
            .filter(l -> incluirBajas || !"BAJA".equals(l.getEstado()))
            .filter(coincide(Libro::getTitulo, titulo))
            .filter(coincide(Libro::getAutor, autor))
            .filter(coincide(Libro::getIsbn, isbn))
            .filter(coincide(Libro::getGenero, genero))
            .filter(coincide(Libro::getCategoria, categoria))
            .filter(coincide(Libro::getEditorial, editorial))
            .filter(l -> anio == null || l.getAnioPublicacion() == anio)
            .collect(Collectors.toList());
    }

    private Predicate<Libro> coincide(Function<Libro, String> getter, String valor) {
        return l -> valor == null || valor.isEmpty() || contiene(getter.apply(l), valor.toLowerCase());
    }

    public void ordenarPorRelevancia(List<Libro> libros, String texto) {
        String busqueda = texto.toLowerCase();
        libros.sort(Comparator.comparingInt(l -> -calcularRelevancia(l, busqueda)));
    }

    private int calcularRelevancia(Libro libro, String busqueda) {
        int score = 0;
        score += puntuarCampo(libro.getTitulo(), busqueda, 100, 50);
        score += puntuarCampo(libro.getAutor(), busqueda, 80, 40);
        score += puntuarCampo(libro.getIsbn(), busqueda, 90, 45);
        score += contiene(libro.getGenero(), busqueda) ? 20 : 0;
        score += contiene(libro.getCategoria(), busqueda) ? 20 : 0;
        score += contiene(libro.getEditorial(), busqueda) ? 15 : 0;
        return score;
    }

    private int puntuarCampo(String campo, String busqueda, int exacto, int parcial) {
        if (igualExacto(campo, busqueda)) return exacto;
        if (contiene(campo, busqueda)) return parcial;
        return 0;
    }

    // ============ Utilidades ============
    private boolean contiene(String campo, String busqueda) {
        return campo != null && campo.toLowerCase().contains(busqueda);
    }

    private boolean igualExacto(String campo, String busqueda) {
        return campo != null && campo.equalsIgnoreCase(busqueda);
    }

    private String defaultIfBlank(String valor, String defecto) {
        return (valor == null || valor.isEmpty()) ? defecto : valor;
    }

    private BufferedWriter newWriter(String archivo) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
    }

    private BufferedReader newReader(String archivo) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8));
    }

    // ============ Validaciones privadas ============
    private void validarLibroNuevo(Libro libro) {
        if (libro == null) throw new IllegalArgumentException("El libro no puede ser nulo.");
        if (!Libro.validarISBN(libro.getIsbn())) throw new IllegalArgumentException("ISBN con formato inválido.");
        if (catalogoLibros.containsKey(libro.getIsbn())) throw new IllegalArgumentException("El ISBN ya existe en el catálogo.");
    }

    private void validarLibroActualizado(String isbnOriginal, Libro actualizado) {
        if (actualizado == null) throw new IllegalArgumentException("El libro no puede ser nulo.");
        if (!Libro.validarISBN(actualizado.getIsbn())) throw new IllegalArgumentException("ISBN con formato inválido.");
        if (!isbnOriginal.equalsIgnoreCase(actualizado.getIsbn()) && catalogoLibros.containsKey(actualizado.getIsbn())) {
            throw new IllegalArgumentException("El nuevo ISBN ya existe en otro libro.");
        }
    }

    // ============ Stub de préstamos ============
    public static class PrestamoService {
        private static final List<String> prestamosSimulados = new ArrayList<>();
        public boolean tienePrestamosActivosOHistoricos(String isbn) { return prestamosSimulados.contains(isbn); }
        public void registrarPrestamo(String isbn) { prestamosSimulados.add(isbn); }
        public void devolverPrestamo(String isbn) { prestamosSimulados.remove(isbn); }
    }
}