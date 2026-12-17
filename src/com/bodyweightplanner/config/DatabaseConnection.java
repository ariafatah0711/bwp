package com.bodyweightplanner.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Mengelola koneksi JDBC PostgreSQL menggunakan Singleton Pattern.
 * Konfigurasi dibaca dari file {@code db.properties} di root project.
 */
public class DatabaseConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static Connection connection;

    private DatabaseConnection() {
        // Mencegah instansiasi langsung dari luar kelas
    }

    /**
     * Mengembalikan instance koneksi database yang aktif (thread-safe).
     * Membuat koneksi baru jika belum ada atau sudah tertutup.
     *
     * @return objek {@link Connection} yang aktif
     * @throws SQLException jika gagal membaca konfigurasi, memuat driver, atau terhubung ke database
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            Properties props = loadProperties();

            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");

            if (url == null || url.trim().isEmpty() || user == null || user.trim().isEmpty() || password == null) {
                throw new SQLException(
                    "Konfigurasi database tidak lengkap di " + PROPERTIES_FILE
                    + ". Pastikan db.url, db.user, dan db.password sudah diisi."
                );
            }

            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "Driver PostgreSQL JDBC (org.postgresql.Driver) tidak ditemukan. "
                    + "Pastikan file JAR PostgreSQL JDBC sudah ditambahkan ke classpath/lib.",
                    e
                );
            }

            try {
                connection = DriverManager.getConnection(url.trim(), user.trim(), password);
            } catch (SQLException e) {
                throw new SQLException(
                    "Gagal terhubung ke database PostgreSQL (" + url.trim() + "): " + e.getMessage(),
                    e
                );
            }
        }
        return connection;
    }

    private static Properties loadProperties() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(PROPERTIES_FILE)) {
            props.load(fis);
        } catch (IOException e) {
            throw new SQLException(
                "Gagal membaca file konfigurasi '" + PROPERTIES_FILE + "'. "
                + "Salin 'db.properties.example' menjadi 'db.properties' di root folder project dan sesuaikan kredensialnya.",
                e
            );
        }
        return props;
    }

    /**
     * Menutup koneksi database yang sedang aktif saat aplikasi keluar.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("[INFO] Koneksi database berhasil ditutup.");
                }
            } catch (SQLException e) {
                System.err.println("[ERROR] Gagal menutup koneksi database: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    /**
     * Entry point sederhana untuk menguji koneksi database.
     */
    public static void main(String[] args) {
        System.out.println("Menguji koneksi ke PostgreSQL...");
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("[BERHASIL] Terhubung ke database: " + conn.getMetaData().getURL());
                System.out.println("           User: " + conn.getMetaData().getUserName());
            } else {
                System.err.println("[GAGAL] Koneksi bernilai null atau sudah tertutup.");
            }
        } catch (SQLException e) {
            System.err.println("[GAGAL] " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection();
        }
    }
}
