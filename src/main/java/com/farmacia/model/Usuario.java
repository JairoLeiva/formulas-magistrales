// este modelo representa a un usuario del sistema.
// es la clase espejo de la tabla usuarios.
package com.farmacia.model;

// clase espejo de la tabla usuarios, simple pojo con sus getters y setters
public class Usuario {

    private int id;
    private String username;
    private String password;
    private String nombreCompleto;
    private String rol;

    public Usuario() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
