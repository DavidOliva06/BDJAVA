package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tPedidoDetIngrediente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tPedidoDetIngredienteDAO {

    public List<V1tPedidoDetIngrediente> listar() {
        List<V1tPedidoDetIngrediente> lista = new ArrayList<>();
        String sql = "SELECT PedDetCod,IngCod,PedDetIngPre,EstReg FROM \"V1T_PEDIDO_DET_INGREDIENTE\" ORDER BY PedDetCod,IngCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tPedidoDetIngrediente(r.getInt(1),r.getInt(2),r.getBigDecimal(3),r.getString(4)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tPedidoDetIngrediente o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"V1T_PEDIDO_DET_INGREDIENTE\"(PedDetCod,IngCod,PedDetIngPre,EstReg) VALUES(?,?,?,?)")) {
            p.setInt(1,o.getPedDetCod()); p.setInt(2,o.getIngCod()); p.setBigDecimal(3,o.getPedDetIngPre()); p.setString(4,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tPedidoDetIngrediente o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_PEDIDO_DET_INGREDIENTE\" SET PedDetIngPre=?,EstReg=? WHERE PedDetCod=? AND IngCod=?")) {
            p.setBigDecimal(1,o.getPedDetIngPre()); p.setString(2,o.getEstReg()); p.setInt(3,o.getPedDetCod()); p.setInt(4,o.getIngCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int pedDetCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_PEDIDO_DET_INGREDIENTE\" WHERE PedDetCod=? AND IngCod=?")) {
            p.setInt(1,pedDetCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int pedDetCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_PEDIDO_DET_INGREDIENTE\" SET EstReg='I' WHERE PedDetCod=? AND IngCod=?")) {
            p.setInt(1,pedDetCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int pedDetCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_PEDIDO_DET_INGREDIENTE\" SET EstReg='A' WHERE PedDetCod=? AND IngCod=?")) {
            p.setInt(1,pedDetCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
