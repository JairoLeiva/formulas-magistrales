// este dao contiene las consultas sql de pacientes.
// permite listar, buscar, registrar, editar y eliminar pacientes, ademas de contar
// cuantas formulas tiene cada uno para el modulo de reportes.
package com.farmacia.dao;

import com.farmacia.dto.PacienteDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PacienteDAOImpl implements IPacienteDAO {

    @Override
    public List<PacienteDTO> listar() {
        List<PacienteDTO> lista = new ArrayList<>();
        String sql = "SELECT id, dni, nombres, apellidos, edad, telefono, tipo_piel, alergias FROM pacientes ORDER BY apellidos";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (Exception e) {
            System.err.println("error listando pacientes: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public PacienteDTO buscarPorId(int id) {
        String sql = "SELECT id, dni, nombres, apellidos, edad, telefono, tipo_piel, alergias FROM pacientes WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (Exception e) {
            System.err.println("error buscando paciente por id: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean existeDni(String dni, Integer idExcluir) {
        String sql = idExcluir == null
                ? "SELECT COUNT(*) FROM pacientes WHERE dni = ?"
                : "SELECT COUNT(*) FROM pacientes WHERE dni = ? AND id <> ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, dni);
            if (idExcluir != null) pst.setInt(2, idExcluir);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.err.println("error verificando dni duplicado: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean guardar(PacienteDTO p) {
        String sql = "INSERT INTO pacientes (dni, nombres, apellidos, edad, telefono, tipo_piel, alergias) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, p.getDni());
            pst.setString(2, p.getNombres());
            pst.setString(3, p.getApellidos());
            pst.setInt(4, p.getEdad());
            pst.setString(5, p.getTelefono());
            pst.setString(6, p.getTipoPiel());
            pst.setString(7, p.getAlergias());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error guardando paciente: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizar(PacienteDTO p) {
        String sql = "UPDATE pacientes SET dni = ?, nombres = ?, apellidos = ?, edad = ?, telefono = ?, tipo_piel = ?, alergias = ? WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, p.getDni());
            pst.setString(2, p.getNombres());
            pst.setString(3, p.getApellidos());
            pst.setInt(4, p.getEdad());
            pst.setString(5, p.getTelefono());
            pst.setString(6, p.getTipoPiel());
            pst.setString(7, p.getAlergias());
            pst.setInt(8, p.getId());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error actualizando paciente: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean eliminar(int id) {
        Connection cn = null;
        try {
            cn = Conexion.getConexion();
            cn.setAutoCommit(false);

            try (PreparedStatement pst = cn.prepareStatement("DELETE FROM formulas WHERE id_paciente = ?")) {
                pst.setInt(1, id);
                pst.executeUpdate();
            }

            boolean eliminado;
            try (PreparedStatement pst = cn.prepareStatement("DELETE FROM pacientes WHERE id = ?")) {
                pst.setInt(1, id);
                eliminado = pst.executeUpdate() > 0;
            }

            cn.commit();
            return eliminado;
        } catch (Exception e) {
            System.err.println("error eliminando paciente: " + e.getMessage());
            e.printStackTrace();
            if (cn != null) try { cn.rollback(); } catch (Exception ex) {}
            return false;
        } finally {
            if (cn != null) try { cn.setAutoCommit(true); cn.close(); } catch (Exception ex) {}
        }
    }

    @Override
    public Map<Integer, Integer> contarFormulasPorPaciente() {
        Map<Integer, Integer> mapa = new HashMap<>();
        String sql = "SELECT id_paciente, COUNT(*) AS total FROM formulas GROUP BY id_paciente";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) mapa.put(rs.getInt("id_paciente"), rs.getInt("total"));
        } catch (Exception e) {
            System.err.println("error contando formulas por paciente: " + e.getMessage());
            e.printStackTrace();
        }
        return mapa;
    }

    private PacienteDTO mapear(ResultSet rs) throws Exception {
        PacienteDTO p = new PacienteDTO();
        p.setId(rs.getInt("id"));
        p.setDni(rs.getString("dni"));
        p.setNombres(rs.getString("nombres"));
        p.setApellidos(rs.getString("apellidos"));
        p.setEdad(rs.getInt("edad"));
        p.setTelefono(rs.getString("telefono"));
        p.setTipoPiel(rs.getString("tipo_piel"));
        p.setAlergias(rs.getString("alergias"));
        return p;
    }
}
