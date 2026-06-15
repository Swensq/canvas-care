package DLL;

public class DatabaseConfig {

    private final String host;
    private final String port;
    private final String name;
    private final String user;
    private final String password;

    public DatabaseConfig() {
        this.host     = read("DB_HOST",     "localhost");
        this.port     = read("DB_PORT",     "3306");
        this.name     = read("DB_NAME",     "canvascare");
        this.user     = read("DB_USER",     "root");
        this.password = read("DB_PASSWORD", "root");
    }

    private String read(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }

    public String getJdbcUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?useSSL=false"
                + "&allowPublicKeyRetrieval=true"
                + "&serverTimezone=UTC";
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "DatabaseConfig{host=" + host + ", port=" + port
                + ", database=" + name + ", user=" + user + "}";
    }
}
