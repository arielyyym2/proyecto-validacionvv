package com.coyagojoel.bibliotecaapp.modelos;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// === RF-LIB-018 : POI (Excel) - imports específicos, SIN wildcard ===
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// === RF-LIB-018 : OpenPDF (PDF) - imports específicos, SIN wildcard ===
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;                 // <-- Este Font es de OpenPDF
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

// Java standard
import java.io.FileOutputStream;
import java.awt.Color;                        // <-- OpenPDF acepta java.awt.Color

public class ReporteInventario {

    private static final String SEP = "──────────────────────────────────────────────────────────\n";
    private static final String DOBLE_SEP = "══════════════════════════════════════════════════════════\n";

    private final int totalLibros;
    private final int totalDisponibles;
    private final int totalPrestados;
    private final int totalBajas;
    private final int totalEdicionLimitada;
    private final Map<String, Integer> librosPorCategoria;
    private final Map<String, Integer> librosPorEstado;
    private final Map<String, Integer> librosPorGenero;
    private final List<Libro> top10Recientes;
    private final List<Libro> librosBaja;

    public ReporteInventario(List<Libro> libros) {
        this.totalLibros = libros.size();
        this.totalDisponibles = (int) libros.stream().filter(Libro::isDisponible).count();
        this.totalBajas = (int) libros.stream().filter(l -> "BAJA".equals(l.getEstado())).count();
        this.totalEdicionLimitada = (int) libros.stream().filter(Libro::esEdicionLimitada).count();
        this.totalPrestados = (int) libros.stream()
            .filter(l -> !l.isDisponible() && "ACTIVO".equals(l.getEstado()))
            .count();

        this.librosPorCategoria = agruparContando(libros, Libro::getCategoria);
        this.librosPorEstado = agruparContando(libros, Libro::getEstado);
        this.librosPorGenero = agruparContando(libros, Libro::getGenero);

        this.top10Recientes = libros.stream()
            .sorted(Comparator.comparing(Libro::getFechaRegistro, Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(10)
            .collect(Collectors.toList());

        this.librosBaja = libros.stream()
            .filter(l -> "BAJA".equals(l.getEstado()))
            .collect(Collectors.toList());
    }

    private Map<String, Integer> agruparContando(List<Libro> libros, java.util.function.Function<Libro, String> clasificador) {
        return libros.stream().collect(Collectors.groupingBy(
            l -> {
                String val = clasificador.apply(l);
                return (val != null && !val.isEmpty()) ? val : "Sin dato";
            },
            Collectors.summingInt(l -> 1)
        ));
    }

    public String generarTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append(encabezado());
        sb.append(seccionResumen());
        sb.append(seccionMapa("📚 LIBROS POR CATEGORÍA", librosPorCategoria));
        sb.append(seccionMapaSimple("📋 LIBROS POR ESTADO", librosPorEstado));
        sb.append(seccionMapa("🎭 LIBROS POR GÉNERO", librosPorGenero));
        sb.append(seccionTop10());
        sb.append(seccionBajas());
        sb.append(pie());
        return sb.toString();
    }

    private String encabezado() {
        return DOBLE_SEP +
               "           REPORTE DE INVENTARIO DE BIBLIOTECA            \n" +
               DOBLE_SEP + "\n";
    }

    private String seccionResumen() {
        return "📊 RESUMEN GENERAL\n" + SEP +
            fmt("Total de libros registrados", totalLibros) +
            fmt("Libros disponibles", totalDisponibles) +
            fmt("Libros prestados", totalPrestados) +
            fmt("Libros dados de baja", totalBajas) +
            fmt("Ediciones limitadas", totalEdicionLimitada) + "\n";
    }

    private String seccionMapa(String titulo, Map<String, Integer> mapa) {
        StringBuilder sb = new StringBuilder(titulo + "\n" + SEP);
        mapa.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(e -> sb.append(fmt(e.getKey(), e.getValue())));
        return sb.append("\n").toString();
    }

    private String seccionMapaSimple(String titulo, Map<String, Integer> mapa) {
        StringBuilder sb = new StringBuilder(titulo + "\n" + SEP);
        mapa.forEach((k, v) -> sb.append(fmt(k, v)));
        return sb.append("\n").toString();
    }

    private String seccionTop10() {
        StringBuilder sb = new StringBuilder("🆕 10 LIBROS MÁS RECIENTES\n" + SEP);
        top10Recientes.forEach(l -> sb.append(String.format("  [%d] %s - %s (%s)\n",
            l.getId(), l.getTitulo(), l.getAutor(),
            l.getFechaRegistro() != null ? l.getFechaRegistro().toLocalDate() : "N/A")));
        return sb.append("\n").toString();
    }

    private String seccionBajas() {
        if (librosBaja.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("⚠️ LIBROS DADOS DE BAJA (HISTÓRICO)\n" + SEP);
        librosBaja.forEach(l -> sb.append(String.format("  [%d] %s - Motivo: %s\n",
            l.getId(), l.getTitulo(),
            l.getUsuarioModificacion() != null ? l.getUsuarioModificacion() : "N/A")));
        return sb.toString();
    }

    private String pie() {
        return "\n" + DOBLE_SEP +
               "Generado el: " + LocalDateTime.now().toLocalDate() + "\n" +
               DOBLE_SEP;
    }

    private String fmt(String clave, int valor) {
        return String.format("  %-35s %d\n", clave + ":", valor);
    }

    public String generarCSV() {
        StringBuilder sb = new StringBuilder("Tipo,Clave,Valor\n");
        appendResumenCSV(sb);
        appendMapaCSV(sb, "CATEGORIA", librosPorCategoria);
        appendMapaCSV(sb, "ESTADO", librosPorEstado);
        appendMapaCSV(sb, "GENERO", librosPorGenero);
        return sb.toString();
    }

    private void appendResumenCSV(StringBuilder sb) {
        sb.append(csvFila("RESUMEN", "Total Libros", totalLibros));
        sb.append(csvFila("RESUMEN", "Disponibles", totalDisponibles));
        sb.append(csvFila("RESUMEN", "Prestados", totalPrestados));
        sb.append(csvFila("RESUMEN", "Dados de Baja", totalBajas));
        sb.append(csvFila("RESUMEN", "Ediciones Limitadas", totalEdicionLimitada));
    }

    private void appendMapaCSV(StringBuilder sb, String tipo, Map<String, Integer> mapa) {
        mapa.forEach((k, v) -> sb.append(csvFila(tipo, k, v)));
    }

    private String csvFila(String tipo, String clave, int valor) {
        return tipo + "," + clave + "," + valor + "\n";
    }

    // === RF-LIB-018 : Exportación a Excel (.xlsx) ===
    public void generarExcel(String ruta) throws Exception {
        Workbook wb = new XSSFWorkbook();

        // Font de POI: USAR NOMBRE COMPLETO para evitar conflicto con com.lowagie.text.Font
        org.apache.poi.ss.usermodel.Font headerFontPoi = wb.createFont();
        headerFontPoi.setBold(true);

        CellStyle headerStyle = wb.createCellStyle();
        headerStyle.setFont(headerFontPoi);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        org.apache.poi.ss.usermodel.Font titleFontPoi = wb.createFont();
        titleFontPoi.setBold(true);
        titleFontPoi.setFontHeightInPoints((short) 14);

        CellStyle titleStyle = wb.createCellStyle();
        titleStyle.setFont(titleFontPoi);

        // Hoja 1: Resumen
        Sheet hojaResumen = wb.createSheet("Resumen");
        Row row = hojaResumen.createRow(0);
        Cell cell = row.createCell(0);
        cell.setCellValue("Reporte de Inventario - Biblioteca");
        cell.setCellStyle(titleStyle);

        String[][] resumen = {
            {"Total de libros registrados", String.valueOf(totalLibros)},
            {"Libros disponibles", String.valueOf(totalDisponibles)},
            {"Libros prestados", String.valueOf(totalPrestados)},
            {"Libros dados de baja", String.valueOf(totalBajas)},
            {"Ediciones limitadas", String.valueOf(totalEdicionLimitada)}
        };

        for (int i = 0; i < resumen.length; i++) {
            row = hojaResumen.createRow(i + 2);
            row.createCell(0).setCellValue(resumen[i][0]);
            row.createCell(1).setCellValue(Integer.parseInt(resumen[i][1]));
        }
        hojaResumen.autoSizeColumn(0);
        hojaResumen.autoSizeColumn(1);

        // Hojas de mapas
        crearHojaMapaExcel(wb, "Por Categoría", "Categoría", "Cantidad", librosPorCategoria, headerStyle);
        crearHojaMapaExcel(wb, "Por Estado", "Estado", "Cantidad", librosPorEstado, headerStyle);
        crearHojaMapaExcel(wb, "Por Género", "Género", "Cantidad", librosPorGenero, headerStyle);

        // Hoja Top 10
        Sheet hojaTop = wb.createSheet("Top 10 Recientes");
        row = hojaTop.createRow(0);
        String[] colsTop = {"ID", "Título", "Autor", "Fecha Registro"};
        for (int i = 0; i < colsTop.length; i++) {
            cell = row.createCell(i);
            cell.setCellValue(colsTop[i]);
            cell.setCellStyle(headerStyle);
        }
        for (int i = 0; i < top10Recientes.size(); i++) {
            Libro l = top10Recientes.get(i);
            row = hojaTop.createRow(i + 1);
            row.createCell(0).setCellValue(l.getId());
            row.createCell(1).setCellValue(l.getTitulo());
            row.createCell(2).setCellValue(l.getAutor());
            row.createCell(3).setCellValue(l.getFechaRegistro() != null ? l.getFechaRegistro().toLocalDate().toString() : "N/A");
        }
        for (int i = 0; i < colsTop.length; i++) hojaTop.autoSizeColumn(i);

        // Hoja Bajas
        if (!librosBaja.isEmpty()) {
            Sheet hojaBajas = wb.createSheet("Libros de Baja");
            row = hojaBajas.createRow(0);
            String[] colsBaja = {"ID", "Título", "Motivo / Usuario"};
            for (int i = 0; i < colsBaja.length; i++) {
                cell = row.createCell(i);
                cell.setCellValue(colsBaja[i]);
                cell.setCellStyle(headerStyle);
            }
            for (int i = 0; i < librosBaja.size(); i++) {
                Libro l = librosBaja.get(i);
                row = hojaBajas.createRow(i + 1);
                row.createCell(0).setCellValue(l.getId());
                row.createCell(1).setCellValue(l.getTitulo());
                row.createCell(2).setCellValue(nvl(l.getUsuarioModificacion(), "N/A"));
            }
            for (int i = 0; i < colsBaja.length; i++) hojaBajas.autoSizeColumn(i);
        }

        try (FileOutputStream fos = new FileOutputStream(ruta)) {
            wb.write(fos);
        }
        wb.close();
    }

    private void crearHojaMapaExcel(Workbook wb, String nombreHoja, String col1, String col2,
                                    Map<String, Integer> mapa, CellStyle headerStyle) {
        Sheet hoja = wb.createSheet(nombreHoja);
        Row row = hoja.createRow(0);
        Cell cell = row.createCell(0);
        cell.setCellValue(col1);
        cell.setCellStyle(headerStyle);
        cell = row.createCell(1);
        cell.setCellValue(col2);
        cell.setCellStyle(headerStyle);

        int i = 1;
        List<Map.Entry<String, Integer>> ordenado = mapa.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .collect(Collectors.toList());
        for (Map.Entry<String, Integer> e : ordenado) {
            row = hoja.createRow(i++);
            row.createCell(0).setCellValue(e.getKey());
            row.createCell(1).setCellValue(e.getValue());
        }
        hoja.autoSizeColumn(0);
        hoja.autoSizeColumn(1);
    }
    // === FIN RF-LIB-018 Excel ===

    // === RF-LIB-018 : Exportación a PDF ===
    public void generarPDF(String ruta) throws Exception {
        Document doc = new Document(PageSize.A4, 36, 36, 54, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(ruta));
        doc.open();

        // Font de OpenPDF (importado como com.lowagie.text.Font)
        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(0, 51, 102));
        Paragraph title = new Paragraph("Reporte de Inventario de Biblioteca", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        doc.add(title);

        Font normalFont = new Font(Font.HELVETICA, 10);
        Font sectionFont = new Font(Font.HELVETICA, 12, Font.BOLD, new Color(0, 102, 153));
        Font whiteBoldFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);

        doc.add(new Paragraph("Generado el: " + LocalDateTime.now().toLocalDate().toString(), normalFont));
        doc.add(new Paragraph(" "));

        // Resumen
        doc.add(new Paragraph("Resumen General", sectionFont));
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.setSpacingAfter(15);
        addPdfRow(table, "Total de libros registrados", String.valueOf(totalLibros), normalFont);
        addPdfRow(table, "Libros disponibles", String.valueOf(totalDisponibles), normalFont);
        addPdfRow(table, "Libros prestados", String.valueOf(totalPrestados), normalFont);
        addPdfRow(table, "Libros dados de baja", String.valueOf(totalBajas), normalFont);
        addPdfRow(table, "Ediciones limitadas", String.valueOf(totalEdicionLimitada), normalFont);
        doc.add(table);

        // Categorías
        doc.add(new Paragraph("Libros por Categoría", sectionFont));
        doc.add(crearPdfTablaMapa(librosPorCategoria, "Categoría", normalFont, whiteBoldFont));

        // Estado
        doc.add(new Paragraph("Libros por Estado", sectionFont));
        doc.add(crearPdfTablaMapa(librosPorEstado, "Estado", normalFont, whiteBoldFont));

        // Género
        doc.add(new Paragraph("Libros por Género", sectionFont));
        doc.add(crearPdfTablaMapa(librosPorGenero, "Género", normalFont, whiteBoldFont));

        // Top 10
        if (!top10Recientes.isEmpty()) {
            doc.add(new Paragraph("Top 10 Libros Más Recientes", sectionFont));
            PdfPTable topTable = new PdfPTable(new float[]{1, 4, 3, 2});
            topTable.setWidthPercentage(100);
            topTable.setSpacingAfter(15);
            String[] cols = {"ID", "Título", "Autor", "Fecha Reg."};
            for (String c : cols) {
                PdfPCell cell = new PdfPCell(new Phrase(c, whiteBoldFont));
                cell.setBackgroundColor(new Color(0, 102, 153));
                topTable.addCell(cell);
            }
            for (Libro l : top10Recientes) {
                topTable.addCell(new Phrase(String.valueOf(l.getId()), normalFont));
                topTable.addCell(new Phrase(l.getTitulo(), normalFont));
                topTable.addCell(new Phrase(l.getAutor(), normalFont));
                topTable.addCell(new Phrase(l.getFechaRegistro() != null ? l.getFechaRegistro().toLocalDate().toString() : "N/A", normalFont));
            }
            doc.add(topTable);
        }

        // Bajas
        if (!librosBaja.isEmpty()) {
            doc.add(new Paragraph("Libros Dados de Baja", sectionFont));
            PdfPTable bajaTable = new PdfPTable(new float[]{1, 4, 4});
            bajaTable.setWidthPercentage(100);
            String[] cols = {"ID", "Título", "Motivo / Usuario"};
            for (String c : cols) {
                PdfPCell cell = new PdfPCell(new Phrase(c, whiteBoldFont));
                cell.setBackgroundColor(new Color(153, 0, 0));
                bajaTable.addCell(cell);
            }
            for (Libro l : librosBaja) {
                bajaTable.addCell(new Phrase(String.valueOf(l.getId()), normalFont));
                bajaTable.addCell(new Phrase(l.getTitulo(), normalFont));
                bajaTable.addCell(new Phrase(nvl(l.getUsuarioModificacion(), "N/A"), normalFont));
            }
            doc.add(bajaTable);
        }

        doc.close();
    }

    private void addPdfRow(PdfPTable table, String key, String value, Font font) {
        PdfPCell cell1 = new PdfPCell(new Phrase(key, font));
        cell1.setBackgroundColor(new Color(240, 240, 240));
        table.addCell(cell1);
        table.addCell(new Phrase(value, font));
    }

    private PdfPTable crearPdfTablaMapa(Map<String, Integer> mapa, String header, Font font, Font headerFont) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setSpacingAfter(15);
        PdfPCell h1 = new PdfPCell(new Phrase(header, headerFont));
        h1.setBackgroundColor(new Color(0, 102, 153));
        PdfPCell h2 = new PdfPCell(new Phrase("Cantidad", headerFont));
        h2.setBackgroundColor(new Color(0, 102, 153));
        table.addCell(h1); table.addCell(h2);
        mapa.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(e -> {
                table.addCell(new Phrase(e.getKey(), font));
                table.addCell(new Phrase(String.valueOf(e.getValue()), font));
            });
        return table;
    }
    // === FIN RF-LIB-018 PDF ===

    private String nvl(String valor, String defecto) {
        return valor != null ? valor : defecto;
    }

    // Getters
    public int getTotalLibros() { return totalLibros; }
    public int getTotalDisponibles() { return totalDisponibles; }
    public int getTotalPrestados() { return totalPrestados; }
    public int getTotalBajas() { return totalBajas; }
    public Map<String, Integer> getLibrosPorCategoria() { return librosPorCategoria; }
    public Map<String, Integer> getLibrosPorEstado() { return librosPorEstado; }
}