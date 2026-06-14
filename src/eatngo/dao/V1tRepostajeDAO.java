package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tRepostaje;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tRepostajeDAO {

    public List<V1tRepostaje> listar() {
        List<V1tRepostaje> lista = new ArrayList<>();
        String sql = "SELECT RepGasCod,ScoCod,RepGasFec,RepGasKm,RepGasCan,RepGasCos,RepGasBol,EstReg FROM \"V1T_REPOSTAJE\" ORDER BY RepGasCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tRepostaje(r.getInt(1),r.getInt(2),r.getTimestamp(3),r.getBigDecimal(4),r.getBigDecimal(5),r.getBigDecimal(6),r.getString(7),r.getString(8)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tRepostaje o) {
        String sql = "INSERT INTO \"V1T_REPOSTAJE\"(ScoCod,RepGasFec,RepGasKm,RepGasCan,RepGasCos,RepGasBol,EstReg) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getScoCod());
            p.setTimestamp(2, o.getRepGasFec() != null ? o.getRepGasFec() : new Timestamp(System.currentTimeMillis()));
            p.setBigDecimal(3,o.getRepGasKm());
            if (o.getRepGasCan() != null) p.setBigDecimal(4,o.getRepGasCan()); else p.setNull(4,Types.NUMERIC);
            p.setBigDecimal(5,o.getRepGasCos()); p.setString(6,o.getRepGasBol()); p.setString(7,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tRepostaje o) {
        String sql = "UPDATE \"V1T_REPOSTAJE\" SET ScoCod=?,RepGasFec=?,RepGasKm=?,RepGasCan=?,RepGasCos=?,RepGasBol=?,EstReg=? WHERE RepGasCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getScoCod()); p.setTimestamp(2,o.getRepGasFec()); p.setBigDecimal(3,o.getRepGasKm());
            if (o.getRepGasCan() != null) p.setBigDecimal(4,o.getRepGasCan()); else p.setNull(4,Types.NUMERIC);
            p.setBigDecimal(5,o.getRepGasCos()); p.setString(6,o.getRepGasBol()); p.setString(7,o.getEstReg()); p.setInt(8,o.getRepGasCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_REPOSTAJE\" WHERE RepGasCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_REPOSTAJE\" SET EstReg='I' WHERE RepGasCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_REPOSTAJE\" SET EstReg='A' WHERE RepGasCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
