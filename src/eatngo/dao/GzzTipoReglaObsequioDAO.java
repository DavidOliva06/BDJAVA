package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.GzzTipoReglaObsequio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GzzTipoReglaObsequioDAO {

    public List<GzzTipoReglaObsequio> listar() {
        List<GzzTipoReglaObsequio> lista = new ArrayList<>();
        String sql = "SELECT TipRegObsCod,TipRegObsDes,EstReg FROM \"GZZ_TIPO_REGLA_OBSEQUIO\" ORDER BY TipRegObsCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new GzzTipoReglaObsequio(r.getInt(1), r.getString(2), r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(GzzTipoReglaObsequio o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"GZZ_TIPO_REGLA_OBSEQUIO\"(TipRegObsDes,EstReg) VALUES(?,?)")) {
            p.setString(1, o.getTipRegObsDes()); p.setString(2, "A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(GzzTipoReglaObsequio o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_REGLA_OBSEQUIO\" SET TipRegObsDes=?,EstReg=? WHERE TipRegObsCod=?")) {
            p.setString(1, o.getTipRegObsDes()); p.setString(2, o.getEstReg()); p.setInt(3, o.getTipRegObsCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"GZZ_TIPO_REGLA_OBSEQUIO\" WHERE TipRegObsCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_REGLA_OBSEQUIO\" SET EstReg='I' WHERE TipRegObsCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_REGLA_OBSEQUIO\" SET EstReg='A' WHERE TipRegObsCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
