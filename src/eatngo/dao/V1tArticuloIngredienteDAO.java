package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tArticuloIngrediente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1tArticuloIngredienteDAO {

    public List<V1tArticuloIngrediente> listar() {
        List<V1tArticuloIngrediente> lista = new ArrayList<>();
        String sql = "SELECT ArtCod,IngCod,ArtIngPre,ArtIngCan,EstReg FROM \"V1T_ARTICULO_INGREDIENTE\" ORDER BY ArtCod,IngCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1tArticuloIngrediente(r.getInt(1),r.getInt(2),r.getBigDecimal(3),r.getBigDecimal(4),r.getString(5)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1tArticuloIngrediente o) {
        String sql = "INSERT INTO \"V1T_ARTICULO_INGREDIENTE\"(ArtCod,IngCod,ArtIngPre,ArtIngCan,EstReg) VALUES(?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getArtCod()); p.setInt(2,o.getIngCod()); p.setBigDecimal(3,o.getArtIngPre()); p.setBigDecimal(4,o.getArtIngCan()); p.setString(5,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1tArticuloIngrediente o) {
        String sql = "UPDATE \"V1T_ARTICULO_INGREDIENTE\" SET ArtIngPre=?,ArtIngCan=?,EstReg=? WHERE ArtCod=? AND IngCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setBigDecimal(1,o.getArtIngPre()); p.setBigDecimal(2,o.getArtIngCan()); p.setString(3,o.getEstReg()); p.setInt(4,o.getArtCod()); p.setInt(5,o.getIngCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int artCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1T_ARTICULO_INGREDIENTE\" WHERE ArtCod=? AND IngCod=?")) {
            p.setInt(1,artCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int artCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_ARTICULO_INGREDIENTE\" SET EstReg='I' WHERE ArtCod=? AND IngCod=?")) {
            p.setInt(1,artCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int artCod, int ingCod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1T_ARTICULO_INGREDIENTE\" SET EstReg='A' WHERE ArtCod=? AND IngCod=?")) {
            p.setInt(1,artCod); p.setInt(2,ingCod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
