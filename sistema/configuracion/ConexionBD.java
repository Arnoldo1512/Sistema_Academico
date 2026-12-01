package co.edu.uniajc.academico.configuracion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Abre conexiones a la base remota leyendo config.properties (classpath). */
public final class ConexionBD {
    private static final Properties PROPIEDADES = new Properties();

    static {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró config.properties en el classpath.");
            }
            PROPIEDADES.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer config.properties", e);
        }
    }

    private ConexionBD() { }

    public static Connection getConnection() throws SQLException {
        DriverManager.setLoginTimeout(30); // Neon puede tardar unos segundos en "despertar"
        String envPass = System.getenv("DB_PASSWORD");
        String pass = (envPass != null && !envPass.isBlank()) ? envPass : PROPIEDADES.getProperty("db.password");
        return DriverManager.getConnection(PROPIEDADES.getProperty("db.url"), PROPIEDADES.getProperty("db.user"), pass);
    }
}
