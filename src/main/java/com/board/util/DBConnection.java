package com.board.util;

import java.sql.*;

public class DBConnection {
    public static Connection open() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/formtest");
        String user = System.getenv().getOrDefault("DB_USER", "postgres");
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isEmpty()) throw new SQLException("DB_PASSWORD 설정 필요");
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC 드라이버 확인 필요", e);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
