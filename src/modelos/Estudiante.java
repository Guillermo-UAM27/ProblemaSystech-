package modelos;

/**
 * Estudiante del evento.
 */
public class Estudiante {
    private final String nombre;
    private final String apellidos;
    private final String correo;
    private final int cif;
    private final int numRecibo;
    private Asiento asiento;
    private Credencial credencial;

    public Estudiante(String nombre, String apellidos, String correo, int cif, int numRecibo) {
        this.nombre = nombre.trim();
        this.apellidos = apellidos.trim();
        this.correo = correo.trim();
        this.cif = cif;
        this.numRecibo = numRecibo;
    }

    public void seleccionarAsiento(Asiento asiento) {
        if (asiento == null) throw new IllegalArgumentException("Asiento no puede ser null.");
        if (this.asiento != null) {
            // opcional: liberar el anterior
            this.asiento.liberar();
        }
        boolean ok = asiento.asignar(this);
        if (ok) this.asiento = asiento;
        else throw new IllegalStateException("Asiento ya estaba ocupado.");
    }

    public void asignarCredencial(Credencial credencial) {
        this.credencial = credencial;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public int getCif() {
        return cif;
    }

    public int getNumRecibo() {
        return numRecibo;
    }

    public Asiento getAsiento() {
        return asiento;
    }

    public Credencial getCredencial() {
        return credencial;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    @Override
    public String toString() {
        return String.format("%s %s (%s)", nombre, apellidos, correo);
    }
}