package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.GzzEstadoPedido;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GzzEstadoPedidoDAO {

    public List<GzzEstadoPedido> listar() {
        List<GzzEstadoPedido> lista = new ArrayList<>();
        String sql = "SELECT EstPedCod,EstPedDes,EstReg FROM \"GZZ_ESTADO_PEDIDO\" ORDER BY EstPedCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new GzzEstadoPedido(r.getInt(1), r.getString(2), r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(GzzEstadoPedido o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"GZZ_ESTADO_PEDIDO\"(EstPedDes,EstReg) VALUES(?,?)")) {
            p.setString(1, o.getEstPedDes()); p.setString(2, "A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(GzzEstadoPedido o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_ESTADO_PEDIDO\" SET EstPedDes=?,EstReg=? WHERE EstPedCod=?")) {
            p.setString(1, o.getEstPedDes()); p.setString(2, o.getEstReg()); p.setInt(3, o.getEstPedCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"GZZ_ESTADO_PEDIDO\" WHERE EstPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_ESTADO_PEDIDO\" SET EstReg='I' WHERE EstPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_ESTADO_PEDIDO\" SET EstReg='A' WHERE EstPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
