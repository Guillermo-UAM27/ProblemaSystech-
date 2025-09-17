package modelos;

/**
 * Credencial generada por el Evento para un Estudiante.
 */
public class Credencial {
    private final int idCredencial;
    private final Estudiante estudiante;
    private final String rango; // opcional, ej. "A", "B"

    public Credencial(int idCredencial, Estudiante estudiante, String rango) {
        this.idCredencial = idCredencial;
        this.estudiante = estudiante;
        this.rango = rango;
    }

    public int getIdCredencial() {
        return idCredencial;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public String getRango() {
        return rango;
    }

    @Override
    public String toString() {
        return String.format("Credencial #%d [%s] -> %s", idCredencial, rango == null ? "-" : rango,
                estudiante == null ? "N/A" : estudiante.getNombreCompleto());
    }
}