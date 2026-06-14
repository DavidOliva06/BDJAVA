package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tReparto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tRepartoDAO {

    public List<V1tReparto> listar() {
        List<V1tReparto> lista = new ArrayList<>();
        String sql = "SELECT RepPedCod,PedCod,TurRepCod,RepPedFecSal,RepPedFecEnt,RepPedKmIni,RepPedKmFin,EstReg FROM \"V1T_REPARTO\" ORDER BY RepPedCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tReparto(r.getInt(1),r.getInt(2),r.getInt(3),r.getTimestamp(4),r.getTimestamp(5),r.getBigDecimal(6),r.getBigDecimal(7),r.getString(8)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tReparto o) {
        String sql = "INSERT INTO \"V1T_REPARTO\"(PedCod,TurRepCod,RepPedFecSal,RepPedFecEnt,RepPedKmIni,RepPedKmFin,EstReg) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getPedCod()); p.setInt(2,o.getTurRepCod());
            if (o.getRepPedFecSal() != null) p.setTimestamp(3,o.getRepPedFecSal()); else p.setNull(3,Types.TIMESTAMP);
            if (o.getRepPedFecEnt() != null) p.setTimestamp(4,o.getRepPedFecEnt()); else p.setNull(4,Types.TIMESTAMP);
            if (o.getRepPedKmIni() != null) p.setBigDecimal(5,o.getRepPedKmIni()); else p.setNull(5,Types.NUMERIC);
            if (o.getRepPedKmFin() != null) p.setBigDecimal(6,o.getRepPedKmFin()); else p.setNull(6,Types.NUMERIC);
            p.setString(7,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tReparto o) {
        String sql = "UPDATE \"V1T_REPARTO\" SET PedCod=?,TurRepCod=?,RepPedFecSal=?,RepPedFecEnt=?,RepPedKmIni=?,RepPedKmFin=?,EstReg=? WHERE RepPedCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getPedCod()); p.setInt(2,o.getTurRepCod());
            if (o.getRepPedFecSal() != null) p.setTimestamp(3,o.getRepPedFecSal()); else p.setNull(3,Types.TIMESTAMP);
            if (o.getRepPedFecEnt() != null) p.setTimestamp(4,o.getRepPedFecEnt()); else p.setNull(4,Types.TIMESTAMP);
            if (o.getRepPedKmIni() != null) p.setBigDecimal(5,o.getRepPedKmIni()); else p.setNull(5,Types.NUMERIC);
            if (o.getRepPedKmFin() != null) p.setBigDecimal(6,o.getRepPedKmFin()); else p.setNull(6,Types.NUMERIC);
            p.setString(7,o.getEstReg()); p.setInt(8,o.getRepPedCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_REPARTO\" WHERE RepPedCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_REPARTO\" SET EstReg='I' WHERE RepPedCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_REPARTO\" SET EstReg='A' WHERE RepPedCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
