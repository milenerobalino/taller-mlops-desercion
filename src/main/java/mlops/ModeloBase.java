package mlops;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Modelo de referencia (baseline): ignora las características y
 * siempre responde con la clase más frecuente en el entrenamiento.
 * Sirve para saber si un modelo "de verdad" aporta algo.
 */
public class ModeloBase implements Modelo {

    private double tasaDesercion;

    @Override
    public void entrenar(List<Registro> datos) {
        double suma = 0;
        for (Registro r : datos) {
            suma += r.getDeserto();
        }
        tasaDesercion = suma / datos.size();
    }

    @Override
    public double probabilidad(Registro r) {
        return tasaDesercion;
    }

    @Override
    public String nombre() {
        return "Modelo base (clase mayoritaria)";
    }

    @Override
    public Map<String, String> parametros() {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("tipo", "base");
        p.put("tasa_desercion", String.valueOf(tasaDesercion));
        return p;
    }
}
