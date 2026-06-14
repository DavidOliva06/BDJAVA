package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mIngrediente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mIngredienteDAO {

    public List<V1mIngrediente> listar() {
        List<V1mIngrediente> lista = new ArrayList<>();
        String sql = "SELECT IngCod,IngNom,EstReg FROM \"V1M_INGREDIENTE\" ORDER BY IngCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1mIngrediente(r.getInt(1),r.getString(2),r.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mIngrediente o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"V1M_INGREDIENTE\"(IngNom,EstReg) VALUES(?,?)")) {
            p.setString(1,o.getIngNom()); p.setString(2,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mIngrediente o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_INGREDIENTE\" SET IngNom=?,EstReg=? WHERE IngCod=?")) {
            p.setString(1,o.getIngNom()); p.setString(2,o.getEstReg()); p.setInt(3,o.getIngCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_INGREDIENTE\" WHERE IngCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_INGREDIENTE\" SET EstReg='I' WHERE IngCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_INGREDIENTE\" SET EstReg='A' WHERE IngCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
