// este dao consulta los insumos de la base de datos.
// lo uso para mostrar el stock disponible.
package com.farmacia.dao;

import com.farmacia.dto.InsumoDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

// trae, crea, edita y elimina insumos del stock
public class InsumoDAOImpl implements IInsumoDAO {

    @Override
    public List<InsumoDTO> listar() {
        List<InsumoDTO> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, descripcion, stock_gramos, unidad FROM insumos ORDER BY nombre";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (Exception e) {
            System.err.println("error listando insumos: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public InsumoDTO buscarPorId(int id) {
        String sql = "SELECT id, nombre, descripcion, stock_gramos, unidad FROM insumos WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (Exception e) {
            System.err.println("error buscando insumo por id: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean guardar(InsumoDTO i) {
        String sql = "INSERT INTO insumos (nombre, descripcion, stock_gramos, unidad) VALUES (?, ?, ?, ?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, i.getNombre());
            pst.setString(2, i.getDescripcion());
            pst.setDouble(3, i.getStockGramos());
            pst.setString(4, i.getUnidad() == null ? "g" : i.getUnidad());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error guardando insumo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizar(InsumoDTO i) {
        String sql = "UPDATE insumos SET nombre = ?, descripcion = ?, stock_gramos = ?, unidad = ? WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, i.getNombre());
            pst.setString(2, i.getDescripcion());
            pst.setDouble(3, i.getStockGramos());
            pst.setString(4, i.getUnidad() == null ? "g" : i.getUnidad());
            pst.setInt(5, i.getId());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error actualizando insumo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean eliminar(int id) {
        // si el insumo ya esta usado en el detalle de alguna formula, la FK impide borrarlo
        // y cae al catch, asi que no se rompe nada, simplemente no se puede eliminar
        String sql = "DELETE FROM insumos WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error eliminando insumo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private InsumoDTO mapear(ResultSet rs) throws Exception {
        InsumoDTO i = new InsumoDTO();
        i.setId(rs.getInt("id"));
        i.setNombre(rs.getString("nombre"));
        i.setDescripcion(rs.getString("descripcion"));
        i.setStockGramos(rs.getDouble("stock_gramos"));
        i.setUnidad(rs.getString("unidad"));
        return i;
    }
}
