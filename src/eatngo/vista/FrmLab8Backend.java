package eatngo.vista;

import eatngo.dao.BackendLab8DAO;
import eatngo.dao.BackendLab8DAO.ResultadoTabla;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.util.List;

/**
 * Frontend del Laboratorio 8: un único panel con pestañas que consume el
 * backend de la base de datos (VISTAS, PROCEDIMIENTOS ALMACENADOS y TRIGGERS).
 */
public class FrmLab8Backend extends JFrame {

    private final BackendLab8DAO dao = new BackendLab8DAO();
    private final Font MONO = new Font("Consolas", Font.PLAIN, 12);

    public FrmLab8Backend() {
        setTitle("EAT 'N GO - Backend Lab 8 (Vistas / Procedimientos / Triggers)");
        setSize(920, 560);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Vistas", crearPanelVistas());
        tabs.addTab("Reportes", crearPanelReportes());
        tabs.addTab("Consultas", crearPanelConsultas());
        tabs.addTab("Procedimientos", crearPanelProcedimientos());
        tabs.addTab("Triggers", crearPanelTriggers());
        add(tabs);
    }

    // ============================ VISTAS ============================

    private JComponent crearPanelVistas() {
        JTabbedPane sub = new JTabbedPane(JTabbedPane.LEFT);
        sub.addTab("1. Catálogo Artículos", panelTablaVista(dao::obtenerCatalogoArticulos));
        sub.addTab("2. Recetario", panelTablaVista(dao::obtenerRecetario));
        sub.addTab("3. Consolidado Pedidos", panelTablaVista(dao::obtenerConsolidadoPedidos));
        return sub;
    }

    /** Panel reutilizable: tabla + botón que consulta una vista (proveedor de datos). */
    private JPanel panelTablaVista(java.util.function.Supplier<ResultadoTabla> proveedor) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        DefaultTableModel modelo = new DefaultTableModel() {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modelo);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JLabel lblInfo = new JLabel(" ");
        JButton btn = new JButton("Refrescar Vista");
        btn.addActionListener(e -> {
            ResultadoTabla r = proveedor.get();
            modelo.setColumnIdentifiers(r.columnas);
            modelo.setRowCount(0);
            for (Object[] fila : r.filas) modelo.addRow(fila);
            lblInfo.setText("  " + r.filas.size() + " registro(s) obtenidos de la vista.");
        });

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(btn, BorderLayout.WEST);
        sur.add(lblInfo, BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(btn::doClick); // carga inicial
        return panel;
    }

    // ============================ REPORTES =========================
    // 2 referenciales (estados, canales) + 2 fundamentales (clientes, consolidado).

    private JComponent crearPanelReportes() {
        JTabbedPane sub = new JTabbedPane(JTabbedPane.LEFT);
        sub.addTab("R1. Estados (ref.)",       panelTablaVista(dao::reporteEstadosPedido));
        sub.addTab("R2. Canales (ref.)",       panelTablaVista(dao::reporteCanalesPedido));
        sub.addTab("R3. Clientes (fund.)",     panelTablaVista(dao::reporteClientes));
        sub.addTab("R4. Consolidado (fund.)",  panelTablaVista(dao::reporteConsolidadoPedidos));
        return sub;
    }

    // ============================ CONSULTAS ========================
    // 2 referenciales (tipo artículo, modalidad) + 2 fundamentales (artículo, cliente-pedidos).

    private JComponent crearPanelConsultas() {
        JTabbedPane sub = new JTabbedPane(JTabbedPane.LEFT);
        sub.addTab("C1. Tipo Artículo (ref.)",   panelConsulta("Descripción contiene:", dao::consultaTipoArticulo));
        sub.addTab("C2. Modalidad (ref.)",       panelConsulta("Modalidad contiene:",   dao::consultaModalidadPedido));
        sub.addTab("C3. Artículo (fund.)",       panelConsulta("Nombre contiene:",       dao::consultaArticulo));
        sub.addTab("C4. Cliente-Pedidos (fund.)",panelConsulta("Cliente / documento:",   dao::consultaClientePedidos));
        return sub;
    }

    /** Panel de consulta interactiva: caja de filtro + tabla que llama a la BD. */
    private JPanel panelConsulta(String etiqueta, java.util.function.Function<String, ResultadoTabla> proveedor) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        DefaultTableModel modelo = new DefaultTableModel() {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modelo);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel(etiqueta));
        JTextField txtFiltro = new JTextField(18);
        norte.add(txtFiltro);
        JButton btnBuscar = new JButton("Buscar");
        norte.add(btnBuscar);
        panel.add(norte, BorderLayout.NORTH);

        JLabel lblInfo = new JLabel(" ");
        panel.add(lblInfo, BorderLayout.SOUTH);

        Runnable buscar = () -> {
            ResultadoTabla r = proveedor.apply(txtFiltro.getText());
            modelo.setColumnIdentifiers(r.columnas);
            modelo.setRowCount(0);
            for (Object[] fila : r.filas) modelo.addRow(fila);
            lblInfo.setText("  " + r.filas.size() + " registro(s).");
        };
        btnBuscar.addActionListener(e -> buscar.run());
        txtFiltro.addActionListener(e -> buscar.run()); // Enter también busca

        SwingUtilities.invokeLater(buscar); // carga inicial (filtro vacío = todo)
        return panel;
    }

    // ======================= PROCEDIMIENTOS ========================

    private JComponent crearPanelProcedimientos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JTextArea consola = crearConsola();

        // --- Panel de acciones (norte) ---
        JPanel acciones = new JPanel(new GridLayout(0, 1, 4, 8));
        acciones.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Proc 1: pa_generar_reporte_ventas (OUT)
        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p1.setBorder(new TitledBorder("Proc 1 - pa_generar_reporte_ventas (parámetro OUT)"));
        JButton b1 = new JButton("Calcular recaudación histórica");
        b1.addActionListener(e -> {
            Timestamp ini = Timestamp.valueOf("2020-01-01 00:00:00");
            Timestamp fin = new Timestamp(System.currentTimeMillis());
            double total = dao.calcularVentasPorRango(ini, fin);
            log(consola, String.format("Proc 1 -> Total recaudado: S/. %.2f", total));
        });
        p1.add(b1);

        // Proc 2: pa_auditar_canales_venta (NOTICE en bucle)
        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p2.setBorder(new TitledBorder("Proc 2 - pa_auditar_canales_venta (RAISE NOTICE en bucle)"));
        JButton b2 = new JButton("Auditar canales de venta");
        b2.addActionListener(e -> {
            log(consola, "Proc 2 -> Auditoría de canales:");
            for (String s : dao.auditarCanales()) log(consola, "   " + s);
        });
        p2.add(b2);

        // Proc 3: pa_procesar_cierres_caja (valida y lanza EXCEPTION)
        JPanel p3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p3.setBorder(new TitledBorder("Proc 3 - pa_procesar_cierres_caja (validación / EXCEPTION)"));
        p3.add(new JLabel("ID Franquicia:"));
        JTextField txtFra = new JTextField("1", 5);
        p3.add(txtFra);
        JButton b3 = new JButton("Procesar cierre de caja");
        b3.addActionListener(e -> {
            Integer id = leerEntero(txtFra.getText());
            if (id == null) { log(consola, "Proc 3 -> Ingrese un ID de franquicia válido."); return; }
            log(consola, "Proc 3 -> " + dao.procesarCierreCaja(id));
        });
        p3.add(b3);

        // Proc 4: pa_tablero_operativo (ejecuta varias vistas y emite informe)
        JPanel p4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p4.setBorder(new TitledBorder("Proc 4 - pa_tablero_operativo (ejecuta varias vistas / informe)"));
        JButton b4 = new JButton("Generar tablero operativo");
        b4.addActionListener(e -> {
            log(consola, "Proc 4 -> Tablero operativo:");
            for (String s : dao.ejecutarTableroOperativo()) log(consola, "   " + s);
        });
        p4.add(b4);

        acciones.add(p1); acciones.add(p2); acciones.add(p3); acciones.add(p4);

        panel.add(acciones, BorderLayout.NORTH);
        panel.add(envolverConsola(consola), BorderLayout.CENTER);
        return panel;
    }

    // ============================ TRIGGERS =========================

    private JComponent crearPanelTriggers() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JTextArea consola = crearConsola();

        JPanel acciones = new JPanel(new GridLayout(0, 1, 4, 8));
        acciones.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Trigger 1: auditoría al insertar cliente
        JPanel t1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        t1.setBorder(new TitledBorder("Trigger 1 - trg_auditoria_cliente (AFTER INSERT V1M_CLIENTE)"));
        t1.add(new JLabel("Documento:"));
        JTextField txtDoc = new JTextField("99887766", 9);
        JTextField txtNom = new JTextField("Comensal", 8);
        t1.add(txtDoc);
        t1.add(new JLabel("Nombre:"));
        t1.add(txtNom);
        JButton bt1 = new JButton("Insertar cliente");
        bt1.addActionListener(e -> {
            log(consola, "Trigger 1 -> Insertando comensal...");
            List<String> avisos = dao.demoTriggerCliente(
                txtDoc.getText().trim(), txtNom.getText().trim(), "Demo", "999999999", "Av. Demo 123");
            for (String s : avisos) log(consola, "   " + s);
        });
        t1.add(bt1);

        // Trigger 2: control de combustible en repostaje
        JPanel t2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        t2.setBorder(new TitledBorder("Trigger 2 - trg_control_combustible (BEFORE INSERT V1T_REPOSTAJE)"));
        t2.add(new JLabel("ID Scooter:"));
        JTextField txtSco = new JTextField("1", 4);
        t2.add(txtSco);
        t2.add(new JLabel("Carga (gal):"));
        JTextField txtCan = new JTextField("20.0", 5);
        t2.add(txtCan);
        JButton bt2 = new JButton("Registrar repostaje");
        bt2.addActionListener(e -> {
            Integer sco = leerEntero(txtSco.getText());
            Double can = leerDecimal(txtCan.getText());
            if (sco == null || can == null) { log(consola, "Trigger 2 -> Datos inválidos."); return; }
            log(consola, "Trigger 2 -> Registrando carga de " + can + " gal...");
            for (String s : dao.demoTriggerRepostaje(sco, can)) log(consola, "   " + s);
        });
        t2.add(bt2);

        // Trigger 3: validador de transiciones de estado (SIN DML)
        JPanel t3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        t3.setBorder(new TitledBorder("Trigger 3 - trg_validar_transicion_pedido (BEFORE UPDATE V1T_PEDIDO_CAB)"));
        t3.add(new JLabel("ID Pedido:"));
        JTextField txtPed = new JTextField("8", 5);
        t3.add(txtPed);
        t3.add(new JLabel("Nuevo estado:"));
        String[] estados = {
            "1 - Registrado", "2 - Preparando", "3 - En reparto",
            "4 - Entregado", "5 - Cancelado"
        };
        JComboBox<String> cboEstado = new JComboBox<>(estados);
        cboEstado.setSelectedIndex(1); // Preparando
        t3.add(cboEstado);
        JButton bt3 = new JButton("Validar transición");
        bt3.addActionListener(e -> {
            Integer ped = leerEntero(txtPed.getText());
            if (ped == null) { log(consola, "Trigger 3 -> Ingrese un ID de pedido válido."); return; }
            int nuevoEstado = cboEstado.getSelectedIndex() + 1; // 1..5
            log(consola, "Trigger 3 -> Intentando pedido " + ped + " al estado " + nuevoEstado + "...");
            for (String s : dao.demoValidarTransicion(ped, nuevoEstado).split("\n"))
                log(consola, "   " + s);
        });
        t3.add(bt3);

        acciones.add(t1); acciones.add(t2); acciones.add(t3);

        JLabel nota = new JLabel("<html><i>Ningún trigger inserta / modifica / elimina registros: solo validan "
                + "(RAISE EXCEPTION) o comunican (RAISE NOTICE). Los NOTICE se capturan vía SQLWarning y se "
                + "muestran abajo; una transición inválida se rechaza y el pedido no cambia.</i></html>");
        nota.setBorder(BorderFactory.createEmptyBorder(0, 10, 6, 10));
        acciones.add(nota);

        panel.add(acciones, BorderLayout.NORTH);
        panel.add(envolverConsola(consola), BorderLayout.CENTER);
        return panel;
    }

    // ============================ UTIL =============================

    private JTextArea crearConsola() {
        JTextArea c = new JTextArea();
        c.setEditable(false);
        c.setFont(MONO);
        c.setBackground(new Color(30, 30, 30));
        c.setForeground(new Color(0, 220, 120));
        return c;
    }

    private JComponent envolverConsola(JTextArea consola) {
        JScrollPane sp = new JScrollPane(consola);
        sp.setBorder(new TitledBorder("Salida del servidor (NOTICE / resultados)"));
        return sp;
    }

    private void log(JTextArea consola, String msg) {
        consola.append(msg + "\n");
        consola.setCaretPosition(consola.getDocument().getLength());
    }

    private Integer leerEntero(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return null; }
    }

    private Double leerDecimal(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return null; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmLab8Backend().setVisible(true));
    }
}
