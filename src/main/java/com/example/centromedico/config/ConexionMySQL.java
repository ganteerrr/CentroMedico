package com.example.centromedico.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionMySQL {

    private static final String URL = "jdbc:mysql://localhost:3306/centro_medico";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    public static void cerrar(Connection conexion) {
        try {
            if (conexion != null) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }

    public static void cerrar(Connection conexion, Statement sentencia) {
        try {
            if (sentencia != null) {
                sentencia.close();
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cerrar la sentencia: " + e.getMessage());
        }
        cerrar(conexion);
    }
}
