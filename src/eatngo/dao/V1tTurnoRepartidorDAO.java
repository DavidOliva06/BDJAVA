package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tTurnoRepartidor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tTurnoRepartidorDAO {

    public List<V1tTurnoRepartidor> listar() {
        List<V1tTurnoRepartidor> lista = new ArrayList<>();
        String sql = "SELECT TurRepCod,RepCod,ScoCod,TurRepFec,TurRepKmIni,TurRepKmFin,EstReg FROM \"V1T_TURNO_REPARTIDOR\" ORDER BY TurRepCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tTurnoRepartidor(r.getInt(1),r.getInt(2),r.getInt(3),r.getDate(4),r.getBigDecimal(5),r.getBigDecimal(6),r.getString(7)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tTurnoRepartidor o) {
        String sql = "INSERT INTO \"V1T_TURNO_REPARTIDOR\"(RepCod,ScoCod,TurRepFec,TurRepKmIni,TurRepKmFin,EstReg) VALUES(?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getRepCod()); p.setInt(2,o.getScoCod());
            p.setDate(3, o.getTurRepFec() != null ? o.getTurRepFec() : new Date(System.currentTimeMillis()));
            p.setBigDecimal(4,o.getTurRepKmIni());
            if (o.getTurRepKmFin() != null) p.setBigDecimal(5,o.getTurRepKmFin()); else p.setNull(5,Types.NUMERIC);
            p.setString(6,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tTurnoRepartidor o) {
        String sql = "UPDATE \"V1T_TURNO_REPARTIDOR\" SET RepCod=?,ScoCod=?,TurRepFec=?,TurRepKmIni=?,TurRepKmFin=?,EstReg=? WHERE TurRepCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getRepCod()); p.setInt(2,o.getScoCod()); p.setDate(3,o.getTurRepFec());
            p.setBigDecimal(4,o.getTurRepKmIni());
            if (o.getTurRepKmFin() != null) p.setBigDecimal(5,o.getTurRepKmFin()); else p.setNull(5,Types.NUMERIC);
            p.setString(6,o.getEstReg()); p.setInt(7,o.getTurRepCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_TURNO_REPARTIDOR\" WHERE TurRepCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_TURNO_REPARTIDOR\" SET EstReg='I' WHERE TurRepCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_TURNO_REPARTIDOR\" SET EstReg='A' WHERE TurRepCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
