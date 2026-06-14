package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.GzzTipoMovimientoStock;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GzzTipoMovimientoStockDAO {

    public List<GzzTipoMovimientoStock> listar() {
        List<GzzTipoMovimientoStock> lista = new ArrayList<>();
        String sql = "SELECT TipMovCod,TipMovDes,EstReg FROM \"GZZ_TIPO_MOVIMIENTO_STOCK\" ORDER BY TipMovCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new GzzTipoMovimientoStock(r.getInt(1), r.getString(2), r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(GzzTipoMovimientoStock o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"GZZ_TIPO_MOVIMIENTO_STOCK\"(TipMovDes,EstReg) VALUES(?,?)")) {
            p.setString(1, o.getTipMovDes()); p.setString(2, "A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(GzzTipoMovimientoStock o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_MOVIMIENTO_STOCK\" SET TipMovDes=?,EstReg=? WHERE TipMovCod=?")) {
            p.setString(1, o.getTipMovDes()); p.setString(2, o.getEstReg()); p.setInt(3, o.getTipMovCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"GZZ_TIPO_MOVIMIENTO_STOCK\" WHERE TipMovCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_MOVIMIENTO_STOCK\" SET EstReg='I' WHERE TipMovCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_MOVIMIENTO_STOCK\" SET EstReg='A' WHERE TipMovCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
