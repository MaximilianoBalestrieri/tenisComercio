package com.tec.apptenisclub.model;
import android.os.StrictMode;
import android.util.Log;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConexionSQL {
    // Estos datos te los da el panel de Somee:
    // Estos datos salen de lo que te mostró Somee
    private static String ip = "TenisClubDB.mssql.somee.com";
    private static String baseDeDatos = "TenisClubDB";
    private static String usuario = "teniscomercio_SQLLogin_1"; // El user largo que te dio Somee
    private static String password = "oedjlot6uw"; // Tu password de la DB

    public Connection conectar() {
        Connection conexion = null;
        try {
            // Política para permitir red en el hilo principal (solo para desarrollo)
            StrictMode.ThreadPolicy politica = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(politica); // <--- Aquí estaba el error

            Class.forName("net.sourceforge.jtds.jdbc.Driver");

            String urlConexion = "jdbc:jtds:sqlserver://" + ip + ":1433/" + baseDeDatos;
            conexion = DriverManager.getConnection(urlConexion, usuario, password);

        } catch (Exception e) {
            Log.e("ERROR_CONEXION", "Error: " + e.getMessage());
        }
        return conexion;
    }
}