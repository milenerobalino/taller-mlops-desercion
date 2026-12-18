package mlops;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Lee los archivos CSV de la carpeta datos/. */
public class Datos {

    public static final String ENCABEZADO = "id,asistencia,promedio,horas_estudio,trabaja,deserto";

    public static List<Registro> leer(List<String> archivos) throws IOException {
        List<Registro> todos = new ArrayList<>();
        for (String archivo : archivos) {
            List<String> lineas = Files.readAllLines(Path.of(archivo), StandardCharsets.UTF_8);
            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty()) {
                    continue;
                }
                String[] c = linea.split(",");
                todos.add(new Registro(c[0].trim(), Double.parseDouble(c[1].trim()),
                        Double.parseDouble(c[2].trim()), Double.parseDouble(c[3].trim()),
                        Integer.parseInt(c[4].trim()), Integer.parseInt(c[5].trim())));
            }
        }
        return todos;
    }
}
