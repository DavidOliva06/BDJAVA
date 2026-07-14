-- =============================================================================
-- DATOS DE PRUEBA - Lab 08  [PostgreSQL]
-- Objetivo: garantizar que existan pedidos en TODOS los estados del catálogo
-- para poder disparar / demostrar los triggers y alimentar reportes y consultas.
--
-- Catálogo de estados: 1=Registrado 2=Preparando 3=En reparto 4=Entregado 5=Cancelado
-- La base ya trae pedidos en los estados 1, 3 y 4; este script completa
-- los estados 2 (Preparando) y 5 (Cancelado) SOLO si aún no existen.
--
-- Es idempotente: puede ejecutarse varias veces sin duplicar registros.
-- Ejecuta INSERT de datos (no toca el backend de vistas/triggers/procedimientos).
-- =============================================================================

DO $$
DECLARE
    v_ped   INT;
    v_fra   INT;
    v_cli   INT;
    v_can   INT;
    v_mod   INT;
    v_art   INT;
    v_pre   NUMERIC;
BEGIN
    -- Referencias válidas existentes (se toman las primeras del sistema).
    SELECT MIN(fracod)    INTO v_fra FROM "V1M_FRANQUICIA";
    SELECT MIN(clicod)    INTO v_cli FROM "V1M_CLIENTE";
    SELECT MIN(canpedcod) INTO v_can FROM "GZZ_CANAL_PEDIDO";
    SELECT MIN(modpedcod) INTO v_mod FROM "GZZ_MODALIDAD_PEDIDO";
    SELECT artcod, artprebas INTO v_art, v_pre
        FROM "V1M_ARTICULO" ORDER BY artcod LIMIT 1;

    -- ---- Estado 2: Preparando ------------------------------------------------
    IF NOT EXISTS (SELECT 1 FROM "V1T_PEDIDO_CAB" WHERE estpedcod = 2) THEN
        INSERT INTO "V1T_PEDIDO_CAB"
            (fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec,
             peddirent, pedcardom, pedmonmin, pedtot, estreg)
        VALUES
            (v_fra, v_cli, v_can, v_mod, 2, CURRENT_TIMESTAMP,
             'Av. Demo Preparando 100', 3.00, 20.00, v_pre * 2, 'A')
        RETURNING pedcod INTO v_ped;

        INSERT INTO "V1T_PEDIDO_DET"
            (pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg)
        VALUES
            (v_ped, v_art, 2, v_pre, v_pre * 2, 'A');

        RAISE NOTICE 'Creado pedido % en estado Preparando (2).', v_ped;
    ELSE
        RAISE NOTICE 'Ya existe pedido(s) en estado Preparando (2); no se inserta.';
    END IF;

    -- ---- Estado 5: Cancelado -------------------------------------------------
    IF NOT EXISTS (SELECT 1 FROM "V1T_PEDIDO_CAB" WHERE estpedcod = 5) THEN
        INSERT INTO "V1T_PEDIDO_CAB"
            (fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec,
             peddirent, pedcardom, pedmonmin, pedtot, estreg)
        VALUES
            (v_fra, v_cli, v_can, v_mod, 5, CURRENT_TIMESTAMP,
             'Av. Demo Cancelado 200', 3.00, 20.00, v_pre, 'A')
        RETURNING pedcod INTO v_ped;

        INSERT INTO "V1T_PEDIDO_DET"
            (pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg)
        VALUES
            (v_ped, v_art, 1, v_pre, v_pre, 'A');

        RAISE NOTICE 'Creado pedido % en estado Cancelado (5).', v_ped;
    ELSE
        RAISE NOTICE 'Ya existe pedido(s) en estado Cancelado (5); no se inserta.';
    END IF;
END $$;
