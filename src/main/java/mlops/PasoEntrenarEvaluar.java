package mlops;

import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

/**
 * ETAPA 2 · Entrenar y evaluar.
 * 1) Separa los datos en entrenamiento y prueba.
 * 2) Entrena el modelo elegido en pipeline.properties.
 * 3) Lo evalúa con datos que NO vio al entrenar.
 * 4) Puerta de calidad: si la exactitud no llega al mínimo, el modelo NO se registra ni se despliega.
 */
public class PasoEntrenarEvaluar {

    public static void main(String[] args) throws Exception {
        Configuracion config = new Configuracion();
        List<String> archivos = config.lista("datos.entrenamiento");
        List<Registro> datos = new ArrayList<>(Datos.leer(archivos));

        Collections.shuffle(datos, new Random(config.entero("entrenamiento.semilla")));
        int nPrueba = datos.size() * config.entero("entrenamiento.porcentaje_prueba") / 100;
        List<Registro> prueba = datos.subList(0, nPrueba);
        List<Registro> entrenamiento = datos.subList(nPrueba, datos.size());

        Modelo modelo = config.crearModelo();
        modelo.entrenar(entrenamiento);
        Metricas m = new Metricas(modelo, prueba);
        double minima = config.numero("calidad.exactitud_minima");
        boolean aprobado = m.exactitud >= minima;
        String version = config.texto("modelo.version");

        Resumen r = new Resumen();
        r.linea("## Etapa 2 · Entrenamiento y evaluación");
        r.linea("Modelo **" + modelo.nombre() + "**, versión **" + version + "**");
        r.linea("Entrenado con " + entrenamiento.size() + " estudiantes y evaluado con " + prueba.size()
                + " que el modelo no vio.");
        r.tablaMarkdown("\n| Métrica | Valor |\n| --- | --- |");
        r.linea("| Exactitud | " + Metricas.pct(m.exactitud) + " |");
        r.linea("| Precisión | " + Metricas.pct(m.precision) + " |");
        r.linea("| Sensibilidad | " + Metricas.pct(m.sensibilidad) + " |");
        r.linea("| Exactitud mínima exigida | " + Metricas.pct(minima) + " |\n");

        if (!aprobado) {
            r.linea("**Puerta de calidad: RECHAZADO.** La exactitud " + Metricas.pct(m.exactitud)
                    + " no alcanza el mínimo " + Metricas.pct(minima) + ". El modelo no se registra ni se despliega;"
                    + " producción conserva el modelo anterior.");
            r.publicar();
            System.exit(1);
        }

        Properties registro = new Properties();
        for (Map.Entry<String, String> e : modelo.parametros().entrySet()) {
            registro.setProperty(e.getKey(), e.getValue());
        }
        registro.setProperty("nombre", modelo.nombre());
        registro.setProperty("version", version);
        registro.setProperty("fecha", ZonedDateTime.now(ZoneId.of("America/Guayaquil"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        registro.setProperty("commit", System.getenv().getOrDefault("GITHUB_SHA", "local"));
        registro.setProperty("datos_entrenamiento", String.join(",", archivos));
        registro.setProperty("n_entrenamiento", String.valueOf(entrenamiento.size()));
        registro.setProperty("n_prueba", String.valueOf(prueba.size()));
        registro.setProperty("exactitud", String.format(Locale.US, "%.4f", m.exactitud));
        registro.setProperty("precision", String.format(Locale.US, "%.4f", m.precision));
        registro.setProperty("sensibilidad", String.format(Locale.US, "%.4f", m.sensibilidad));
        registro.setProperty("exactitud_minima", String.valueOf(minima));
        Files.createDirectories(ModeloRegistrado.ARCHIVO.getParent());
        try (Writer w = Files.newBufferedWriter(ModeloRegistrado.ARCHIVO, StandardCharsets.UTF_8)) {
            registro.store(w, "Registro del modelo v" + version);
        }
        r.linea("**Puerta de calidad: APROBADO.** Modelo guardado en el registro como versión " + version + ".");
        r.publicar();
    }
}
