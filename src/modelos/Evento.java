package modelos;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Representa un evento y mantiene los asientos / participantes.
 */
public class Evento {
    private final int idEvento;
    private final String nombre;
    private final Date fecha;
    private final String lugar;
    private final List<Estudiante> participantes;
    private final List<Asiento> asientos;

    public Evento(int idEvento, String nombre, Date fecha, String lugar, int totalAsientos) {
        this.idEvento = idEvento;
        this.nombre = nombre;
        this.fecha = new Date(fecha.getTime());
        this.lugar = lugar;
        this.participantes = new ArrayList<>();
        this.asientos = new ArrayList<>(totalAsientos);
        for (int i = 1; i <= totalAsientos; i++) {
            this.asientos.add(new Asiento(i, i)); // idAsiento == numero aquí
        }
    }

    public List<Asiento> getAsientos() {
        return asientos;
    }

    public void registrarEstudiante(Estudiante estudiante) {
        if (estudiante == null) throw new IllegalArgumentException("Estudiante no puede ser null.");
        participantes.add(estudiante);
    }

    public List<Estudiante> getParticipantes() {
        return participantes;
    }

    @Override
    public String toString() {
        return String.format("%s en %s (%s)", nombre, lugar,fecha);
}
}