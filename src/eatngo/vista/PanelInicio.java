package eatngo.vista;

import eatngo.dao.DashboardDAO;
import eatngo.dao.DashboardDAO.Kpis;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Pantalla de inicio (dashboard) del sistema.
 * Muestra tarjetas KPI con datos reales de la BD y accesos rápidos a los procesos
 * más frecuentes. Reemplaza la antigua grilla de botones-por-tabla.
 */
public class PanelInicio extends JPanel {

    private final DashboardDAO dao = new DashboardDAO();
    private JLabel valVentas, valPedidos, valClientes, valArticulos;

    private static final Color AZUL   = new Color(9, 132, 227);
    private static final Color VERDE  = new Color(39, 174, 96);
    private static final Color NARANJA= new Color(230, 126, 34);
    private static final Color MORADO = new Color(142, 68, 173);

    public PanelInicio() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(14, 16, 14, 16));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearTarjetas(),   BorderLayout.CENTER);
        add(crearAccesos(),    BorderLayout.SOUTH);

        refrescarKpis();
    }

    // ---- Encabezado con título + botón actualizar ----
    private JComponent crearEncabezado() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Panel de Control");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));

        JButton btnRef = new JButton("Actualizar");
        btnRef.setFocusPainted(false);
        btnRef.addActionListener(e -> refrescarKpis());

        p.add(titulo, BorderLayout.WEST);
        p.add(btnRef, BorderLayout.EAST);
        return p;
    }

    // ---- Fila de tarjetas KPI ----
    private JComponent crearTarjetas() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        valVentas    = new JLabel("--", SwingConstants.CENTER);
        valPedidos   = new JLabel("--", SwingConstants.CENTER);
        valClientes  = new JLabel("--", SwingConstants.CENTER);
        valArticulos = new JLabel("--", SwingConstants.CENTER);

        grid.add(tarjeta("VENTAS DE HOY", valVentas, AZUL));
        grid.add(tarjeta("PEDIDOS DE HOY", valPedidos, VERDE));
        grid.add(tarjeta("CLIENTES ACTIVOS", valClientes, NARANJA));
        grid.add(tarjeta("ARTÍCULOS ACTIVOS", valArticulos, MORADO));
        return grid;
    }

    private JPanel tarjeta(String titulo, JLabel valor, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, color),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel lblT = new JLabel(titulo);
        lblT.setFont(new Font("Arial", Font.PLAIN, 12));
        lblT.setForeground(new Color(120, 120, 120));

        valor.setHorizontalAlignment(SwingConstants.LEFT);
        valor.setFont(new Font("Arial", Font.BOLD, 26));
        valor.setForeground(color);

        card.add(lblT, BorderLayout.NORTH);
        card.add(valor, BorderLayout.CENTER);
        return card;
    }

    // ---- Accesos rápidos a procesos ----
    private JComponent crearAccesos() {
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBorder(new EmptyBorder(6, 0, 0, 0));

        JLabel lbl = new JLabel("Accesos rápidos");
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setBorder(new EmptyBorder(0, 0, 6, 0));

        JPanel grid = new JPanel(new GridLayout(1, 4, 10, 0));
        grid.add(accion("Gestionar Pedidos",  () -> new VentanaGestionPedido()));
        grid.add(accion("Reparto / Logística", () -> new VentanaReparto()));
        grid.add(accion("Cierre de Caja / Reportes", () -> new FrmReportesDashboard().setVisible(true)));
        grid.add(accion("Analítica (Vistas/Triggers/Proc.)", () -> new FrmLab8Backend().setVisible(true)));

        cont.add(lbl, BorderLayout.NORTH);
        cont.add(grid, BorderLayout.CENTER);
        return cont;
    }

    private JButton accion(String texto, Runnable r) {
        JButton b = new JButton("<html><center>" + texto + "</center></html>");
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(180, 56));
        b.addActionListener(e -> r.run());
        return b;
    }

    // ---- Carga de datos ----
    private void refrescarKpis() {
        Kpis k = dao.obtenerKpis();
        valVentas.setText(String.format("S/. %,.2f", k.ventasHoy));
        valPedidos.setText(String.valueOf(k.pedidosHoy));
        valClientes.setText(String.valueOf(k.clientesActivos));
        valArticulos.setText(String.valueOf(k.articulosActivos));
    }
}
