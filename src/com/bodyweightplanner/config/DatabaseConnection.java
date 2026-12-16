package com.bodyweightplanner.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton koneksi JDBC PostgreSQL untuk seluruh DAO di Bodyweight Planner.
 *
 * Urutan pembacaan konfigurasi:
 * 1. File {@code db.properties} di direktori kerja (jika ada)
 * 2. Environment variable ({@code BWP_DB_URL}, {@code BWP_DB_USER}, {@code BWP_DB_PASSWORD})
 * 3. Nilai default localhost PostgreSQL ({@code bodyweight_planner})
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/bodyweight_planner";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "postgres";
    private static final String DRIVER_CLASS = "org.postgresql.Driver";
    private static final String CONFIG_FILE = "db.properties";

    private static volatile DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DatabaseConnection() {
        Properties props = loadPropertiesFile();
        this.url = resolveConfig(props, "db.url", "BWP_DB_URL", DEFAULT_URL);
        this.user = resolveConfig(props, "db.user", "BWP_DB_USER", DEFAULT_USER);
        this.password = resolveConfig(props, "db.password", "BWP_DB_PASSWORD", DEFAULT_PASSWORD);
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

    private static Properties loadPropertiesFile() {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            props.load(input);
        } catch (IOException ignored) {
            // Gunakan env variable atau default jika db.properties tidak dibuat
        }
        return props;
    }

    private static String resolveConfig(Properties props, String propKey, String envKey, String defaultValue) {
        String fromFile = props.getProperty(propKey);
        if (fromFile != null && !fromFile.trim().isEmpty()) {
            return fromFile.trim();
        }
        String fromEnv = System.getenv(envKey);
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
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
