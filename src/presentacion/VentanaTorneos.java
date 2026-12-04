package presentacion;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;

import modelo.Club;
import modelo.Empleado;
import modelo.Entrenador;
import modelo.Equipo;
import modelo.InscripcionTorneo;
import modelo.Torneo;
import modelo.Usuario;

public class VentanaTorneos extends JFrame {
    private final Club club;
    private final Empleado empleado;

    public VentanaTorneos(Club club, Empleado empleado) {
        this.club = club;
        this.empleado = empleado;
        JPanel p = EstiloEmpleado.vertical();
        EstiloEmpleado.boton(p, "Consultar torneos", this::listar);
        EstiloEmpleado.boton(p, "Ver participantes de un torneo", this::inscritos);
        EstiloEmpleado.boton(p, "Consultar mis inscripciones", this::mias);
        EstiloEmpleado.boton(p, "Inscribirme en sencillos", this::individual);
        EstiloEmpleado.boton(p, "Inscribir pareja de dobles", this::pareja);
        EstiloEmpleado.boton(p, "Retirarme de un torneo", this::retirar);
        if (empleado instanceof Entrenador) {
            EstiloEmpleado.boton(p, "Inscribir equipo", this::equipo);
            EstiloEmpleado.boton(p, "Retirar equipo", this::retirarEquipo);
        }
        EstiloEmpleado.boton(p, "Consultar historial de torneo", this::historial);
        EstiloEmpleado.boton(p, "Volver", this::dispose);
        JFrame f = EstiloEmpleado.ventana("Torneos", 670, 580, p);
        setTitle(f.getTitle());
        setSize(f.getSize());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(f.getContentPane());
    }

    private Torneo elegir() {
        return EstiloEmpleado.elegir(this, "Torneo", club.getTorneos(),
                t -> t.getNombre() + " | " + t.getEstado() + " | " + t.getDeporte() + " | " + t.getFecha());
    }

    private void listar() {
        EstiloEmpleado.listado(this, "Torneos", club.consultarTorneos());
    }

    private void inscritos() {
        Torneo t = elegir();
        EstiloEmpleado.listado(this, "Inscritos", club.consultarInscripciones(t));
    }

    private void mias() {
        List<String> l = new ArrayList<>();
        for (InscripcionTorneo i : club.consultarMisInscripciones(empleado.getCodigo()))
            l.add(i.toString());
        EstiloEmpleado.listado(this, "Mis inscripciones", l);
    }

    private void individual() {
        Torneo t = elegir();
        if (!EstiloEmpleado.confirmar(this, "¿Inscribirte en " + t.getNombre() + "?"))
            return;
        EstiloEmpleado.ok(this, "Inscripción registrada: " + club.inscribirJugadorEnTorneo(empleado.getCodigo(), t));
    }

    private void pareja() {
        Torneo t = elegir();
        String login = EstiloEmpleado.texto(this, "Usuario o login de tu pareja");
        Usuario u = null;
        for (Usuario candidato : club.getUsuarios()) if (candidato.getLogin().equals(login)) {
            u = candidato;
            break;
        }
        if (u == null)
            throw new IllegalArgumentException("No existe la persona indicada");
        if (!EstiloEmpleado.confirmar(this, "¿Inscribir pareja con " + u.getNombre() + "?"))
            return;
        EstiloEmpleado.ok(this, "Pareja inscrita: " + club.inscribirParejaEnTorneo(empleado.getCodigo(), u.getCodigo(), t));
    }

    private void retirar() {
        Torneo t = elegir();
        if (EstiloEmpleado.confirmar(this, "¿Retirarte de " + t.getNombre() + "?")) {
            club.retirarDeTorneo(empleado.getCodigo(), t);
            EstiloEmpleado.ok(this, "Inscripción retirada.");
        }
    }

    private void equipo() {
        Torneo t = elegir();
        Equipo e = EstiloEmpleado.elegir(this, "Equipo", club.getEquipos(), Equipo::getNombre);
        if (EstiloEmpleado.confirmar(this, "¿Inscribir equipo " + e.getNombre() + "?"))
            EstiloEmpleado.ok(this, "Equipo inscrito: " + club.inscribirEquipoEnTorneo(empleado.getCodigo(),
            e, t));
    }

    private void retirarEquipo() {
        Torneo t = elegir();
        Equipo e = EstiloEmpleado.elegir(this, "Equipo", club.getEquipos(), Equipo::getNombre);
        if (EstiloEmpleado.confirmar(this, "¿Retirar equipo?")) {
            club.retirarEquipoDeTorneo(empleado.getCodigo(), e, t);
            EstiloEmpleado.ok(this, "Equipo retirado.");
        }
    }

    private void historial() {
        Torneo t = elegir();
        EstiloEmpleado.listado(this, "Historial", club.consultarHistorialTorneo(t));
    }
}
