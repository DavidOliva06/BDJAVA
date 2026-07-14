-- =============================================================================
-- CARGA DE DATOS MIGRADOS  PostgreSQL -> Oracle XE 21c  (EAT 'N GO)
-- Generado desde pg_dump --data-only --column-inserts.
-- Desactiva FKs para cargar sin orden, reactiva, y re-siembra los IDENTITY.
-- =============================================================================
SET DEFINE OFF
ALTER SESSION SET NLS_DATE_FORMAT='YYYY-MM-DD';
ALTER SESSION SET NLS_TIMESTAMP_FORMAT='YYYY-MM-DD HH24:MI:SS.FF';

-- ---- Desactivar todas las FKs ----
BEGIN
   FOR c IN (SELECT table_name, constraint_name FROM user_constraints WHERE constraint_type='R') LOOP
      EXECUTE IMMEDIATE 'ALTER TABLE "'||c.table_name||'" DISABLE CONSTRAINT "'||c.constraint_name||'"';
   END LOOP;
END;
/

INSERT INTO "GZZ_CANAL_PEDIDO" (canpedcod, canpeddes, estreg) VALUES (1, 'Local', 'A');
INSERT INTO "GZZ_CANAL_PEDIDO" (canpedcod, canpeddes, estreg) VALUES (2, 'Teléfono', 'A');
INSERT INTO "GZZ_CANAL_PEDIDO" (canpedcod, canpeddes, estreg) VALUES (3, 'Página Web', 'A');
INSERT INTO "GZZ_CANAL_PEDIDO" (canpedcod, canpeddes, estreg) VALUES (4, 'Facebook', 'A');
INSERT INTO "GZZ_ESTADO_PEDIDO" (estpedcod, estpeddes, estreg) VALUES (1, 'Registrado', 'A');
INSERT INTO "GZZ_ESTADO_PEDIDO" (estpedcod, estpeddes, estreg) VALUES (2, 'Preparando', 'A');
INSERT INTO "GZZ_ESTADO_PEDIDO" (estpedcod, estpeddes, estreg) VALUES (3, 'En reparto', 'A');
INSERT INTO "GZZ_ESTADO_PEDIDO" (estpedcod, estpeddes, estreg) VALUES (4, 'Entregado', 'A');
INSERT INTO "GZZ_ESTADO_PEDIDO" (estpedcod, estpeddes, estreg) VALUES (5, 'Cancelado', 'A');
INSERT INTO "GZZ_MODALIDAD_PEDIDO" (modpedcod, modpeddes, estreg) VALUES (1, 'Consumir en local', 'A');
INSERT INTO "GZZ_MODALIDAD_PEDIDO" (modpedcod, modpeddes, estreg) VALUES (2, 'Recoger en local', 'A');
INSERT INTO "GZZ_MODALIDAD_PEDIDO" (modpedcod, modpeddes, estreg) VALUES (3, 'Domicilio', 'A');
INSERT INTO "GZZ_TAMANO" (tamcod, tamdes, estreg) VALUES (1, 'Pequeño', 'A');
INSERT INTO "GZZ_TAMANO" (tamcod, tamdes, estreg) VALUES (2, 'Normal', 'A');
INSERT INTO "GZZ_TAMANO" (tamcod, tamdes, estreg) VALUES (3, 'Grande', 'A');
INSERT INTO "GZZ_TIPO_ARTICULO" (tipartcod, tipartdes, estreg) VALUES (1, 'Pizza', 'A');
INSERT INTO "GZZ_TIPO_ARTICULO" (tipartcod, tipartdes, estreg) VALUES (2, 'Bocadillo', 'A');
INSERT INTO "GZZ_TIPO_ARTICULO" (tipartcod, tipartdes, estreg) VALUES (3, 'Complementario', 'A');
INSERT INTO "GZZ_TIPO_MOVIMIENTO_STOCK" (tipmovcod, tipmovdes, estreg) VALUES (1, 'Entrada', 'A');
INSERT INTO "GZZ_TIPO_MOVIMIENTO_STOCK" (tipmovcod, tipmovdes, estreg) VALUES (2, 'Salida', 'A');
INSERT INTO "GZZ_TIPO_MOVIMIENTO_STOCK" (tipmovcod, tipmovdes, estreg) VALUES (3, 'Ajuste', 'A');
INSERT INTO "GZZ_TIPO_REGLA_OBSEQUIO" (tipregobscod, tipregobsdes, estreg) VALUES (1, 'Por consumo acumulado', 'A');
INSERT INTO "GZZ_TIPO_REGLA_OBSEQUIO" (tipregobscod, tipregobsdes, estreg) VALUES (2, 'Por monto de pedido', 'A');
INSERT INTO "V1M_FRANQUICIA" (fracod, franom, fradir, fraciu, frareg, fratel, estreg) VALUES (1, 'Eat N Go Central', 'Av. Ejército 123', 'Arequipa', NULL, NULL, 'A');
INSERT INTO "V1M_ARTICULO" (artcod, tipartcod, tamcod, artnom, artprebas, estreg) VALUES (1, 1, 1, 'Pizza Hawaina', 12.00, 'A');
INSERT INTO "V1M_ARTICULO" (artcod, tipartcod, tamcod, artnom, artprebas, estreg) VALUES (2, 1, 3, 'Pizza Suprema Especial', 45.90, 'A');
INSERT INTO "V1M_ARTICULO" (artcod, tipartcod, tamcod, artnom, artprebas, estreg) VALUES (3, 1, 2, 'Pizza Pepperoni Clásica', 35.50, 'A');
INSERT INTO "V1M_ARTICULO" (artcod, tipartcod, tamcod, artnom, artprebas, estreg) VALUES (4, 2, 2, 'Bocadillo de Pollo y Queso', 18.00, 'A');
INSERT INTO "V1M_ARTICULO" (artcod, tipartcod, tamcod, artnom, artprebas, estreg) VALUES (5, 3, 2, 'Papas Fritas Familiares', 12.50, 'A');
INSERT INTO "V1M_CLIENTE" (clicod, clidoc, clinom, cliape, clitel, clidir, estreg) VALUES (1, '77777777', 'David', 'Oliva', '987654321', 'Calle Mercaderes 456', 'A');
INSERT INTO "V1M_CLIENTE" (clicod, clidoc, clinom, cliape, clitel, clidir, estreg) VALUES (3, '22222222', 'Luis', 'Pérez', '944444444', 'Urb. Yanahuara B-5', 'A');
INSERT INTO "V1M_CLIENTE" (clicod, clidoc, clinom, cliape, clitel, clidir, estreg) VALUES (4, '33333333', 'María', 'Gomez', '933333333', 'Distrito Cercado 102', 'A');
INSERT INTO "V1M_CLIENTE" (clicod, clidoc, clinom, cliape, clitel, clidir, estreg) VALUES (7, '11111211', 'Pepe', 'Martínez', '955555555', 'Av. Cayma 789', 'A');
INSERT INTO "V1M_CLIENTE" (clicod, clidoc, clinom, cliape, clitel, clidir, estreg) VALUES (8, '99887766', 'Comensal', 'Demo', '999999999', 'Av. Demo 123', 'A');
INSERT INTO "V1M_CLIENTE" (clicod, clidoc, clinom, cliape, clitel, clidir, estreg) VALUES (2, '11111111', 'Ana', 'Martínez', '955555555', 'Av. Cayma 789', 'I');
INSERT INTO "V1M_CLIENTE" (clicod, clidoc, clinom, cliape, clitel, clidir, estreg) VALUES (5, '102031023', 'Test', 'Test', '9843284123', 'Av Test', 'I');
INSERT INTO "V1M_INGREDIENTE" (ingcod, ingnom, estreg) VALUES (1, 'Piña', 'A');
INSERT INTO "V1M_REPARTIDOR" (repcod, repdoc, repnom, reptel, estreg) VALUES (1, '44444444', 'Carlos Repartidor', '911111111', 'A');
INSERT INTO "V1M_SCOOTER" (scocod, scopla, scoano, estreg) VALUES (1, 'V1-9999', 2024, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (2, 1, 2, 2, 3, 1, '2026-06-30 14:41:35.936489', NULL, 0.00, 0.00, 63.90, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (4, 1, 4, 1, 1, 4, '2026-06-30 14:41:35.936489', NULL, 0.00, 0.00, 30.50, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (5, 1, 2, 4, 3, 1, '2026-06-30 14:41:35.936489', NULL, 0.00, 0.00, 45.90, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (3, 1, 3, 3, 3, 3, '2026-06-30 14:41:35.936489', '', 0.00, 0.00, 112.00, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (1, 1, 1, 1, 1, 3, '2026-06-29 16:51:00.189', 'Av Mercaderes', 321.00, 12.00, 24.00, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (9, 1, 3, 1, 1, 1, '2026-07-07 14:22:46.943', '', 0.00, 0.00, 47.50, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (10, 1, 1, 1, 1, 2, '2026-07-12 17:43:09.329719', 'Av. Demo Preparando 100', 3.00, 20.00, 24.00, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (11, 1, 1, 1, 1, 5, '2026-07-12 17:43:09.329719', 'Av. Demo Cancelado 200', 3.00, 20.00, 12.00, 'A');
INSERT INTO "V1T_PEDIDO_CAB" (pedcod, fracod, clicod, canpedcod, modpedcod, estpedcod, pedfec, peddirent, pedcardom, pedmonmin, pedtot, estreg) VALUES (8, 1, 2, 1, 1, 4, '2026-07-07 14:15:09.367', 'Av Caceres', 0.00, 0.00, 36.00, 'A');
INSERT INTO "V1T_PEDIDO_DET" (peddetcod, pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg) VALUES (1, 1, 1, 2, 12.00, 24.00, 'A');
INSERT INTO "V1T_PEDIDO_DET" (peddetcod, pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg) VALUES (5, 8, 4, 1, 18.00, 18.00, 'A');
INSERT INTO "V1T_PEDIDO_DET" (peddetcod, pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg) VALUES (6, 8, 4, 1, 18.00, 18.00, 'A');
INSERT INTO "V1T_PEDIDO_DET" (peddetcod, pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg) VALUES (7, 9, 1, 1, 12.00, 12.00, 'A');
INSERT INTO "V1T_PEDIDO_DET" (peddetcod, pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg) VALUES (8, 9, 3, 1, 35.50, 35.50, 'A');
INSERT INTO "V1T_PEDIDO_DET" (peddetcod, pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg) VALUES (9, 10, 1, 2, 12.00, 24.00, 'A');
INSERT INTO "V1T_PEDIDO_DET" (peddetcod, pedcod, artcod, peddetcan, peddetpre, peddetsub, estreg) VALUES (10, 11, 1, 1, 12.00, 12.00, 'A');
INSERT INTO "V1T_PEDIDO_DET_INGREDIENTE" (peddetcod, ingcod, peddetingpre, estreg) VALUES (1, 1, 2.00, 'A');
INSERT INTO "V1T_TURNO_REPARTIDOR" (turrepcod, repcod, scocod, turrepfec, turrepkmini, turrepkmfin, estreg) VALUES (1, 1, 1, '2026-06-29', 0.00, NULL, 'A');
INSERT INTO "V1T_REPARTO" (reppedcod, pedcod, turrepcod, reppedfecsal, reppedfecent, reppedkmini, reppedkmfin, estreg) VALUES (1, 3, 1, '2026-06-30 15:24:53.511971', NULL, NULL, NULL, 'A');
INSERT INTO "V1T_REPARTO" (reppedcod, pedcod, turrepcod, reppedfecsal, reppedfecent, reppedkmini, reppedkmfin, estreg) VALUES (2, 1, 1, '2026-07-07 11:15:15.204425', NULL, NULL, NULL, 'A');
INSERT INTO "V1T_REPOSTAJE" (repgascod, scocod, repgasfec, repgaskm, repgascan, repgascos, repgasbol, estreg) VALUES (1, 1, '2026-07-07 11:15:07.10315', 0.00, 20.00, 0.00, 'DEMO', 'A');
INSERT INTO "V1T_REPOSTAJE" (repgascod, scocod, repgasfec, repgaskm, repgascan, repgascos, repgasbol, estreg) VALUES (2, 1, '2026-07-12 18:01:18.308691', 0.00, 20.00, 0.00, 'DEMO', 'A');

COMMIT;

-- ---- Reactivar todas las FKs (valida integridad de lo cargado) ----
BEGIN
   FOR c IN (SELECT table_name, constraint_name FROM user_constraints WHERE constraint_type='R') LOOP
      EXECUTE IMMEDIATE 'ALTER TABLE "'||c.table_name||'" ENABLE CONSTRAINT "'||c.constraint_name||'"';
   END LOOP;
END;
/

-- ---- Re-sembrar los contadores IDENTITY a MAX(pk)+1 ----
ALTER TABLE GZZ_CANAL_PEDIDO          MODIFY canpedcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE GZZ_ESTADO_PEDIDO         MODIFY estpedcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE GZZ_MODALIDAD_PEDIDO      MODIFY modpedcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE GZZ_TAMANO                MODIFY tamcod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE GZZ_TIPO_ARTICULO         MODIFY tipartcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE GZZ_TIPO_MOVIMIENTO_STOCK MODIFY tipmovcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE GZZ_TIPO_REGLA_OBSEQUIO   MODIFY tipregobscod GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_FRANQUICIA            MODIFY fracod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_ALMACEN               MODIFY almcod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_CLIENTE               MODIFY clicod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_INGREDIENTE           MODIFY ingcod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_ARTICULO              MODIFY artcod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_REPARTIDOR            MODIFY repcod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_SCOOTER               MODIFY scocod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1M_OBSEQUIO              MODIFY obscod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_MOVIMIENTO_STOCK      MODIFY movstocod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_TURNO_REPARTIDOR      MODIFY turrepcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_REPOSTAJE             MODIFY repgascod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_PEDIDO_CAB            MODIFY pedcod       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_PEDIDO_DET            MODIFY peddetcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_REPARTO               MODIFY reppedcod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_OBSEQUIO_CLIENTE      MODIFY obsclicod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE V1T_REGLA_OBSEQUIO        MODIFY regobscod    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
COMMIT;
