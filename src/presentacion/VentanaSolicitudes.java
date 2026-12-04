package presentacion;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;

import modelo.Club;
import modelo.Empleado;
import modelo.SolicitudCambioTurno;
import modelo.Turno;

public class VentanaSolicitudes extends JFrame {
    private final Club club;
    private final Empleado empleado;

    public VentanaSolicitudes(Club club, Empleado empleado) {
        this.club = club;
        this.empleado = empleado;
        JPanel p = EstiloEmpleado.vertical();
        EstiloEmpleado.boton(p, "Consultar mis solicitudes", this::consultar);
        EstiloEmpleado.boton(p, "Solicitar cambio de turno", this::solicitar);
        EstiloEmpleado.boton(p, "Volver", this::dispose);
        JFrame f = EstiloEmpleado.ventana("Solicitudes de turno", 600, 390, p);
        copiar(f);
    }

    private void copiar(JFrame f) {
        setTitle(f.getTitle());
        setSize(f.getSize());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(f.getContentPane());
    }

    private void consultar() {
        List<String> l = new ArrayList<>();
        for (SolicitudCambioTurno s : club.getSolicitudes()) if (s.getEmpleado().getCodigo() == empleado.getCodigo()) {
            l.add(s.toString() + (s.getObservacionEvaluacion() == null ? "" : "\nMotivo de evaluación: " + s.getObservacionEvaluacion()));
        }
        EstiloEmpleado.listado(this, "Mis solicitudes", l);
    }

    private void solicitar() {
        Turno t = EstiloEmpleado.elegir(this, "Turno a cambiar", empleado.getTurnos(), Turno::toString);
        String dia = EstiloEmpleado.texto(this, "Nuevo día de la semana");
        LocalTime inicio = EstiloEmpleado.hora(this, "Hora de inicio");
        LocalTime fin = EstiloEmpleado.hora(this, "Hora de fin");
        String motivo = EstiloEmpleado.texto(this, "Motivo del cambio");
        if (!EstiloEmpleado.confirmar(this, "¿Enviar solicitud para el turno seleccionado?"))
            return;
        club.solicitarCambioTurno(empleado.getCodigo(), t, motivo, dia, inicio, fin);
        EstiloEmpleado.ok(this, "Solicitud creada como PENDIENTE. El horario anterior continúa vigente.");
    }
}
