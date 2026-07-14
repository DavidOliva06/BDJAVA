-- =============================================================================
-- Lab 08 BD - BACKEND (Vistas / Triggers / Procedimientos)  [PostgreSQL]
-- Reglas del enunciado aplicadas:
--   * Los TRIGGERS no realizan INSERT / UPDATE / DELETE sobre ninguna tabla.
--     Solo validan y comunican (RAISE NOTICE / RAISE EXCEPTION).
--   * Los PROCEDIMIENTOS no realizan INSERT / UPDATE / DELETE. Ejecutan
--     vistas / consultas / informes.
-- Catálogo real de estados (GZZ_ESTADO_PEDIDO):
--   1=Registrado  2=Preparando  3=En reparto  4=Entregado  5=Cancelado
-- =============================================================================


-- =============================================================================
-- 1. VISTAS BASE (relación binaria y multi-join)
-- =============================================================================

-- Vista 1: Catálogo General de Artículos con su Tipo (Relación Binaria)
CREATE OR REPLACE VIEW vw_catalogo_articulos AS
SELECT
    a.artcod,
    a.artnom,
    a.artprebas,
    t.tipartdes,
    a.estreg
FROM "V1M_ARTICULO" a
JOIN "GZZ_TIPO_ARTICULO" t ON a.tipartcod = t.tipartcod
WHERE a.estreg = 'A';

-- Vista 2: Recetario Estructurado de Producción por Plato
CREATE OR REPLACE VIEW vw_recetario_detallado AS
SELECT
    a.artnom,
    i.ingnom,
    ai.artingcan,
    ai.artingpre
FROM "V1T_ARTICULO_INGREDIENTE" ai
JOIN "V1M_ARTICULO" a ON ai.artcod = a.artcod
JOIN "V1M_INGREDIENTE" i ON ai.ingcod = i.ingcod
WHERE ai.estreg = 'A';

-- Vista 3: Consolidado Transaccional Avanzado de Ventas (Multi-Join)
CREATE OR REPLACE VIEW vw_consolidado_pedidos AS
SELECT
    p.pedcod,
    f.franom,
    coalesce(c.clinom || ' ' || c.cliape, 'Cliente Genérico') AS cliente,
    cp.canpeddes AS canal,
    mp.modpeddes AS modalidad,
    ep.estpeddes AS estado,
    p.pedfec,
    p.pedtot
FROM "V1T_PEDIDO_CAB" p
JOIN "V1M_FRANQUICIA" f ON p.fracod = f.fracod
LEFT JOIN "V1M_CLIENTE" c ON p.clicod = c.clicod
JOIN "GZZ_CANAL_PEDIDO" cp ON p.canpedcod = cp.canpedcod
JOIN "GZZ_MODALIDAD_PEDIDO" mp ON p.modpedcod = mp.modpedcod
JOIN "GZZ_ESTADO_PEDIDO" ep ON p.estpedcod = ep.estpedcod;


-- =============================================================================
-- 1b. VISTAS PARA REPORTES / CONSULTAS
--     (2 sobre tablas REFERENCIALES [GZZ] + 2 sobre tablas FUNDAMENTALES)
-- =============================================================================

-- REFERENCIAL 1: Estados de pedido con su nivel de uso (GZZ_ESTADO_PEDIDO).
--   Reporte simple de una tabla referencial + conteo de pedidos en cada estado.
CREATE OR REPLACE VIEW vw_ref_estados_pedido AS
SELECT
    e.estpedcod,
    e.estpeddes,
    e.estreg,
    COUNT(p.pedcod) AS pedidos_en_estado
FROM "GZZ_ESTADO_PEDIDO" e
LEFT JOIN "V1T_PEDIDO_CAB" p ON p.estpedcod = e.estpedcod
GROUP BY e.estpedcod, e.estpeddes, e.estreg
ORDER BY e.estpedcod;

-- REFERENCIAL 2: Canales de pedido con recaudación (GZZ_CANAL_PEDIDO).
--   Distinta en su esquema respecto a la anterior: agrega montos, no solo conteos.
CREATE OR REPLACE VIEW vw_ref_canales_pedido AS
SELECT
    cp.canpedcod,
    cp.canpeddes,
    cp.estreg,
    COUNT(p.pedcod)                 AS total_pedidos,
    COALESCE(SUM(p.pedtot), 0)      AS recaudacion,
    COALESCE(AVG(p.pedtot), 0)      AS ticket_promedio
FROM "GZZ_CANAL_PEDIDO" cp
LEFT JOIN "V1T_PEDIDO_CAB" p ON p.canpedcod = cp.canpedcod
GROUP BY cp.canpedcod, cp.canpeddes, cp.estreg
ORDER BY cp.canpedcod;

-- FUNDAMENTAL 1: Directorio de clientes (V1M_CLIENTE), tabla fundamental sola.
CREATE OR REPLACE VIEW vw_fund_clientes AS
SELECT
    c.clicod,
    c.clidoc,
    c.clinom,
    c.cliape,
    c.clitel,
    c.clidir,
    c.estreg
FROM "V1M_CLIENTE" c
ORDER BY c.clicod;

-- FUNDAMENTAL 2: Clientes con sus tablas referenciadas a través de sus pedidos
--   (cliente + canal + modalidad + estado). Tabla fundamental relacionada con
--   varias tablas referenciales.
CREATE OR REPLACE VIEW vw_fund_cliente_pedidos AS
SELECT
    c.clicod,
    c.clinom || ' ' || c.cliape AS cliente,
    c.clidoc,
    p.pedcod,
    cp.canpeddes  AS canal,
    mp.modpeddes  AS modalidad,
    ep.estpeddes  AS estado,
    p.pedfec,
    p.pedtot
FROM "V1M_CLIENTE" c
JOIN "V1T_PEDIDO_CAB" p       ON p.clicod = c.clicod
JOIN "GZZ_CANAL_PEDIDO" cp    ON p.canpedcod = cp.canpedcod
JOIN "GZZ_MODALIDAD_PEDIDO" mp ON p.modpedcod = mp.modpedcod
JOIN "GZZ_ESTADO_PEDIDO" ep   ON p.estpedcod = ep.estpedcod
ORDER BY c.clicod, p.pedcod;


-- =============================================================================
-- 2. TRIGGERS  (NO ejecutan INSERT / UPDATE / DELETE sobre tablas)
-- =============================================================================

-- Trigger 1 (SIMPLE): Auditoría al insertar clientes. Solo emite NOTICE.
CREATE OR REPLACE FUNCTION fn_trg_auditoria_cliente()
RETURNS TRIGGER AS $$
BEGIN
    RAISE NOTICE 'ALERTA DE AUDITORÍA: Se ha registrado un nuevo comensal con Documento: %', NEW.clidoc;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_auditoria_cliente
AFTER INSERT ON "V1M_CLIENTE"
FOR EACH ROW EXECUTE FUNCTION fn_trg_auditoria_cliente();

-- Trigger 2 (complejidad media): Validación de seguridad en repostajes. Solo NOTICE.
CREATE OR REPLACE FUNCTION fn_trg_control_combustible()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.repgascan > 15.00 THEN
        RAISE NOTICE 'ADVERTENCIA: Carga de combustible inusual registrada para la unidad ID: %', NEW.scocod;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_control_combustible
BEFORE INSERT ON "V1T_REPOSTAJE"
FOR EACH ROW EXECUTE FUNCTION fn_trg_control_combustible();

-- Trigger 3 (MAYOR COMPLEJIDAD): Validador de transiciones de estado del pedido.
--   Al cambiar V1T_PEDIDO_CAB.estpedcod comprueba que la transición sea válida
--   dentro del flujo 1->2->3->4 (con cancelación ->5 desde estados abiertos).
--   NO inserta / modifica / elimina ninguna tabla: bloquea con RAISE EXCEPTION
--   las transiciones inválidas y confirma las válidas con RAISE NOTICE.
--   (Se retira el antiguo trigger que insertaba en V1T_REPARTO.)
DROP TRIGGER IF EXISTS trg_flujo_pedido_logistica ON "V1T_PEDIDO_CAB";
DROP FUNCTION IF EXISTS fn_trg_flujo_pedido_logistica();

CREATE OR REPLACE FUNCTION fn_trg_validar_transicion_pedido()
RETURNS TRIGGER AS $$
DECLARE
    v_desc_old TEXT;
    v_desc_new TEXT;
BEGIN
    -- Solo interviene si el estado realmente cambia.
    IF NEW.estpedcod IS DISTINCT FROM OLD.estpedcod THEN

        SELECT estpeddes INTO v_desc_old FROM "GZZ_ESTADO_PEDIDO" WHERE estpedcod = OLD.estpedcod;
        SELECT estpeddes INTO v_desc_new FROM "GZZ_ESTADO_PEDIDO" WHERE estpedcod = NEW.estpedcod;

        -- El nuevo estado debe existir en el catálogo.
        IF v_desc_new IS NULL THEN
            RAISE EXCEPTION 'ESTADO INVÁLIDO: el código de estado % no existe en el catálogo.', NEW.estpedcod;
        END IF;

        -- Un pedido Entregado (4) o Cancelado (5) está cerrado: no admite cambios.
        IF OLD.estpedcod IN (4, 5) THEN
            RAISE EXCEPTION 'TRANSICIÓN INVÁLIDA: el pedido % ya está cerrado ("%") y no admite cambios de estado.',
                NEW.pedcod, v_desc_old;
        END IF;

        -- No se permite retroceder en el flujo (la cancelación =5 siempre avanza).
        IF NEW.estpedcod < OLD.estpedcod THEN
            RAISE EXCEPTION 'TRANSICIÓN INVÁLIDA en el pedido %: no se puede retroceder de "%" (%) a "%" (%).',
                NEW.pedcod, v_desc_old, OLD.estpedcod, v_desc_new, NEW.estpedcod;
        END IF;

        -- Transición válida: se comunica sin tocar ninguna otra tabla.
        RAISE NOTICE 'FLUJO PEDIDO %: "% (%)" -> "% (%)"  | Monto: S/. %',
            NEW.pedcod, v_desc_old, OLD.estpedcod, v_desc_new, NEW.estpedcod, NEW.pedtot;
    END IF;

    RETURN NEW;  -- BEFORE UPDATE: autoriza la actualización del propio registro.
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_validar_transicion_pedido
BEFORE UPDATE ON "V1T_PEDIDO_CAB"
FOR EACH ROW EXECUTE FUNCTION fn_trg_validar_transicion_pedido();


-- =============================================================================
-- 3. PROCEDIMIENTOS ALMACENADOS  (NO ejecutan INSERT / UPDATE / DELETE)
-- =============================================================================

-- Procedimiento 1: Consolidación Analítica de Ventas Globales (parámetro OUT).
CREATE OR REPLACE PROCEDURE pa_generar_reporte_ventas(
    IN p_fecha_inicio TIMESTAMP,
    IN p_fecha_fin TIMESTAMP,
    OUT p_total_recaudado NUMERIC
)
AS $$
BEGIN
    SELECT COALESCE(SUM(pedtot), 0) INTO p_total_recaudado
    FROM "V1T_PEDIDO_CAB"
    WHERE pedfec BETWEEN p_fecha_inicio AND p_fecha_fin AND estreg = 'A';
END;
$$ LANGUAGE plpgsql;

-- Procedimiento 2: Auditoría Cuantitativa de Pedidos por Canal (ejecuta la vista).
CREATE OR REPLACE PROCEDURE pa_auditar_canales_venta()
AS $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN
        SELECT canal, COUNT(*) AS compras, SUM(pedtot) AS ingresos
        FROM vw_consolidado_pedidos
        GROUP BY canal
    LOOP
        RAISE NOTICE 'CANAL COMERCIAL: % | COMPRAS: % | INGRESOS NETOS: %', r.canal, r.compras, r.ingresos;
    END LOOP;
END;
$$ LANGUAGE plpgsql;

-- Procedimiento 3: Validación de Franquicia para Cierres Operativos.
CREATE OR REPLACE PROCEDURE pa_procesar_cierres_caja(IN p_fra_id INT)
AS $$
DECLARE
    v_existe INT;
BEGIN
    SELECT COUNT(*) INTO v_existe FROM "V1M_FRANQUICIA" WHERE fracod = p_fra_id;
    IF v_existe = 0 THEN
        RAISE EXCEPTION 'Error Técnico: La franquicia especificada no está dada de alta.';
    ELSE
        RAISE NOTICE 'Cierre de caja inicializado lógicamente para Franquicia ID: %', p_fra_id;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Procedimiento 4 (estilo "PA_Muestra"): Tablero operativo. Un solo procedimiento
--   que EJECUTA VARIAS VISTAS/CONSULTAS y emite un informe consolidado por NOTICE,
--   sin modificar datos (ilustra "un PA que ejecuta un conjunto de vistas").
CREATE OR REPLACE PROCEDURE pa_tablero_operativo()
AS $$
DECLARE
    v_total_articulos INT;
    v_total_clientes  INT;
    v_total_pedidos   INT;
    v_recaudacion     NUMERIC;
    r RECORD;
BEGIN
    -- Consulta la vista de catálogo (referencial + fundamental).
    SELECT COUNT(*) INTO v_total_articulos FROM vw_catalogo_articulos;

    -- Consulta una tabla fundamental.
    SELECT COUNT(*) INTO v_total_clientes FROM "V1M_CLIENTE" WHERE estreg = 'A';

    -- Consulta la vista consolidada (multi-join).
    SELECT COUNT(*), COALESCE(SUM(pedtot), 0) INTO v_total_pedidos, v_recaudacion
    FROM vw_consolidado_pedidos;

    RAISE NOTICE '===== TABLERO OPERATIVO EAT N GO =====';
    RAISE NOTICE 'Artículos activos en catálogo : %', v_total_articulos;
    RAISE NOTICE 'Clientes activos             : %', v_total_clientes;
    RAISE NOTICE 'Pedidos consolidados         : % (S/. %)', v_total_pedidos, v_recaudacion;
    RAISE NOTICE '----- Distribución por estado -----';

    -- Ejecuta la vista referencial de estados.
    FOR r IN SELECT estpeddes, pedidos_en_estado FROM vw_ref_estados_pedido LOOP
        RAISE NOTICE 'Estado "%": % pedido(s)', r.estpeddes, r.pedidos_en_estado;
    END LOOP;
END;
$$ LANGUAGE plpgsql;
