# BDJAVA — EAT 'N GO Sistema de Gestión

Sistema CRUD de escritorio desarrollado en **Java Swing + PostgreSQL** para la gestión de un negocio de comidas a domicilio.

## Tecnologías
- Java SE 24
- Java Swing (interfaz gráfica)
- JDBC + PostgreSQL 17/18
- Arquitectura en capas: modelo / DAO / vista

## Módulos (26 tablas)
- 7 Catálogos (GZZ)
- 8 Maestros (V1M)
- 11 Transacciones (V1T)

## Configuración

1. Copiar la plantilla de conexión:
```
cp src/eatngo/conexion/ConexionDB.template.java src/eatngo/conexion/ConexionDB.java
```

2. Editar `ConexionDB.java` con los datos reales de tu base de datos.

3. Ejecutar el script SQL para agregar la columna EstReg:
```
psql -U postgres -d <nombre_bd> -f alter_tables.sql
```

4. Compilar y ejecutar:
```powershell
javac -cp "lib\postgresql-42.7.11.jar" -d out -sourcepath src src\eatngo\Main.java
java -cp "out;lib\postgresql-42.7.11.jar" eatngo.Main
```

O usar el script incluido: `run.bat`

## Driver JDBC
Descargar `postgresql-42.x.x.jar` desde https://jdbc.postgresql.org/download/ y colocarlo en la carpeta `lib/`.
