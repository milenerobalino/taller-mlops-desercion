package mlops;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Lee pipeline.properties, el archivo que se edita en el taller. */
public class Configuracion {

    private final Properties p = new Properties();

    public Configuracion() throws IOException {
        try (Reader r = Files.newBufferedReader(Path.of("pipeline.properties"), StandardCharsets.UTF_8)) {
            p.load(r);
        }
    }

    public String texto(String clave) {
        String v = p.getProperty(clave);
        if (v == null) {
            throw new IllegalStateException("Falta la clave '" + clave + "' en pipeline.properties");
        }
        return v.trim();
    }

    public double numero(String clave) {
        return Double.parseDouble(texto(clave));
    }

    public int entero(String clave) {
        return Integer.parseInt(texto(clave));
    }

    public List<String> lista(String clave) {
        List<String> l = new ArrayList<>();
        for (String s : texto(clave).split(",")) {
            if (!s.isBlank()) {
                l.add(s.trim());
            }
        }
        return l;
    }

    /** Crea el modelo indicado en modelo.tipo (polimorfismo: ambos son Modelo). */
    public Modelo crearModelo() {
        String tipo = texto("modelo.tipo");
        return switch (tipo) {
            case "logistica" -> new RegresionLogistica(entero("entrenamiento.iteraciones"),
                    numero("entrenamiento.tasa_aprendizaje"));
            case "base" -> new ModeloBase();
            default -> throw new IllegalStateException("modelo.tipo debe ser 'logistica' o 'base', no '" + tipo + "'");
        };
    }
}
