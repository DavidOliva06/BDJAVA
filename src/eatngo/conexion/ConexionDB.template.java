package eatngo.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PLANTILLA DE CONEXIÓN — copiar este archivo como ConexionDB.java
 * y completar los valores reales antes de compilar.
 */
public class ConexionDB {
    private static final String HOST     = "localhost";       // IP o hostname del servidor
    private static final String PORT     = "5432";            // Puerto PostgreSQL
    private static final String DATABASE = "nombre_base_datos"; // Nombre de la BD
    private static final String USER     = "usuario";         // Usuario PostgreSQL
    private static final String PASSWORD = "contraseña";      // Contraseña

    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DATABASE;

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver PostgreSQL no encontrado en el classpath.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
