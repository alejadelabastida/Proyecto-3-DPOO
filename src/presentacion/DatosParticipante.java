package presentacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import consola.DatosBase;
import modelo.Club;
import modelo.Deporte;
import modelo.InscripcionDisciplina;
import modelo.Modalidad;
import modelo.Partido;
import modelo.PartidoPractica;
import modelo.Socio;

public class DatosParticipante {

    private DatosParticipante() {
    }

    public static void cargarSiHaceFalta(Club club) {
        Socio sofia = (Socio) DatosBase.usuario(club, DatosBase.SOCIO1);
        Socio juan = (Socio) DatosBase.usuario(club, DatosBase.SOCIO2);
        InscripcionDisciplina tenisSofia = buscarTenis(sofia);
        InscripcionDisciplina tenisJuan = buscarTenis(juan);
        if (tenisSofia == null || tenisJuan == null) {
            return;
        }
        for (Partido partido : club.getPartidos()) {
            if (partido instanceof PartidoPractica) {
                PartidoPractica practica = (PartidoPractica) partido;
                if (practica.resuelto() && practica.getParticipantes().contains(tenisSofia)) {
                    return;
                }
            }
        }
        int[] dias = { 40, 33, 26, 19, 12, 5 };
        int[] setsSofia = { 2, 0, 2, 2, 0, 2 };
        for (int i = 0; i < dias.length; i++) {
            jugar(club, tenisSofia, tenisJuan, LocalDate.now().minusDays(dias[i]), setsSofia[i]);
        }
        club.guardar();
    }

    private static InscripcionDisciplina buscarTenis(Socio socio) {
        for (InscripcionDisciplina inscripcion : socio.getInscripciones()) {
            if (inscripcion.getDisciplina() == Deporte.TENIS) {
                return inscripcion;
            }
        }
        return null;
    }

    private static void jugar(Club club, InscripcionDisciplina a, InscripcionDisciplina b, LocalDate fecha,
            int setsA) {
        List<InscripcionDisciplina> participantes = new ArrayList<>();
        participantes.add(a);
        participantes.add(b);
        PartidoPractica partido = club.programarPractica(participantes, Modalidad.SENCILLOS, fecha);
        Map<InscripcionDisciplina, Map<String, Integer>> estadisticas = new HashMap<>();
        estadisticas.put(a, tenis(setsA));
        estadisticas.put(b, tenis(2 - setsA));
        club.registrarPractica(partido, estadisticas);
    }

    private static Map<String, Integer> tenis(int sets) {
        Map<String, Integer> datos = new HashMap<>();
        datos.put("sets", sets);
        datos.put("games", 6 * sets);
        datos.put("aces", 1);
        datos.put("erroresNoForzados", 2);
        return datos;
    }
    
}
