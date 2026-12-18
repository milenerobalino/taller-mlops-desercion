package mlops;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Regresión logística entrenada con descenso de gradiente.
 * Aprende un peso por característica: un peso positivo aumenta el riesgo
 * de deserción y uno negativo lo reduce.
 * No necesitas modificar esta clase en el taller.
 */
public class RegresionLogistica implements Modelo {

    private final int iteraciones;
    private final double tasaAprendizaje;
    private double[] medias;
    private double[] desviaciones;
    private double[] pesos;
    private double sesgo;

    public RegresionLogistica(int iteraciones, double tasaAprendizaje) {
        this.iteraciones = iteraciones;
        this.tasaAprendizaje = tasaAprendizaje;
    }

    @Override
    public void entrenar(List<Registro> datos) {
        int n = datos.size();
        int k = Registro.NOMBRES.length;
        medias = new double[k];
        desviaciones = new double[k];
        double[][] x = new double[n][];
        for (int i = 0; i < n; i++) {
            x[i] = datos.get(i).caracteristicas();
            for (int j = 0; j < k; j++) {
                medias[j] += x[i][j] / n;
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < k; j++) {
                desviaciones[j] += Math.pow(x[i][j] - medias[j], 2) / n;
            }
        }
        for (int j = 0; j < k; j++) {
            desviaciones[j] = Math.sqrt(desviaciones[j]);
            if (desviaciones[j] == 0) {
                desviaciones[j] = 1;
            }
        }
        pesos = new double[k];
        sesgo = 0;
        for (int it = 0; it < iteraciones; it++) {
            double[] gradiente = new double[k];
            double gradienteSesgo = 0;
            for (int i = 0; i < n; i++) {
                double[] z = estandarizar(x[i]);
                double error = sigmoide(producto(z)) - datos.get(i).getDeserto();
                for (int j = 0; j < k; j++) {
                    gradiente[j] += error * z[j] / n;
                }
                gradienteSesgo += error / n;
            }
            for (int j = 0; j < k; j++) {
                pesos[j] -= tasaAprendizaje * gradiente[j];
            }
            sesgo -= tasaAprendizaje * gradienteSesgo;
        }
    }

    @Override
    public double probabilidad(Registro r) {
        return sigmoide(producto(estandarizar(r.caracteristicas())));
    }

    @Override
    public String nombre() {
        return "Regresión logística";
    }

    @Override
    public Map<String, String> parametros() {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("tipo", "logistica");
        p.put("iteraciones", String.valueOf(iteraciones));
        p.put("tasa_aprendizaje", String.valueOf(tasaAprendizaje));
        p.put("sesgo", String.valueOf(sesgo));
        for (int j = 0; j < pesos.length; j++) {
            p.put("peso." + Registro.NOMBRES[j], String.valueOf(pesos[j]));
            p.put("media." + Registro.NOMBRES[j], String.valueOf(medias[j]));
            p.put("desviacion." + Registro.NOMBRES[j], String.valueOf(desviaciones[j]));
        }
        return p;
    }

    private double[] estandarizar(double[] x) {
        double[] z = new double[x.length];
        for (int j = 0; j < x.length; j++) {
            z[j] = (x[j] - medias[j]) / desviaciones[j];
        }
        return z;
    }

    private double producto(double[] z) {
        double s = sesgo;
        for (int j = 0; j < z.length; j++) {
            s += pesos[j] * z[j];
        }
        return s;
    }

    private static double sigmoide(double v) {
        return 1.0 / (1.0 + Math.exp(-v));
    }
}
