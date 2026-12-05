package org.test.gestioncapacitacion.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionBD {

    private ConexionBD() { }   // clase utilitaria: no se instancia

    public static Connection obtenerConexion() throws SQLException {
        Properties props = cargarPropiedades();
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }

    private static Properties cargarPropiedades() throws SQLException {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new SQLException("No se encontró db.properties en resources.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer db.properties.", e);
        }
        return props;
    }
}
