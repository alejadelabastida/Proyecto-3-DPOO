package presentacion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;

import modelo.Asistencia;
import modelo.Club;
import modelo.Competencia;
import modelo.Convocatoria;
import modelo.Deporte;
import modelo.Empleado;
import modelo.Entrenador;
import modelo.Equipo;
import modelo.EstadisticaPartido;
import modelo.InscripcionDisciplina;
import modelo.InscripcionEquipo;
import modelo.Instalacion;
import modelo.Jugador;
import modelo.Partido;
import modelo.PartidoCompeticion;
import modelo.PartidoInterno;
import modelo.PartidoPractica;
import modelo.SesionEntrenamiento;
import modelo.Socio;
import modelo.Usuario;

/** Las nueve operaciones de gestión deportiva mediante Swing. */
public class VentanaGestionDeportiva extends JFrame {
    private final Club club;
    private final Entrenador entrenador;

    public VentanaGestionDeportiva(Club club, Empleado empleado) {
        if (!(empleado instanceof Entrenador))
            throw new IllegalArgumentException("Solo entrenadores");
        this.club = club;
        this.entrenador = (Entrenador) empleado;
        JPanel p = EstiloEmpleado.vertical();
        EstiloEmpleado.boton(p, "1. Organizar entrenamiento", this::organizar);
        EstiloEmpleado.boton(p, "2. Registrar asistencia y evaluación", this::asistencia);
        EstiloEmpleado.boton(p, "3. Programar partido interno", this::programar);
        EstiloEmpleado.boton(p, "4. Definir alineación", this::alineacion);
        EstiloEmpleado.boton(p, "5. Registrar resultado de partido interno", this::resultadoInterno);
        EstiloEmpleado.boton(p, "6. Registrar estadísticas y tarjetas", this::estadisticas);
        EstiloEmpleado.boton(p, "7. Registrar resultado de competencia", this::competencia);
        EstiloEmpleado.boton(p, "8. Registrar resultado de práctica", this::practica);
        EstiloEmpleado.boton(p, "9. Consultar mis sesiones", this::sesiones);
        EstiloEmpleado.boton(p, "Volver al menú", this::dispose);
        JFrame f = EstiloEmpleado.ventana("Gestión deportiva", 670, 650, p);
        setTitle(f.getTitle());
        setSize(f.getSize());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(f.getContentPane());
    }

    private int codigo() {
        return entrenador.getCodigo();
    }

    private List<SesionEntrenamiento> misSesiones(boolean terminadas) {
        List<SesionEntrenamiento> l = new ArrayList<>();
        for (SesionEntrenamiento s : club.getSesiones())
            if (s.getEntrenador().getCodigo() == codigo() && (!terminadas || s.haTerminado()))
                l.add(s);
        return l;
    }

    private void sesiones() {
        List<String> l = new ArrayList<>();
        for (SesionEntrenamiento s : misSesiones(false))
            l.add(s.toString());
        EstiloEmpleado.listado(this, "Mis sesiones", l);
    }

    private void organizar() {
        List<Instalacion> instalaciones = new ArrayList<>();
        for (Instalacion i : club.getInstalaciones())
            if (i.getDisciplina() == Deporte.TENIS || i.getDisciplina() == Deporte.PADEL || i.getDisciplina() == Deporte.TENIS_DE_MESA)
                instalaciones.add(i);
        Instalacion i = EstiloEmpleado.elegir(this, "Instalación de academia", instalaciones, x -> x.getNombre() + " | " + x.getDisciplina());
        LocalDate fecha = EstiloEmpleado.fecha(this, "Fecha de entrenamiento");
        LocalTime hora = EstiloEmpleado.hora(this, "Hora de inicio");
        int duracion = EstiloEmpleado.rango(this, "Duración en minutos", 1, 480);
        List<Socio> elegibles = new ArrayList<>();
        for (Usuario u : club.getUsuarios()) if (u instanceof Socio) {
            Socio socio = (Socio) u;
            for (InscripcionDisciplina d : socio.getInscripciones()) if (d.getDisciplina() == i.getDisciplina()) {
                elegibles.add(socio);
                break;
            }
        }
        List<Socio> convocados = EstiloEmpleado.elegirVarios(this, "Convocados", elegibles, Socio::getNombre);
        if (!EstiloEmpleado.confirmar(this, "Crear entrenamiento para " + convocados.size() + " convocados?"))
            return;
        SesionEntrenamiento sesion = club.organizarSesion(codigo(), i, fecha, hora, duracion, convocados);
        EstiloEmpleado.ok(this, "Entrenamiento creado:\n" + sesion);
    }

    private void asistencia() {
        SesionEntrenamiento s = EstiloEmpleado.elegir(this, "Sesión finalizada", misSesiones(true), SesionEntrenamiento::toString);
        List<Convocatoria> pendientes = new ArrayList<>();
        for (Convocatoria c : s.getConvocatorias())
            if (c.getAsistencia() == null)
                pendientes.add(c);
        Convocatoria c = EstiloEmpleado.elegir(this, "Convocado pendiente", pendientes, x -> x.getSocio().getNombre());
        Asistencia a = EstiloEmpleado.elegir(this, "Asistencia", Arrays.asList(Asistencia.values()), Asistencia::name);
        int nota = 0;
        String comentario = null;
        if (a != Asistencia.FALTO && EstiloEmpleado.confirmar(this, "¿Registrar evaluación?")) {
            nota = EstiloEmpleado.rango(this, "Nota (1 a 5)", 1, 5);
            comentario = EstiloEmpleado.texto(this, "Comentario");
        }
        if (!EstiloEmpleado.confirmar(this, "¿Registrar asistencia?"))
            return;
        club.registrarAsistencia(codigo(), s, c.getSocio(), a, nota, comentario);
        EstiloEmpleado.ok(this, "Asistencia registrada.");
    }

    private PartidoInterno seleccionarInterno(int modo) {
        List<PartidoInterno> partidos = new ArrayList<>();
        for (Partido p : club.getPartidos()) if (p instanceof PartidoInterno) {
            PartidoInterno i = (PartidoInterno) p;
            if (i.getCodigoEntrenadorResponsable() != codigo())
                continue;
            if (modo == 0 && i.tieneResultado())
                continue; // pendiente de alineación
            if (modo == 1 && (i.tieneResultado() || i.getFecha().isAfter(LocalDate.now())))
                continue;
            if (modo == 2 && !i.tieneResultado())
                continue;
            partidos.add(i);
        }
        return EstiloEmpleado.elegir(this, "Partido interno", partidos,
                p -> p.getEquipo1().getNombre() + " vs " + p.getEquipo2().getNombre() + " | " + p.getFecha());
    }

    private void programar() {
        Equipo local = EstiloEmpleado.elegir(this, "Equipo local", club.getEquipos(),
                x -> x.getNombre() + " - " + x.getDeporte() + " - " + x.getCategoria());
        Equipo visitante = EstiloEmpleado.elegir(this, "Equipo visitante", club.getEquipos(),
                x -> x.getNombre() + " - " + x.getDeporte() + " - " + x.getCategoria());
        LocalDate fecha = EstiloEmpleado.fecha(this, "Fecha futura del partido");
        if (!EstiloEmpleado.confirmar(this, "¿Programar " + local.getNombre() + " vs " + visitante.getNombre() + "?"))
            return;
        PartidoInterno partido = club.programarPartidoInterno(codigo(), local, visitante, fecha);
        EstiloEmpleado.ok(this, "Partido programado:\n" + partido.getFecha());
    }

    private void alineacion() {
        PartidoInterno p = seleccionarInterno(0);
        Equipo e = EstiloEmpleado.elegir(this, "Elegir equipo", Arrays.asList(p.getEquipo1(), p.getEquipo2()), Equipo::getNombre);
        List<Jugador> habilitados = new ArrayList<>();
        for (Jugador j : e.getJugadores())
            if (!j.estaSuspendido())
                habilitados.add(j);
        List<Jugador> jugadores = EstiloEmpleado.elegirVarios(this, "Jugadores alineados", habilitados,
                j -> j.getNombre() + " #" + j.getNumeroCamiseta());
        if (!EstiloEmpleado.confirmar(this, "¿Guardar alineación de " + jugadores.size() + " jugadores?"))
            return;
        club.definirAlineacionInterna(codigo(), p, e, jugadores);
        EstiloEmpleado.ok(this, "Alineación guardada.");
    }

    private void resultadoInterno() {
        PartidoInterno p = seleccionarInterno(1);
        int local = EstiloEmpleado.rango(this, "Marcador de " + p.getEquipo1().getNombre(), 0, 999);
        int visitante = EstiloEmpleado.rango(this, "Marcador de " + p.getEquipo2().getNombre(), 0, 999);
        if (!EstiloEmpleado.confirmar(this, "¿Registrar marcador " + local + " - " + visitante + "?"))
            return;
        club.registrarResultadoInterno(codigo(), p, local, visitante);
        EstiloEmpleado.ok(this, "Resultado registrado.");
    }

    private void estadisticas() {
        PartidoInterno p = seleccionarInterno(2);
        List<Jugador> jugadores = new ArrayList<>();
        jugadores.addAll(p.getAlineacionLocal());
        jugadores.addAll(p.getAlineacionVisitante());
        List<Jugador> pendientes = new ArrayList<>();
        for (Jugador j : jugadores) {
            boolean listo = false;
            for (EstadisticaPartido e : p.getEstadisticas())
                if (e.getJugador() == j)
                    listo = true;
            if (!listo)
                pendientes.add(j);
        }
        Jugador j = EstiloEmpleado.elegir(this, "Jugador sin estadísticas", pendientes, Jugador::getNombre);
        Map<String, Integer> valores = new HashMap<>();
        if (p.getDeporte() == Deporte.FUTBOL) {
            valores.put("goles", EstiloEmpleado.rango(this, "Goles", 0, 999));
            valores.put("asistencias", EstiloEmpleado.rango(this, "Asistencias", 0, 999));
            valores.put("tarjetasAmarillas", EstiloEmpleado.rango(this, "Tarjetas amarillas", 0, 2));
            valores.put("tarjetasRojas", EstiloEmpleado.rango(this, "Tarjetas rojas", 0, 1));
        } else if (p.getDeporte() == Deporte.BALONCESTO) {
            valores.put("puntos", EstiloEmpleado.rango(this, "Puntos", 0, 999));
            valores.put("rebotes", EstiloEmpleado.rango(this, "Rebotes", 0, 999));
        } else if (p.getDeporte() == Deporte.VOLEIBOL) {
            valores.put("aces", EstiloEmpleado.rango(this, "Aces", 0, 999));
            valores.put("bloqueos", EstiloEmpleado.rango(this, "Bloqueos", 0, 999));
        } else {
            EstiloEmpleado.ok(this, "Deporte no compatible.");
            return;
        }
        if (!EstiloEmpleado.confirmar(this, "¿Registrar estadísticas para " + j.getNombre() + "?"))
            return;
        Map<Jugador, Map<String, Integer >> mapa = new HashMap<>();
        mapa.put(j, valores);
        club.registrarEstadisticasPartidoInterno(codigo(), p, mapa);
        EstiloEmpleado.ok(this, "Estadísticas registradas.");
    }

    private void competencia() {
        List<InscripcionEquipo> inscripciones = new ArrayList<>();
        for (Competencia c : club.getCompetencias())
            inscripciones.addAll(c.getInscripciones());
        InscripcionEquipo i = EstiloEmpleado.elegir(this, "Inscripción", inscripciones,
                x -> x.getEquipo().getNombre() + " - " + x.getCompetencia().getNombre());
        String rival = EstiloEmpleado.texto(this, "Institución rival");
        String lugar = EstiloEmpleado.texto(this, "Escenario");
        LocalDate fecha = EstiloEmpleado.fecha(this, "Fecha del partido (no futura)");
        int favor = EstiloEmpleado.rango(this, "Marcador del club", 0, 999);
        int contra = EstiloEmpleado.rango(this, "Marcador rival", 0, 999);
        if (!EstiloEmpleado.confirmar(this, "¿Registrar resultado de competencia?"))
            return;
        PartidoCompeticion p = club.registrarPartidoCompeticion(codigo(), i, rival, lugar, fecha, favor, contra, null);
        EstiloEmpleado.ok(this, "Resultado registrado ante " + p.getInstitucionRival() + ". Puntos: " + i.getPuntos());
    }

    private void practica() {
        List<PartidoPractica> disponibles = new ArrayList<>();
        for (Partido p : club.getPartidos()) if (p instanceof PartidoPractica) {
            PartidoPractica x = (PartidoPractica) p;
            if (!x.resuelto() && !x.getFecha().isAfter(LocalDate.now()))
                disponibles.add(x);
        }
        PartidoPractica p = EstiloEmpleado.elegir(this, "Práctica pendiente", disponibles,
                x -> x.getDeporte() + " - " + x.getModalidad() + " - " + x.getFecha());
        Map<InscripcionDisciplina, Map<String, Integer >> mapa = new HashMap<>();
        for (InscripcionDisciplina i : p.getParticipantes()) {
            String nombre = i.getSocio().getNombre();
            Map<String, Integer> v = new HashMap<>();
            v.put("sets", EstiloEmpleado.rango(this, nombre + " - Sets ganados", 0, 5));
            if (p.getDeporte() == Deporte.TENIS_DE_MESA)
                v.put("puntosTotales", EstiloEmpleado.rango(this, nombre + " - Puntos totales", 0, 999));
            else {
                v.put("games", EstiloEmpleado.rango(this, nombre + " - Games ganados", 0, 99));
                v.put("aces", EstiloEmpleado.rango(this, nombre + " - Aces", 0, 999));
                v.put("erroresNoForzados", EstiloEmpleado.rango(this, nombre + " - Errores no forzados", 0, 999));
            }
            mapa.put(i, v);
        }
        if (!EstiloEmpleado.confirmar(this, "¿Registrar resultado y actualizar ranking?"))
            return;
        club.registrarPractica(p, mapa);
        EstiloEmpleado.ok(this, "Práctica registrada.");
    }
}
