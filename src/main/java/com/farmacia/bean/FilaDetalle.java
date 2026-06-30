// clase de apoyo: representa una fila del formulario dinamico de insumos al crear una
// formula. idInsumo y cantidad se manejan como texto y se validan/parsean en el bean.
package com.farmacia.bean;

import java.io.Serializable;

public class FilaDetalle implements Serializable {

    private String idInsumo;
    private String cantidad;

    public String getIdInsumo() { return idInsumo; }
    public void setIdInsumo(String idInsumo) { this.idInsumo = idInsumo; }

    public String getCantidad() { return cantidad; }
    public void setCantidad(String cantidad) { this.cantidad = cantidad; }
}
