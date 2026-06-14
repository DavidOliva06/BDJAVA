package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mScooter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mScooterDAO {

    public List<V1mScooter> listar() {
        List<V1mScooter> lista = new ArrayList<>();
        String sql = "SELECT ScoCod,ScoPla,ScoAno,EstReg FROM \"V1M_SCOOTER\" ORDER BY ScoCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                int ano = r.getInt(3);
                lista.add(new V1mScooter(r.getInt(1),r.getString(2),r.wasNull()?null:ano,r.getString(4)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mScooter o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"V1M_SCOOTER\"(ScoPla,ScoAno,EstReg) VALUES(?,?,?)")) {
            p.setString(1,o.getScoPla());
            if (o.getScoAno() != null) p.setInt(2,o.getScoAno()); else p.setNull(2,Types.INTEGER);
            p.setString(3,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mScooter o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_SCOOTER\" SET ScoPla=?,ScoAno=?,EstReg=? WHERE ScoCod=?")) {
            p.setString(1,o.getScoPla());
            if (o.getScoAno() != null) p.setInt(2,o.getScoAno()); else p.setNull(2,Types.INTEGER);
            p.setString(3,o.getEstReg()); p.setInt(4,o.getScoCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_SCOOTER\" WHERE ScoCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_SCOOTER\" SET EstReg='I' WHERE ScoCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_SCOOTER\" SET EstReg='A' WHERE ScoCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
