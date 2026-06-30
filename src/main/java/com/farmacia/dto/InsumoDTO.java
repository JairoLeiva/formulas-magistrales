// este dto lleva los datos de un insumo hacia la pantalla.
// incluye nombre, descripcion, stock y unidad.
package com.farmacia.dto;

import java.io.Serializable;

// dto del insumo, en este caso es identico al model pero lo mantengo separado por la capa
public class InsumoDTO implements Serializable {

    private int id;
    private String nombre;
    private String descripcion;
    private double stockGramos;
    private String unidad;

    public InsumoDTO() {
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
