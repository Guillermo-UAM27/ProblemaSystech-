package servicios;

import modelos.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * Servicio que contiene la lógica de negocio:
 * - registrar estudiantes con validaciones
 * - asignar asientos
 * - generar credenciales
 */
public class EventoService {
    private final Evento evento;
    private final AtomicInteger credencialCounter = new AtomicInteger(1000);
    private final Pattern emailPattern = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$");

    public EventoService(Evento evento) {
        this.evento = evento;
    }

    public Evento getEvento() {
        return evento;
    }

    // Validaciones mínimas
    public void validarDatosEstudiante(String nombre, String apellidos, String correo, int cif, int numRecibo) {
        if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("Nombre vacío");
        if (apellidos == null || apellidos.trim().isEmpty()) throw new IllegalArgumentException("Apellidos vacíos");
        if (correo == null || !emailPattern.matcher(correo.trim()).matches())
            throw new IllegalArgumentException("Correo inválido");
        if (cif <= 0) throw new IllegalArgumentException("CIF inválido");
        if (numRecibo <= 0) throw new IllegalArgumentException("Número de recibo inválido");
    }

    public Estudiante registrarEstudiante(String nombre, String apellidos, String correo, int cif, int numRecibo) {
        validarDatosEstudiante(nombre, apellidos, correo, cif, numRecibo);
        Estudiante e = new Estudiante(nombre, apellidos, correo, cif, numRecibo);
        evento.registrarEstudiante(e);
        return e;
    }

    // busca un asiento por número
    public Optional<Asiento> buscarAsientoPorNumero(int numero) {
        List<Asiento> asientos = evento.getAsientos();
        return asientos.stream().filter(a -> a.getNumero() == numero).findFirst();
    }

    // asigna asiento (si está libre). Lanza excepción si falla.
    public void asignarAsiento(Estudiante estudiante, Asiento asiento) {
        if (estudiante == null) throw new IllegalArgumentException("Estudiante null");
        if (asiento == null) throw new IllegalArgumentException("Asiento null");
        if (asiento.isOcupado()) throw new IllegalStateException("Asiento ya ocupado");
        estudiante.seleccionarAsiento(asiento);
    }

    // genera credencial con id incremental y rango opcional
    public Credencial generarCredencial(Estudiante estudiante, String rango) {
        int id = credencialCounter.incrementAndGet();
        Credencial c = new Credencial(id, estudiante, rango);
        estudiante.asignarCredencial(c);
        return c;
}
}