// esta clase abre la conexion con mysql usando jdbc.
// si cambia la clave o la base de datos, se modifica aqui.
package com.farmacia.dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/farmacia_magistral";
    private static final String USER = "root";
    private static final String PASS = "1234";

    public static Connection getConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            // antes esto solo imprimia el error y devolvia null, lo que provocaba
            // un NullPointerException mas abajo en cada DAO en vez de mostrar el error real.
            // ahora se relanza para que el error de conexion se vea claramente.
            System.out.println("Error de conexion: " + e.getMessage());
            throw new RuntimeException("No se pudo conectar a la base de datos: " + e.getMessage(), e);
        }
    }
    public static void main(String[] args) {
        Connection cn = getConexion();
        if (cn != null) {
            System.out.println("=== CONEXION OK ===");
        } else {
            System.out.println("=== CONEXION NULL ===");
        }
    }
}
