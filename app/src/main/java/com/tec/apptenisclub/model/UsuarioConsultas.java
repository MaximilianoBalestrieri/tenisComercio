package com.tec.apptenisclub.model;

import android.util.Log;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UsuarioConsultas {
    private ConexionSQL conexionSQL = new ConexionSQL();

    // 1. VALIDAR SI EL EMAIL YA EXISTE (Para el nuevo botón registrar de MainActivity)
    public boolean existeEmail(String email) {
        Connection cn = conexionSQL.conectar();
        boolean existe = false;
        if (cn != null) {
            try {
                String sql = "SELECT id_usuario FROM Usuarios WHERE email = ?";
                PreparedStatement pst = cn.prepareStatement(sql);
                pst.setString(1, email);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    existe = true;
                }
                cn.close();
            } catch (Exception e) {
                Log.e("SQL_DEBUG", "Error chequeando email: " + e.getMessage());
            }
        }
        return existe;
    }

    // 2. REGISTRO INTEGRAL Y COMPLETO CON FOTO (Actualizado para guardar Base64)
    public boolean registrarUsuarioCompleto(String nombre, String apellido, String telefono, String email,
                                            String password, String dni, String sexo, String tipoUsuario, String fechaNac, String fotoBase64) {
        Connection cn = conexionSQL.conectar();
        if (cn != null) {
            try {
                String sql = "INSERT INTO Usuarios (nombre, apellido, telefono, email, password, dni, sexo, tipo_usuario, fecha_nacimiento, foto_base64) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = cn.prepareStatement(sql);
                pst.setString(1, nombre);
                pst.setString(2, apellido);
                pst.setString(3, telefono);
                pst.setString(4, email);
                pst.setString(5, password);
                pst.setString(6, dni);
                pst.setString(7, sexo);
                pst.setString(8, tipoUsuario);
                pst.setString(9, fechaNac);
                pst.setString(10, fotoBase64); // Guardamos la foto en formato string largo

                int filas = pst.executeUpdate();
                cn.close();
                return filas > 0;
            } catch (Exception e) {
                Log.e("SQL_DEBUG", "Error insert integral con foto: " + e.getMessage());
            }
        }
        return false;
    }

    public int validarLogin(String email, String password) {
        Connection cn = conexionSQL.conectar();
        int idEncontrado = 0;

        if (cn != null) {
            try {
                String sql = "SELECT id_usuario FROM Usuarios WHERE email = ? AND password = ?";
                PreparedStatement pst = cn.prepareStatement(sql);
                pst.setString(1, email);
                pst.setString(2, password);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    idEncontrado = rs.getInt("id_usuario");
                }
                cn.close();
            } catch (Exception e) {
                Log.e("ERROR_LOGIN", "Error en consulta: " + e.getMessage());
            }
        }
        return idEncontrado;
    }

    // 3. OBTENER DATOS EXTENDIDOS CON FOTO (Devuelve 9 campos para la pantalla Perfil)
    public String[] obtenerDatosPerfil(int idUsuario) {
        String[] datos = new String[9];
        // [0]:nombre, [1]:apellido, [2]:telefono, [3]:email, [4]:dni, [5]:sexo, [6]:tipo_usuario, [7]:fecha_nacimiento, [8]:foto_base64
        Connection cn = conexionSQL.conectar();
        if (cn != null) {
            try {
                String sql = "SELECT nombre, apellido, telefono, email, dni, sexo, tipo_usuario, fecha_nacimiento, foto_base64 FROM Usuarios WHERE id_usuario = ?";
                PreparedStatement pst = cn.prepareStatement(sql);
                pst.setInt(1, idUsuario);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    datos[0] = rs.getString("nombre");
                    datos[1] = rs.getString("apellido");
                    datos[2] = rs.getString("telefono");
                    datos[3] = rs.getString("email");
                    datos[4] = rs.getString("dni");
                    datos[5] = rs.getString("sexo");
                    datos[6] = rs.getString("tipo_usuario");
                    datos[7] = rs.getString("fecha_nacimiento");
                    datos[8] = rs.getString("foto_base64"); // Recuperamos la foto de Somee
                }
                cn.close();
            } catch (Exception e) {
                Log.e("SQL_DEBUG", "Error perfil extendido con foto: " + e.getMessage());
            }
        }
        return datos;
    }

    // 4. ACTUALIZAR PERFIL COMPLETO CON FOTO (Guarda todas las modificaciones incluyendo la imagen)
    public boolean actualizarPerfilCompleto(int idUsuario, String nombre, String apellido, String telefono,
                                            String dni, String sexo, String tipoUsuario, String fechaNac, String fotoBase64) {
        Connection cn = conexionSQL.conectar();
        if (cn != null) {
            try {
                String sql = "UPDATE Usuarios SET nombre = ?, apellido = ?, telefono = ?, dni = ?, sexo = ?, tipo_usuario = ?, fecha_nacimiento = ?, foto_base64 = ? WHERE id_usuario = ?";
                PreparedStatement pst = cn.prepareStatement(sql);
                pst.setString(1, nombre);
                pst.setString(2, apellido);
                pst.setString(3, telefono);
                pst.setString(4, dni);
                pst.setString(5, sexo);
                pst.setString(6, tipoUsuario);
                pst.setString(7, fechaNac);
                pst.setString(8, fotoBase64); // Actualizamos la imagen en base de datos
                pst.setInt(9, idUsuario);

                int filas = pst.executeUpdate();
                cn.close();
                return filas > 0;
            } catch (Exception e) {
                Log.e("SQL_DEBUG", "Error al actualizar perfil completo con foto: " + e.getMessage());
            }
        }
        return false;
    }

    public List<Cancha> obtenerCanchas() {
        List<Cancha> lista = new ArrayList<>();
        Connection cn = conexionSQL.conectar();
        if (cn != null) {
            try {
                String sql = "SELECT id_cancha, nombre_cancha FROM Canchas ORDER BY id_cancha";
                Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery(sql);

                while (rs.next()) {
                    lista.add(new Cancha(rs.getInt("id_cancha"), rs.getString("nombre_cancha")));
                }
                cn.close();
            } catch (Exception e) {
                Log.e("ERROR_SQL", e.getMessage());
            }
        }
        return lista;
    }

    public boolean guardarReserva(int idUsuario, int idCancha, String fecha, String hora) {
        Connection cn = conexionSQL.conectar();
        if (cn != null) {
            try {
                String checkSql = "SELECT id_reserva FROM Reservas WHERE id_cancha = ? AND fecha = ? AND hora_inicio = ?";
                PreparedStatement checkPst = cn.prepareStatement(checkSql);
                checkPst.setInt(1, idCancha);
                checkPst.setString(2, fecha);
                checkPst.setString(3, hora);

                ResultSet rs = checkPst.executeQuery();
                if (rs.next()) {
                    cn.close();
                    return false;
                }

                String sql = "INSERT INTO Reservas (id_usuario, id_cancha, fecha, hora_inicio) VALUES (?, ?, ?, ?)";
                PreparedStatement pst = cn.prepareStatement(sql);
                pst.setInt(1, idUsuario);
                pst.setInt(2, idCancha);
                pst.setString(3, fecha);
                pst.setString(4, hora);

                int filas = pst.executeUpdate();
                cn.close();
                return filas > 0;
            } catch (Exception e) {
                Log.e("SQL_DEBUG", "ERROR DE SQL: " + e.getMessage());
            }
        }
        return false;
    }

    public List<Reserva> obtenerMisReservasObjetos(int idUsuario) {
        List<Reserva> lista = new ArrayList<>();
        Connection cn = conexionSQL.conectar();
        if (cn != null) {
            try {
                String sql = "SELECT C.nombre_cancha, R.fecha, R.hora_inicio FROM Reservas R " +
                        "JOIN Canchas C ON R.id_cancha = C.id_cancha WHERE R.id_usuario = ? " +
                        "ORDER BY R.fecha DESC, R.hora_inicio DESC";
                PreparedStatement pst = cn.prepareStatement(sql);
                pst.setInt(1, idUsuario);
                ResultSet rs = pst.executeQuery();

                SimpleDateFormat sdfFecha = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm", Locale.getDefault());

                Date ahora = new Date();
                String hoyStr = sdfFecha.format(ahora);
                String horaActualStr = sdfHora.format(ahora);

                while (rs.next()) {
                    String fechaRaw = rs.getString("fecha");
                    String horaRaw = rs.getString("hora_inicio");

                    String horaLimpia = horaRaw != null && horaRaw.length() >= 5 ? horaRaw.substring(0, 5) : "00:00";

                    boolean pasada;
                    if (fechaRaw.compareTo(hoyStr) < 0) {
                        pasada = true;
                    } else if (fechaRaw.equals(hoyStr)) {
                        pasada = horaLimpia.compareTo(horaActualStr) < 0;
                    } else {
                        pasada = false;
                    }

                    SimpleDateFormat sdfSalida = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                    String fechaFormateada = fechaRaw;
                    try {
                        Date date = sdfFecha.parse(fechaRaw);
                        fechaFormateada = sdfSalida.format(date);
                    } catch (Exception e) { }

                    lista.add(new Reserva(
                            rs.getString("nombre_cancha"),
                            fechaFormateada,
                            horaLimpia,
                            pasada
                    ));
                }
                cn.close();
            } catch (Exception e) { Log.e("SQL", e.getMessage()); }
        }
        return lista;
    }
}