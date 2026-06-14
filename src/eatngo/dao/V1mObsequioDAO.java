package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mObsequio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mObsequioDAO {

    public List<V1mObsequio> listar() {
        List<V1mObsequio> lista = new ArrayList<>();
        String sql = "SELECT ObsCod,ObsDes,ObsSto,EstReg FROM \"V1M_OBSEQUIO\" ORDER BY ObsCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1mObsequio(r.getInt(1),r.getString(2),r.getInt(3),r.getString(4)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mObsequio o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"V1M_OBSEQUIO\"(ObsDes,ObsSto,EstReg) VALUES(?,?,?)")) {
            p.setString(1,o.getObsDes()); p.setInt(2,o.getObsSto()); p.setString(3,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mObsequio o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_OBSEQUIO\" SET ObsDes=?,ObsSto=?,EstReg=? WHERE ObsCod=?")) {
            p.setString(1,o.getObsDes()); p.setInt(2,o.getObsSto()); p.setString(3,o.getEstReg()); p.setInt(4,o.getObsCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_OBSEQUIO\" WHERE ObsCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_OBSEQUIO\" SET EstReg='I' WHERE ObsCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_OBSEQUIO\" SET EstReg='A' WHERE ObsCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
