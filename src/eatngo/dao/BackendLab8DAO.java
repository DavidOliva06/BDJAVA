package eatngo.dao;

import eatngo.conexion.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO del Laboratorio 8: consume las VISTAS, invoca los PROCEDIMIENTOS ALMACENADOS
 * y dispara / captura la salida de los TRIGGERS (mensajes RAISE NOTICE).
 *
 * Los mensajes NOTICE de PL/pgSQL llegan al driver JDBC como una cadena de
 * SQLWarning asociada al Statement luego de ejecutar la sentencia.
 */
public class BackendLab8DAO {

    /** Estructura genérica para poblar cualquier JTable a partir de una vista. */
    public static class ResultadoTabla {
        public final String[] columnas;
        public final List<Object[]> filas;
        public ResultadoTabla(String[] columnas, List<Object[]> filas) {
            this.columnas = columnas; this.filas = filas;
        }
    }

    // ============================ VISTAS ============================

    /** Vista 1: vw_catalogo_articulos (relación binaria artículo - tipo). */
    public ResultadoTabla obtenerCatalogoArticulos() {
        return consultarVista(
            "SELECT artcod AS \"Código\", artnom AS \"Artículo\", " +
            "artprebas AS \"Precio Base\", tipartdes AS \"Tipo\", estreg AS \"Est.\" " +
            "FROM vw_catalogo_articulos ORDER BY artcod");
    }

    /** Vista 2: vw_recetario_detallado (receta de producción por plato). */
    public ResultadoTabla obtenerRecetario() {
        return consultarVista(
            "SELECT artnom AS \"Plato\", ingnom AS \"Ingrediente\", " +
            "artingcan AS \"Cantidad\", artingpre AS \"Precio Ing.\" " +
            "FROM vw_recetario_detallado ORDER BY artnom, ingnom");
    }

    /** Vista 3: vw_consolidado_pedidos (multi-join transaccional). */
    public ResultadoTabla obtenerConsolidadoPedidos() {
        return consultarVista(
            "SELECT pedcod AS \"Pedido\", franom AS \"Franquicia\", cliente AS \"Cliente\", " +
            "canal AS \"Canal\", modalidad AS \"Modalidad\", estado AS \"Estado\", " +
            "pedfec AS \"Fecha\", pedtot AS \"Total\" " +
            "FROM vw_consolidado_pedidos ORDER BY pedfec DESC");
    }

    /** Ejecuta un SELECT genérico y arma columnas + filas usando el metadata del ResultSet. */
    private ResultadoTabla consultarVista(String sql) {
        List<Object[]> filas = new ArrayList<>();
        String[] columnas = new String[0];
        try (Connection con = ConexionDB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            columnas = new String[n];
            for (int i = 0; i < n; i++) columnas[i] = md.getColumnLabel(i + 1);

            while (rs.next()) {
                Object[] fila = new Object[n];
                for (int i = 0; i < n; i++) fila[i] = rs.getObject(i + 1);
                filas.add(fila);
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar vista: " + e.getMessage());
        }
        return new ResultadoTabla(columnas, filas);
    }

    // ======================= PROCEDIMIENTOS ========================

    /** Procedimiento 1: pa_generar_reporte_ventas (parámetro OUT NUMERIC). */
    public double calcularVentasPorRango(Timestamp inicio, Timestamp fin) {
        double total = 0.0;
        try (Connection con = ConexionDB.getConnection();
             CallableStatement cs = con.prepareCall("CALL pa_generar_reporte_ventas(?, ?, ?)")) {
            cs.setTimestamp(1, inicio);
            cs.setTimestamp(2, fin);
            cs.registerOutParameter(3, Types.NUMERIC);
            cs.execute();
            java.math.BigDecimal bd = cs.getBigDecimal(3);
            if (bd != null) total = bd.doubleValue();
        } catch (SQLException e) {
            System.out.println("Error en pa_generar_reporte_ventas: " + e.getMessage());
        }
        return total;
    }

    /** Procedimiento 2: pa_auditar_canales_venta (imprime NOTICE por cada canal). */
    public List<String> auditarCanales() {
        List<String> avisos = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             CallableStatement cs = con.prepareCall("CALL pa_auditar_canales_venta()")) {
            cs.execute();
            recolectarAvisos(cs.getWarnings(), avisos);
            if (avisos.isEmpty()) avisos.add("El procedimiento se ejecutó (sin canales con ventas).");
        } catch (SQLException e) {
            avisos.add("ERROR: " + e.getMessage());
        }
        return avisos;
    }

    /**
     * Procedimiento 3: pa_procesar_cierres_caja. Lanza EXCEPTION si la franquicia
     * no existe; caso contrario emite un NOTICE de cierre.
     */
    public String procesarCierreCaja(int fraId) {
        try (Connection con = ConexionDB.getConnection();
             CallableStatement cs = con.prepareCall("CALL pa_procesar_cierres_caja(?)")) {
            cs.setInt(1, fraId);
            cs.execute();
            List<String> avisos = new ArrayList<>();
            recolectarAvisos(cs.getWarnings(), avisos);
            return avisos.isEmpty()
                ? "Cierre procesado para la franquicia " + fraId + "."
                : String.join("\n", avisos);
        } catch (SQLException e) {
            // La EXCEPTION de PL/pgSQL viaja como SQLException con el mensaje RAISE.
            return "EXCEPCIÓN: " + e.getMessage();
        }
    }

    // ============================ TRIGGERS =========================

    /**
     * Trigger 1 (trg_auditoria_cliente): AFTER INSERT sobre V1M_CLIENTE.
     * Inserta el comensal y devuelve el NOTICE de auditoría emitido por el trigger.
     */
    public List<String> demoTriggerCliente(String doc, String nom, String ape, String tel, String dir) {
        List<String> avisos = new ArrayList<>();
        String sql = "INSERT INTO \"V1M_CLIENTE\"(CliDoc,CliNom,CliApe,CliTel,CliDir,EstReg) VALUES(?,?,?,?,?,'A')";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setString(1, doc); p.setString(2, nom); p.setString(3, ape);
            p.setString(4, tel); p.setString(5, dir);
            p.executeUpdate();
            recolectarAvisos(p.getWarnings(), avisos);
            if (avisos.isEmpty()) avisos.add("Cliente insertado (el trigger no emitió NOTICE).");
        } catch (SQLException e) {
            avisos.add("ERROR: " + e.getMessage());
        }
        return avisos;
    }

    /**
     * Trigger 2 (trg_control_combustible): BEFORE INSERT sobre V1T_REPOSTAJE.
     * Emite ADVERTENCIA vía NOTICE cuando la carga supera 15.00.
     */
    public List<String> demoTriggerRepostaje(int scoCod, double cantidad) {
        List<String> avisos = new ArrayList<>();
        String sql = "INSERT INTO \"V1T_REPOSTAJE\"(ScoCod,RepGasFec,RepGasKm,RepGasCan,RepGasCos,RepGasBol,EstReg) " +
                     "VALUES(?,CURRENT_TIMESTAMP,0,?,0,'DEMO','A')";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setInt(1, scoCod);
            p.setBigDecimal(2, java.math.BigDecimal.valueOf(cantidad));
            p.executeUpdate();
            recolectarAvisos(p.getWarnings(), avisos);
            if (avisos.isEmpty())
                avisos.add("Repostaje registrado con normalidad (carga <= 15.00, sin advertencia).");
        } catch (SQLException e) {
            avisos.add("ERROR: " + e.getMessage());
        }
        return avisos;
    }

    /**
     * Trigger 3 (trg_flujo_pedido_logistica): AFTER UPDATE sobre V1T_PEDIDO_CAB.
     * Al mover el estado a 3 (En reparto) inserta automáticamente en V1T_REPARTO.
     * Devuelve un resumen del efecto observado.
     */
    public String demoTriggerLogistica(int pedCod) {
        try (Connection con = ConexionDB.getConnection()) {
            // Estado del reparto ANTES del disparo
            boolean repartoAntes = existeReparto(con, pedCod);

            try (PreparedStatement p = con.prepareStatement(
                    "UPDATE \"V1T_PEDIDO_CAB\" SET EstPedCod=3 WHERE PedCod=?")) {
                p.setInt(1, pedCod);
                int filas = p.executeUpdate();
                if (filas == 0) return "No existe el pedido " + pedCod + ".";
            }

            boolean repartoDespues = existeReparto(con, pedCod);
            if (!repartoAntes && repartoDespues)
                return "Pedido " + pedCod + " -> estado 'En reparto'. "
                     + "El trigger creó AUTOMÁTICAMENTE el registro en V1T_REPARTO.";
            if (repartoDespues)
                return "Pedido " + pedCod + " actualizado. Ya existía un reparto asociado (sin duplicar).";
            return "Pedido " + pedCod + " actualizado, pero no hay turnos de repartidor activos "
                 + "para generar el reparto.";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private boolean existeReparto(Connection con, int pedCod) throws SQLException {
        try (PreparedStatement p = con.prepareStatement(
                "SELECT 1 FROM \"V1T_REPARTO\" WHERE PedCod=?")) {
            p.setInt(1, pedCod);
            try (ResultSet rs = p.executeQuery()) { return rs.next(); }
        }
    }

    // ============================ UTIL =============================

    /** Recorre la cadena de SQLWarning (mensajes RAISE NOTICE) y los acumula. */
    private void recolectarAvisos(SQLWarning w, List<String> destino) {
        while (w != null) {
            destino.add(w.getMessage());
            w = w.getNextWarning();
        }
    }
}
