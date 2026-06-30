// este dao valida el usuario y la clave en la base de datos, y ademas
// permite administrar usuarios: listar, crear, editar y eliminar.
package com.farmacia.dao;

import com.farmacia.dto.UsuarioDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

// implementacion del dao, uso preparedstatement para no tener problemas de inyeccion sql
public class UsuarioDAOImpl implements IUsuarioDAO {

    @Override
    public UsuarioDTO autenticar(String username, String password) {
        String sql = "SELECT id, username, nombre_completo, rol FROM usuarios WHERE username = ? AND password = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, username);
            pst.setString(2, password);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (Exception e) {
            // si algo falla aviso por consola para poder revisar despues
            System.err.println("error autenticando usuario: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<UsuarioDTO> listar() {
        List<UsuarioDTO> lista = new ArrayList<>();
        String sql = "SELECT id, username, nombre_completo, rol FROM usuarios ORDER BY nombre_completo";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (Exception e) {
            System.err.println("error listando usuarios: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public UsuarioDTO buscarPorId(int id) {
        String sql = "SELECT id, username, nombre_completo, rol FROM usuarios WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (Exception e) {
            System.err.println("error buscando usuario por id: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean existeUsername(String username, Integer idExcluir) {
        String sql = idExcluir == null
                ? "SELECT COUNT(*) FROM usuarios WHERE username = ?"
                : "SELECT COUNT(*) FROM usuarios WHERE username = ? AND id <> ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, username);
            if (idExcluir != null) pst.setInt(2, idExcluir);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.err.println("error verificando username duplicado: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean guardar(UsuarioDTO u, String password) {
        String sql = "INSERT INTO usuarios (username, password, nombre_completo, rol) VALUES (?, ?, ?, ?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, u.getUsername());
            pst.setString(2, password);
            pst.setString(3, u.getNombreCompleto());
            pst.setString(4, u.getRol() == null ? "farmaceutico" : u.getRol());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error guardando usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizar(UsuarioDTO u, String nuevaPassword) {
        boolean cambiaPassword = nuevaPassword != null && !nuevaPassword.trim().isEmpty();
        String sql = cambiaPassword
                ? "UPDATE usuarios SET username = ?, password = ?, nombre_completo = ?, rol = ? WHERE id = ?"
                : "UPDATE usuarios SET username = ?, nombre_completo = ?, rol = ? WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            if (cambiaPassword) {
                pst.setString(1, u.getUsername());
                pst.setString(2, nuevaPassword);
                pst.setString(3, u.getNombreCompleto());
                pst.setString(4, u.getRol());
                pst.setInt(5, u.getId());
            } else {
                pst.setString(1, u.getUsername());
                pst.setString(2, u.getNombreCompleto());
                pst.setString(3, u.getRol());
                pst.setInt(4, u.getId());
            }
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error actualizando usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean eliminar(int id) {
        // si el usuario ya creo formulas, la FK id_usuario_creador impide borrarlo y cae al catch
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error eliminando usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private UsuarioDTO mapear(ResultSet rs) throws Exception {
        UsuarioDTO u = new UsuarioDTO();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setNombreCompleto(rs.getString("nombre_completo"));
        u.setRol(rs.getString("rol"));
        return u;
    }
}
