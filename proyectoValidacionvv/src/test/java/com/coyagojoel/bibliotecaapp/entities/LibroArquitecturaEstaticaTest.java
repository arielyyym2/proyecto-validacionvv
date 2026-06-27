
package com.coyagojoel.bibliotecaapp.entities;

//Testing de Coyago Zambrano Joel Alejandro

import org.junit.jupiter.api.Test;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test ESTÁTICO: Analiza el código fuente SIN ejecutar la app.
 * Un caso valida que las reglas se cumplen; el otro documenta violaciones conocidas.
 */
public class LibroArquitecturaEstaticaTest {

    private static final String SRC_ROOT = "src/main/java/";
    private static final String PKG = "com/coyagojoel/bibliotecaapp/";

    @Test
    public void testCodigoCumpleReglas() throws Exception {
        System.out.println("[TEST ESTATICO CORRECTO] Verificando buenas prácticas en fuentes...");

        // REGLA: ReporteInventario NO usa imports wildcard (RF-LIB-018)
        File reporte = new File(SRC_ROOT + PKG + "modelos/ReporteInventario.java");
        assertTrue(reporte.exists(), "Fuente no encontrado");

        boolean tieneWildcard = false;
        try (BufferedReader br = new BufferedReader(new FileReader(reporte))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().startsWith("import") && linea.contains(".*;")) {
                    tieneWildcard = true;
                    break;
                }
            }
        }
        assertFalse(tieneWildcard, "No debe haber imports wildcard");
        System.out.println("[TEST ESTATICO CORRECTO] ✓ RF-LIB-018: Imports específicos en ReporteInventario");

        // REGLA: Libro.java es puro modelo (sin Swing/AWT)
        File libro = new File(SRC_ROOT + PKG + "modelos/Libro.java");
        boolean dependeGUI = false;
        try (BufferedReader br = new BufferedReader(new FileReader(libro))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String t = linea.trim();
                if (t.startsWith("import javax.swing") || t.startsWith("import java.awt")) {
                    dependeGUI = true;
                    break;
                }
            }
        }
        assertFalse(dependeGUI, "El modelo no debe depender de GUI");
        System.out.println("[TEST ESTATICO CORRECTO] ✓ Libro.java es puro modelo, sin dependencias Swing/AWT");
    }

    @Test
    public void testCodigoViolacionesDetectadas() throws Exception {
        System.out.println("[TEST ESTATICO INCORRECTO] Buscando violaciones arquitectónicas...");

        // VIOLACIÓN: catalogoLibros es 'public static' (rompe encapsulamiento)
        Class<?> gestorClass = Class.forName("com.coyagojoel.bibliotecaapp.controladores.GestorLibros");
        Field catalogo = gestorClass.getDeclaredField("catalogoLibros");
        int mod = catalogo.getModifiers();

        boolean esPublico = Modifier.isPublic(mod);
        boolean esStatic = Modifier.isStatic(mod);

        System.out.println("[TEST ESTATICO INCORRECTO] ℹ catalogoLibros es public=" + esPublico + ", static=" + esStatic);

        // Documentamos la falla: debería ser private
        if (esPublico && esStatic) {
            System.out.println("[TEST ESTATICO INCORRECTO] ✗ VIOLACIÓN: catalogoLibros es public static. Cualquier clase puede mutar el catálogo.");
        }

        // Fallamos el test para forzar la corrección
        assertFalse(esPublico,
            "catalogoLibros NO debería ser público. Violación grave de encapsulamiento.");

        System.out.println("[TEST ESTATICO INCORRECTO] ✓ (Si llega aquí, la violación fue corregida)");
    }
}