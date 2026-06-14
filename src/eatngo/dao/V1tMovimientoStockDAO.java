package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tMovimientoStock;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tMovimientoStockDAO {

    public List<V1tMovimientoStock> listar() {
        List<V1tMovimientoStock> lista = new ArrayList<>();
        String sql = "SELECT MovStoCod,AlmCod,IngCod,TipMovCod,MovStoFec,MovStoCan,MovStoObs,EstReg FROM \"V1T_MOVIMIENTO_STOCK\" ORDER BY MovStoCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tMovimientoStock(r.getInt(1),r.getInt(2),r.getInt(3),r.getInt(4),r.getTimestamp(5),r.getBigDecimal(6),r.getString(7),r.getString(8)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tMovimientoStock o) {
        String sql = "INSERT INTO \"V1T_MOVIMIENTO_STOCK\"(AlmCod,IngCod,TipMovCod,MovStoFec,MovStoCan,MovStoObs,EstReg) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getAlmCod()); p.setInt(2,o.getIngCod()); p.setInt(3,o.getTipMovCod());
            p.setTimestamp(4, o.getMovStoFec() != null ? o.getMovStoFec() : new Timestamp(System.currentTimeMillis()));
            p.setBigDecimal(5,o.getMovStoCan()); p.setString(6,o.getMovStoObs()); p.setString(7,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tMovimientoStock o) {
        String sql = "UPDATE \"V1T_MOVIMIENTO_STOCK\" SET AlmCod=?,IngCod=?,TipMovCod=?,MovStoFec=?,MovStoCan=?,MovStoObs=?,EstReg=? WHERE MovStoCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getAlmCod()); p.setInt(2,o.getIngCod()); p.setInt(3,o.getTipMovCod());
            p.setTimestamp(4,o.getMovStoFec()); p.setBigDecimal(5,o.getMovStoCan()); p.setString(6,o.getMovStoObs()); p.setString(7,o.getEstReg()); p.setInt(8,o.getMovStoCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_MOVIMIENTO_STOCK\" WHERE MovStoCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_MOVIMIENTO_STOCK\" SET EstReg='I' WHERE MovStoCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_MOVIMIENTO_STOCK\" SET EstReg='A' WHERE MovStoCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
