package cl.duoc.consolafix.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza los datos de conexión a MySQL y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public final class ConexionBD {

    // Actualiza estos valores según la configuración de MySQL de tu equipo.
    private static final String URL = "jdbc:mysql://localhost:3306/consolafix";
    private static final String USUARIO = "root";
    private static final String CLAVE = null;

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}