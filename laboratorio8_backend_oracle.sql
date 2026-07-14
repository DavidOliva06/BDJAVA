-- =============================================================================
-- Lab 08 BD - BACKEND (Vistas / Triggers / Procedimientos)  [ORACLE XE 21c]
-- Traduccion PL/SQL del backend PostgreSQL.
--   * Triggers: NO hacen INSERT/UPDATE/DELETE. Validan (RAISE_APPLICATION_ERROR)
--     o comunican (DBMS_OUTPUT.PUT_LINE).
--   * Procedimientos: NO hacen DML; ejecutan vistas / consultas / informes.
-- Catalogo de estados: 1=Registrado 2=Preparando 3=En reparto 4=Entregado 5=Cancelado
-- =============================================================================

-- =============================== 1. VISTAS BASE ==============================

CREATE OR REPLACE VIEW vw_catalogo_articulos AS
SELECT a.artcod, a.artnom, a.artprebas, t.tipartdes, a.estreg
FROM V1M_ARTICULO a
JOIN GZZ_TIPO_ARTICULO t ON a.tipartcod = t.tipartcod
WHERE a.estreg = 'A';

CREATE OR REPLACE VIEW vw_recetario_detallado AS
SELECT a.artnom, i.ingnom, ai.artingcan, ai.artingpre
FROM V1T_ARTICULO_INGREDIENTE ai
JOIN V1M_ARTICULO a ON ai.artcod = a.artcod
JOIN V1M_INGREDIENTE i ON ai.ingcod = i.ingcod
WHERE ai.estreg = 'A';

CREATE OR REPLACE VIEW vw_consolidado_pedidos AS
SELECT
    p.pedcod,
    f.franom,
    CASE WHEN c.clinom IS NULL THEN 'Cliente Genérico'
         ELSE c.clinom || ' ' || c.cliape END AS cliente,
    cp.canpeddes AS canal,
    mp.modpeddes AS modalidad,
    ep.estpeddes AS estado,
    p.pedfec,
    p.pedtot
FROM V1T_PEDIDO_CAB p
JOIN V1M_FRANQUICIA f ON p.fracod = f.fracod
LEFT JOIN V1M_CLIENTE c ON p.clicod = c.clicod
JOIN GZZ_CANAL_PEDIDO cp ON p.canpedcod = cp.canpedcod
JOIN GZZ_MODALIDAD_PEDIDO mp ON p.modpedcod = mp.modpedcod
JOIN GZZ_ESTADO_PEDIDO ep ON p.estpedcod = ep.estpedcod;

-- ==================== 1b. VISTAS PARA REPORTES / CONSULTAS ====================

CREATE OR REPLACE VIEW vw_ref_estados_pedido AS
SELECT e.estpedcod, e.estpeddes, e.estreg, COUNT(p.pedcod) AS pedidos_en_estado
FROM GZZ_ESTADO_PEDIDO e
LEFT JOIN V1T_PEDIDO_CAB p ON p.estpedcod = e.estpedcod
GROUP BY e.estpedcod, e.estpeddes, e.estreg
ORDER BY e.estpedcod;

CREATE OR REPLACE VIEW vw_ref_canales_pedido AS
SELECT
    cp.canpedcod, cp.canpeddes, cp.estreg,
    COUNT(p.pedcod)            AS total_pedidos,
    COALESCE(SUM(p.pedtot), 0) AS recaudacion,
    COALESCE(AVG(p.pedtot), 0) AS ticket_promedio
FROM GZZ_CANAL_PEDIDO cp
LEFT JOIN V1T_PEDIDO_CAB p ON p.canpedcod = cp.canpedcod
GROUP BY cp.canpedcod, cp.canpeddes, cp.estreg
ORDER BY cp.canpedcod;

CREATE OR REPLACE VIEW vw_fund_clientes AS
SELECT clicod, clidoc, clinom, cliape, clitel, clidir, estreg
FROM V1M_CLIENTE
ORDER BY clicod;

CREATE OR REPLACE VIEW vw_fund_cliente_pedidos AS
SELECT
    c.clicod,
    c.clinom || ' ' || c.cliape AS cliente,
    c.clidoc,
    p.pedcod,
    cp.canpeddes AS canal,
    mp.modpeddes AS modalidad,
    ep.estpeddes AS estado,
    p.pedfec,
    p.pedtot
FROM V1M_CLIENTE c
JOIN V1T_PEDIDO_CAB p ON p.clicod = c.clicod
JOIN GZZ_CANAL_PEDIDO cp ON p.canpedcod = cp.canpedcod
JOIN GZZ_MODALIDAD_PEDIDO mp ON p.modpedcod = mp.modpedcod
JOIN GZZ_ESTADO_PEDIDO ep ON p.estpedcod = ep.estpedcod
ORDER BY c.clicod, p.pedcod;

-- ================================ 2. TRIGGERS ================================

-- Trigger 1 (SIMPLE): auditoria al insertar clientes.
CREATE OR REPLACE TRIGGER trg_auditoria_cliente
AFTER INSERT ON V1M_CLIENTE
FOR EACH ROW
BEGIN
    DBMS_OUTPUT.PUT_LINE(
        'ALERTA DE AUDITORÍA: Se ha registrado un nuevo comensal con Documento: ' || :NEW.clidoc);
END;
/

-- Trigger 2 (media): control de combustible en repostajes.
CREATE OR REPLACE TRIGGER trg_control_combustible
BEFORE INSERT ON V1T_REPOSTAJE
FOR EACH ROW
BEGIN
    IF :NEW.repgascan > 15.00 THEN
        DBMS_OUTPUT.PUT_LINE(
            'ADVERTENCIA: Carga de combustible inusual registrada para la unidad ID: ' || :NEW.scocod);
    END IF;
END;
/

-- Trigger 3 (MAYOR COMPLEJIDAD): validador de transiciones de estado (SIN DML).
CREATE OR REPLACE TRIGGER trg_validar_transicion_pedido
BEFORE UPDATE ON V1T_PEDIDO_CAB
FOR EACH ROW
DECLARE
    v_desc_old VARCHAR2(50);
    v_desc_new VARCHAR2(50);
BEGIN
    IF :NEW.estpedcod <> :OLD.estpedcod THEN

        BEGIN
            SELECT estpeddes INTO v_desc_old FROM GZZ_ESTADO_PEDIDO WHERE estpedcod = :OLD.estpedcod;
        EXCEPTION WHEN NO_DATA_FOUND THEN v_desc_old := NULL;
        END;
        BEGIN
            SELECT estpeddes INTO v_desc_new FROM GZZ_ESTADO_PEDIDO WHERE estpedcod = :NEW.estpedcod;
        EXCEPTION WHEN NO_DATA_FOUND THEN v_desc_new := NULL;
        END;

        -- El nuevo estado debe existir en el catálogo.
        IF v_desc_new IS NULL THEN
            RAISE_APPLICATION_ERROR(-20010,
                'ESTADO INVÁLIDO: el código de estado ' || :NEW.estpedcod || ' no existe en el catálogo.');
        END IF;

        -- Un pedido Entregado (4) o Cancelado (5) está cerrado: no admite cambios.
        IF :OLD.estpedcod IN (4, 5) THEN
            RAISE_APPLICATION_ERROR(-20011,
                'TRANSICIÓN INVÁLIDA: el pedido ' || :NEW.pedcod ||
                ' ya está cerrado ("' || v_desc_old || '") y no admite cambios de estado.');
        END IF;

        -- No se permite retroceder en el flujo (la cancelación =5 siempre avanza).
        IF :NEW.estpedcod < :OLD.estpedcod THEN
            RAISE_APPLICATION_ERROR(-20012,
                'TRANSICIÓN INVÁLIDA en el pedido ' || :NEW.pedcod ||
                ': no se puede retroceder de "' || v_desc_old || '" (' || :OLD.estpedcod ||
                ') a "' || v_desc_new || '" (' || :NEW.estpedcod || ').');
        END IF;

        -- Transición válida: se comunica sin tocar ninguna otra tabla.
        DBMS_OUTPUT.PUT_LINE(
            'FLUJO PEDIDO ' || :NEW.pedcod || ': "' || v_desc_old || ' (' || :OLD.estpedcod ||
            ')" -> "' || v_desc_new || ' (' || :NEW.estpedcod || ')"  | Monto: S/. ' || :NEW.pedtot);
    END IF;
END;
/

-- ============================ 3. PROCEDIMIENTOS ==============================

-- Procedimiento 1: consolidacion de ventas (parametro OUT).
CREATE OR REPLACE PROCEDURE pa_generar_reporte_ventas(
    p_fecha_inicio    IN  TIMESTAMP,
    p_fecha_fin       IN  TIMESTAMP,
    p_total_recaudado OUT NUMBER
) AS
BEGIN
    SELECT COALESCE(SUM(pedtot), 0) INTO p_total_recaudado
    FROM V1T_PEDIDO_CAB
    WHERE pedfec BETWEEN p_fecha_inicio AND p_fecha_fin AND estreg = 'A';
END;
/

-- Procedimiento 2: auditoria de pedidos por canal (ejecuta la vista).
CREATE OR REPLACE PROCEDURE pa_auditar_canales_venta AS
BEGIN
    FOR r IN (
        SELECT canal, COUNT(*) AS compras, SUM(pedtot) AS ingresos
        FROM vw_consolidado_pedidos
        GROUP BY canal
    ) LOOP
        DBMS_OUTPUT.PUT_LINE('CANAL COMERCIAL: ' || r.canal ||
            ' | COMPRAS: ' || r.compras || ' | INGRESOS NETOS: ' || r.ingresos);
    END LOOP;
END;
/

-- Procedimiento 3: validacion de franquicia para cierres.
CREATE OR REPLACE PROCEDURE pa_procesar_cierres_caja(p_fra_id IN NUMBER) AS
    v_existe NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_existe FROM V1M_FRANQUICIA WHERE fracod = p_fra_id;
    IF v_existe = 0 THEN
        RAISE_APPLICATION_ERROR(-20020,
            'Error Técnico: La franquicia especificada no está dada de alta.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Cierre de caja inicializado lógicamente para Franquicia ID: ' || p_fra_id);
    END IF;
END;
/

-- Procedimiento 4 (estilo "PA_Muestra"): tablero operativo (ejecuta varias vistas).
CREATE OR REPLACE PROCEDURE pa_tablero_operativo AS
    v_total_articulos NUMBER;
    v_total_clientes  NUMBER;
    v_total_pedidos   NUMBER;
    v_recaudacion     NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_total_articulos FROM vw_catalogo_articulos;
    SELECT COUNT(*) INTO v_total_clientes  FROM V1M_CLIENTE WHERE estreg = 'A';
    SELECT COUNT(*), COALESCE(SUM(pedtot), 0) INTO v_total_pedidos, v_recaudacion
    FROM vw_consolidado_pedidos;

    DBMS_OUTPUT.PUT_LINE('===== TABLERO OPERATIVO EAT N GO =====');
    DBMS_OUTPUT.PUT_LINE('Artículos activos en catálogo : ' || v_total_articulos);
    DBMS_OUTPUT.PUT_LINE('Clientes activos             : ' || v_total_clientes);
    DBMS_OUTPUT.PUT_LINE('Pedidos consolidados         : ' || v_total_pedidos || ' (S/. ' || v_recaudacion || ')');
    DBMS_OUTPUT.PUT_LINE('----- Distribución por estado -----');

    FOR r IN (SELECT estpeddes, pedidos_en_estado FROM vw_ref_estados_pedido) LOOP
        DBMS_OUTPUT.PUT_LINE('Estado "' || r.estpeddes || '": ' || r.pedidos_en_estado || ' pedido(s)');
    END LOOP;
END;
/
