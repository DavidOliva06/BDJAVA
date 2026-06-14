package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tObsequioCliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tObsequioClienteDAO {

    public List<V1tObsequioCliente> listar() {
        List<V1tObsequioCliente> lista = new ArrayList<>();
        String sql = "SELECT ObsCliCod,CliCod,ObsCod,PedCod,ObsCliFec,EstReg FROM \"V1T_OBSEQUIO_CLIENTE\" ORDER BY ObsCliCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                int ped = r.getInt(4); Integer pedCod = r.wasNull() ? null : ped;
                lista.add(new V1tObsequioCliente(r.getInt(1),r.getInt(2),r.getInt(3),pedCod,r.getTimestamp(5),r.getString(6)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tObsequioCliente o) {
        String sql = "INSERT INTO \"V1T_OBSEQUIO_CLIENTE\"(CliCod,ObsCod,PedCod,ObsCliFec,EstReg) VALUES(?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getCliCod()); p.setInt(2,o.getObsCod());
            if (o.getPedCod() != null) p.setInt(3,o.getPedCod()); else p.setNull(3,Types.INTEGER);
            p.setTimestamp(4, o.getObsCliFec() != null ? o.getObsCliFec() : new Timestamp(System.currentTimeMillis()));
            p.setString(5,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tObsequioCliente o) {
        String sql = "UPDATE \"V1T_OBSEQUIO_CLIENTE\" SET CliCod=?,ObsCod=?,PedCod=?,ObsCliFec=?,EstReg=? WHERE ObsCliCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getCliCod()); p.setInt(2,o.getObsCod());
            if (o.getPedCod() != null) p.setInt(3,o.getPedCod()); else p.setNull(3,Types.INTEGER);
            p.setTimestamp(4,o.getObsCliFec()); p.setString(5,o.getEstReg()); p.setInt(6,o.getObsCliCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_OBSEQUIO_CLIENTE\" WHERE ObsCliCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_OBSEQUIO_CLIENTE\" SET EstReg='I' WHERE ObsCliCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_OBSEQUIO_CLIENTE\" SET EstReg='A' WHERE ObsCliCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
