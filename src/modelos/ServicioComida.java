package modelos;

/**
 * Servicio de comida que atiende credenciales.
 */
public class ServicioComida {
    private final int idServicio;

    public ServicioComida(int idServicio) {
        this.idServicio = idServicio;
    }

    // Asigna turno (ejemplo simple) y devuelve número de turno
    public int asignarTurno(Credencial credencial, int turno) {
        System.out.printf("Servicio %d: asignado turno %d a %s%n", idServicio, turno, credencial);
        return turno;
    }

    public void atender(Credencial credencial) {
        System.out.printf("Servicio %d: atendiendo a %s%n", idServicio,
                credencial.getEstudiante().getNombreCompleto());
    }

    public int getIdServicio() {
        return idServicio;
}
}