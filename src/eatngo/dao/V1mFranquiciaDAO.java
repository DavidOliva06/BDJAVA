package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mFranquicia;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mFranquiciaDAO {

    public List<V1mFranquicia> listar() {
        List<V1mFranquicia> lista = new ArrayList<>();
        String sql = "SELECT FraCod,FraNom,FraDir,FraCiu,FraReg,FraTel,EstReg FROM \"V1M_FRANQUICIA\" ORDER BY FraCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1mFranquicia(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mFranquicia o) {
        String sql = "INSERT INTO \"V1M_FRANQUICIA\"(FraNom,FraDir,FraCiu,FraReg,FraTel,EstReg) VALUES(?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1,o.getFraNom()); p.setString(2,o.getFraDir()); p.setString(3,o.getFraCiu());
            p.setString(4,o.getFraReg()); p.setString(5,o.getFraTel()); p.setString(6,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mFranquicia o) {
        String sql = "UPDATE \"V1M_FRANQUICIA\" SET FraNom=?,FraDir=?,FraCiu=?,FraReg=?,FraTel=?,EstReg=? WHERE FraCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1,o.getFraNom()); p.setString(2,o.getFraDir()); p.setString(3,o.getFraCiu());
            p.setString(4,o.getFraReg()); p.setString(5,o.getFraTel()); p.setString(6,o.getEstReg()); p.setInt(7,o.getFraCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_FRANQUICIA\" WHERE FraCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_FRANQUICIA\" SET EstReg='I' WHERE FraCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_FRANQUICIA\" SET EstReg='A' WHERE FraCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
