package presentacion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;

import modelo.ArticuloTienda;
import modelo.Club;
import modelo.Empleado;
import modelo.Producto;
import modelo.VentaCafeteria;
import modelo.VentaTienda;

public class VentanaCompras extends JFrame {
    private final Club club;
    private final Empleado empleado;

    public VentanaCompras(Club club, Empleado empleado) {
        this.club = club;
        this.empleado = empleado;
        JPanel p = EstiloEmpleado.vertical();
        EstiloEmpleado.boton(p, "Comprar en tienda", () -> comprar(true));
        EstiloEmpleado.boton(p, "Comprar en cafetería", () -> comprar(false));
        EstiloEmpleado.boton(p, "Ver mi código de descuento",
                () -> EstiloEmpleado.ok(this, "Código: " + empleado.getCodigoDescuento()
                        + "\n15% para el propio empleado; 8% si se comparte."));
        EstiloEmpleado.boton(p, "Volver", this::dispose);
        JFrame f = EstiloEmpleado.ventana("Compras", 640, 410, p);
        setTitle(f.getTitle());
        setSize(f.getSize());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(f.getContentPane());
    }

    private void comprar(boolean tienda) {
        List<Producto> disponibles = new ArrayList<>();
        for (Producto p : club.getProductos())
            if ((p instanceof ArticuloTienda) == tienda)
                disponibles.add(p);
        if (disponibles.isEmpty()) {
            EstiloEmpleado.ok(this, "No hay productos registrados.");
            return;
        }
        Map<Producto, Integer> carrito = new LinkedHashMap<>();
        do {
            Producto p = EstiloEmpleado.elegir(this, "Seleccione producto", disponibles, x -> x.getNombre() + " - $" + x.getPrecio());
            int cantidad = EstiloEmpleado.rango(this, "Cantidad de " + p.getNombre(), 1, 9999);
            carrito.put(p, carrito.getOrDefault(p, 0) + cantidad);
        }
        while (EstiloEmpleado.confirmar(this, "¿Agregar otro producto?"));
        String codigo = EstiloEmpleado.opcional(this, "Código de descuento (vacío para no usar código)");
        StringBuilder detalle = new StringBuilder();
        carrito.forEach((p, c) -> detalle.append(p.getNombre()).append(" x ").append(c).append("\n"));
        if (!EstiloEmpleado.confirmar(this, "Confirmar compra:\n" + detalle))
            return;
        if (tienda) {
            Map<ArticuloTienda, Integer> articulos = new LinkedHashMap<>();
            carrito.forEach((p, c) -> articulos.put((ArticuloTienda) p, c));
            VentaTienda v = club.comprarTienda(empleado.getCodigo(), articulos, codigo);
            EstiloEmpleado.ok(this, "Compra de tienda registrada.\n" + v);
        } else {
            double propina = EstiloEmpleado.decimal(this, "Propina en porcentaje (ej.: 10 para 10%)");
            Map<Producto, Integer> productos = new LinkedHashMap<>(carrito);
            VentaCafeteria v = club.comprarCafeteria(empleado.getCodigo(), productos, propina / 100.0, 0, codigo);
            EstiloEmpleado.ok(this, "Compra de cafetería registrada.\n" + v);
        }
    }
}
