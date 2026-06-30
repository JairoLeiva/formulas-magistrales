// este dto lleva los datos de una formula hacia las pantallas.
// incluye codigo, paciente, estado, progreso y detalle.
package com.farmacia.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// dto de la formula con los datos del paciente y la lista de detalle ya cargada
// implementa serializable porque viaja dentro de beans @ViewScoped de JSF
public class FormulaDTO implements Serializable {

    private int id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String indicaciones;
    private int idPaciente;
    private String nombrePaciente;
    private int idUsuarioCreador;
    private String nombreUsuarioCreador;
    private String estado;
    private int progreso;
    private String fechaCreacion;
    private String fechaActualizacion;
    // fecha estimada de entrega al paciente (opcional, formato yyyy-MM-dd). se usa para
    // saber a quien entregar primero junto con el orden de llegada (fecha_creacion).
    private String fechaEntrega;
    private List<FormulaDetalleDTO> detalle = new ArrayList<>();

    public FormulaDTO() {
    }

    // devuelve la etiqueta bonita del estado para mostrar en pantalla
    public String getEstadoLabel() {
        if (estado == null) return "";
        switch (estado) {
            case "en_proceso": return "En proceso";
            case "en_preparacion": return "En preparacion";
            case "listo": return "Listo";
            case "entregado": return "Entregado";
            default: return estado;
        }
    }

    // aqui comparo la fecha de entrega con hoy porque quiero marcar como "Atrasada" si ya se paso.
    public boolean isEntregaAtrasada() {
        if (fechaEntrega == null || fechaEntrega.isEmpty()) return false;
        if ("entregado".equals(estado)) return false;
        try {
            return java.sql.Date.valueOf(fechaEntrega).before(new java.sql.Date(System.currentTimeMillis()));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String indicaciones) { this.indicaciones = indicaciones; }

    public int getIdPaciente() { return idPaciente; }
    public void setIdPaciente(int idPaciente) { this.idPaciente = idPaciente; }

    public String getNombrePaciente() { return nombrePaciente; }
    public void setNombrePaciente(String nombrePaciente) { this.nombrePaciente = nombrePaciente; }

    public int getIdUsuarioCreador() { return idUsuarioCreador; }
    public void setIdUsuarioCreador(int idUsuarioCreador) { this.idUsuarioCreador = idUsuarioCreador; }

    public String getNombreUsuarioCreador() { return nombreUsuarioCreador; }
    public void setNombreUsuarioCreador(String nombreUsuarioCreador) { this.nombreUsuarioCreador = nombreUsuarioCreador; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getProgreso() { return progreso; }
    public void setProgreso(int progreso) { this.progreso = progreso; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(String fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public String getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(String fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public List<FormulaDetalleDTO> getDetalle() { return detalle; }
    public void setDetalle(List<FormulaDetalleDTO> detalle) { this.detalle = detalle; }
}
