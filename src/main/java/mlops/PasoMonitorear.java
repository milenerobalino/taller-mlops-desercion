package mlops;

import java.util.List;
import java.util.Locale;

/**
 * ETAPA 4 · Monitorear producción.
 * Compara los datos que llegan en producción con los de entrenamiento:
 * - Drift: ¿cambió el perfil de los estudiantes? (cambio de la media, medido en desviaciones estándar)
 * - Desempeño real: ¿el modelo sigue acertando? (si ya se conoce quién desertó)
 * Si algo se sale del umbral, la etapa termina en rojo como ALERTA: hay que reentrenar.
 */
public class PasoMonitorear {

    public static void main(String[] args) throws Exception {
        Configuracion config = new Configuracion();
        List<String> archEntrenamiento = config.lista("datos.entrenamiento");
        List<String> archProduccion = config.lista("datos.produccion");
        List<Registro> entrenamiento = Datos.leer(archEntrenamiento);
        List<Registro> produccion = Datos.leer(archProduccion);
        double umbral = config.numero("monitoreo.umbral_drift");
        double minima = config.numero("calidad.exactitud_minima");
        ModeloRegistrado modelo = new ModeloRegistrado();

        Resumen r = new Resumen();
        r.linea("## Etapa 4 · Monitoreo de producción");
        r.linea("Modelo en producción: **v" + modelo.dato("version") + "**. Datos de producción: `"
                + String.join(", ", archProduccion) + "` (" + produccion.size() + " estudiantes).");
        r.tablaMarkdown("\n| Característica | Media entrenamiento | Media producción | Cambio (desv. est.) | Estado |\n| --- | --- | --- | --- | --- |");
        boolean alerta = false;
        int k = Registro.NOMBRES.length;
        for (int j = 0; j < k; j++) {
            double[] e = estadisticas(entrenamiento, j);
            double[] p = estadisticas(produccion, j);
            double cambio = Math.abs(p[0] - e[0]) / e[1];
            boolean drift = cambio > umbral;
            alerta |= drift;
            r.linea(String.format(Locale.US, "| %s | %.2f | %.2f | %.2f | %s |", Registro.NOMBRES[j], e[0], p[0],
                    cambio, drift ? "DRIFT" : "OK"));
        }
        r.linea("\nUmbral de drift: " + umbral + " desviaciones estándar.");

        boolean solapados = archEntrenamiento.stream().anyMatch(archProduccion::contains);
        if (solapados) {
            r.linea("Desempeño real: no se calcula, porque estos datos ya se usaron para entrenar el modelo.");
        } else {
            Metricas m = new Metricas(modelo, produccion);
            boolean bajo = m.exactitud < minima;
            alerta |= bajo;
            r.linea("Desempeño real en producción: exactitud **" + Metricas.pct(m.exactitud) + "** (en la etapa de prueba fue "
                    + Metricas.pct(Double.parseDouble(modelo.dato("exactitud"))) + "; mínimo " + Metricas.pct(minima) + ")"
                    + (bajo ? " · BAJO EL MÍNIMO" : " · OK"));
        }

        if (alerta) {
            r.linea("\n**ALERTA: el modelo ya no representa bien a los estudiantes actuales. Se recomienda reentrenar.**");
            r.publicar();
            System.exit(1);
        }
        r.linea("\n**Todo en orden: el modelo sigue siendo adecuado para los datos actuales.**");
        r.publicar();
    }

    /** Devuelve {media, desviación estándar} de la característica j. */
    private static double[] estadisticas(List<Registro> datos, int j) {
        double media = 0;
        for (Registro x : datos) {
            media += x.caracteristicas()[j] / datos.size();
        }
        double var = 0;
        for (Registro x : datos) {
            var += Math.pow(x.caracteristicas()[j] - media, 2) / datos.size();
        }
        double desv = Math.sqrt(var);
        return new double[] {media, desv == 0 ? 1 : desv};
    }
}
