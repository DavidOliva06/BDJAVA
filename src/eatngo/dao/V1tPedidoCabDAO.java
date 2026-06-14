package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tPedidoCab;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tPedidoCabDAO {

    public List<V1tPedidoCab> listar() {
        List<V1tPedidoCab> lista = new ArrayList<>();
        String sql = "SELECT PedCod,FraCod,CliCod,CanPedCod,ModPedCod,EstPedCod,PedFec,PedDirEnt,PedCarDom,PedMonMin,PedTot,EstReg FROM \"V1T_PEDIDO_CAB\" ORDER BY PedCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                int cli = r.getInt(3); Integer cliCod = r.wasNull() ? null : cli;
                lista.add(new V1tPedidoCab(r.getInt(1),r.getInt(2),cliCod,r.getInt(4),r.getInt(5),r.getInt(6),r.getTimestamp(7),r.getString(8),r.getBigDecimal(9),r.getBigDecimal(10),r.getBigDecimal(11),r.getString(12)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tPedidoCab o) {
        String sql = "INSERT INTO \"V1T_PEDIDO_CAB\"(FraCod,CliCod,CanPedCod,ModPedCod,EstPedCod,PedFec,PedDirEnt,PedCarDom,PedMonMin,PedTot,EstReg) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getFraCod());
            if (o.getCliCod() != null) p.setInt(2,o.getCliCod()); else p.setNull(2,Types.INTEGER);
            p.setInt(3,o.getCanPedCod()); p.setInt(4,o.getModPedCod()); p.setInt(5,o.getEstPedCod());
            p.setTimestamp(6, o.getPedFec() != null ? o.getPedFec() : new Timestamp(System.currentTimeMillis()));
            p.setString(7,o.getPedDirEnt()); p.setBigDecimal(8,o.getPedCarDom()); p.setBigDecimal(9,o.getPedMonMin()); p.setBigDecimal(10,o.getPedTot()); p.setString(11,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tPedidoCab o) {
        String sql = "UPDATE \"V1T_PEDIDO_CAB\" SET FraCod=?,CliCod=?,CanPedCod=?,ModPedCod=?,EstPedCod=?,PedFec=?,PedDirEnt=?,PedCarDom=?,PedMonMin=?,PedTot=?,EstReg=? WHERE PedCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getFraCod());
            if (o.getCliCod() != null) p.setInt(2,o.getCliCod()); else p.setNull(2,Types.INTEGER);
            p.setInt(3,o.getCanPedCod()); p.setInt(4,o.getModPedCod()); p.setInt(5,o.getEstPedCod());
            p.setTimestamp(6,o.getPedFec()); p.setString(7,o.getPedDirEnt()); p.setBigDecimal(8,o.getPedCarDom());
            p.setBigDecimal(9,o.getPedMonMin()); p.setBigDecimal(10,o.getPedTot()); p.setString(11,o.getEstReg()); p.setInt(12,o.getPedCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_PEDIDO_CAB\" WHERE PedCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_PEDIDO_CAB\" SET EstReg='I' WHERE PedCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_PEDIDO_CAB\" SET EstReg='A' WHERE PedCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
