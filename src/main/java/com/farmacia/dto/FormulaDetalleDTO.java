// este dto lleva los insumos usados en una formula.
// guarda el insumo, cantidad y unidad.
package com.farmacia.dto;

import java.io.Serializable;

// dto de una linea del detalle de la formula, ya trae el nombre del insumo del join
public class FormulaDetalleDTO implements Serializable {

    private int id;
    private int idFormula;
    private int idInsumo;
    private String nombreInsumo;
    private double cantidad;
    private String unidad;
    private String notas;

    public FormulaDetalleDTO() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdFormula() { return idFormula; }
    public void setIdFormula(int idFormula) { this.idFormula = idFormula; }

    public int getIdInsumo() { return idInsumo; }
    public void setIdInsumo(int idInsumo) { this.idInsumo = idInsumo; }

    public String getNombreInsumo() { return nombreInsumo; }
    public void setNombreInsumo(String nombreInsumo) { this.nombreInsumo = nombreInsumo; }

    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
