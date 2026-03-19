package com.gestiontareas.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final Logger logger = LoggerFactory.getLogger(ConexionBD.class);
    private static final Properties propiedades = new Properties();

    static {
        try (InputStream entrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream("aplicacion.properties")) {
            if (entrada == null) {
                throw new RuntimeException("No se encontró el archivo aplicacion.properties");
            }
            propiedades.load(entrada);
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (IOException | ClassNotFoundException ex) {
            logger.error("Error al inicializar ConexionBD", ex);
            throw new RuntimeException("Error al inicializar la conexión a la base de datos", ex);
        }
    }

    private ConexionBD() {}

    public static Connection obtenerConexion() throws SQLException {
        String url = propiedades.getProperty("db.url");
        String usuario = propiedades.getProperty("db.usuario");
        String contrasena = propiedades.getProperty("db.contrasena");
        return DriverManager.getConnection(url, usuario, contrasena);
    }

    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ex) {
                logger.error("Error al cerrar la conexión", ex);
            }
        }
    }
}
