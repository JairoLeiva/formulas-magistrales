
package com.farmacia.model;

// pojo de la tabla insumos, son los componentes activos del preparado
public class Insumo {

    private int id;
    private String nombre;
    private String descripcion;
    private double stockGramos;
    private String unidad;

    public Insumo() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getStockGramos() { return stockGramos; }
    public void setStockGramos(double stockGramos) { this.stockGramos = stockGramos; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
}
