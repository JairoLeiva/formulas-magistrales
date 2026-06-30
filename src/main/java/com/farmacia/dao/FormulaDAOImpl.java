// este dao contiene las consultas sql de formulas.
// es importante porque guarda formulas, cambia estados, elimina y descuenta stock al pasar a listo.
package com.farmacia.dao;

import com.farmacia.dto.FormulaDTO;
import com.farmacia.dto.FormulaDetalleDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// implementacion del dao de formulas, lo mas importante es guardar() porque usa transaccion
public class FormulaDAOImpl implements IFormulaDAO {

    // guarda el mensaje de la ultima excepcion sql capturada, para poder mostrarlo en
    // pantalla (ver getUltimoError()) sin depender de revisar la consola del servidor.
    private String ultimoError;

    @Override
    public String getUltimoError() {
        return ultimoError;
    }

    @Override
    public List<FormulaDTO> listar() {
        // traigo todas las formulas con join para tener el nombre del paciente.
        // ORDER BY ASC = orden de llegada (la mas antigua primero), para saber
        // a quien atender/entregar primero, tal como se pidio para el listado general.
        List<FormulaDTO> lista = new ArrayList<>();
        String sql =
            "SELECT f.id, f.codigo, f.nombre, f.estado, f.progreso, f.fecha_creacion, f.fecha_entrega, " +
            "CONCAT(p.nombres, ' ', p.apellidos) AS nombre_paciente " +
            "FROM formulas f INNER JOIN pacientes p ON f.id_paciente = p.id " +
            "ORDER BY f.fecha_creacion ASC";

        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                FormulaDTO f = new FormulaDTO();
                f.setId(rs.getInt("id"));
                f.setCodigo(rs.getString("codigo"));
                f.setNombre(rs.getString("nombre"));
                f.setEstado(rs.getString("estado"));
                f.setProgreso(rs.getInt("progreso"));
                f.setNombrePaciente(rs.getString("nombre_paciente"));
                f.setFechaCreacion(String.valueOf(rs.getTimestamp("fecha_creacion")));
                java.sql.Date fe = rs.getDate("fecha_entrega");
                f.setFechaEntrega(fe == null ? null : fe.toString());
                lista.add(f);
            }
        } catch (Exception e) {
            System.err.println("error listando formulas: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public List<FormulaDTO> ultimas(int cantidad) {
        // "proximas a entregar": solo las que aun no se entregaron, ordenadas por
        // orden de llegada (la que espera hace mas tiempo aparece primero). esto es
        // lo que se muestra en el dashboard para saber a quien atender primero.
        List<FormulaDTO> lista = new ArrayList<>();
        String sql =
            "SELECT f.id, f.codigo, f.nombre, f.estado, f.progreso, f.fecha_entrega, " +
            "CONCAT(p.nombres, ' ', p.apellidos) AS nombre_paciente " +
            "FROM formulas f INNER JOIN pacientes p ON f.id_paciente = p.id " +
            "WHERE f.estado <> 'entregado' " +
            "ORDER BY f.fecha_creacion ASC LIMIT ?";

        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, cantidad);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    FormulaDTO f = new FormulaDTO();
                    f.setId(rs.getInt("id"));
                    f.setCodigo(rs.getString("codigo"));
                    f.setNombre(rs.getString("nombre"));
                    f.setEstado(rs.getString("estado"));
                    f.setProgreso(rs.getInt("progreso"));
                    f.setNombrePaciente(rs.getString("nombre_paciente"));
                    java.sql.Date fe = rs.getDate("fecha_entrega");
                    f.setFechaEntrega(fe == null ? null : fe.toString());
                    lista.add(f);
                }
            }
        } catch (Exception e) {
            System.err.println("error trayendo proximas formulas a entregar: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public FormulaDTO buscarPorId(int id) {
        // traigo la formula completa con su detalle, son 2 consultas
        FormulaDTO f = null;
        String sqlCab =
            "SELECT f.id, f.codigo, f.nombre, f.descripcion, f.indicaciones, " +
            "f.id_paciente, f.estado, f.progreso, f.fecha_creacion, f.fecha_entrega, " +
            "CONCAT(p.nombres, ' ', p.apellidos) AS nombre_paciente " +
            "FROM formulas f INNER JOIN pacientes p ON f.id_paciente = p.id " +
            "WHERE f.id = ?";

        String sqlDet =
            "SELECT d.id, d.id_insumo, i.nombre AS nombre_insumo, d.cantidad, d.unidad " +
            "FROM formula_detalle d INNER JOIN insumos i ON d.id_insumo = i.id " +
            "WHERE d.id_formula = ?";

        try (Connection cn = Conexion.getConexion()) {
            try (PreparedStatement pst = cn.prepareStatement(sqlCab)) {
                pst.setInt(1, id);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        f = new FormulaDTO();
                        f.setId(rs.getInt("id"));
                        f.setCodigo(rs.getString("codigo"));
                        f.setNombre(rs.getString("nombre"));
                        f.setDescripcion(rs.getString("descripcion"));
                        f.setIndicaciones(rs.getString("indicaciones"));
                        f.setIdPaciente(rs.getInt("id_paciente"));
                        f.setNombrePaciente(rs.getString("nombre_paciente"));
                        f.setEstado(rs.getString("estado"));
                        f.setProgreso(rs.getInt("progreso"));
                        f.setFechaCreacion(String.valueOf(rs.getTimestamp("fecha_creacion")));
                        java.sql.Date fe = rs.getDate("fecha_entrega");
                        f.setFechaEntrega(fe == null ? null : fe.toString());
                    }
                }
            }
            if (f != null) {
                try (PreparedStatement pst = cn.prepareStatement(sqlDet)) {
                    pst.setInt(1, id);
                    try (ResultSet rs = pst.executeQuery()) {
                        List<FormulaDetalleDTO> det = new ArrayList<>();
                        while (rs.next()) {
                            FormulaDetalleDTO d = new FormulaDetalleDTO();
                            d.setId(rs.getInt("id"));
                            d.setIdInsumo(rs.getInt("id_insumo"));
                            d.setNombreInsumo(rs.getString("nombre_insumo"));
                            d.setCantidad(rs.getDouble("cantidad"));
                            d.setUnidad(rs.getString("unidad"));
                            det.add(d);
                        }
                        f.setDetalle(det);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("error buscando formula por id: " + e.getMessage());
            e.printStackTrace();
        }
        return f;
    }

    @Override
    public boolean guardar(FormulaDTO f) {
        // aqui uso transaccion (autoCommit false + commit/rollback) porque guardar una
        // formula son 2 inserts (cabecera + detalle) y no quiero que quede a medias.
        Connection cn = null;
        try {
            cn = Conexion.getConexion();
            cn.setAutoCommit(false);

            String sqlCab = "INSERT INTO formulas (codigo, nombre, descripcion, indicaciones, " +
                            "id_paciente, id_usuario_creador, estado, progreso, fecha_entrega) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            int idGenerado;
            try (PreparedStatement pst = cn.prepareStatement(sqlCab, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, f.getCodigo());
                pst.setString(2, f.getNombre());
                pst.setString(3, f.getDescripcion());
                pst.setString(4, f.getIndicaciones());
                pst.setInt(5, f.getIdPaciente());
                pst.setInt(6, f.getIdUsuarioCreador());
                pst.setString(7, "en_proceso");
                pst.setInt(8, 10);
                if (f.getFechaEntrega() == null) {
                    pst.setNull(9, java.sql.Types.DATE);
                } else {
                    pst.setDate(9, java.sql.Date.valueOf(f.getFechaEntrega()));
                }
                pst.executeUpdate();
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) idGenerado = rs.getInt(1);
                    else throw new Exception("no se genero id");
                }
            }

            // ahora cada linea del detalle
            String sqlDet = "INSERT INTO formula_detalle (id_formula, id_insumo, cantidad, unidad) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pst = cn.prepareStatement(sqlDet)) {
                for (FormulaDetalleDTO d : f.getDetalle()) {
                    pst.setInt(1, idGenerado);
                    pst.setInt(2, d.getIdInsumo());
                    pst.setDouble(3, d.getCantidad());
                    pst.setString(4, d.getUnidad() == null ? "g" : d.getUnidad());
                    pst.addBatch();
                }
                pst.executeBatch();
            }

            cn.commit();
            f.setId(idGenerado);
            return true;
        } catch (Exception e) {
            // si algo sale mal regreso todo como estaba
            ultimoError = e.getMessage() != null ? e.getMessage() : e.toString();
            System.err.println("error guardando formula, hago rollback: " + ultimoError);
            e.printStackTrace();
            if (cn != null) try { cn.rollback(); } catch (Exception ex) {}
            return false;
        } finally {
            if (cn != null) try { cn.setAutoCommit(true); cn.close(); } catch (Exception ex) {}
        }
    }

    @Override
    public boolean actualizarDatos(FormulaDTO f) {
        // solo edita los datos generales de la cabecera; el detalle de insumos y el estado
        // se manejan aparte para no interferir con el descuento de stock ya aplicado
        String sql = "UPDATE formulas SET nombre = ?, descripcion = ?, indicaciones = ?, id_paciente = ?, fecha_entrega = ? WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, f.getNombre());
            pst.setString(2, f.getDescripcion());
            pst.setString(3, f.getIndicaciones());
            pst.setInt(4, f.getIdPaciente());
            if (f.getFechaEntrega() == null) {
                pst.setNull(5, java.sql.Types.DATE);
            } else {
                pst.setDate(5, java.sql.Date.valueOf(f.getFechaEntrega()));
            }
            pst.setInt(6, f.getId());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            ultimoError = e.getMessage() != null ? e.getMessage() : e.toString();
            System.err.println("error actualizando datos de formula: " + ultimoError);
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizarEstado(int id, String estado, int progreso) {
        Connection cn = null;
        try {
            cn = Conexion.getConexion();
            cn.setAutoCommit(false);

            boolean debeDescontar = false;
            String sqlActual = "SELECT estado, stock_descontado FROM formulas WHERE id = ?";
            try (PreparedStatement pst = cn.prepareStatement(sqlActual)) {
                pst.setInt(1, id);
                try (ResultSet rs = pst.executeQuery()) {
                    if (!rs.next()) throw new Exception("formula no encontrada");
                    debeDescontar = "listo".equals(estado) && !rs.getBoolean("stock_descontado");
                }
            }

            // antes esto usaba un solo UPDATE con "stock_descontado = CASE WHEN ? THEN 1 ELSE ..."
            // pasando el booleano como parametro dentro del CASE. eso es una posicion ambigua
            // para el driver de MySQL (no siempre puede inferir el tipo del "?" ahi), y si el
            // UPDATE fallaba silenciosamente, el bean ignoraba el resultado: por eso a veces
            // "actualizar" no hacia nada visible. ahora son dos UPDATE simples y sin ambiguedad.
            String sql = "UPDATE formulas SET estado = ?, progreso = ? WHERE id = ?";
            try (PreparedStatement pst = cn.prepareStatement(sql)) {
                pst.setString(1, estado);
                pst.setInt(2, progreso);
                pst.setInt(3, id);
                if (pst.executeUpdate() == 0) throw new Exception("no se pudo actualizar estado/progreso");
            }

            // aqui reviso stock_descontado porque solo quiero descontar stock una vez.
            if (debeDescontar) {
                String sqlFlag = "UPDATE formulas SET stock_descontado = TRUE WHERE id = ?";
                try (PreparedStatement pst = cn.prepareStatement(sqlFlag)) {
                    pst.setInt(1, id);
                    pst.executeUpdate();
                }
                descontarStock(cn, id);
            }

            cn.commit();
            return true;
        } catch (Exception e) {
            ultimoError = e.getMessage() != null ? e.getMessage() : e.toString();
            System.err.println("error cambiando estado: " + ultimoError);
            e.printStackTrace();
            if (cn != null) try { cn.rollback(); } catch (Exception ex) {}
            return false;
        } finally {
            if (cn != null) try { cn.setAutoCommit(true); cn.close(); } catch (Exception ex) {}
        }
    }

    private void descontarStock(Connection cn, int idFormula) throws Exception {
        String sql =
            "UPDATE insumos i " +
            "INNER JOIN formula_detalle d ON d.id_insumo = i.id " +
            "SET i.stock_gramos = GREATEST(i.stock_gramos - d.cantidad, 0) " +
            "WHERE d.id_formula = ?";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, idFormula);
            pst.executeUpdate();
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM formulas WHERE id = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("error eliminando formula: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Map<String, Integer> contarPorEstado() {
        Map<String, Integer> mapa = new HashMap<>();
        mapa.put("en_proceso", 0);
        mapa.put("en_preparacion", 0);
        mapa.put("listo", 0);
        mapa.put("entregado", 0);

        String sql = "SELECT estado, COUNT(*) AS total FROM formulas GROUP BY estado";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement pst = cn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) mapa.put(rs.getString("estado"), rs.getInt("total"));
        } catch (Exception e) {
            System.err.println("error contando formulas: " + e.getMessage());
            e.printStackTrace();
        }
        return mapa;
    }
}
