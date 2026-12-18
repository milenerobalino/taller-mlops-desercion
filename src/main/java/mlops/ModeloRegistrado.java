package mlops;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Un modelo ya entrenado, leído desde el registro (salida/modelo.properties).
 * Así producción y monitoreo usan EXACTAMENTE el modelo aprobado, sin reentrenar.
 */
public class ModeloRegistrado implements Modelo {

    public static final Path ARCHIVO = Path.of("salida", "modelo.properties");
    private final Properties p = new Properties();

    public ModeloRegistrado() throws IOException {
        try (Reader r = Files.newBufferedReader(ARCHIVO, StandardCharsets.UTF_8)) {
            p.load(r);
        }
    }

    public String dato(String clave) {
        return p.getProperty(clave, "");
    }

    private double num(String clave) {
        return Double.parseDouble(p.getProperty(clave));
    }

    @Override
    public void entrenar(List<Registro> datos) {
        throw new UnsupportedOperationException("Un modelo registrado no se reentrena: se entrena uno nuevo");
    }

    @Override
    public double probabilidad(Registro r) {
        if ("base".equals(p.getProperty("tipo"))) {
            return num("tasa_desercion");
        }
        double s = num("sesgo");
        double[] x = r.caracteristicas();
        for (int j = 0; j < x.length; j++) {
            String n = Registro.NOMBRES[j];
            s += num("peso." + n) * (x[j] - num("media." + n)) / num("desviacion." + n);
        }
        return 1.0 / (1.0 + Math.exp(-s));
    }

    @Override
    public String nombre() {
        return p.getProperty("nombre");
    }

    @Override
    public Map<String, String> parametros() {
        Map<String, String> m = new LinkedHashMap<>();
        for (String k : p.stringPropertyNames()) {
            m.put(k, p.getProperty(k));
        }
        return m;
    }
}
