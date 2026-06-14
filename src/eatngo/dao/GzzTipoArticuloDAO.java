package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.GzzTipoArticulo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GzzTipoArticuloDAO {

    public List<GzzTipoArticulo> listar() {
        List<GzzTipoArticulo> lista = new ArrayList<>();
        String sql = "SELECT TipArtCod,TipArtDes,EstReg FROM \"GZZ_TIPO_ARTICULO\" ORDER BY TipArtCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new GzzTipoArticulo(r.getInt(1), r.getString(2), r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(GzzTipoArticulo o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"GZZ_TIPO_ARTICULO\"(TipArtDes,EstReg) VALUES(?,?)")) {
            p.setString(1, o.getTipArtDes()); p.setString(2, "A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(GzzTipoArticulo o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_ARTICULO\" SET TipArtDes=?,EstReg=? WHERE TipArtCod=?")) {
            p.setString(1, o.getTipArtDes()); p.setString(2, o.getEstReg()); p.setInt(3, o.getTipArtCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"GZZ_TIPO_ARTICULO\" WHERE TipArtCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_ARTICULO\" SET EstReg='I' WHERE TipArtCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"GZZ_TIPO_ARTICULO\" SET EstReg='A' WHERE TipArtCod=?")) {
            p.setInt(1, cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
