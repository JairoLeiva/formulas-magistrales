// este dto guarda los datos del usuario logueado.
// se usa en la sesion para saber quien esta usando el sistema.
package com.farmacia.dto;

import java.io.Serializable;

// dto del usuario, sin password porque eso no viaja al jsp por seguridad
// implementa serializable porque viaja dentro de un bean @SessionScoped
public class UsuarioDTO implements Serializable {

    private int id;
    private String username;
    private String nombreCompleto;
    private String rol;

    public UsuarioDTO() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
