package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Ventana unificada de gestión de pedidos (maestro-detalle tipo POS).
 * Reemplaza a las antiguas VentanaPedidoCab + VentanaPedidoDet: la cabecera y sus
 * artículos se editan juntos y se guardan en UNA sola transacción (GestionPedidoDAO).
 */
public class VentanaGestionPedido extends JFrame {

    private final GestionPedidoDAO gestionDAO = new GestionPedidoDAO();
    private final V1tPedidoCabDAO cabDAO = new V1tPedidoCabDAO();
    private final V1tPedidoDetDAO detDAO = new V1tPedidoDetDAO();

    // Cabecera
    private JTextField txtCod, txtFec, txtDir, txtCar, txtMon;
    private JComboBox<V1mFranquicia> cmbFra;
    private JComboBox<Object> cmbCli;
    private JComboBox<GzzCanalPedido> cmbCan;
    private JComboBox<GzzModalidadPedido> cmbMod;
    private JComboBox<GzzEstadoPedido> cmbEst;

    // Sub-formulario de línea
    private JComboBox<V1mArticulo> cmbArt;
    private JTextField txtCan, txtPre, txtSub;

    // Tablas
    private JTable tblPedidos, tblLineas;
    private DefaultTableModel modPedidos, modLineas;
    private JLabel lblTotal;

    // Estado
    private final List<V1tPedidoDet> lineas = new ArrayList<>();
    private int pedCodActual = -1;   // -1 = nuevo pedido
    private String estRegActual = "A";

    public VentanaGestionPedido() {
        setTitle("GESTIÓN DE PEDIDOS");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(920, 780);
        setLocationRelativeTo(null);
        initUI();
        cargarCombos();
        cargarPedidos();
        nuevo();
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(6, 6));
        add(crearPanelPedidos(), BorderLayout.NORTH);
        add(crearPanelEdicion(), BorderLayout.CENTER);
        add(crearPanelSur(), BorderLayout.SOUTH);
    }

    // ---- NORTE: lista de pedidos existentes ----
    private JComponent crearPanelPedidos() {
        modPedidos = new DefaultTableModel(new String[]{"Cód", "Fecha", "Dir. Entrega", "Total", "Est"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPedidos = new JTable(modPedidos);
        tblPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPedidos.getSelectedRow() >= 0)
                cargarPedidoSeleccionado(tblPedidos.getSelectedRow());
        });

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton bNuevo = new JButton("Nuevo pedido");
        JButton bDel   = new JButton("Eliminar pedido");
        JButton bRef   = new JButton("Actualizar lista");
        bNuevo.addActionListener(e -> nuevo());
        bDel.addActionListener(e -> eliminarPedido());
        bRef.addActionListener(e -> cargarPedidos());
        bar.add(bNuevo); bar.add(bDel); bar.add(bRef);

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new TitledBorder("Pedidos registrados"));
        JScrollPane sp = new JScrollPane(tblPedidos);
        sp.setPreferredSize(new Dimension(900, 140));
        p.add(bar, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    // ---- CENTRO: cabecera (arriba) + líneas (abajo) ----
    private JComponent crearPanelEdicion() {
        JPanel cont = new JPanel(new BorderLayout(6, 6));
        cont.add(crearPanelCabecera(), BorderLayout.NORTH);
        cont.add(crearPanelLineas(), BorderLayout.CENTER);
        return cont;
    }

    private JComponent crearPanelCabecera() {
        JPanel pForm = new JPanel(new GridBagLayout());
        pForm.setBorder(new TitledBorder("Datos del pedido (cabecera)"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 8, 3, 8);
        g.anchor = GridBagConstraints.WEST;

        cmbFra = new JComboBox<>(); cmbCli = new JComboBox<>();
        cmbCan = new JComboBox<>(); cmbMod = new JComboBox<>(); cmbEst = new JComboBox<>();
        for (JComboBox<?> c : new JComboBox[]{cmbFra, cmbCli, cmbCan, cmbMod, cmbEst})
            c.setPreferredSize(new Dimension(220, 25));

        txtCod = ro(new JTextField(8));
        txtFec = new JTextField(18); txtDir = new JTextField(22);
        txtCar = new JTextField(10); txtMon = new JTextField(10);

        int y = 0;
        addPar(pForm, g, 0, y, "Código:", txtCod);
        addPar(pForm, g, 2, y, "Franquicia:", cmbFra);
        y++;
        addPar(pForm, g, 0, y, "Cliente (opc.):", cmbCli);
        addPar(pForm, g, 2, y, "Canal:", cmbCan);
        y++;
        addPar(pForm, g, 0, y, "Modalidad:", cmbMod);
        addPar(pForm, g, 2, y, "Estado:", cmbEst);
        y++;
        addPar(pForm, g, 0, y, "Fecha (vacío=ahora):", txtFec);
        addPar(pForm, g, 2, y, "Dir. Entrega:", txtDir);
        y++;
        addPar(pForm, g, 0, y, "Cargo Domicilio:", txtCar);
        addPar(pForm, g, 2, y, "Monto Mínimo:", txtMon);
        return pForm;
    }

    private JComponent crearPanelLineas() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(new TitledBorder("Artículos del pedido"));

        // Sub-formulario de captura de línea
        JPanel cap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        cmbArt = new JComboBox<>(); cmbArt.setPreferredSize(new Dimension(230, 25));
        txtCan = new JTextField("1", 5); txtPre = new JTextField(8); txtSub = ro(new JTextField(8));
        cmbArt.addActionListener(e -> autocompletarPrecio());
        txtCan.getDocument().addDocumentListener(new SimpleDocListener(this::recalcularSubtotal));
        txtPre.getDocument().addDocumentListener(new SimpleDocListener(this::recalcularSubtotal));
        JButton bAdd = new JButton("+ Agregar artículo");
        JButton bQuit = new JButton("Quitar");
        bAdd.addActionListener(e -> agregarLinea());
        bQuit.addActionListener(e -> quitarLinea());

        cap.add(new JLabel("Artículo:")); cap.add(cmbArt);
        cap.add(new JLabel("Cant:"));     cap.add(txtCan);
        cap.add(new JLabel("Precio:"));   cap.add(txtPre);
        cap.add(new JLabel("Subtotal:")); cap.add(txtSub);
        cap.add(bAdd); cap.add(bQuit);

        modLineas = new DefaultTableModel(new String[]{"Artículo", "Cantidad", "Precio", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLineas = new JTable(modLineas);
        tblLineas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        p.add(cap, BorderLayout.NORTH);
        p.add(new JScrollPane(tblLineas), BorderLayout.CENTER);
        return p;
    }

    private JComponent crearPanelSur() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));

        lblTotal = new JLabel("TOTAL: S/. 0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton bGuardar = new JButton("Guardar Pedido");
        bGuardar.setFont(new Font("Arial", Font.BOLD, 12));
        bGuardar.setForeground(new Color(39, 174, 96));
        JButton bSalir = new JButton("Salir");
        bGuardar.addActionListener(e -> guardarPedido());
        bSalir.addActionListener(e -> dispose());
        botones.add(bGuardar); botones.add(bSalir);

        p.add(lblTotal, BorderLayout.WEST);
        p.add(botones, BorderLayout.EAST);
        return p;
    }

    // ================= CARGA DE DATOS =================

    private void cargarCombos() {
        cmbFra.removeAllItems(); for (V1mFranquicia f : new V1mFranquiciaDAO().listar()) cmbFra.addItem(f);
        cmbCli.removeAllItems(); cmbCli.addItem("(Sin cliente)"); for (V1mCliente c : new V1mClienteDAO().listar()) cmbCli.addItem(c);
        cmbCan.removeAllItems(); for (GzzCanalPedido c : new GzzCanalPedidoDAO().listar()) cmbCan.addItem(c);
        cmbMod.removeAllItems(); for (GzzModalidadPedido m : new GzzModalidadPedidoDAO().listar()) cmbMod.addItem(m);
        cmbEst.removeAllItems(); for (GzzEstadoPedido e : new GzzEstadoPedidoDAO().listar()) cmbEst.addItem(e);
        cmbArt.removeAllItems(); for (V1mArticulo a : new V1mArticuloDAO().listar()) cmbArt.addItem(a);
    }

    private void cargarPedidos() {
        modPedidos.setRowCount(0);
        for (V1tPedidoCab o : cabDAO.listar())
            modPedidos.addRow(new Object[]{o.getPedCod(), o.getPedFec(), o.getPedDirEnt(), o.getPedTot(), o.getEstReg()});
    }

    private void cargarPedidoSeleccionado(int fila) {
        int cod = (int) modPedidos.getValueAt(fila, 0);
        V1tPedidoCab cab = null;
        for (V1tPedidoCab o : cabDAO.listar()) if (o.getPedCod() == cod) { cab = o; break; }
        if (cab == null) return;

        pedCodActual = cab.getPedCod();
        estRegActual = cab.getEstReg();
        txtCod.setText(String.valueOf(cab.getPedCod()));
        seleccionarPorId(cmbFra, cab.getFraCod());
        if (cab.getCliCod() == null) cmbCli.setSelectedIndex(0);
        else seleccionarCliente(cab.getCliCod());
        seleccionarPorId(cmbCan, cab.getCanPedCod());
        seleccionarPorId(cmbMod, cab.getModPedCod());
        seleccionarPorId(cmbEst, cab.getEstPedCod());
        txtFec.setText(sv(cab.getPedFec()));
        txtDir.setText(sv(cab.getPedDirEnt()));
        txtCar.setText(sv(cab.getPedCarDom()));
        txtMon.setText(sv(cab.getPedMonMin()));

        lineas.clear();
        lineas.addAll(detDAO.listarPorPedido(cab.getPedCod()));
        refrescarLineas();
    }

    // ================= LÍNEAS EN MEMORIA =================

    private void autocompletarPrecio() {
        V1mArticulo a = (V1mArticulo) cmbArt.getSelectedItem();
        if (a != null && a.getArtPreBas() != null) txtPre.setText(a.getArtPreBas().toPlainString());
        recalcularSubtotal();
    }

    private void recalcularSubtotal() {
        BigDecimal sub = calcularSubtotalCaptura();
        txtSub.setText(sub == null ? "" : sub.toPlainString());
    }

    private BigDecimal calcularSubtotalCaptura() {
        try {
            int can = Integer.parseInt(txtCan.getText().trim());
            BigDecimal pre = new BigDecimal(txtPre.getText().trim());
            return pre.multiply(BigDecimal.valueOf(can));
        } catch (Exception e) { return null; }
    }

    private void agregarLinea() {
        V1mArticulo a = (V1mArticulo) cmbArt.getSelectedItem();
        if (a == null) { aviso("Seleccione un artículo."); return; }
        int can;
        BigDecimal pre;
        try {
            can = Integer.parseInt(txtCan.getText().trim());
            pre = new BigDecimal(txtPre.getText().trim());
            if (can <= 0 || pre.signum() < 0) throw new NumberFormatException();
        } catch (Exception e) { aviso("Cantidad y precio inválidos."); return; }

        BigDecimal sub = pre.multiply(BigDecimal.valueOf(can));
        lineas.add(new V1tPedidoDet(0, pedCodActual, a.getArtCod(), can, pre, sub, "A"));
        refrescarLineas();

        // Preparar para la siguiente línea
        txtCan.setText("1"); txtPre.setText(""); txtSub.setText("");
        cmbArt.requestFocusInWindow();
    }

    private void quitarLinea() {
        int f = tblLineas.getSelectedRow();
        if (f < 0) { aviso("Seleccione una línea para quitar."); return; }
        lineas.remove(f);
        refrescarLineas();
    }

    private void refrescarLineas() {
        modLineas.setRowCount(0);
        for (V1tPedidoDet d : lineas)
            modLineas.addRow(new Object[]{nombreArticulo(d.getArtCod()), d.getPedDetCan(), d.getPedDetPre(), d.getPedDetSub()});
        lblTotal.setText(String.format("TOTAL: S/. %,.2f", calcularTotal()));
    }

    private BigDecimal calcularTotal() {
        BigDecimal t = BigDecimal.ZERO;
        for (V1tPedidoDet d : lineas) if (d.getPedDetSub() != null) t = t.add(d.getPedDetSub());
        return t;
    }

    // ================= PERSISTENCIA =================

    private void guardarPedido() {
        if (cmbFra.getSelectedItem() == null || cmbCan.getSelectedItem() == null
                || cmbMod.getSelectedItem() == null || cmbEst.getSelectedItem() == null) {
            aviso("Franquicia, Canal, Modalidad y Estado son obligatorios."); return;
        }
        if (lineas.isEmpty()) { aviso("Agregue al menos un artículo al pedido."); return; }
        Timestamp fec = parseTs(txtFec.getText());
        if (fec == null) return;

        V1tPedidoCab cab = new V1tPedidoCab();
        cab.setPedCod(pedCodActual);
        cab.setFraCod(((V1mFranquicia) cmbFra.getSelectedItem()).getFraCod());
        cab.setCliCod(cliSel());
        cab.setCanPedCod(((GzzCanalPedido) cmbCan.getSelectedItem()).getCanPedCod());
        cab.setModPedCod(((GzzModalidadPedido) cmbMod.getSelectedItem()).getModPedCod());
        cab.setEstPedCod(((GzzEstadoPedido) cmbEst.getSelectedItem()).getEstPedCod());
        cab.setPedFec(fec);
        cab.setPedDirEnt(txtDir.getText().trim());
        cab.setPedCarDom(parseMoney(txtCar.getText()));
        cab.setPedMonMin(parseMoney(txtMon.getText()));
        cab.setPedTot(calcularTotal());
        cab.setEstReg(estRegActual);

        if (pedCodActual < 0) {
            int nuevoCod = gestionDAO.crearPedido(cab, lineas);
            if (nuevoCod > 0) { ok("Pedido #" + nuevoCod + " guardado con " + lineas.size() + " artículo(s)."); cargarPedidos(); nuevo(); }
            else err("No se pudo guardar el pedido.");
        } else {
            if (gestionDAO.actualizarPedido(cab, lineas)) {
                ok("Pedido #" + pedCodActual + " actualizado.");
                cargarPedidos();
            } else {
                err("No se pudo actualizar. Si el pedido tiene desglose de ingredientes,\n"
                  + "edítelo desde 'Ingredientes de Pedido'.");
            }
        }
    }

    private void eliminarPedido() {
        if (pedCodActual < 0) { aviso("Seleccione un pedido de la lista."); return; }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el pedido #" + pedCodActual + " y sus artículos?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (gestionDAO.eliminarPedido(pedCodActual)) { ok("Pedido eliminado."); cargarPedidos(); nuevo(); }
        else err("No se pudo eliminar (verifique dependencias).");
    }

    private void nuevo() {
        pedCodActual = -1;
        estRegActual = "A";
        txtCod.setText("NUEVO");
        if (cmbFra.getItemCount() > 0) cmbFra.setSelectedIndex(0);
        if (cmbCli.getItemCount() > 0) cmbCli.setSelectedIndex(0);
        if (cmbCan.getItemCount() > 0) cmbCan.setSelectedIndex(0);
        if (cmbMod.getItemCount() > 0) cmbMod.setSelectedIndex(0);
        if (cmbEst.getItemCount() > 0) cmbEst.setSelectedIndex(0);
        txtFec.setText(""); txtDir.setText(""); txtCar.setText("0"); txtMon.setText("0");
        txtCan.setText("1"); txtPre.setText(""); txtSub.setText("");
        lineas.clear();
        refrescarLineas();
        tblPedidos.clearSelection();
    }

    // ================= HELPERS =================

    private String nombreArticulo(int artCod) {
        for (int i = 0; i < cmbArt.getItemCount(); i++)
            if (cmbArt.getItemAt(i).getArtCod() == artCod) return cmbArt.getItemAt(i).toString();
        return String.valueOf(artCod);
    }

    private void seleccionarPorId(JComboBox<?> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object it = combo.getItemAt(i);
            int code = -1;
            if (it instanceof V1mFranquicia)       code = ((V1mFranquicia) it).getFraCod();
            else if (it instanceof GzzCanalPedido)  code = ((GzzCanalPedido) it).getCanPedCod();
            else if (it instanceof GzzModalidadPedido) code = ((GzzModalidadPedido) it).getModPedCod();
            else if (it instanceof GzzEstadoPedido) code = ((GzzEstadoPedido) it).getEstPedCod();
            if (code == id) { combo.setSelectedIndex(i); return; }
        }
    }

    private void seleccionarCliente(int cliCod) {
        for (int i = 1; i < cmbCli.getItemCount(); i++)
            if (((V1mCliente) cmbCli.getItemAt(i)).getCliCod() == cliCod) { cmbCli.setSelectedIndex(i); return; }
        cmbCli.setSelectedIndex(0);
    }

    private Integer cliSel() {
        Object it = cmbCli.getSelectedItem();
        return (it instanceof V1mCliente) ? ((V1mCliente) it).getCliCod() : null;
    }

    private Timestamp parseTs(String s) {
        if (s == null || s.trim().isEmpty()) return new Timestamp(System.currentTimeMillis());
        try { return Timestamp.valueOf(s.trim()); }
        catch (Exception e) { aviso("Fecha inválida. Use: yyyy-MM-dd HH:mm:ss"); return null; }
    }

    private BigDecimal parseMoney(String s) {
        try { return new BigDecimal(s.trim().isEmpty() ? "0" : s.trim()); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    private JTextField ro(JTextField t) { t.setEditable(false); t.setBackground(new Color(220, 220, 220)); return t; }
    private String sv(Object o) { return o == null ? "" : String.valueOf(o); }

    private void addPar(JPanel p, GridBagConstraints g, int x, int y, String label, JComponent field) {
        g.gridx = x; g.gridy = y; p.add(new JLabel(label), g);
        g.gridx = x + 1; p.add(field, g);
    }

    private void ok(String m)    { JOptionPane.showMessageDialog(this, m); }
    private void aviso(String m) { JOptionPane.showMessageDialog(this, m, "Aviso", JOptionPane.WARNING_MESSAGE); }
    private void err(String m)   { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }

    /** DocumentListener minimalista que ejecuta un Runnable ante cualquier cambio. */
    private static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable r;
        SimpleDocListener(Runnable r) { this.r = r; }
        public void insertUpdate(javax.swing.event.DocumentEvent e)  { r.run(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e)  { r.run(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
    }
}
