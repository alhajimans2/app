package com.agriconnect.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestJdbcConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/agri_connect?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "root";
        String pass = "password";

        System.out.println("Attempting JDBC connection to: " + url + " as user: " + user);
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connection successful. Database: " + c.getMetaData().getDatabaseProductName() + " " + c.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("JDBC connection failed:");
            e.printStackTrace(System.err);
            System.exit(2);
        }
        System.exit(0);
    }
}
