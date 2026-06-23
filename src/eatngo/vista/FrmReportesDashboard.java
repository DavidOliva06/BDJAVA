package eatngo.vista;

import eatngo.dao.ReporteDAO;
import eatngo.modelo.ReporteVenta;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.util.List;

public class FrmReportesDashboard extends JFrame {
    private JTable tblReporte;
    private DefaultTableModel modeloTabla;
    private JButton btnCalcularTotales, btnRefrescarVista;
    private JLabel lblTotalCalculado;
    private ReporteDAO reporteDAO;

    public FrmReportesDashboard() {
        reporteDAO = new ReporteDAO();
        initComponentes();
        cargarDatosVista();
    }

    private void initComponentes() {
        setTitle("EAT 'N GO - Panel Analítico y de Reportes Gerenciales");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Superior: Título e Indicadores de Control Operativo
        JPanel pnlSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlSuperior.setBackground(new Color(45, 52, 54));
        JLabel lblTitulo = new JLabel(" Dashboard Estadístico (Laboratorio 8 - Objetos SGBD)");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        pnlSuperior.add(lblTitulo);
        add(pnlSuperior, BorderLayout.NORTH);

        // Panel Central: Renderizado de la Vista Avanzada
        modeloTabla = new DefaultTableModel(new Object[]{"Pedido ID", "Franquicia", "Cliente", "Canal", "Modalidad", "Estado Actual", "Fecha / Hora", "Monto Total"}, 0);
        tblReporte = new JTable(modeloTabla);
        JScrollPane jsp = new JScrollPane(tblReporte);
        add(jsp, BorderLayout.CENTER);

        // Panel Inferior: Interacción con el Procedimiento Almacenado
        JPanel pnlInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRefrescarVista = new JButton("Actualizar Grilla");
        btnCalcularTotales = new JButton("Calcular Histórico Global (Procedimiento)");
        lblTotalCalculado = new JLabel("Total Acumulado: S/. 0.00");
        lblTotalCalculado.setFont(new Font("Arial", Font.BOLD, 13));

        pnlInferior.add(btnRefrescarVista);
        pnlInferior.add(new JSeparator(JSeparator.VERTICAL));
        pnlInferior.add(btnCalcularTotales);
        pnlInferior.add(lblTotalCalculado);
        add(pnlInferior, BorderLayout.SOUTH);

        // Eventos
        btnRefrescarVista.addActionListener(e -> cargarDatosVista());
        
        btnCalcularTotales.addActionListener(e -> {
            // instante exacto actual del sistema para evitar desfases de zona horaria
            long ahora = System.currentTimeMillis();
            
            // rango dinámico real: Desde el año 2020 hasta el segundo actual
            Timestamp inicio = Timestamp.valueOf("2020-01-01 00:00:00");
            Timestamp fin = new Timestamp(ahora); 
            
            // DAO para que ejecute el procedimiento almacenado en Postgres
            double totalRecaudado = reporteDAO.calcularVentasPorRango(inicio, fin);
            
            // resultado formateado en la interfaz
            lblTotalCalculado.setText(String.format("Total Acumulado: S/. %.2f", totalRecaudado));
            JOptionPane.showMessageDialog(this, "Procedimiento almacenado ejecutado con éxito.");
        });
    }

    private void cargarDatosVista() {
        modeloTabla.setRowCount(0); // Limpiar la tabla
        List<ReporteVenta> datos = reporteDAO.obtenerConsolidadoPedidos();
        for (ReporteVenta r : datos) {
            modeloTabla.addRow(new Object[]{
                r.getPedCod(),
                r.getFranom(),
                r.getCliente(),
                r.getCanal(),
                r.getModalidad(),
                r.getEstado(),
                r.getPedFec(),
                r.getPedTot()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmReportesDashboard().setVisible(true));
    }
}
