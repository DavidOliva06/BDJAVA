package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tStock;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tStockDAO {

    public List<V1tStock> listar() {
        List<V1tStock> lista = new ArrayList<>();
        String sql = "SELECT AlmCod,IngCod,StoAct,StoMin,StoSeg,StoMax,EstReg FROM \"V1T_STOCK\" ORDER BY AlmCod,IngCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tStock(r.getInt(1),r.getInt(2),r.getBigDecimal(3),r.getBigDecimal(4),r.getBigDecimal(5),r.getBigDecimal(6),r.getString(7)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tStock o) {
        String sql = "INSERT INTO \"V1T_STOCK\"(AlmCod,IngCod,StoAct,StoMin,StoSeg,StoMax,EstReg) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getAlmCod()); p.setInt(2,o.getIngCod()); p.setBigDecimal(3,o.getStoAct());
            p.setBigDecimal(4,o.getStoMin()); p.setBigDecimal(5,o.getStoSeg()); p.setBigDecimal(6,o.getStoMax()); p.setString(7,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tStock o) {
        String sql = "UPDATE \"V1T_STOCK\" SET StoAct=?,StoMin=?,StoSeg=?,StoMax=?,EstReg=? WHERE AlmCod=? AND IngCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setBigDecimal(1,o.getStoAct()); p.setBigDecimal(2,o.getStoMin()); p.setBigDecimal(3,o.getStoSeg());
            p.setBigDecimal(4,o.getStoMax()); p.setString(5,o.getEstReg()); p.setInt(6,o.getAlmCod()); p.setInt(7,o.getIngCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int almCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_STOCK\" WHERE AlmCod=? AND IngCod=?")) {
            p.setInt(1,almCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int almCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_STOCK\" SET EstReg='I' WHERE AlmCod=? AND IngCod=?")) {
            p.setInt(1,almCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int almCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_STOCK\" SET EstReg='A' WHERE AlmCod=? AND IngCod=?")) {
            p.setInt(1,almCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
