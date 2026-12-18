package mlops;

/** Un estudiante: sus características y si desertó (1) o no (0). */
public class Registro {

    private final String id;
    private final double asistencia;     // porcentaje 0-100
    private final double promedio;       // nota 0-10
    private final double horasEstudio;   // horas por semana
    private final int trabaja;           // 1 = trabaja, 0 = no
    private final int deserto;           // 1 = desertó, 0 = continuó

    public Registro(String id, double asistencia, double promedio, double horasEstudio, int trabaja, int deserto) {
        this.id = id;
        this.asistencia = asistencia;
        this.promedio = promedio;
        this.horasEstudio = horasEstudio;
        this.trabaja = trabaja;
        this.deserto = deserto;
    }

    /** Las 4 características que usa el modelo, en orden fijo. */
    public double[] caracteristicas() {
        return new double[] {asistencia, promedio, horasEstudio, trabaja};
    }

    public static final String[] NOMBRES = {"asistencia", "promedio", "horas_estudio", "trabaja"};

    public String getId() { return id; }
    public int getDeserto() { return deserto; }
}
