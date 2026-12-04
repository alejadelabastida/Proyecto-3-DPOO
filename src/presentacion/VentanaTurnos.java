package presentacion;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import modelo.Empleado;
import modelo.Turno;

public class VentanaTurnos extends JFrame {
    public VentanaTurnos(Empleado empleado) {
        setTitle("Club Deportivo Séneca - Mis turnos");
        setSize(600, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        String[] columnas = {
            "Día", "Hora inicio", "Hora fin"
        };
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for (Turno turno : empleado.getTurnos()) {
            modelo.addRow(new Object[] {
                turno.getDiaSemana(), turno.getHoraInicio(), turno.getHoraFin()
            });
        }
        JTable tabla = new JTable(modelo);
        tabla.setEnabled(false);
        JLabel titulo = new JLabel("Turnos de " + empleado.getNombre(), SwingConstants.CENTER);
        JButton volver = new JButton("Volver");
        volver.addActionListener(e -> dispose());
        if (empleado.getTurnos().isEmpty()) {
            titulo.setText("No tiene turnos asignados");
        }
        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(volver, BorderLayout.SOUTH);
    }
}
