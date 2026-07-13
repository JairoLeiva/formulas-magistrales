// implementacion del dao de bitacora: solo inserta y lista, no tiene update ni delete
// porque un registro de actividad no deberia poder editarse despues de creado.
package com.farmacia.dao;

import com.farmacia.dto.BitacoraDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BitacoraDAOImpl implements IBitacoraDAO {

    // aqui hago un insert simple cada vez que pasa algo importante, despues de que la accion principal ya funciono.
    @Override
    public void registrar(String usuario, String accion, String descripcion) {
        String sql = "INSERT INTO bitacora (usuario, accion, descripcion) VALUES (?, ?, ?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, usuario);
            pst.setString(2, accion);
            pst.setString(3, descripcion);
            pst.executeUpdate();
        } catch (Exception e) {
            // el registro de actividad es informativo: si falla (por ejemplo la tabla
            // bitacora todavia no existe en la base de datos del usuario), no debe
            // impedir que la accion principal (guardar, cambiar estado, eliminar) continue.
            System.err.println("error registrando en bitacora: " + e.getMessage());
        }
    }

    @Override
    public List<BitacoraDTO> listar(int limite) {
        List<BitacoraDTO> lista = new ArrayList<>();
        String sql = "SELECT id, fecha, usuario, accion, descripcion FROM bitacora ORDER BY fecha DESC LIMIT ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, limite);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    BitacoraDTO b = new BitacoraDTO();
                    b.setId(rs.getInt("id"));
                    b.setFecha(String.valueOf(rs.getTimestamp("fecha")));
                    b.setUsuario(rs.getString("usuario"));
                    b.setAccion(rs.getString("accion"));
                    b.setDescripcion(rs.getString("descripcion"));
                    lista.add(b);
                }
            }
        } catch (Exception e) {
            System.err.println("error listando bitacora: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }
}
