package com.github.mariambarakzai;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Db {

    private static final String URL =
            env("DB_URL", "jdbc:mariadb://localhost:3306/bank_access");

    private Db() {
    }

    public static Connection connect(String user, String password) throws SQLException {
        return DriverManager.getConnection(URL, user, password);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }
}