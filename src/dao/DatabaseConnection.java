package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_CONNECTION = "jdbc:mysql://localhost:3306/campus_atm_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Mysql123@";

    private DatabaseConnection() {

    }

    public static Connection getConnection() throws SQLException {

        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException exception) {
            throw new SQLException("MySQL Driver not found.", exception);
        }

        return DriverManager.getConnection(DB_CONNECTION,DB_USER,DB_PASSWORD
        );
    }
}