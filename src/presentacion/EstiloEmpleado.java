package presentacion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

/** Herramientas de presentacion. No contiene reglas de negocio. */
final class EstiloEmpleado {
    private EstiloEmpleado() {
    }

    static JPanel vertical() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        return p;
    }

    static JButton boton(JPanel p, String nombre, Runnable accion) {
        JButton b = new JButton(nombre);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(440, 38));
        b.addActionListener(e -> ejecutar(p, accion));
        p.add(Box.createVerticalStrut(6));
        p.add(b);
        return b;
    }

    static JFrame ventana(String titulo, int w, int h, JPanel contenido) {
        JFrame f = new JFrame("Club Deportivo Séneca - " + titulo);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setSize(w, h);
        f.setLocationRelativeTo(null);
        f.setLayout(new BorderLayout());
        JLabel cab = new JLabel(titulo.toUpperCase(), SwingConstants.CENTER);
        cab.setFont(new Font("Arial", Font.BOLD, 19));
        cab.setBorder(BorderFactory.createEmptyBorder(18, 12, 12, 12));
        f.add(cab, BorderLayout.NORTH);
        f.add(new JScrollPane(contenido), BorderLayout.CENTER);
        return f;
    }

    static void ejecutar(Component parent, Runnable r) {
        try {
            r.run();
        } catch (Cancelado ex) {
            /* El usuario canceló: no cambia nada */
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "No se pudo", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void ok(Component parent, String texto) {
        JOptionPane.showMessageDialog(parent, texto, "Listo", JOptionPane.INFORMATION_MESSAGE);
    }

    static String texto(Component parent, String pregunta) {
        String v = JOptionPane.showInputDialog(parent, pregunta);
        if (v == null)
            throw new Cancelado();
        if (v.trim().isEmpty())
            throw new IllegalArgumentException("El campo no puede estar vacío: " + pregunta);
        return v.trim();
    }

    static String opcional(Component parent, String pregunta) {
        String v = JOptionPane.showInputDialog(parent, pregunta);
        if (v == null)
            throw new Cancelado();
        return v.trim();
    }

    static int entero(Component parent, String etiqueta) {
        return Integer.parseInt(texto(parent, etiqueta));
    }

    static int rango(Component parent, String etiqueta, int min, int max) {
        int n = entero(parent, etiqueta);
        if (n < min || n > max)
            throw new IllegalArgumentException("Valor permitido: " + min + " a " + max);
        return n;
    }

    static double decimal(Component parent, String etiqueta) {
        return Double.parseDouble(texto(parent, etiqueta).replace(',', '.'));
    }

    static LocalDate fecha(Component p, String q) {
        return LocalDate.parse(texto(p, q + " (AAAA-MM-DD)"));
    }

    static LocalTime hora(Component p, String q) {
        return LocalTime.parse(texto(p, q + " (HH:mm)"));
    }

    static boolean confirmar(Component p, String q) {
        return JOptionPane.showConfirmDialog(p, q, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static <T> T elegir(Component padre, String titulo, List<T> datos, java.util.function.Function<T, String> etiqueta) {
        if (datos.isEmpty()) {
            ok(padre, "No hay elementos disponibles.");
            throw new Cancelado();
        }
        Object[] nombres = new Object[datos.size()];
        for (int i = 0; i < datos.size(); i++)
            nombres[i] = (i + 1) + ". " + etiqueta.apply(datos.get(i));
        Object r = JOptionPane.showInputDialog(padre, titulo, "Seleccionar", JOptionPane.QUESTION_MESSAGE, null, nombres,
            nombres[0]);
        if (r == null)
            throw new Cancelado();
        for (int i = 0; i < nombres.length; i++)
            if (nombres[i].equals(r))
                return datos.get(i);
        throw new Cancelado();
    }

    static <T> List<T> elegirVarios(Component padre, String titulo, List<T> datos, java.util.function.Function<T, String> etiqueta) {
        if (datos.isEmpty()) {
            ok(padre, "No hay elementos disponibles.");
            throw new Cancelado();
        }
        DefaultListModel<String> model = new DefaultListModel<>();
        for (T d : datos)
            model.addElement(etiqueta.apply(d));
        JList<String> lista = new JList<>(model);
        lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lista.setVisibleRowCount(Math.min(datos.size(), 12));
        JOptionPane.showMessageDialog(padre, new Object[] {
            titulo, "Mantén Ctrl para seleccionar varios", new JScrollPane(lista)
        }, "Seleccionar", JOptionPane.PLAIN_MESSAGE);
        List<T> resultado = new ArrayList<>();
        for (int i : lista.getSelectedIndices())
            resultado.add(datos.get(i));
        if (resultado.isEmpty())
            throw new Cancelado();
        return resultado;
    }

    static void listado(Component p, String titulo, Collection<String> lineas) {
        JTextArea area = new JTextArea(17, 60);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        for (String l : lineas)
            area.append(l + "\n");
        if (lineas.isEmpty())
            area.setText("No hay registros.");
        JOptionPane.showMessageDialog(p, new JScrollPane(area), titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    static class Cancelado extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
