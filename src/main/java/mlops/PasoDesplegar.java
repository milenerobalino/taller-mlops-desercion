package mlops;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * ETAPA 3 · Desplegar.
 * Toma el modelo APROBADO del registro y genera la aplicación de producción:
 * una página web con el predictor y la ficha del modelo.
 * No necesitas modificar esta clase en el taller.
 */
public class PasoDesplegar {

    public static void main(String[] args) throws Exception {
        ModeloRegistrado m = new ModeloRegistrado();
        boolean base = "base".equals(m.dato("tipo"));
        String version = m.dato("version");

        StringBuilder js = new StringBuilder("const MODELO = {tipo:'" + m.dato("tipo") + "'");
        if (base) {
            js.append(", tasa:").append(m.dato("tasa_desercion"));
        } else {
            js.append(", sesgo:").append(m.dato("sesgo")).append(", vars:[");
            for (String n : Registro.NOMBRES) {
                js.append("{id:'").append(n).append("', peso:").append(m.dato("peso." + n))
                  .append(", media:").append(m.dato("media." + n))
                  .append(", desv:").append(m.dato("desviacion." + n)).append("},");
            }
            js.append("]");
        }
        js.append("};");

        StringBuilder pesos = new StringBuilder();
        if (!base) {
            String[] legibles = {"Asistencia (%)", "Promedio (0-10)", "Horas de estudio por semana", "Trabaja"};
            for (int j = 0; j < Registro.NOMBRES.length; j++) {
                double w = Double.parseDouble(m.dato("peso." + Registro.NOMBRES[j]));
                pesos.append("<tr><td>").append(legibles[j]).append("</td><td>")
                     .append(String.format(Locale.US, "%+.2f", w)).append("</td><td>")
                     .append(w > 0 ? "aumenta el riesgo" : "reduce el riesgo").append("</td></tr>");
            }
        } else {
            pesos.append("<tr><td colspan='3'>El modelo base no usa las características: responde siempre igual.</td></tr>");
        }

        String html = """
            <!DOCTYPE html><html lang="es"><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Predictor de deserción v%s</title>
            <style>
             body{font-family:Calibri,Arial,sans-serif;max-width:860px;margin:32px auto;padding:0 16px;color:#111;font-size:18px}
             .version{display:inline-block;background:#2683C6;color:#fff;padding:4px 12px;border-radius:12px;font-weight:bold}
             .caja{background:#DEEBF7;border-radius:10px;padding:16px 20px;margin:20px 0}
             label{display:block;margin-top:10px} input{font-size:18px;padding:4px;width:120px}
             button{margin-top:14px;font-size:18px;padding:8px 18px;background:#2683C6;color:#fff;border:0;border-radius:8px;cursor:pointer}
             #resultado{font-size:22px;font-weight:bold;margin-top:14px}
             table{border-collapse:collapse;width:100%%} th,td{border:1px solid #bbb;padding:6px 10px;text-align:left} th{background:#BDD7EE}
             .nota{color:#555;font-size:15px}
            </style></head><body>
            <h1>Predictor de riesgo de deserción</h1>
            <span class="version">Modelo v%s</span>
            <div class="caja"><h2>Probar el modelo</h2>
             <label>Asistencia (%%) <input id="asistencia" type="number" value="80" min="0" max="100"></label>
             <label>Promedio (0 a 10) <input id="promedio" type="number" value="7" min="0" max="10" step="0.1"></label>
             <label>Horas de estudio por semana <input id="horas_estudio" type="number" value="10" min="0" max="80"></label>
             <label>¿Trabaja? (1 = sí, 0 = no) <input id="trabaja" type="number" value="0" min="0" max="1"></label>
             <button onclick="predecir()">Predecir</button>
             <div id="resultado"></div>
            </div>
            <h2>Ficha del modelo</h2>
            <table>
             <tr><th>Dato</th><th>Valor</th></tr>
             <tr><td>Tipo</td><td>%s</td></tr>
             <tr><td>Versión</td><td>%s</td></tr>
             <tr><td>Entrenado el</td><td>%s (hora de Ecuador)</td></tr>
             <tr><td>Datos de entrenamiento</td><td>%s</td></tr>
             <tr><td>Estudiantes (entrenamiento / prueba)</td><td>%s / %s</td></tr>
             <tr><td>Exactitud en prueba</td><td>%s (mínimo exigido %s)</td></tr>
             <tr><td>Precisión / Sensibilidad</td><td>%s / %s</td></tr>
             <tr><td>Commit</td><td>%s</td></tr>
            </table>
            <h2>¿Qué aprendió el modelo?</h2>
            <table><tr><th>Característica</th><th>Peso</th><th>Efecto</th></tr>%s</table>
            <p class="nota">Datos sintéticos con fines educativos. Un modelo así apoya la decisión de ofrecer tutorías; no reemplaza el criterio de las personas.</p>
            <script>
            %s
            function predecir(){
              let p;
              if (MODELO.tipo === 'base') { p = MODELO.tasa; }
              else {
                let s = MODELO.sesgo;
                for (const v of MODELO.vars) { s += v.peso * (Number(document.getElementById(v.id).value) - v.media) / v.desv; }
                p = 1 / (1 + Math.exp(-s));
              }
              const riesgo = p >= 0.5 ? 'RIESGO ALTO' : 'riesgo bajo';
              document.getElementById('resultado').textContent = riesgo + ' de deserción (' + (p * 100).toFixed(1) + ' %%)';
            }
            </script></body></html>
            """.formatted(version, version, m.nombre(), version, m.dato("fecha"),
                m.dato("datos_entrenamiento").replace(",", ", "), m.dato("n_entrenamiento"), m.dato("n_prueba"),
                Metricas.pct(Double.parseDouble(m.dato("exactitud"))),
                Metricas.pct(Double.parseDouble(m.dato("exactitud_minima"))),
                Metricas.pct(Double.parseDouble(m.dato("precision"))),
                Metricas.pct(Double.parseDouble(m.dato("sensibilidad"))),
                m.dato("commit").length() > 7 ? m.dato("commit").substring(0, 7) : m.dato("commit"),
                pesos, js);

        Path salida = Path.of("salida", "sitio", "index.html");
        Files.createDirectories(salida.getParent());
        Files.writeString(salida, html, StandardCharsets.UTF_8);

        Resumen r = new Resumen();
        r.linea("## Etapa 3 · Despliegue");
        r.linea("Modelo **v" + version + "** (" + m.nombre() + ") publicado en producción.");
        r.publicar();
    }
}
