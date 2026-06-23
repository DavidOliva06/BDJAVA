-- Lab 08 BD
-- 1. IMPLEMENTACIÓN DE VISTAS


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


-- 2. IMPLEMENTACIÓN DE TRIGGERS Y FUNCIONES PROCEDURALES (PL/pgSQL)


-- Trigger 1: Auditoría Simple al Insertar Clientes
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

-- Trigger 2: Complejidad Media - Validación de Seguridad en Repostajes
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

-- Trigger 3: Mayor Complejidad - Flujo de Despacho Logístico Automatizado
CREATE OR REPLACE FUNCTION fn_trg_flujo_pedido_logistica()
RETURNS TRIGGER AS $$
DECLARE
    v_turno_activo INT;
BEGIN
    -- Se dispara únicamente cuando el estado muta a '3' (En reparto)
    IF NEW.estpedcod = 3 AND (OLD.estpedcod IS NULL OR OLD.estpedcod != 3) THEN
        
        -- Buscamos un turno de repartidor disponible en el sistema
        SELECT turrepcod INTO v_turno_activo 
        FROM "V1T_TURNO_REPARTIDOR" 
        WHERE estreg = 'A' 
        LIMIT 1;
        
        IF v_turno_activo IS NOT NULL THEN
            -- Inserción automatizada en la tabla transaccional de reparto
            INSERT INTO "V1T_REPARTO" (pedcod, turrepcod, reppedfecsal, estreg)
            VALUES (NEW.pedcod, v_turno_activo, CURRENT_TIMESTAMP, 'A')
            ON CONFLICT (pedcod) DO NOTHING;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_flujo_pedido_logistica
AFTER UPDATE ON "V1T_PEDIDO_CAB"
FOR EACH ROW EXECUTE FUNCTION fn_trg_flujo_pedido_logistica();


-- 3. PROCEDIMIENTOS ALMACENADOS DE CONTROL


-- Procedimiento 1: Consolidación Analítica de Ventas Globales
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

-- Procedimiento 2: Auditoría Cuantitativa de Pedidos por Canal
CREATE OR REPLACE PROCEDURE pa_auditar_canales_venta()
AS $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN 
        SELECT canal, COUNT(*), SUM(pedtot) 
        FROM vw_consolidado_pedidos 
        GROUP BY canal
    LOOP
        RAISE NOTICE 'CANAL COMERCIAL: % | COMPRAS: % | INGRESOS NETOS: %', r.canal, r.count, r.sum;
    END LOOP;
END;
$$ LANGUAGE plpgsql;

-- Procedimiento 3: Procesamiento de Cierres Operativos por Franquicia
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
