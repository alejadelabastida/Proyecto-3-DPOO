package presentacion;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;

import modelo.Club;
import modelo.Empleado;
import modelo.SugerenciaProducto;

public class VentanaSugerencias extends JFrame {
    private final Club club;
    private final Empleado empleado;

    public VentanaSugerencias(Club club, Empleado empleado) {
        this.club = club;
        this.empleado = empleado;
        JPanel p = EstiloEmpleado.vertical();
        EstiloEmpleado.boton(p, "Enviar sugerencia", this::enviar);
        EstiloEmpleado.boton(p, "Ver mis sugerencias", this::ver);
        EstiloEmpleado.boton(p, "Volver", this::dispose);
        JFrame f = EstiloEmpleado.ventana("Sugerencias de productos", 600, 390, p);
        setTitle(f.getTitle());
        setSize(f.getSize());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(f.getContentPane());
    }

    private void enviar() {
        String nombre = EstiloEmpleado.texto(this, "Nombre del artículo o snack");
        String descripcion = EstiloEmpleado.texto(this, "Descripción");
        if (!EstiloEmpleado.confirmar(this, "¿Enviar sugerencia?"))
            return;
        club.sugerirProducto(empleado.getCodigo(), nombre, descripcion);
        EstiloEmpleado.ok(this, "Sugerencia enviada.");
    }

    private void ver() {
        List<String> l = new ArrayList<>();
        for (SugerenciaProducto s : empleado.getSugerencias())
            l.add(s.toString());
        EstiloEmpleado.listado(this, "Mis sugerencias", l);
    }
}
