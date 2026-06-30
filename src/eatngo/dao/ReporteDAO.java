package eatngo.dao;
import eatngo.conexion.ConexionDB;
import eatngo.modelo.ReporteVenta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    // CONSUMO DE VISTA: SELECT directo a la vista de la Base de Datos
    public List<ReporteVenta> obtenerConsolidadoPedidos() {
        List<ReporteVenta> lista = new ArrayList<>();
        String sql = "SELECT pedcod, franom, cliente, canal, modalidad, estado, pedfec, pedtot FROM vw_consolidado_pedidos ORDER BY pedfec DESC";
        
        try (Connection con = ConexionDB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                lista.add(new ReporteVenta(
                    rs.getInt("pedcod"), rs.getString("franom"), rs.getString("cliente"),
                    rs.getString("canal"), rs.getString("modalidad"), rs.getString("estado"),
                    rs.getTimestamp("pedfec"), rs.getDouble("pedtot")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error en Vista: " + e.getMessage());
        }
        return lista;
    }

    // INVOCACIÓN DE PROCEDIMIENTO ALMACENADO: Uso de CallableStatement y parámetro OUT
    public double calcularVentasPorRango(Timestamp inicio, Timestamp fin) {
        String sql = "CALL pa_generar_reporte_ventas(?, ?, ?)";
        double total = 0.0;
        
        try (Connection con = ConexionDB.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            
            cs.setTimestamp(1, inicio); // Parámetro IN 1
            cs.setTimestamp(2, fin);    // Parámetro IN 2
            cs.registerOutParameter(3, java.sql.Types.NUMERIC); // Parámetro OUT 3 (Definido en Postgres)
            
            cs.execute(); // Ejecuta la subrutina en el servidor
            // si el servidor devuelve un valor, extraerlo limpiamente
            java.math.BigDecimal BDtotal = cs.getBigDecimal(3);
            if (BDtotal != null) {
                total = BDtotal.doubleValue();
            }
            
        } catch (SQLException e) {
            System.out.println("Error en Procedimiento: " + e.getMessage());
        }
        return total;
    }
}
