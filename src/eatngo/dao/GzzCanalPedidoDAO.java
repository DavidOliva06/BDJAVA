package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.GzzCanalPedido;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GzzCanalPedidoDAO {

    public List<GzzCanalPedido> listar() {
        List<GzzCanalPedido> lista = new ArrayList<>();
        String sql = "SELECT CanPedCod,CanPedDes,EstReg FROM \"GZZ_CANAL_PEDIDO\" ORDER BY CanPedCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new GzzCanalPedido(r.getInt(1), r.getString(2), r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(GzzCanalPedido o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"GZZ_CANAL_PEDIDO\"(CanPedDes,EstReg) VALUES(?,?)")) {
            p.setString(1, o.getCanPedDes()); p.setString(2, "A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(GzzCanalPedido o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_CANAL_PEDIDO\" SET CanPedDes=?,EstReg=? WHERE CanPedCod=?")) {
            p.setString(1, o.getCanPedDes()); p.setString(2, o.getEstReg()); p.setInt(3, o.getCanPedCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"GZZ_CANAL_PEDIDO\" WHERE CanPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_CANAL_PEDIDO\" SET EstReg='I' WHERE CanPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_CANAL_PEDIDO\" SET EstReg='A' WHERE CanPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
