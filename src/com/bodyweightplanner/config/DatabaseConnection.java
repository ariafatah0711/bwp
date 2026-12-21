package com.bodyweightplanner.config;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Singleton koneksi JDBC PostgreSQL untuk seluruh DAO di Bodyweight Planner.
 *
 * Urutan pembacaan konfigurasi (tanpa library eksternal):
 * 1. File {@code .env} di root project (mendukung {@code BWP_DB_*} maupun {@code POSTGRES_*})
 * 2. File {@code db.properties} di root project (kompatibel dengan konfigurasi Java standar)
 * 3. Environment variable OS ({@code BWP_DB_URL}, {@code BWP_DB_USER}, {@code BWP_DB_PASSWORD})
 * 4. Nilai default localhost PostgreSQL ({@code bodyweight_planner})
 */
public final class DatabaseConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "5432";
    private static final String DEFAULT_DB = "bodyweight_planner";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "postgres";
    private static final String DRIVER_CLASS = "org.postgresql.Driver";
    private static final String ENV_FILE = ".env";
    private static final String CONFIG_FILE = "db.properties";

    private static volatile DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DatabaseConnection() {
        Map<String, String> dotEnv = loadDotEnvFile();
        Properties props = loadPropertiesFile();

        String composedDefaultUrl = "jdbc:postgresql://"
                + resolveSimple(dotEnv, "POSTGRES_HOST", DEFAULT_HOST)
                + ":"
                + resolveSimple(dotEnv, "POSTGRES_PORT", DEFAULT_PORT)
                + "/"
                + resolveSimple(dotEnv, "POSTGRES_DB", DEFAULT_DB);

        String defaultUser = resolveSimple(dotEnv, "POSTGRES_USER", DEFAULT_USER);
        String defaultPassword = resolveSimple(dotEnv, "POSTGRES_PASSWORD", DEFAULT_PASSWORD);

        this.url = resolveConfig(dotEnv, props, "db.url", "BWP_DB_URL", composedDefaultUrl);
        this.user = resolveConfig(dotEnv, props, "db.user", "BWP_DB_USER", defaultUser);
        this.password = resolveConfig(dotEnv, props, "db.password", "BWP_DB_PASSWORD", defaultPassword);
    }

    /**
     * Mengembalikan satu-satunya instance DatabaseConnection (Thread-Safe Double-Checked Locking).
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Mengembalikan objek Connection yang aktif. Jika belum ada atau sudah tertutup,
     * koneksi akan dibuka ulang secara otomatis.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName(DRIVER_CLASS);
            } catch (ClassNotFoundException ex) {
                throw new SQLException(
                    "Driver PostgreSQL JDBC tidak ditemukan (" + DRIVER_CLASS + "). "
                        + "Pastikan file JAR driver ada di folder lib/ dan terdaftar di classpath.",
                    ex
                );
            }
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    /**
     * Mengecek apakah database dapat dihubungi tanpa melempar exception.
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed() && conn.isValid(2);
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Menutup koneksi aktif jika masih terbuka.
     */
    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
                // Abaikan error saat proses cleanup koneksi
            } finally {
                connection = null;
            }
        }
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    private static Map<String, String> loadDotEnvFile() {
        Map<String, String> envMap = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(ENV_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("export ")) {
                    trimmed = trimmed.substring(7).trim();
                }
                int eq = trimmed.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = trimmed.substring(0, eq).trim();
                String val = trimmed.substring(eq + 1).trim();
                if ((val.startsWith("\"") && val.endsWith("\""))
                        || (val.startsWith("'") && val.endsWith("'"))) {
                    if (val.length() >= 2) {
                        val = val.substring(1, val.length() - 1);
                    }
                }
                envMap.put(key, val);
            }
        } catch (IOException ignored) {
            // Gunakan db.properties / env OS / default jika file .env tidak ada
        }
        return envMap;
    }

    private static Properties loadPropertiesFile() {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            props.load(input);
        } catch (IOException ignored) {
            // Gunakan .env / env OS / default jika db.properties tidak dibuat
        }
        return props;
    }

    private static String resolveSimple(Map<String, String> dotEnv, String key, String defaultValue) {
        String fromDotEnv = dotEnv.get(key);
        if (fromDotEnv != null && !fromDotEnv.trim().isEmpty()) {
            return fromDotEnv.trim();
        }
        String fromOs = System.getenv(key);
        if (fromOs != null && !fromOs.trim().isEmpty()) {
            return fromOs.trim();
        }
        return defaultValue;
    }

    private static String resolveConfig(Map<String, String> dotEnv, Properties props,
                                        String propKey, String envKey, String defaultValue) {
        String fromDotEnv = dotEnv.get(envKey);
        if (fromDotEnv != null && !fromDotEnv.trim().isEmpty()) {
            return fromDotEnv.trim();
        }
        String fromFile = props.getProperty(propKey);
        if (fromFile != null && !fromFile.trim().isEmpty()) {
            return fromFile.trim();
        }
        String fromOs = System.getenv(envKey);
        if (fromOs != null && !fromOs.trim().isEmpty()) {
            return fromOs.trim();
        }
        return defaultValue;
    }

    /**
     * Entry point singkat untuk menguji koneksi ke PostgreSQL dari CLI/IDE.
     */
    public static void main(String[] args) {
        DatabaseConnection db = DatabaseConnection.getInstance();
        System.out.println("Menguji koneksi ke: " + db.getUrl() + " (user: " + db.getUser() + ")");
        try {
            Connection conn = db.getConnection();
            System.out.println("BERHASIL terhubung ke PostgreSQL: " + conn.getMetaData().getDatabaseProductVersion());
        } catch (SQLException ex) {
            System.err.println("GAGAL terhubung ke PostgreSQL: " + ex.getMessage());
            System.err.println("Pastikan layanan PostgreSQL aktif, database sudah dibuat, dan driver JDBC ada di classpath.");
        } finally {
            db.closeConnection();
        }
    }
}
