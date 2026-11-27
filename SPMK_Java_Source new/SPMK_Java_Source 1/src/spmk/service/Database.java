package spmk.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/spmk_db?useSSL=false&serverTimezone=Asia/Jakarta";

    private Database() {
    }

    public static Connection connect() throws SQLException {
        String url = setting("SPMK_DB_URL", DEFAULT_URL);
        String username = setting("SPMK_DB_USER", "root");
        String password = System.getenv("SPMK_DB_PASSWORD");
        if (password == null) password = "";
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException exception) {
            if (exception.getMessage() != null
                    && exception.getMessage().toLowerCase().contains("no suitable driver")) {
                throw new SQLException("Driver MySQL JDBC tidak ditemukan. Jalankan aplikasi "
                        + "melalui Maven agar Connector/J tersedia.", exception);
            }
            throw exception;
        }
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
