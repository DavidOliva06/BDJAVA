package eatngo.vista;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        setTitle("EAT 'N GO - COMIDAS A DOMICILIO");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(580, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitulo = new JLabel("EAT 'N GO - Sistema de Gestión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel pCentro = new JPanel(new GridLayout(1, 3, 6, 6));
        pCentro.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        // Columna GZZ_ - Catálogos
        JPanel pGzz = new JPanel(new GridLayout(0, 1, 4, 4));
        pGzz.setBorder(BorderFactory.createTitledBorder("Catálogos (GZZ)"));
        pGzz.add(boton("Tipo Artículo", () -> new VentanaTipoArticulo()));
        pGzz.add(boton("Tamaño", () -> new VentanaTamano()));
        pGzz.add(boton("Canal Pedido", () -> new VentanaCanalPedido()));
        pGzz.add(boton("Modalidad Pedido", () -> new VentanaModalidadPedido()));
        pGzz.add(boton("Estado Pedido", () -> new VentanaEstadoPedido()));
        pGzz.add(boton("Tipo Mov. Stock", () -> new VentanaTipoMovimientoStock()));
        pGzz.add(boton("Tipo Regla Obsequio", () -> new VentanaTipoReglaObsequio()));

        // Columna V1M_ - Maestros
        JPanel pV1m = new JPanel(new GridLayout(0, 1, 4, 4));
        pV1m.setBorder(BorderFactory.createTitledBorder("Maestros (V1M)"));
        pV1m.add(boton("Franquicia", () -> new VentanaFranquicia()));
        pV1m.add(boton("Almacen", () -> new VentanaAlmacen()));
        pV1m.add(boton("Cliente", () -> new VentanaCliente()));
        pV1m.add(boton("Ingrediente", () -> new VentanaIngrediente()));
        pV1m.add(boton("Artículo", () -> new VentanaArticulo()));
        pV1m.add(boton("Repartidor", () -> new VentanaRepartidor()));
        pV1m.add(boton("Scooter", () -> new VentanaScooter()));
        pV1m.add(boton("Obsequio", () -> new VentanaObsequio()));

        // Columna V1T_ - Transacciones
        JPanel pV1t = new JPanel(new GridLayout(0, 1, 4, 4));
        pV1t.setBorder(BorderFactory.createTitledBorder("Transacciones (V1T)"));
        pV1t.add(boton("Artículo-Ingrediente", () -> new VentanaArticuloIngrediente()));
        pV1t.add(boton("Stock", () -> new VentanaStock()));
        pV1t.add(boton("Movimiento Stock", () -> new VentanaMovimientoStock()));
        pV1t.add(boton("Turno Repartidor", () -> new VentanaTurnoRepartidor()));
        pV1t.add(boton("Repostaje", () -> new VentanaRepostaje()));
        pV1t.add(boton("Pedido Cabecera", () -> new VentanaPedidoCab()));
        pV1t.add(boton("Pedido Detalle", () -> new VentanaPedidoDet()));
        pV1t.add(boton("Ped. Det. Ingrediente", () -> new VentanaPedidoDetIngrediente()));
        pV1t.add(boton("Reparto", () -> new VentanaReparto()));
        pV1t.add(boton("Regla Obsequio", () -> new VentanaReglaObsequio()));
        pV1t.add(boton("Obsequio Cliente", () -> new VentanaObsequioCliente()));

        pCentro.add(pGzz);
        pCentro.add(pV1m);
        pCentro.add(pV1t);
        add(pCentro, BorderLayout.CENTER);

        // Panel Sur - Botones Globales de Control
        JPanel pSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pSur.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

        JButton btnReportes = new JButton("Dashboard Analítico (Lab 8)");
        btnReportes.setFont(new Font("Arial", Font.BOLD, 12));
        btnReportes.setForeground(new Color(9, 132, 227)); // Texto en azul destacado
        btnReportes.setFocusPainted(false); // Quita el cuadro de foco feo
        btnReportes.addActionListener(e -> new FrmReportesDashboard().setVisible(true));
        
        JButton btnSalir = new JButton("Salir del Sistema");
        btnSalir.addActionListener(e -> System.exit(0));

        pSur.add(btnReportes);
        pSur.add(btnSalir);
        add(pSur, BorderLayout.SOUTH);
    }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> accion.run());
        return b;
    }
}
