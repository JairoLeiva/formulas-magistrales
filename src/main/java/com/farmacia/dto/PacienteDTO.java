// este dto lleva los datos del paciente hacia las pantallas.
// tambien ayuda a mostrar el nombre completo.
package com.farmacia.dto;

import java.io.Serializable;

// dto del paciente con el nombre completo ya armado para no concatenar en el jsp
public class PacienteDTO implements Serializable {

    private int id;
    private String dni;
    private String nombres;
    private String apellidos;
    private int edad;
    private String telefono;
    private String tipoPiel;
    private String alergias;

    public PacienteDTO() {
    }

    // metodo derivado, jstl lo lee como propiedad nombreCompleto
    public String getNombreCompleto() {
        return (nombres != null ? nombres : "") + " " + (apellidos != null ? apellidos : "");
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getTipoPiel() { return tipoPiel; }
    public void setTipoPiel(String tipoPiel) { this.tipoPiel = tipoPiel; }

    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }
}
