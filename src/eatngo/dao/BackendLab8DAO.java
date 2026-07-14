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

    // ===================== REPORTES / INFORMES =====================
    // 2 sobre tablas REFERENCIALES (GZZ) + 2 sobre tablas FUNDAMENTALES.

    /** Reporte 1 (referencial): estados de pedido con su nivel de uso. */
    public ResultadoTabla reporteEstadosPedido() {
        return consultarVista(
            "SELECT estpedcod AS \"Código\", estpeddes AS \"Estado\", " +
            "estreg AS \"Est.\", pedidos_en_estado AS \"N° Pedidos\" " +
            "FROM vw_ref_estados_pedido");
    }

    /** Reporte 2 (referencial, distinto esquema): canales con recaudación. */
    public ResultadoTabla reporteCanalesPedido() {
        return consultarVista(
            "SELECT canpedcod AS \"Código\", canpeddes AS \"Canal\", " +
            "total_pedidos AS \"Pedidos\", recaudacion AS \"Recaudación\", " +
            "ROUND(ticket_promedio,2) AS \"Ticket Prom.\" " +
            "FROM vw_ref_canales_pedido");
    }

    /** Reporte 3 (fundamental): directorio de clientes. */
    public ResultadoTabla reporteClientes() {
        return consultarVista(
            "SELECT clicod AS \"Código\", clidoc AS \"Documento\", " +
            "clinom AS \"Nombres\", cliape AS \"Apellidos\", " +
            "clitel AS \"Teléfono\", clidir AS \"Dirección\", estreg AS \"Est.\" " +
            "FROM vw_fund_clientes");
    }

    /** Reporte 4 (fundamental + tablas referenciadas): consolidado de pedidos. */
    public ResultadoTabla reporteConsolidadoPedidos() {
        return obtenerConsolidadoPedidos();
    }

    // ========================= CONSULTAS ===========================
    // 2 sobre tablas REFERENCIALES (GZZ) + 2 sobre tablas FUNDAMENTALES.
    // Cada consulta admite un filtro de texto (interfaz de búsqueda).

    /** Consulta 1 (referencial): tipos de artículo por descripción. */
    public ResultadoTabla consultaTipoArticulo(String filtro) {
        return consultarConFiltro(
            "SELECT tipartcod AS \"Código\", tipartdes AS \"Descripción\", estreg AS \"Est.\" " +
            "FROM \"GZZ_TIPO_ARTICULO\" WHERE UPPER(tipartdes) LIKE UPPER(?) ORDER BY tipartcod",
            filtro);
    }

    /** Consulta 2 (referencial, distinta interfaz): modalidades de pedido. */
    public ResultadoTabla consultaModalidadPedido(String filtro) {
        return consultarConFiltro(
            "SELECT modpedcod AS \"Código\", modpeddes AS \"Modalidad\", estreg AS \"Est.\" " +
            "FROM \"GZZ_MODALIDAD_PEDIDO\" WHERE UPPER(modpeddes) LIKE UPPER(?) ORDER BY modpedcod",
            filtro);
    }

    /** Consulta 3 (fundamental): artículos por nombre (con su tipo). */
    public ResultadoTabla consultaArticulo(String filtro) {
        return consultarConFiltro(
            "SELECT a.artcod AS \"Código\", a.artnom AS \"Artículo\", " +
            "t.tipartdes AS \"Tipo\", a.artprebas AS \"Precio\", a.estreg AS \"Est.\" " +
            "FROM \"V1M_ARTICULO\" a JOIN \"GZZ_TIPO_ARTICULO\" t ON a.tipartcod=t.tipartcod " +
            "WHERE UPPER(a.artnom) LIKE UPPER(?) ORDER BY a.artcod",
            filtro);
    }

    /** Consulta 4 (fundamental + referenciadas): pedidos de un cliente. */
    public ResultadoTabla consultaClientePedidos(String filtro) {
        return consultarConFiltro(
            "SELECT clicod AS \"Cliente\", cliente AS \"Nombre\", clidoc AS \"Documento\", " +
            "pedcod AS \"Pedido\", canal AS \"Canal\", modalidad AS \"Modalidad\", " +
            "estado AS \"Estado\", pedfec AS \"Fecha\", pedtot AS \"Total\" " +
            "FROM vw_fund_cliente_pedidos WHERE UPPER(cliente) LIKE UPPER(?) OR UPPER(clidoc) LIKE UPPER(?) " +
            "ORDER BY clicod, pedcod",
            filtro);
    }

    /** Ejecuta un SELECT con uno o dos parámetros de filtro de texto (ILIKE). */
    private ResultadoTabla consultarConFiltro(String sql, String filtro) {
        List<Object[]> filas = new ArrayList<>();
        String[] columnas = new String[0];
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        int params = (sql.length() - sql.replace("?", "").length()); // n° de '?'
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i <= params; i++) ps.setString(i, patron);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                columnas = new String[n];
                for (int i = 0; i < n; i++) columnas[i] = md.getColumnLabel(i + 1);
                while (rs.next()) {
                    Object[] fila = new Object[n];
                    for (int i = 0; i < n; i++) fila[i] = rs.getObject(i + 1);
                    filas.add(fila);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en consulta: " + e.getMessage());
        }
        return new ResultadoTabla(columnas, filas);
    }

    // ======================= PROCEDIMIENTOS ========================

    /** Procedimiento 1: pa_generar_reporte_ventas (parámetro OUT NUMERIC). */
    public double calcularVentasPorRango(Timestamp inicio, Timestamp fin) {
        double total = 0.0;
        try (Connection con = ConexionDB.getConnection();
             CallableStatement cs = con.prepareCall("{ call pa_generar_reporte_ventas(?, ?, ?) }")) {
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
             CallableStatement cs = con.prepareCall("{ call pa_auditar_canales_venta() }")) {
            habilitarSalida(con);
            cs.execute();
            recolectarSalida(con, avisos);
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
             CallableStatement cs = con.prepareCall("{ call pa_procesar_cierres_caja(?) }")) {
            habilitarSalida(con);
            cs.setInt(1, fraId);
            cs.execute();
            List<String> avisos = new ArrayList<>();
            recolectarSalida(con, avisos);
            return avisos.isEmpty()
                ? "Cierre procesado para la franquicia " + fraId + "."
                : String.join("\n", avisos);
        } catch (SQLException e) {
            // La EXCEPTION de PL/SQL (RAISE_APPLICATION_ERROR) viaja como SQLException.
            return "EXCEPCIÓN: " + e.getMessage();
        }
    }

    /**
     * Procedimiento 4 (estilo PA_Muestra): pa_tablero_operativo. Ejecuta varias
     * vistas/consultas y emite un informe consolidado por NOTICE (sin DML).
     */
    public List<String> ejecutarTableroOperativo() {
        List<String> avisos = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             CallableStatement cs = con.prepareCall("{ call pa_tablero_operativo() }")) {
            habilitarSalida(con);
            cs.execute();
            recolectarSalida(con, avisos);
            if (avisos.isEmpty()) avisos.add("El procedimiento se ejecutó (sin avisos).");
        } catch (SQLException e) {
            avisos.add("ERROR: " + e.getMessage());
        }
        return avisos;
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
            habilitarSalida(con);
            p.setString(1, doc); p.setString(2, nom); p.setString(3, ape);
            p.setString(4, tel); p.setString(5, dir);
            p.executeUpdate();
            recolectarSalida(con, avisos);
            if (avisos.isEmpty()) avisos.add("Cliente insertado (el trigger no emitió aviso).");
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
            habilitarSalida(con);
            p.setInt(1, scoCod);
            p.setBigDecimal(2, java.math.BigDecimal.valueOf(cantidad));
            p.executeUpdate();
            recolectarSalida(con, avisos);
            if (avisos.isEmpty())
                avisos.add("Repostaje registrado con normalidad (carga <= 15.00, sin advertencia).");
        } catch (SQLException e) {
            avisos.add("ERROR: " + e.getMessage());
        }
        return avisos;
    }

    /**
     * Trigger 3 (trg_validar_transicion_pedido): BEFORE UPDATE sobre V1T_PEDIDO_CAB.
     * Valida la transición del flujo de estados (1->2->3->4, cancelación ->5) SIN
     * insertar / modificar / eliminar ninguna otra tabla:
     *   - transición válida  -> el trigger emite un NOTICE (aquí capturado).
     *   - transición inválida -> el trigger lanza EXCEPTION y bloquea el cambio.
     */
    public String demoValidarTransicion(int pedCod, int nuevoEstado) {
        List<String> avisos = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement p = con.prepareStatement(
                 "UPDATE \"V1T_PEDIDO_CAB\" SET EstPedCod=? WHERE PedCod=?")) {
            habilitarSalida(con);
            p.setInt(1, nuevoEstado);
            p.setInt(2, pedCod);
            int filas = p.executeUpdate();
            if (filas == 0) return "No existe el pedido " + pedCod + ".";
            recolectarSalida(con, avisos);
            return avisos.isEmpty()
                ? "Pedido " + pedCod + " actualizado (el estado no cambió, sin transición)."
                : String.join("\n", avisos);
        } catch (SQLException e) {
            // La EXCEPTION del trigger (transición inválida) llega como SQLException.
            return "TRANSICIÓN RECHAZADA por el trigger -> " + e.getMessage();
        }
    }

    // ============================ UTIL =============================

    /** Activa el buffer DBMS_OUTPUT en la conexión (antes de ejecutar). */
    private void habilitarSalida(Connection con) throws SQLException {
        try (CallableStatement cs = con.prepareCall("begin dbms_output.enable(null); end;")) {
            cs.execute();
        }
    }

    /**
     * Lee las líneas emitidas por DBMS_OUTPUT.PUT_LINE (equivalente Oracle de los
     * RAISE NOTICE de PostgreSQL) desde la misma conexión y las acumula.
     */
    private void recolectarSalida(Connection con, List<String> destino) {
        try (CallableStatement cs = con.prepareCall("begin dbms_output.get_line(?, ?); end;")) {
            cs.registerOutParameter(1, Types.VARCHAR);
            cs.registerOutParameter(2, Types.INTEGER);
            int status;
            do {
                cs.execute();
                status = cs.getInt(2);              // 0 = hay línea; 1 = no hay más
                if (status == 0) {
                    String linea = cs.getString(1);
                    if (linea != null) destino.add(linea);
                }
            } while (status == 0);
        } catch (SQLException e) {
            // Si DBMS_OUTPUT no está disponible, se ignora (no rompe la operación).
        }
    }
}
