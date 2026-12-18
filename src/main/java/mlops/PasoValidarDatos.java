package mlops;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * ETAPA 1 · Validar datos (DataOps).
 * Revisa que cada archivo tenga el formato y los rangos esperados.
 * Si encuentra un error, detiene el pipeline: con datos malos no se entrena.
 */
public class PasoValidarDatos {

    public static void main(String[] args) throws Exception {
        Configuracion config = new Configuracion();
        Set<String> archivos = new LinkedHashSet<>(config.lista("datos.entrenamiento"));
        archivos.addAll(config.lista("datos.produccion"));
        Resumen resumen = new Resumen();
        resumen.linea("## Etapa 1 · Validación de datos");
        List<String> errores = new ArrayList<>();
        for (String archivo : archivos) {
            int filas = validar(archivo, errores);
            resumen.linea("- `" + archivo + "`: " + filas + " filas revisadas");
        }
        if (errores.isEmpty()) {
            resumen.linea("**Resultado: datos válidos. El pipeline continúa.**");
            resumen.publicar();
        } else {
            resumen.linea("**Resultado: se encontraron " + errores.size() + " errores. El pipeline se detiene.**");
            for (String e : errores.subList(0, Math.min(errores.size(), 20))) {
                resumen.linea("- " + e);
            }
            resumen.publicar();
            System.exit(1);
        }
    }

    private static int validar(String archivo, List<String> errores) throws Exception {
        Path ruta = Path.of(archivo);
        if (!Files.exists(ruta)) {
            errores.add(archivo + ": el archivo no existe (revisa el nombre en pipeline.properties)");
            return 0;
        }
        List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        if (lineas.isEmpty() || !lineas.get(0).trim().equals(Datos.ENCABEZADO)) {
            errores.add(archivo + " línea 1: el encabezado debe ser " + Datos.ENCABEZADO);
            return 0;
        }
        Set<String> ids = new HashSet<>();
        int filas = 0;
        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (linea.isEmpty()) {
                continue;
            }
            filas++;
            String donde = archivo + " línea " + (i + 1) + ": ";
            String[] c = linea.split(",", -1);
            if (c.length != 6) {
                errores.add(donde + "debe tener 6 columnas y tiene " + c.length);
                continue;
            }
            if (!ids.add(c[0].trim())) {
                errores.add(donde + "el id " + c[0].trim() + " está repetido");
            }
            rango(c[1], 0, 100, "asistencia", donde, errores);
            rango(c[2], 0, 10, "promedio", donde, errores);
            rango(c[3], 0, 80, "horas_estudio", donde, errores);
            binario(c[4], "trabaja", donde, errores);
            binario(c[5], "deserto", donde, errores);
        }
        if (filas < 50) {
            errores.add(archivo + ": tiene " + filas + " filas; se necesitan al menos 50");
        }
        return filas;
    }

    private static void rango(String valor, double min, double max, String col, String donde, List<String> errores) {
        try {
            double v = Double.parseDouble(valor.trim());
            if (v < min || v > max) {
                errores.add(donde + col + " = " + valor.trim() + " está fuera del rango " + (int) min + " a " + (int) max);
            }
        } catch (NumberFormatException e) {
            errores.add(donde + col + " = '" + valor.trim() + "' no es un número");
        }
    }

    private static void binario(String valor, String col, String donde, List<String> errores) {
        String v = valor.trim();
        if (!v.equals("0") && !v.equals("1")) {
            errores.add(donde + col + " debe ser 0 o 1, no '" + v + "'");
        }
    }
}
