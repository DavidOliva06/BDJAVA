package eatngo.dao;

import eatngo.conexion.ConexionDB;
import eatngo.modelo.V1tPedidoCab;
import eatngo.modelo.V1tPedidoDet;
import java.sql.*;
import java.util.List;

/**
 * Orquestador TRANSACCIONAL del pedido completo (cabecera + detalle).
 * A diferencia de los DAOs por-tabla, aquí una sola Connection con
 * autoCommit=false garantiza atomicidad: o se guarda todo el pedido, o nada.
 */
public class GestionPedidoDAO {

    private static final String INS_CAB =
        "INSERT INTO \"V1T_PEDIDO_CAB\"" +
        "(FraCod,CliCod,CanPedCod,ModPedCod,EstPedCod,PedFec,PedDirEnt,PedCarDom,PedMonMin,PedTot,EstReg) " +
        "VALUES(?,?,?,?,?,?,?,?,?,?,'A')";

    private static final String UPD_CAB =
        "UPDATE \"V1T_PEDIDO_CAB\" SET FraCod=?,CliCod=?,CanPedCod=?,ModPedCod=?,EstPedCod=?," +
        "PedFec=?,PedDirEnt=?,PedCarDom=?,PedMonMin=?,PedTot=?,EstReg=? WHERE PedCod=?";

    private static final String INS_DET =
        "INSERT INTO \"V1T_PEDIDO_DET\"(PedCod,ArtCod,PedDetCan,PedDetPre,PedDetSub,EstReg) " +
        "VALUES(?,?,?,?,?,'A')";

    /** Crea cabecera + líneas en una transacción. Devuelve el PedCod nuevo o -1. */
    public int crearPedido(V1tPedidoCab cab, List<V1tPedidoDet> lineas) {
        Connection c = null;
        try {
            c = ConexionDB.getConnection();
            c.setAutoCommit(false);

            int pedCod;
            // Oracle: recuperamos la PK IDENTITY generada vía getGeneratedKeys().
            try (PreparedStatement p = c.prepareStatement(INS_CAB, new String[]{"PEDCOD"})) {
                enlazarCab(p, cab);
                p.executeUpdate();
                try (ResultSet rs = p.getGeneratedKeys()) {
                    if (!rs.next()) { c.rollback(); return -1; }
                    pedCod = rs.getInt(1);
                }
            }

            insertarLineas(c, pedCod, lineas);

            c.commit();
            return pedCod;
        } catch (SQLException e) {
            revertir(c);
            System.out.println("Error al crear pedido: " + e.getMessage());
            return -1;
        } finally {
            cerrar(c);
        }
    }

    /**
     * Actualiza la cabecera y reemplaza sus líneas en una transacción.
     * Si alguna línea tiene desglose en V1T_PEDIDO_DET_INGREDIENTE (FK), el DELETE
     * falla y se revierte todo sin pérdida de datos.
     */
    public boolean actualizarPedido(V1tPedidoCab cab, List<V1tPedidoDet> lineas) {
        Connection c = null;
        try {
            c = ConexionDB.getConnection();
            c.setAutoCommit(false);

            try (PreparedStatement p = c.prepareStatement(UPD_CAB)) {
                enlazarCab(p, cab);
                p.setString(11, cab.getEstReg() == null ? "A" : cab.getEstReg());
                p.setInt(12, cab.getPedCod());
                p.executeUpdate();
            }

            try (PreparedStatement d = c.prepareStatement("DELETE FROM \"V1T_PEDIDO_DET\" WHERE PedCod=?")) {
                d.setInt(1, cab.getPedCod());
                d.executeUpdate();
            }

            insertarLineas(c, cab.getPedCod(), lineas);

            c.commit();
            return true;
        } catch (SQLException e) {
            revertir(c);
            System.out.println("Error al actualizar pedido: " + e.getMessage());
            return false;
        } finally {
            cerrar(c);
        }
    }

    /** Elimina el pedido completo (detalles + cabecera) en una transacción. */
    public boolean eliminarPedido(int pedCod) {
        Connection c = null;
        try {
            c = ConexionDB.getConnection();
            c.setAutoCommit(false);

            try (PreparedStatement d = c.prepareStatement("DELETE FROM \"V1T_PEDIDO_DET\" WHERE PedCod=?")) {
                d.setInt(1, pedCod);
                d.executeUpdate();
            }
            try (PreparedStatement d = c.prepareStatement("DELETE FROM \"V1T_PEDIDO_CAB\" WHERE PedCod=?")) {
                d.setInt(1, pedCod);
                d.executeUpdate();
            }

            c.commit();
            return true;
        } catch (SQLException e) {
            revertir(c);
            System.out.println("Error al eliminar pedido: " + e.getMessage());
            return false;
        } finally {
            cerrar(c);
        }
    }

    // ---- helpers ----

    private void enlazarCab(PreparedStatement p, V1tPedidoCab o) throws SQLException {
        p.setInt(1, o.getFraCod());
        if (o.getCliCod() != null) p.setInt(2, o.getCliCod()); else p.setNull(2, Types.INTEGER);
        p.setInt(3, o.getCanPedCod());
        p.setInt(4, o.getModPedCod());
        p.setInt(5, o.getEstPedCod());
        p.setTimestamp(6, o.getPedFec() != null ? o.getPedFec() : new Timestamp(System.currentTimeMillis()));
        p.setString(7, o.getPedDirEnt());
        p.setBigDecimal(8, o.getPedCarDom());
        p.setBigDecimal(9, o.getPedMonMin());
        p.setBigDecimal(10, o.getPedTot());
    }

    private void insertarLineas(Connection c, int pedCod, List<V1tPedidoDet> lineas) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(INS_DET)) {
            for (V1tPedidoDet d : lineas) {
                p.setInt(1, pedCod);
                p.setInt(2, d.getArtCod());
                p.setInt(3, d.getPedDetCan());
                p.setBigDecimal(4, d.getPedDetPre());
                p.setBigDecimal(5, d.getPedDetSub());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private void revertir(Connection c) {
        if (c != null) try { c.rollback(); } catch (SQLException ex) { /* ignore */ }
    }

    private void cerrar(Connection c) {
        if (c != null) try { c.setAutoCommit(true); c.close(); } catch (SQLException ex) { /* ignore */ }
    }
}
