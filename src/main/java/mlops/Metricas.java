package mlops;

import java.util.List;

/** Calcula qué tan bien predice un modelo sobre un conjunto de datos. */
public class Metricas {

    public final double exactitud;   // % de predicciones correctas
    public final double precision;   // de los que el modelo marcó en riesgo, cuántos desertaron
    public final double sensibilidad; // de los que desertaron, cuántos detectó el modelo
    public final int total;

    public Metricas(Modelo modelo, List<Registro> datos) {
        int vp = 0, vn = 0, fp = 0, fn = 0;
        for (Registro r : datos) {
            int pred = modelo.predecir(r);
            int real = r.getDeserto();
            if (pred == 1 && real == 1) vp++;
            else if (pred == 0 && real == 0) vn++;
            else if (pred == 1) fp++;
            else fn++;
        }
        total = datos.size();
        exactitud = (double) (vp + vn) / total;
        precision = vp + fp == 0 ? 0 : (double) vp / (vp + fp);
        sensibilidad = vp + fn == 0 ? 0 : (double) vp / (vp + fn);
    }

    public static String pct(double v) {
        return String.format(java.util.Locale.US, "%.1f %%", v * 100);
    }
}
