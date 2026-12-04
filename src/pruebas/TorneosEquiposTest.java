package pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import consola.DatosBase;
import modelo.Bono;
import modelo.Categoria;
import modelo.Club;
import modelo.Deporte;
import modelo.Entrenador;
import modelo.EncuentroTorneo;
import modelo.Equipo;
import modelo.EstadoTorneo;
import modelo.InscripcionDisciplina;
import modelo.Jugador;
import modelo.Modalidad;
import modelo.Nivel;
import modelo.ReglaNegocioException;
import modelo.Socio;
import modelo.TipoTorneo;
import modelo.Torneo;

public class TorneosEquiposTest {

    private Club club;
    private Equipo halcones;
    private Equipo aguilas;

    @BeforeEach
    void preparar() {
        club = new Club();
        DatosBase.cargar(club);
        halcones = crearEquipo("Halcones", 300);
        aguilas = crearEquipo("Aguilas", 400);
    }

    private Equipo crearEquipo(String nombre, int primerCodigo) {
        Equipo equipo = new Equipo(nombre, Deporte.FUTBOL, Categoria.SUB_15, 12);
        for (int i = 0; i < 7; i++) {
            Jugador jugador = new Jugador(primerCodigo + i, "J" + i, nombre, "j" + nombre + i, "1234",
                    LocalDate.of(2012, 1, 1 + i), "Defensa", i + 1);
            equipo.inscribirJugador(jugador);
            club.getUsuarios().add(jugador);
        }
        equipo.setEntrenadorResponsable((Entrenador) DatosBase.usuario(club, DatosBase.ENTRENADOR1));
        club.getEquipos().add(equipo);
        return equipo;
    }

    private Torneo torneoDeEquiposEnCurso(TipoTorneo tipo, double tarifa) {
        Torneo torneo = club.crearTorneo(DatosBase.ADMIN, "Copa Futbol", tipo, Deporte.FUTBOL,
                Categoria.SUB_15, null, null, 4, tarifa, LocalDate.now().plusDays(14));
        club.inscribirEquipoEnTorneo(DatosBase.ENTRENADOR1, halcones, torneo);
        club.inscribirEquipoEnTorneo(DatosBase.ENTRENADOR1, aguilas, torneo);
        club.iniciarTorneo(DatosBase.ADMIN, torneo);
        return torneo;
    }

    // ---------- Finalizar solo con todos los encuentros jugados ----------

    @Test
    void noSePuedeFinalizarConEncuentrosPendientes() {
        Torneo torneo = torneoDeEquiposEnCurso(TipoTorneo.RECREATIVO, 0);

        assertThrows(ReglaNegocioException.class, () -> club.finalizarTorneo(DatosBase.ADMIN, torneo));

        assertEquals(EstadoTorneo.EN_CURSO, torneo.getEstado());
        assertTrue(club.getBonos().isEmpty());
    }

    @Test
    void conEncuentrosPendientesNoSeRepartenPremios() {
        Torneo torneo = torneoDeEquiposEnCurso(TipoTorneo.COMPETITIVO, 100000);

        assertThrows(ReglaNegocioException.class, () -> club.finalizarTorneo(DatosBase.ADMIN, torneo));

        Jugador jugador = halcones.getJugadores().get(0);
        assertEquals(0.0, torneo.premioEfectivoDe(jugador), 0.001);
    }

    @Test
    void sePuedeFinalizarCuandoTodosLosEncuentrosTienenResultado() {
        Torneo torneo = torneoDeEquiposEnCurso(TipoTorneo.RECREATIVO, 0);
        EncuentroTorneo encuentro = torneo.getEncuentros().get(0);
        club.registrarResultado(DatosBase.ADMIN, torneo, encuentro, 2, 0);

        club.finalizarTorneo(DatosBase.ADMIN, torneo);

        assertEquals(EstadoTorneo.FINALIZADO, torneo.getEstado());
    }

    // ---------- Bono cuando gana un equipo ----------

    @Test
    void cuandoGanaUnEquipoCadaJugadorRecibeUnBono() {
        Torneo torneo = torneoDeEquiposEnCurso(TipoTorneo.RECREATIVO, 0);
        EncuentroTorneo encuentro = torneo.getEncuentros().get(0);
        Equipo ganador = encuentro.getLocal().getEquipo();
        club.registrarResultado(DatosBase.ADMIN, torneo, encuentro, 3, 1);

        club.finalizarTorneo(DatosBase.ADMIN, torneo);

        assertEquals(7, club.getBonos().size());
        for (Bono bono : club.getBonos()) {
            assertTrue(ganador.getJugadores().contains(bono.getDueno()));
            assertFalse(bono.isRedimido());
        }
    }

    @Test
    void elEquipoQuePierdeNoRecibeBonos() {
        Torneo torneo = torneoDeEquiposEnCurso(TipoTorneo.RECREATIVO, 0);
        EncuentroTorneo encuentro = torneo.getEncuentros().get(0);
        Equipo perdedor = encuentro.getVisitante().getEquipo();
        club.registrarResultado(DatosBase.ADMIN, torneo, encuentro, 3, 1);

        club.finalizarTorneo(DatosBase.ADMIN, torneo);

        for (Bono bono : club.getBonos()) {
            assertFalse(perdedor.getJugadores().contains(bono.getDueno()));
        }
    }

    // ---------- Premio en efectivo cuando gana un equipo ----------

    @Test
    void cuandoGanaUnEquipoElPremioSeReparteEntreSusJugadores() {
        Torneo torneo = torneoDeEquiposEnCurso(TipoTorneo.COMPETITIVO, 100000);
        EncuentroTorneo encuentro = torneo.getEncuentros().get(0);
        Equipo ganador = encuentro.getLocal().getEquipo();
        Equipo perdedor = encuentro.getVisitante().getEquipo();
        club.registrarResultado(DatosBase.ADMIN, torneo, encuentro, 2, 0);

        club.finalizarTorneo(DatosBase.ADMIN, torneo);
        double parteGanador = 200000 * 0.60 / 7;
        double partePerdedor = 200000 * 0.30 / 7;
        assertEquals(parteGanador, torneo.premioEfectivoDe(ganador.getJugadores().get(0)), 0.001);
        assertEquals(partePerdedor, torneo.premioEfectivoDe(perdedor.getJugadores().get(0)), 0.001);
    }

    @Test
    void torneoCompetitivoDeEquiposNoEntregaBonos() {
        Torneo torneo = torneoDeEquiposEnCurso(TipoTorneo.COMPETITIVO, 100000);
        club.registrarResultado(DatosBase.ADMIN, torneo, torneo.getEncuentros().get(0), 2, 0);

        club.finalizarTorneo(DatosBase.ADMIN, torneo);

        assertTrue(club.getBonos().isEmpty());
    }

    // ---------- Jugador que entra a otro equipo ----------

    private Equipo equipoDeBaloncesto(String nombre) {
        Equipo equipo = new Equipo(nombre, Deporte.BALONCESTO, Categoria.SUB_15, 12);
        club.getEquipos().add(equipo);
        return equipo;
    }

    @Test
    void jugadorPuedeCambiarPosicionYCamisetaAlEntrarAOtroEquipo() {
        Socio socio = (Socio) DatosBase.usuario(club, DatosBase.SOCIO3);
        equipoDeBaloncesto("Cestas");
        Equipo futbolEquipo = new Equipo("Leones", Deporte.FUTBOL, Categoria.SUB_15, 12);
        club.getEquipos().add(futbolEquipo);

        Jugador primera = club.inscribirJugador(socio.getCodigo(), "Leones", "Delantero", 9);
        Jugador segunda = club.inscribirJugador(socio.getCodigo(), "Cestas", "Base", 4);

        assertEquals(primera, segunda);
        assertEquals("Base", segunda.getPosicion());
        assertEquals(4, segunda.getNumeroCamiseta());
        assertEquals(2, segunda.getEquipos().size());
    }

    @Test
    void siNoLoInscribenSeConservanLaPosicionYLaCamiseta() {
        Socio socio = (Socio) DatosBase.usuario(club, DatosBase.SOCIO3);
        Equipo futbolEquipo = new Equipo("Leones", Deporte.FUTBOL, Categoria.SUB_15, 12);
        club.getEquipos().add(futbolEquipo);
        Jugador jugador = club.inscribirJugador(socio.getCodigo(), "Leones", "Delantero", 9);
        Equipo otroFutbol = new Equipo("Pumas", Deporte.FUTBOL, Categoria.SUB_15, 12);
        club.getEquipos().add(otroFutbol);
        assertThrows(ReglaNegocioException.class,
                () -> club.inscribirJugador(socio.getCodigo(), "Pumas", "Portero", 1));

        assertEquals("Delantero", jugador.getPosicion());
        assertEquals(9, jugador.getNumeroCamiseta());
    }
}