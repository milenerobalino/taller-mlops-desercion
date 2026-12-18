# Taller MLOps · Predicción de deserción estudiantil

Repositorio plantilla del taller de MLOps (Desarrollo y Mantenimiento de Software). Todo está en Java: no se usa Python.

Cada commit en `main` activa el pipeline de `.github/workflows/pipeline-ml.yml`:

1. **Validar datos**: revisa formato y rangos de los CSV (DataOps).
2. **Entrenar y evaluar**: entrena el modelo, lo evalúa con datos que no vio y aplica la puerta de calidad.
3. **Registrar y desplegar**: guarda el modelo aprobado (`modelo-vX`) y publica el predictor en GitHub Pages.
4. **Monitorear producción**: compara los datos del nuevo semestre con los de entrenamiento (drift) y mide el desempeño real.

## Archivos que editarás en el taller

| Archivo | Para qué |
| --- | --- |
| `pipeline.properties` | Versión, tipo de modelo, datos, puerta de calidad y umbral de drift |
| `datos/historico_2025.csv` | Datos con los que se entrena el modelo |
| `datos/produccion_2026A.csv` | Estudiantes del semestre 2026-A (perfil parecido al histórico) |
| `datos/produccion_2026B.csv` | Estudiantes del semestre 2026-B, en modalidad virtual (perfil distinto) |

## Las clases Java

| Clase | Rol |
| --- | --- |
| `Modelo` | Interfaz que cumple todo modelo (polimorfismo) |
| `ModeloBase`, `RegresionLogistica` | Dos implementaciones de `Modelo` |
| `PasoValidarDatos`, `PasoEntrenarEvaluar`, `PasoDesplegar`, `PasoMonitorear` | Una clase por etapa del pipeline |

## Primera vez

1. Pulsa **Use this template → Create a new repository** (público).
2. En tu repositorio: **Settings → Pages → Build and deployment → Source: GitHub Actions**.
3. Ve a **Actions → Pipeline MLOps → Run workflow**.
4. Cuando termine, la URL del predictor aparece en la etapa **3. Registrar y desplegar**.

Los datos son sintéticos y tienen fines educativos.
