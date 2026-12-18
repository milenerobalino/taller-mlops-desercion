package mlops;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Escribe en la consola y en el resumen visible de GitHub Actions. */
public class Resumen {

    private final StringBuilder md = new StringBuilder();

    public void linea(String texto) {
        System.out.println(texto.replace("**", "").replace("`", ""));
        md.append(texto).append("\n");
    }

    public void tablaMarkdown(String texto) {
        md.append(texto).append("\n");
    }

    public void publicar() throws IOException {
        String destino = System.getenv("GITHUB_STEP_SUMMARY");
        if (destino != null && !destino.isBlank()) {
            Files.writeString(Path.of(destino), md.toString() + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
    }
}
