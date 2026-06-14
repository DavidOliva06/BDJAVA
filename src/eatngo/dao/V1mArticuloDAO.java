package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mArticulo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mArticuloDAO {

    public List<V1mArticulo> listar() {
        List<V1mArticulo> lista = new ArrayList<>();
        String sql = "SELECT ArtCod,TipArtCod,TamCod,ArtNom,ArtPreBas,EstReg FROM \"V1M_ARTICULO\" ORDER BY ArtCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                int tamCod = r.getInt(3);
                lista.add(new V1mArticulo(r.getInt(1),r.getInt(2),r.wasNull()?null:tamCod,r.getString(4),r.getBigDecimal(5),r.getString(6)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mArticulo o) {
        String sql = "INSERT INTO \"V1M_ARTICULO\"(TipArtCod,TamCod,ArtNom,ArtPreBas,EstReg) VALUES(?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getTipArtCod());
            if (o.getTamCod() != null) p.setInt(2,o.getTamCod()); else p.setNull(2,Types.INTEGER);
            p.setString(3,o.getArtNom()); p.setBigDecimal(4,o.getArtPreBas()); p.setString(5,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mArticulo o) {
        String sql = "UPDATE \"V1M_ARTICULO\" SET TipArtCod=?,TamCod=?,ArtNom=?,ArtPreBas=?,EstReg=? WHERE ArtCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,o.getTipArtCod());
            if (o.getTamCod() != null) p.setInt(2,o.getTamCod()); else p.setNull(2,Types.INTEGER);
            p.setString(3,o.getArtNom()); p.setBigDecimal(4,o.getArtPreBas()); p.setString(5,o.getEstReg()); p.setInt(6,o.getArtCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_ARTICULO\" WHERE ArtCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_ARTICULO\" SET EstReg='I' WHERE ArtCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_ARTICULO\" SET EstReg='A' WHERE ArtCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
