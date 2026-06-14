package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mAlmacen;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mAlmacenDAO {

    public List<V1mAlmacen> listar() {
        List<V1mAlmacen> lista = new ArrayList<>();
        String sql = "SELECT AlmCod,FraCod,AlmNom,EstReg FROM \"V1M_ALMACEN\" ORDER BY AlmCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1mAlmacen(r.getInt(1),r.getInt(2),r.getString(3),r.getString(4)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mAlmacen o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"V1M_ALMACEN\"(FraCod,AlmNom,EstReg) VALUES(?,?,?)")) {
            p.setInt(1,o.getFraCod()); p.setString(2,o.getAlmNom()); p.setString(3,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mAlmacen o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_ALMACEN\" SET FraCod=?,AlmNom=?,EstReg=? WHERE AlmCod=?")) {
            p.setInt(1,o.getFraCod()); p.setString(2,o.getAlmNom()); p.setString(3,o.getEstReg()); p.setInt(4,o.getAlmCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_ALMACEN\" WHERE AlmCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_ALMACEN\" SET EstReg='I' WHERE AlmCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_ALMACEN\" SET EstReg='A' WHERE AlmCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
