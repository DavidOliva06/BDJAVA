package eatngo.vista;
import eatngo.dao.ReporteDAO;
import eatngo.modelo.ReporteVenta;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;

public class FrmReportesDashboard extends JFrame {
    private JTable tblReporte;
    private DefaultTableModel modeloTabla;
    private JButton btnCalcular, btnRefrescar;
    private JLabel lblTotal;
    private ReporteDAO reporteDAO;

    public FrmReportesDashboard() {
        reporteDAO = new ReporteDAO();
        
        setTitle("EAT 'N GO - Panel de Control (Lab 8)");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // Centro: Tabla para mostrar los datos de la Vista
        modeloTabla = new DefaultTableModel(new Object[]{"Pedido ID", "Franquicia", "Cliente", "Canal", "Modalidad", "Estado", "Fecha", "Total"}, 0);
        tblReporte = new JTable(modeloTabla);
        add(new JScrollPane(tblReporte), BorderLayout.CENTER);

        // Sur: Botones de acción y llamadas operativas
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRefrescar = new JButton("Actualizar Tabla (Vista)");
        btnCalcular = new JButton("Calcular Histórico (Procedimiento Almacenado)");
        lblTotal = new JLabel(" Total: S/. 0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 12));

        pnlBotones.add(btnRefrescar);
        pnlBotones.add(btnCalcular);
        pnlBotones.add(lblTotal);
        add(pnlBotones, BorderLayout.SOUTH);

        // Vinculación de Eventos (Controlador)
        btnRefrescar.addActionListener(e -> cargarDatosVista());
        
        btnCalcular.addActionListener(e -> {
            Timestamp inicio = Timestamp.valueOf("2020-01-01 00:00:00");
            Timestamp fin = new Timestamp(System.currentTimeMillis()); 
            
            double totalRecaudado = reporteDAO.calcularVentasPorRango(inicio, fin);
            lblTotal.setText(String.format(" Total: S/. %.2f", totalRecaudado));
            JOptionPane.showMessageDialog(this, "Procedimiento ejecutado en PostgreSQL con éxito.");
        });

        cargarDatosVista(); // Carga inicial al abrir la ventana
    }

    private void cargarDatosVista() {
        modeloTabla.setRowCount(0);
        for (ReporteVenta r : reporteDAO.obtenerConsolidadoPedidos()) {
            modeloTabla.addRow(new Object[]{
                r.getPedCod(), r.getFranom(), r.getCliente(), r.getCanal(),
                r.getModalidad(), r.getEstado(), r.getPedFec(), r.getPedTot()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmReportesDashboard().setVisible(true));
    }
}
