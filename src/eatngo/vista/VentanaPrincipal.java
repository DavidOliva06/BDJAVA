package eatngo.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana principal (shell) del sistema EAT 'N GO.
 * En vez de una grilla de botones por tabla de BD, presenta una barra de menú
 * organizada por MÓDULOS DE NEGOCIO y una pantalla de inicio tipo dashboard.
 * Los mantenimientos CRUD se abren desde los menús; el dashboard concentra
 * indicadores y accesos a procesos.
 */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        setTitle("EAT 'N GO - Sistema de Gestión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setJMenuBar(crearBarraMenu());
        add(new PanelInicio(), BorderLayout.CENTER);
        setVisible(true);
    }

    private JMenuBar crearBarraMenu() {
        JMenuBar barra = new JMenuBar();

        // --- Ventas y Pedidos ---
        JMenu mVentas = new JMenu("Ventas");
        mVentas.add(item("Gestión de Pedidos",    () -> new VentanaGestionPedido()));
        mVentas.add(item("Ingredientes de Pedido",() -> new VentanaPedidoDetIngrediente()));

        // --- Logística y Reparto ---
        JMenu mLog = new JMenu("Logística");
        mLog.add(item("Repartidores", () -> new VentanaRepartidor()));
        mLog.add(item("Scooters",     () -> new VentanaScooter()));
        mLog.add(item("Turnos",       () -> new VentanaTurnoRepartidor()));
        mLog.add(item("Repartos",     () -> new VentanaReparto()));
        mLog.add(item("Repostajes",   () -> new VentanaRepostaje()));

        // --- Almacén e Inventario ---
        JMenu mAlm = new JMenu("Almacén");
        mAlm.add(item("Almacenes",           () -> new VentanaAlmacen()));
        mAlm.add(item("Stock",               () -> new VentanaStock()));
        mAlm.add(item("Movimientos de Stock",() -> new VentanaMovimientoStock()));

        // --- Productos y Recetas ---
        JMenu mProd = new JMenu("Productos");
        mProd.add(item("Artículos",         () -> new VentanaArticulo()));
        mProd.add(item("Ingredientes",      () -> new VentanaIngrediente()));
        mProd.add(item("Recetas (Art-Ing)", () -> new VentanaArticuloIngrediente()));
        mProd.add(item("Obsequios",         () -> new VentanaObsequio()));

        // --- Clientes y Fidelización ---
        JMenu mCli = new JMenu("Clientes");
        mCli.add(item("Clientes",            () -> new VentanaCliente()));
        mCli.add(item("Reglas de Obsequio",  () -> new VentanaReglaObsequio()));
        mCli.add(item("Obsequios a Cliente", () -> new VentanaObsequioCliente()));

        // --- Analítica ---
        JMenu mAna = new JMenu("Analítica");
        mAna.add(item("Dashboard Analítico", () -> new FrmReportesDashboard().setVisible(true)));
        mAna.add(item("Backend Lab 8",       () -> new FrmLab8Backend().setVisible(true)));

        // --- Configuración / Mantenimientos ---
        JMenu mConf = new JMenu("Configuración");
        mConf.add(item("Franquicias", () -> new VentanaFranquicia()));
        mConf.addSeparator();
        mConf.add(item("Tipo Artículo",       () -> new VentanaTipoArticulo()));
        mConf.add(item("Tamaño",              () -> new VentanaTamano()));
        mConf.add(item("Canal Pedido",        () -> new VentanaCanalPedido()));
        mConf.add(item("Modalidad Pedido",    () -> new VentanaModalidadPedido()));
        mConf.add(item("Estado Pedido",       () -> new VentanaEstadoPedido()));
        mConf.add(item("Tipo Mov. Stock",     () -> new VentanaTipoMovimientoStock()));
        mConf.add(item("Tipo Regla Obsequio", () -> new VentanaTipoReglaObsequio()));

        // --- Sistema ---
        JMenu mSis = new JMenu("Sistema");
        mSis.add(item("Ir al Inicio", this::irAInicio));
        mSis.addSeparator();
        mSis.add(item("Salir", () -> System.exit(0)));

        barra.add(mVentas);
        barra.add(mLog);
        barra.add(mAlm);
        barra.add(mProd);
        barra.add(mCli);
        barra.add(mAna);
        barra.add(mConf);
        barra.add(mSis);
        return barra;
    }

    /** Recarga el dashboard en el centro (útil tras navegar por los menús). */
    private void irAInicio() {
        getContentPane().removeAll();
        add(new PanelInicio(), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JMenuItem item(String texto, Runnable accion) {
        JMenuItem mi = new JMenuItem(texto);
        mi.addActionListener(e -> accion.run());
        return mi;
    }
}
