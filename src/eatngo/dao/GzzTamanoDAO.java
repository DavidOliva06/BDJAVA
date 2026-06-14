package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.GzzTamano;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GzzTamanoDAO {

    public List<GzzTamano> listar() {
        List<GzzTamano> lista = new ArrayList<>();
        String sql = "SELECT TamCod,TamDes,EstReg FROM \"GZZ_TAMANO\" ORDER BY TamCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new GzzTamano(r.getInt(1), r.getString(2), r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(GzzTamano o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"GZZ_TAMANO\"(TamDes,EstReg) VALUES(?,?)")) {
            p.setString(1, o.getTamDes()); p.setString(2, "A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(GzzTamano o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TAMANO\" SET TamDes=?,EstReg=? WHERE TamCod=?")) {
            p.setString(1, o.getTamDes()); p.setString(2, o.getEstReg()); p.setInt(3, o.getTamCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"GZZ_TAMANO\" WHERE TamCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TAMANO\" SET EstReg='I' WHERE TamCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TAMANO\" SET EstReg='A' WHERE TamCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
