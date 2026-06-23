package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.ReporteVenta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    // 1. Método que consume la Vista transaccional avanzada integrada (vw_consolidado_pedidos)
    public List<ReporteVenta> obtenerConsolidadoPedidos() {
        List<ReporteVenta> lista = new ArrayList<>();
        String sql = "SELECT pedcod, franom, cliente, canal, modalidad, estado, pedfec, pedtot FROM vw_consolidado_pedidos ORDER BY pedfec DESC";
        
        try (Connection con = ConexionDB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                ReporteVenta r = new ReporteVenta(
                    rs.getInt("pedcod"),
                    rs.getString("franom"),
                    rs.getString("cliente"),
                    rs.getString("canal"),
                    rs.getString("modalidad"),
                    rs.getString("estado"),
                    rs.getTimestamp("pedfec"),
                    rs.getDouble("pedtot")
                );
                lista.add(r);
            }
        } catch (SQLException e) {
            System.out.println("Error al leer la vista analítica: " + e.getMessage());
        }
        return lista;
    }

    // 2. Método que invoca al Procedimiento Almacenado de control (pa_generar_reporte_ventas)
    public double calcularVentasPorRango(Timestamp inicio, Timestamp fin) {
        String sql = "CALL pa_generar_reporte_ventas(?, ?, ?)";
        double total = 0.0;
        
        try (Connection con = ConexionDB.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            
            // Asignación de parámetros de Entrada (IN)
            cs.setTimestamp(1, inicio);
            cs.setTimestamp(2, fin);
            
            // Registro del parámetro lógico de Salida (OUT)
            cs.registerOutParameter(3, Types.NUMERIC);
            
            // Ejecución de la subrutina en el servidor PostgreSQL
            cs.execute();
            
            // Recuperación del resultado calculado
            total = cs.getDouble(3);
            
        } catch (SQLException e) {
            System.out.println("Error al ejecutar el procedimiento almacenado: " + e.getMessage());
        }
        return total;
    }
}
