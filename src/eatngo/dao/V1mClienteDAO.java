package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1mCliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class V1mClienteDAO {

    public List<V1mCliente> listar() {
        List<V1mCliente> lista = new ArrayList<>();
        String sql = "SELECT CliCod,CliDoc,CliNom,CliApe,CliTel,CliDir,EstReg FROM \"V1M_CLIENTE\" ORDER BY CliCod";
        try (Connection c = ConexionDB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(new V1mCliente(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(V1mCliente o) {
        String sql = "INSERT INTO \"V1M_CLIENTE\"(CliDoc,CliNom,CliApe,CliTel,CliDir,EstReg) VALUES(?,?,?,?,?,?)";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1,o.getCliDoc()); p.setString(2,o.getCliNom()); p.setString(3,o.getCliApe());
            p.setString(4,o.getCliTel()); p.setString(5,o.getCliDir()); p.setString(6,"A");
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(V1mCliente o) {
        String sql = "UPDATE \"V1M_CLIENTE\" SET CliDoc=?,CliNom=?,CliApe=?,CliTel=?,CliDir=?,EstReg=? WHERE CliCod=?";
        try (Connection c = ConexionDB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1,o.getCliDoc()); p.setString(2,o.getCliNom()); p.setString(3,o.getCliApe());
            p.setString(4,o.getCliTel()); p.setString(5,o.getCliDir()); p.setString(6,o.getEstReg()); p.setInt(7,o.getCliCod());
            return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM \"V1M_CLIENTE\" WHERE CliCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_CLIENTE\" SET EstReg='I' WHERE CliCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean reactivar(int cod) {
        try (Connection c = ConexionDB.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE \"V1M_CLIENTE\" SET EstReg='A' WHERE CliCod=?")) {
            p.setInt(1,cod); return p.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
