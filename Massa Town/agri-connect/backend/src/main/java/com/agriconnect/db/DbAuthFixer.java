package com.agriconnect.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Simple utility to switch a MySQL user's authentication plugin to mysql_native_password.
 * Usage (from project root):
 * mvn -f backend exec:java -Dexec.mainClass=com.agriconnect.db.DbAuthFixer -Dexec.args="--url=jdbc:mysql://localhost:3306/mysql?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true --user=root --password=password"
 */
public class DbAuthFixer {
    public static void main(String[] args) {
        String defaultUrl1 = "jdbc:mysql://localhost:3306/mysql?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String defaultUrl2 = "jdbc:mysql://127.0.0.1:3306/mysql?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "password";

        String providedUrl = null;
        for (String a : args) {
            if (a.startsWith("--url=")) providedUrl = a.substring(6);
            if (a.startsWith("--user=")) user = a.substring(7);
            if (a.startsWith("--password=")) password = a.substring(11);
        }

        String[] urlsToTry = providedUrl != null ? new String[]{providedUrl} : new String[]{defaultUrl1, defaultUrl2};

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver not found on classpath: " + e.getMessage());
            System.exit(2);
        }

        boolean overallSuccess = false;
        for (String url : urlsToTry) {
            System.out.println("Attempting connection to: " + url + " as user: " + user);
            try (Connection conn = DriverManager.getConnection(url, user, password);
                 Statement stmt = conn.createStatement()) {

                System.out.println("Connected to " + url + ". Attempting to alter user authentication plugin to mysql_native_password...");

                String[] hostsToTry = {"localhost", "%", "127.0.0.1"};
                boolean success = false;
                for (String host : hostsToTry) {
                    String alter = String.format("ALTER USER '%s'@'%s' IDENTIFIED WITH mysql_native_password BY '%s'", user, host, password);
                    try {
                        stmt.execute(alter);
                        stmt.execute("FLUSH PRIVILEGES");
                        System.out.println("Successfully altered user '" + user + "'@'" + host + "' to mysql_native_password");
                        success = true;
                        break;
                    } catch (SQLException ex) {
                        System.out.println("Failed to ALTER for host '" + host + "': " + ex.getMessage());
                    }
                }

                if (success) {
                    overallSuccess = true;
                    break;
                } else {
                    System.err.println("Connected but could not change authentication plugin for user on this connection. Trying next URL if available.");
                }

            } catch (SQLException e) {
                System.err.println("JDBC error connecting to " + url + ": " + e.getMessage());
            }
        }

        if (!overallSuccess) {
            System.err.println("Could not change authentication plugin for user on any tried URL. Check that the root credentials and network accessibility are correct.");
            System.exit(1);
        }

        System.out.println("Done.");
    }
}
