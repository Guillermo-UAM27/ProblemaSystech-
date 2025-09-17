package modelos;

/**
 * Representa un asiento (parte del diagrama UML).
 */
public class Asiento {
    private final int idAsiento;
    private final int numero;
    private boolean ocupado;
    private Estudiante estudiante; // null si libre

    public Asiento(int idAsiento, int numero) {
        this.idAsiento = idAsiento;
        this.numero = numero;
        this.ocupado = false;
    }

    // asigna si está libre; devuelve true si tuvo éxito
    public boolean asignar(Estudiante estudiante) {
        if (!ocupado && estudiante != null) {
            this.estudiante = estudiante;
            this.ocupado = true;
            return true;
        }
        return false;
    }

    // libera el asiento
    public void liberar() {
        this.estudiante = null;
        this.ocupado = false;
    }

    public int getIdAsiento() {
        return idAsiento;
    }

    public int getNumero() {
        return numero;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    @Override
    public String toString() {
        return String.format("Asiento %d [%s]", numero, ocupado ? "ocupado" : "libre");}
}