package eatngo.dao;

import eatngo.conexion.ConexionDB;
import java.sql.*;

/**
 * DAO de indicadores (KPIs) para la pantalla de inicio.
 * Consultas ligeras y de solo lectura sobre las tablas del sistema.
 */
public class DashboardDAO {

    /** Agrupa los indicadores del tablero para poblarlos en una sola pasada. */
    public static class Kpis {
        public double ventasHoy;
        public int pedidosHoy;
        public int clientesActivos;
        public int articulosActivos;
    }

    public Kpis obtenerKpis() {
        Kpis k = new Kpis();
        k.ventasHoy = ventasDeHoy();
        k.pedidosHoy = pedidosDeHoy();
        k.clientesActivos = clientesActivos();
        k.articulosActivos = articulosActivos();
        return k;
    }

    public double ventasDeHoy() {
        String sql = "SELECT COALESCE(SUM(PedTot),0) FROM \"V1T_PEDIDO_CAB\" " +
                     "WHERE TRUNC(PedFec) = TRUNC(SYSDATE) AND EstReg='A'";
        return escalarDouble(sql);
    }

    public int pedidosDeHoy() {
        String sql = "SELECT COUNT(*) FROM \"V1T_PEDIDO_CAB\" " +
                     "WHERE TRUNC(PedFec) = TRUNC(SYSDATE) AND EstReg='A'";
        return escalarInt(sql);
    }

    public int clientesActivos() {
        return escalarInt("SELECT COUNT(*) FROM \"V1M_CLIENTE\" WHERE EstReg='A'");
    }

    public int articulosActivos() {
        return escalarInt("SELECT COUNT(*) FROM \"V1M_ARTICULO\" WHERE EstReg='A'");
    }

    // ---- utilitarios de consulta escalar ----

    private double escalarDouble(String sql) {
        try (Connection c = ConexionDB.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) return r.getDouble(1);
        } catch (SQLException e) {
            System.out.println("Error KPI: " + e.getMessage());
        }
        return 0.0;
    }

    private int escalarInt(String sql) {
        try (Connection c = ConexionDB.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) {
            System.out.println("Error KPI: " + e.getMessage());
        }
        return 0;
    }
}
