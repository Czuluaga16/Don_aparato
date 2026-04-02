package modelo.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexionBD {

    private static final String URL      = "jdbc:mysql://localhost:3306/don_aparato_BD"
                                         + "?useUnicode=true&serverTimezone=UTC";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "";

   
    public static Connection getConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado. Agrega el JAR al Build Path.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
