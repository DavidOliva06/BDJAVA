package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.GzzModalidadPedido;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GzzModalidadPedidoDAO {

    public List<GzzModalidadPedido> listar() {
        List<GzzModalidadPedido> lista = new ArrayList<>();
        String sql = "SELECT ModPedCod,ModPedDes,EstReg FROM \"GZZ_MODALIDAD_PEDIDO\" ORDER BY ModPedCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new GzzModalidadPedido(r.getInt(1), r.getString(2), r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(GzzModalidadPedido o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"GZZ_MODALIDAD_PEDIDO\"(ModPedDes,EstReg) VALUES(?,?)")) {
            p.setString(1, o.getModPedDes()); p.setString(2, "A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(GzzModalidadPedido o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_MODALIDAD_PEDIDO\" SET ModPedDes=?,EstReg=? WHERE ModPedCod=?")) {
            p.setString(1, o.getModPedDes()); p.setString(2, o.getEstReg()); p.setInt(3, o.getModPedCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"GZZ_MODALIDAD_PEDIDO\" WHERE ModPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_MODALIDAD_PEDIDO\" SET EstReg='I' WHERE ModPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_MODALIDAD_PEDIDO\" SET EstReg='A' WHERE ModPedCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
