package mlops;

import java.util.List;
import java.util.Map;

/**
 * Contrato que cumple cualquier modelo del pipeline (polimorfismo).
 * El pipeline no sabe qué modelo concreto usa: solo llama a estos métodos.
 */
public interface Modelo {

    /** Aprende a partir de los datos de entrenamiento. */
    void entrenar(List<Registro> datos);

    /** Probabilidad (0 a 1) de que el estudiante deserte. */
    double probabilidad(Registro r);

    /** Predicción final: 1 si la probabilidad es al menos 0.5. */
    default int predecir(Registro r) {
        return probabilidad(r) >= 0.5 ? 1 : 0;
    }

    /** Nombre legible del modelo. */
    String nombre();

    /** Lo aprendido (para guardarlo en el registro de modelos). */
    Map<String, String> parametros();
}
