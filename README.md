# BDJAVA — EAT 'N GO Sistema de Gestión

Sistema CRUD de escritorio desarrollado en **Java Swing + Oracle Database XE** para la gestión de un negocio de comidas a domicilio.

## Tecnologías
- Java SE 24
- Java Swing (interfaz gráfica)
- JDBC + Oracle Database XE 21c (PDB `XEPDB1`)
- Arquitectura en capas: modelo / DAO / vista

## Módulos (26 tablas)
- 7 Catálogos (GZZ)
- 8 Maestros (V1M)
- 11 Transacciones (V1T)

## Configuración de la base de datos (Oracle XE 21c)

1. Crear el usuario/esquema (una vez, como SYS/SYSTEM en el PDB `XEPDB1`):
```sql
ALTER SESSION SET CONTAINER = XEPDB1;
CREATE USER eatngo IDENTIFIED BY Eatngo123 QUOTA UNLIMITED ON USERS;
GRANT CONNECT, RESOURCE, CREATE VIEW, CREATE PROCEDURE, CREATE TRIGGER TO eatngo;
```

2. Crear el esquema, el backend y cargar los datos (con SQL*Plus o SQL Developer,
   conectado como `eatngo/Eatngo123@localhost:1521/XEPDB1`):
```
@schema_oracle.sql                 -- 26 tablas (PK IDENTITY, FK, CHECK)
@laboratorio8_backend_oracle.sql   -- 7 vistas + 3 triggers + 4 procedimientos
@datosMigracion_oracle.sql         -- datos de prueba migrados
```
> `ConexionDB.java` ya viene configurado para `jdbc:oracle:thin:@//localhost:1521/XEPDB1`
> con el usuario `eatngo`. Ajusta host/usuario/clave si difieren.

3. Compilar y ejecutar:
```powershell
javac -cp "lib\ojdbc11.jar" -d out -sourcepath src src\eatngo\Main.java
java -cp "out;lib\ojdbc11.jar" eatngo.Main
```
O usar el script incluido: `run.bat`

## Driver JDBC
Se usa `ojdbc11.jar` (incluido con Oracle XE en
`...\dbhomeXE\jdbc\lib\ojdbc11.jar`), ya copiado en la carpeta `lib/`.

## Migración desde PostgreSQL
El proyecto se migró desde PostgreSQL. Los scripts originales de PostgreSQL
(`alter_tables.sql`, `laboratorio8_backend.sql`, `datosPrueba_lab08.sql`,
`pg_schema.sql`) se conservan como referencia. Ver `PLAN_MIGRACION_ORACLE_XE.txt`.
