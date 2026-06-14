package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mRepartidor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mRepartidorDAO {

    public List<V1mRepartidor> listar() {
        List<V1mRepartidor> lista = new ArrayList<>();
        String sql = "SELECT RepCod,RepDoc,RepNom,RepTel,EstReg FROM \"V1M_REPARTIDOR\" ORDER BY RepCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1mRepartidor(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mRepartidor o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO \"V1M_REPARTIDOR\"(RepDoc,RepNom,RepTel,EstReg) VALUES(?,?,?,?)")) {
            p.setString(1,o.getRepDoc()); p.setString(2,o.getRepNom()); p.setString(3,o.getRepTel()); p.setString(4,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mRepartidor o) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_REPARTIDOR\" SET RepDoc=?,RepNom=?,RepTel=?,EstReg=? WHERE RepCod=?")) {
            p.setString(1,o.getRepDoc()); p.setString(2,o.getRepNom()); p.setString(3,o.getRepTel()); p.setString(4,o.getEstReg()); p.setInt(5,o.getRepCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_REPARTIDOR\" WHERE RepCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_REPARTIDOR\" SET EstReg='I' WHERE RepCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_REPARTIDOR\" SET EstReg='A' WHERE RepCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
