-- A) Insertamos una franquicia y un cliente base
INSERT INTO "V1M_FRANQUICIA" (franom, fradir, fraciu, estreg) 
VALUES ('Eat N Go Central', 'Av. Ejército 123', 'Arequipa', 'A');

INSERT INTO "V1M_CLIENTE" (clidoc, clinom, cliape, clitel, clidir, estreg) 
VALUES ('77777777', 'David', 'Oliva', '987654321', 'Calle Mercaderes 456', 'A');

-- B) Insertamos un repartidor y un scooter con su turno activo (Requerido para el Trigger)
INSERT INTO "V1M_REPARTIDOR" (repdoc, repnom, reptel, estreg) 
VALUES ('44444444', 'Carlos Repartidor', '911111111', 'A');

INSERT INTO "V1M_SCOOTER" (scopla, scoano, estreg) 
VALUES ('V1-9999', 2024, 'A');

INSERT INTO "V1T_TURNO_REPARTIDOR" (repcod, scocod, turrepkmini, estreg) 
VALUES (1, 1, 0.00, 'A');
