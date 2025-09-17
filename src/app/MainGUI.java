package app;

import modelos.*;
import servicios.EventoService;

import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.List;

/**
 * Interfaz gráfica principal: muestra asientos estilo cine según el plano,
 * con registro, credenciales y servicio de comida.
 */
public class MainGUI {
    private final EventoService service;
    private final JFrame frame;
    private final JTextArea logArea;

    public MainGUI(EventoService service) {
        this.service = service;
        frame = new JFrame("🎟 Gestión de Evento - Visual de Asientos");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);
        frame.setLayout(new BorderLayout());

        // Top: escenario
        JLabel stage = new JLabel("MAIN STAGE", JLabel.CENTER);
        stage.setFont(new Font("Arial", Font.BOLD, 22));
        stage.setOpaque(true);
        stage.setBackground(new Color(255, 200, 120));
        stage.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(stage, BorderLayout.NORTH);

        // Panel central dividido en secciones
        JPanel hallPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        hallPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        hallPanel.add(createSectionPanel("Sección A", 1, 60, 6, 10));
        hallPanel.add(createSectionPanel("Sección B", 61, 120, 6, 10));
        hallPanel.add(createSectionPanel("Sección C", 121, 180, 6, 10));

        frame.add(hallPanel, BorderLayout.CENTER);

        // Izquierda: servicio de comida A
        JLabel leftService = new JLabel("<html><center>🍽 Servicio<br>de comida<br>Sección A</center></html>", JLabel.CENTER);
        leftService.setFont(new Font("Arial", Font.PLAIN, 14));
        leftService.setOpaque(true);
        leftService.setBackground(new Color(200, 220, 250));
        leftService.setPreferredSize(new Dimension(120, 0));
        frame.add(leftService, BorderLayout.WEST);

        // Derecha: panel de acciones + log
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(300, 0));

        JPanel actions = new JPanel(new GridLayout(0, 1, 6, 6));
        JButton btnRegister = new JButton("Registrar Estudiante");
        JButton btnGenerate = new JButton("Generar Credencial");
        JButton btnFood = new JButton("Asignar Servicio Comida");
        actions.add(btnRegister);
        actions.add(btnGenerate);
        actions.add(btnFood);
        rightPanel.add(actions, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        rightPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        frame.add(rightPanel, BorderLayout.EAST);

        // Sur: servicio de comida B y C
        JLabel rightService = new JLabel("<html><center>🍽 Servicio<br>de comida<br>Secciones B y C</center></html>", JLabel.CENTER);
        rightService.setFont(new Font("Arial", Font.PLAIN, 14));
        rightService.setOpaque(true);
        rightService.setBackground(new Color(200, 220, 250));
        rightService.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        frame.add(rightService, BorderLayout.SOUTH);

        // Listeners
        btnRegister.addActionListener(e -> showRegisterDialog());
        btnGenerate.addActionListener(e -> showGenerateDialog());
        btnFood.addActionListener(e -> showFoodDialog());

        SwingUtilities.invokeLater(() -> frame.setVisible(true));
    }

    private JPanel createSectionPanel(String title, int start, int end, int rows, int cols) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(title + " (" + start + "-" + end + ")", JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(label, BorderLayout.NORTH);

        JPanel seatsGrid = new JPanel(new GridLayout(rows, cols, 5, 5));
        List<Asiento> asientos = service.getEvento().getAsientos();
        for (Asiento a : asientos) {
            if (a.getNumero() >= start && a.getNumero() <= end) {
                JButton btn = new JButton(String.valueOf(a.getNumero()));
                btn.setOpaque(true);
                btn.setBackground(a.isOcupado() ? Color.RED : Color.GREEN);
                btn.setBorderPainted(true);
                btn.addActionListener(ev -> onSeatClicked(a, btn));
                seatsGrid.add(btn);
            }
        }
        panel.add(seatsGrid, BorderLayout.CENTER);
        return panel;
    }

    private void onSeatClicked(Asiento asiento, JButton btn) {
        if (asiento.isOcupado()) {
            Estudiante e = asiento.getEstudiante();
            JOptionPane.showMessageDialog(frame,
                    "Asiento " + asiento.getNumero() + " ocupado por:\n" +
                            (e == null ? "N/D" : e.getNombreCompleto()),
                    "Asiento ocupado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int resp = JOptionPane.showConfirmDialog(frame,
                "¿Reservar asiento " + asiento.getNumero() + "?",
                "Reservar asiento", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            Estudiante est = promptForStudentData();
            if (est == null) return;
            try {
                service.registrarEstudiante(est.getNombre(), est.getApellidos(),
                        est.getCorreo(), est.getCif(), est.getNumRecibo());
                Estudiante registrado = service.getEvento().getParticipantes()
                        .get(service.getEvento().getParticipantes().size() - 1);
                service.asignarAsiento(registrado, asiento);
                log("Reservado " + asiento + " para " + registrado.getNombreCompleto());
                btn.setBackground(Color.RED);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Estudiante promptForStudentData() {
        JTextField nombre = new JTextField();
        JTextField apellidos = new JTextField();
        JTextField correo = new JTextField();
        JTextField cif = new JTextField();
        JTextField recibo = new JTextField();

        Object[] form = {
                "Nombre:", nombre,
                "Apellidos:", apellidos,
                "Correo:", correo,
                "CIF (número):", cif,
                "Número recibo:", recibo
        };
        int opt = JOptionPane.showConfirmDialog(frame, form, "Datos Estudiante", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return null;
        try {
            String n = nombre.getText().trim();
            String ap = apellidos.getText().trim();
            String em = correo.getText().trim();
            int cifVal = Integer.parseInt(cif.getText().trim());
            int reciboVal = Integer.parseInt(recibo.getText().trim());
            service.validarDatosEstudiante(n, ap, em, cifVal, reciboVal);
            return new Estudiante(n, ap, em, cifVal, reciboVal);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "CIF o recibo deben ser numéricos.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frame, "Datos inválidos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void showRegisterDialog() {
        Estudiante est = promptForStudentData();
        if (est == null) return;
        try {
            service.registrarEstudiante(est.getNombre(), est.getApellidos(), est.getCorreo(), est.getCif(), est.getNumRecibo());
            log("Registrado estudiante: " + est.getNombreCompleto());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error al registrar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showGenerateDialog() {
        List<Estudiante> lista = service.getEvento().getParticipantes();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No hay estudiantes registrados.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Estudiante seleccion = (Estudiante) JOptionPane.showInputDialog(frame,
                "Seleccione estudiante:",
                "Generar credencial",
                JOptionPane.QUESTION_MESSAGE,
                null,
                lista.toArray(), null);
        if (seleccion == null) return;
        String rango = JOptionPane.showInputDialog(frame, "Rango para la credencial (ej. A, B):");
        Credencial cred = service.generarCredencial(seleccion, rango);
        log("Credencial generada: " + cred);
    }

    private void showFoodDialog() {
        List<Estudiante> lista = service.getEvento().getParticipantes();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No hay estudiantes registrados.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Estudiante seleccion = (Estudiante) JOptionPane.showInputDialog(frame,
                "Seleccione estudiante:",
                "Servicio de comida",
                JOptionPane.QUESTION_MESSAGE,
                null,
                lista.toArray(), null);
        if (seleccion == null) return;
        if (seleccion.getCredencial() == null) {
            JOptionPane.showMessageDialog(frame, "El estudiante no tiene credencial. Genera una primero.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ServicioComida svc = new ServicioComida(501);
        int turno = service.getEvento().getParticipantes().indexOf(seleccion) + 1;
        svc.asignarTurno(seleccion.getCredencial(), turno);
        svc.atender(seleccion.getCredencial());
        log("Comida atendida a: " + seleccion.getNombreCompleto() + " (turno " + turno + ")");
    }

    private void log(String msg) {
        logArea.append(msg + "\n");
    }

    public static void main(String[] args) {
        Evento evento = new Evento(101, "Congreso Ingeniería 2025", new Date(), "Auditorio Nacional", 180);
        EventoService service = new EventoService(evento);
        SwingUtilities.invokeLater(() -> new MainGUI(service));
    }
}