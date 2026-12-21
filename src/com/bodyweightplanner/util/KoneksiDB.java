package com.bodyweightplanner.util;

import com.bodyweightplanner.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Kelas utilitas koneksi JDBC PostgreSQL di package {@code util}.
 *
 * Berfungsi sebagai fasad terpusat (sesuai struktur project PBO) yang
 * mendelegasikan manajemen koneksi Singleton ke {@link DatabaseConnection}.
 */
public final class KoneksiDB {

    private KoneksiDB() {
        // Utility class
    }

    /**
     * Mengembalikan koneksi PostgreSQL aktif dari Singleton {@link DatabaseConnection}.
     */
    public static Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Mengecek apakah database PostgreSQL dapat dijangkau.
     */
    public static boolean testConnection() {
        return DatabaseConnection.getInstance().testConnection();
    }

    /**
     * Menutup koneksi database aktif jika masih terbuka.
     */
    public static void closeConnection() {
        DatabaseConnection.getInstance().closeConnection();
    }

    public static String getUrl() {
        return DatabaseConnection.getInstance().getUrl();
    }

    public static String getUser() {
        return DatabaseConnection.getInstance().getUser();
    }

    public static void main(String[] args) {
        System.out.println("Menguji KoneksiDB ke: " + getUrl() + " (user: " + getUser() + ")");
        try {
            Connection conn = getConnection();
            System.out.println("BERHASIL terhubung ke PostgreSQL: " + conn.getMetaData().getDatabaseProductVersion());
        } catch (SQLException ex) {
            System.err.println("GAGAL terhubung ke PostgreSQL: " + ex.getMessage());
            System.err.println("Pastikan Docker/PostgreSQL aktif, database sudah dibuat, dan driver JAR ada di lib/.");
        } finally {
            closeConnection();
        }
    }
}
