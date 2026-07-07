package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tPedidoDet;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tPedidoDetDAO {

    public List<V1tPedidoDet> listar() {
        List<V1tPedidoDet> lista = new ArrayList<>();
        String sql = "SELECT PedDetCod,PedCod,ArtCod,PedDetCan,PedDetPre,PedDetSub,EstReg FROM \"V1T_PEDIDO_DET\" ORDER BY PedDetCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tPedidoDet(r.getInt(1),r.getInt(2),r.getInt(3),r.getInt(4),r.getBigDecimal(5),r.getBigDecimal(6),r.getString(7)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public List<V1tPedidoDet> listarPorPedido(int pedCod) {
        List<V1tPedidoDet> lista = new ArrayList<>();
        String sql = "SELECT PedDetCod,PedCod,ArtCod,PedDetCan,PedDetPre,PedDetSub,EstReg FROM \"V1T_PEDIDO_DET\" WHERE PedCod=? AND EstReg='A' ORDER BY PedDetCod";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, pedCod);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) lista.add(new V1tPedidoDet(r.getInt(1),r.getInt(2),r.getInt(3),r.getInt(4),r.getBigDecimal(5),r.getBigDecimal(6),r.getString(7)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tPedidoDet o) {
        String sql = "INSERT INTO \"V1T_PEDIDO_DET\"(PedCod,ArtCod,PedDetCan,PedDetPre,PedDetSub,EstReg) VALUES(?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getPedCod()); p.setInt(2,o.getArtCod()); p.setInt(3,o.getPedDetCan());
            p.setBigDecimal(4,o.getPedDetPre()); p.setBigDecimal(5,o.getPedDetSub()); p.setString(6,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tPedidoDet o) {
        String sql = "UPDATE \"V1T_PEDIDO_DET\" SET PedCod=?,ArtCod=?,PedDetCan=?,PedDetPre=?,PedDetSub=?,EstReg=? WHERE PedDetCod=?";
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
                p.setInt(1,o.getPedCod()); p.setInt(2,o.getArtCod()); p.setInt(3,o.getPedDetCan());
                p.setBigDecimal(4,o.getPedDetPre()); p.setBigDecimal(5,o.getPedDetSub()); p.setString(6,o.getEstReg()); p.setInt(7,o.getPedDetCod());
                return p.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_PEDIDO_DET\" WHERE PedDetCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_PEDIDO_DET\" SET EstReg='I' WHERE PedDetCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_PEDIDO_DET\" SET EstReg='A' WHERE PedDetCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}


