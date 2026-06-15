package DLL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private final DatabaseConfig config;
    private Connection connection;

    public DatabaseConnection(DatabaseConfig config) {
        this.config = config;
    }

    public Connection get() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                        config.getJdbcUrl(),
                        config.getUser(),
                        config.getPassword());
                System.out.println("Connected to " + config);
            }
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not connect to the database (" + config + "): " + e.getMessage(), e);
        }
    }

    public void close() {
        if (connection == null) {
            return;
        }
        try {
            if (!connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Warning: could not close the database connection: " + e.getMessage());
        }
    }
}
