package presentacion;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import modelo.Club;
import modelo.Empleado;
import modelo.Usuario;

import persistencia.Persistencia;

public class VentanaLoginEmpleado extends JFrame {
    private JTextField campoUsuario;
    private JPasswordField campoContrasena;
    private JLabel mensajeSistema;
    private Club club;

    public VentanaLoginEmpleado() {
        this(cargarClub());
    }

    private static Club cargarClub() {
        File carpetaDatos = new File("datos");
        if (!new File(carpetaDatos, "club.dat").isFile())
            carpetaDatos = new File("Proyecto 3/Entrega unica/datos");
        if (!new File(carpetaDatos, "club.dat").isFile())
            throw new IllegalStateException(
                "No se encontró club.dat. Abra el proyecto desde Entrega unica o desde la raíz del repositorio.");
        return new Persistencia(carpetaDatos.getPath()).cargar();
    }

    public VentanaLoginEmpleado(Club club) {
        this.club = club;
        setTitle("Club Deportivo Séneca - Inicio de sesión");
        setSize(550, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Título
        JPanel panelTitulo = new JPanel(new GridBagLayout());
        GridBagConstraints tituloGbc = new GridBagConstraints();
        tituloGbc.insets = new Insets(5, 5, 5, 5);
        JLabel titulo = new JLabel("CLUB DEPORTIVO SÉNECA");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        JLabel subtitulo = new JLabel("Inicio de sesión");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 16));
        tituloGbc.gridx = 0;
        tituloGbc.gridy = 0;
        panelTitulo.add(titulo, tituloGbc);
        tituloGbc.gridy = 1;
        panelTitulo.add(subtitulo, tituloGbc);
        add(panelTitulo, BorderLayout.NORTH);

        // Formulario
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel etiquetaUsuario = new JLabel("Usuario:");
        JLabel etiquetaContrasena = new JLabel("Contraseña:");
        campoUsuario = new JTextField(20);
        campoContrasena = new JPasswordField(20);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(etiquetaUsuario, gbc);
        gbc.gridy = 1;
        panelFormulario.add(campoUsuario, gbc);
        gbc.gridy = 2;
        panelFormulario.add(etiquetaContrasena, gbc);
        gbc.gridy = 3;
        panelFormulario.add(campoContrasena, gbc);
        JButton botonIngresar = new JButton("Ingresar");
        JButton botonLimpiar = new JButton("Limpiar campos");
        gbc.gridy = 4;
        panelFormulario.add(botonIngresar, gbc);
        gbc.gridy = 5;
        panelFormulario.add(botonLimpiar, gbc);
        add(panelFormulario, BorderLayout.CENTER);

        // Mensajes
        mensajeSistema = new JLabel("Ingrese sus credenciales para continuar", SwingConstants.CENTER);
        mensajeSistema.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 20, 10));
        add(mensajeSistema, BorderLayout.SOUTH);

        // Acción de limpiar campos
        botonLimpiar.addActionListener(e -> {
            campoUsuario.setText("");
            campoContrasena.setText("");
            mensajeSistema.setText("Ingrese sus credenciales para continuar");
            campoUsuario.requestFocusInWindow();
        });

        // Validación de credenciales y acceso del empleado
        botonIngresar.addActionListener(e -> {
            String login = campoUsuario.getText().trim();
            char[] clave = campoContrasena.getPassword();
            if (login.isEmpty() || clave.length == 0) {
                mensajeSistema.setText("Ingrese usuario y contraseña.");
                java.util.Arrays.fill(clave, '\0');
                return;
            }
            try {
                Usuario usuario = club.iniciarSesion(login, new String(clave));
                if (usuario instanceof Empleado) {
                    Empleado empleado = (Empleado) usuario;
                    VentanaMenuEmpleado menu = new VentanaMenuEmpleado(club, empleado);
                    menu.setVisible(true);
                    dispose();
                } else {
                    mensajeSistema.setText("Credenciales incorrectas o usuario no autorizado.");
                }
            } catch (Exception ex) {
                mensajeSistema.setText("No se pudo iniciar sesión: " + ex.getMessage());
            } finally {
                java.util.Arrays.fill(clave, '\0');
            }
        });
        getRootPane().setDefaultButton(botonIngresar);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaLoginEmpleado ventana = new VentanaLoginEmpleado();
            ventana.setVisible(true);
        });
    }
}
