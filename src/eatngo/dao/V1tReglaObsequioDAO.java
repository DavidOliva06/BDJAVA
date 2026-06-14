package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tReglaObsequio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tReglaObsequioDAO {

    public List<V1tReglaObsequio> listar() {
        List<V1tReglaObsequio> lista = new ArrayList<>();
        String sql = "SELECT RegObsCod,ObsCod,TipRegObsCod,TipArtCod,RegObsCanMin,RegObsMonMin,EstReg FROM \"V1T_REGLA_OBSEQUIO\" ORDER BY RegObsCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                int tac = r.getInt(4); Integer tipArt = r.wasNull() ? null : tac;
                int can = r.getInt(5); Integer canMin = r.wasNull() ? null : can;
                lista.add(new V1tReglaObsequio(r.getInt(1),r.getInt(2),r.getInt(3),tipArt,canMin,r.getBigDecimal(6),r.getString(7)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tReglaObsequio o) {
        String sql = "INSERT INTO \"V1T_REGLA_OBSEQUIO\"(ObsCod,TipRegObsCod,TipArtCod,RegObsCanMin,RegObsMonMin,EstReg) VALUES(?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getObsCod()); p.setInt(2,o.getTipRegObsCod());
            if (o.getTipArtCod() != null) p.setInt(3,o.getTipArtCod()); else p.setNull(3,Types.INTEGER);
            if (o.getRegObsCanMin() != null) p.setInt(4,o.getRegObsCanMin()); else p.setNull(4,Types.INTEGER);
            if (o.getRegObsMonMin() != null) p.setBigDecimal(5,o.getRegObsMonMin()); else p.setNull(5,Types.NUMERIC);
            p.setString(6,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tReglaObsequio o) {
        String sql = "UPDATE \"V1T_REGLA_OBSEQUIO\" SET ObsCod=?,TipRegObsCod=?,TipArtCod=?,RegObsCanMin=?,RegObsMonMin=?,EstReg=? WHERE RegObsCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getObsCod()); p.setInt(2,o.getTipRegObsCod());
            if (o.getTipArtCod() != null) p.setInt(3,o.getTipArtCod()); else p.setNull(3,Types.INTEGER);
            if (o.getRegObsCanMin() != null) p.setInt(4,o.getRegObsCanMin()); else p.setNull(4,Types.INTEGER);
            if (o.getRegObsMonMin() != null) p.setBigDecimal(5,o.getRegObsMonMin()); else p.setNull(5,Types.NUMERIC);
            p.setString(6,o.getEstReg()); p.setInt(7,o.getRegObsCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_REGLA_OBSEQUIO\" WHERE RegObsCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_REGLA_OBSEQUIO\" SET EstReg='I' WHERE RegObsCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_REGLA_OBSEQUIO\" SET EstReg='A' WHERE RegObsCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
