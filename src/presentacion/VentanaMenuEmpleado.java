package presentacion;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import modelo.Club;
import modelo.Empleado;
import modelo.Entrenador;

public class VentanaMenuEmpleado extends JFrame {
    private final Empleado empleadoActual;
    private final Club clubActual;

    public VentanaMenuEmpleado(Club club, Empleado empleado) {
        if (club == null || empleado == null)
            throw new IllegalArgumentException("Debe iniciar sesión como empleado.");
        this.empleadoActual = empleado;
        this.clubActual = club;
        String nombreEmpleado = empleado.getNombre();
        String rolEmpleado = empleado instanceof Entrenador ? "Entrenador" : "Fisioterapeuta";
        setTitle("Club Deportivo Séneca - Empleados");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                clubActual.guardar();
            }
        });
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        // Encabezado de la ventana
        JLabel titulo = new JLabel("CLUB DEPORTIVO SÉNECA - EMPLEADOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(titulo, BorderLayout.NORTH);

        // Panel del lado izquierdo
        JPanel panelMenu = new JPanel(new GridLayout(7, 1, 5, 10));
        panelMenu.setPreferredSize(new Dimension(230, 0));
        panelMenu.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JButton botonTurnos = new JButton("Mis turnos");
        JButton botonSolicitudes = new JButton("Solicitudes");
        JButton botonSugerencias = new JButton("Sugerencias");
        JButton botonCompras = new JButton("Compras");
        JButton botonTorneos = new JButton("Torneos");
        JButton botonGestion = new JButton("Gestión deportiva");
        JButton botonSalir = new JButton("Cerrar sesión");
        panelMenu.add(botonTurnos);
        panelMenu.add(botonSolicitudes);
        panelMenu.add(botonSugerencias);
        panelMenu.add(botonCompras);
        panelMenu.add(botonTorneos);

        // Gestión deportiva solo para entrenadores
        if (rolEmpleado.equalsIgnoreCase("Entrenador")) {
            panelMenu.add(botonGestion);
        } else {
            panelMenu.add(new JLabel(""));
        }
        panelMenu.add(botonSalir);
        add(panelMenu, BorderLayout.WEST);

        // Panel central de información
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JPanel panelDatos = new JPanel(new GridLayout(3, 1, 5, 10));
        JLabel usuario = new JLabel("Usuario: " + nombreEmpleado);
        JLabel rol = new JLabel("Rol: " + rolEmpleado);
        JLabel bienvenida = new JLabel("Bienvenido al sistema de empleados.");
        usuario.setFont(new Font("Arial", Font.BOLD, 16));
        rol.setFont(new Font("Arial", Font.PLAIN, 15));
        bienvenida.setFont(new Font("Arial", Font.PLAIN, 15));
        panelDatos.add(usuario);
        panelDatos.add(rol);
        panelDatos.add(bienvenida);
        panelCentral.add(panelDatos, BorderLayout.NORTH);
        JLabel instrucciones = new JLabel(
                "<html>Seleccione una opción del menú lateral.<br>" + "Aquí aparecerán las funcionalidades correspondientes.</html>",
            SwingConstants.CENTER);
        panelCentral.add(instrucciones, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        // Navegación hacia las ventanas funcionales
        botonTurnos.addActionListener(e -> {
            new VentanaTurnos(empleadoActual).setVisible(true);
        });
        botonSolicitudes.addActionListener(e -> abrirVentana(new VentanaSolicitudes(clubActual, empleadoActual)));
        botonSugerencias.addActionListener(e -> abrirVentana(new VentanaSugerencias(clubActual, empleadoActual)));
        botonCompras.addActionListener(e -> abrirVentana(new VentanaCompras(clubActual, empleadoActual)));
        botonTorneos.addActionListener(e -> abrirVentana(new VentanaTorneos(clubActual, empleadoActual)));
        botonGestion.addActionListener(e -> abrirVentana(new VentanaGestionDeportiva(clubActual, empleadoActual)));

        // Cerrar sesión
        botonSalir.addActionListener(e -> {
            int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea cerrar sesión?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                dispose();
                clubActual.guardar();
                new VentanaLoginEmpleado(clubActual).setVisible(true);
            }
        });
    }

    private void abrirVentana(JFrame ventana) {
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                clubActual.guardar();
            }
        });
        ventana.setVisible(true);
    }
}
