// este dto representa una fila del registro de actividad (bitacora).
// guarda quien hizo una accion, que accion fue y una descripcion legible, con su fecha.
package com.farmacia.dto;

import java.io.Serializable;

public class BitacoraDTO implements Serializable {

    private int id;
    private String fecha;
    private String usuario;
    private String accion;
    private String descripcion;

    public BitacoraDTO() {
    }

    // etiqueta legible para la accion guardada (coincide con las claves usadas
    // al registrar desde FormulaBean: crear_formula, cambiar_estado, eliminar_formula)
    public String getAccionLabel() {
        if (accion == null) return "";
        switch (accion) {
            case "crear_formula": return "Fórmula creada";
            case "cambiar_estado": return "Cambio de estado";
            case "eliminar_formula": return "Fórmula eliminada";
            default: return accion;
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
