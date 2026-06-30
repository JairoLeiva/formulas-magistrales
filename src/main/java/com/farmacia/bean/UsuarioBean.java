// este managed bean reemplaza a UsuarioServlet: crud de usuarios, solo para administradores.
// el acceso ya esta bloqueado a nivel de SesionFilter para no-admins, pero igual el enlace
// del menu solo aparece si sesionBean.admin es true.
package com.farmacia.bean;

import com.farmacia.dao.IUsuarioDAO;
import com.farmacia.dao.UsuarioDAOImpl;
import com.farmacia.dto.UsuarioDTO;
import com.farmacia.util.Validador;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@Named("usuarioBean")
@RequestScoped
public class UsuarioBean {

    private final IUsuarioDAO dao = new UsuarioDAOImpl();

    private List<UsuarioDTO> usuarios;
    private List<String> errores = new ArrayList<>();

    private Integer id;
    private String username;
    private String nombreCompleto;
    private String rol = "farmaceutico";
    // la password solo es obligatoria al crear; al editar, vacia = no cambiar
    private String password;

    public void cargar() {
        usuarios = dao.listar();
        if (id != null) {
            UsuarioDTO u = dao.buscarPorId(id);
            if (u != null) {
                username = u.getUsername();
                nombreCompleto = u.getNombreCompleto();
                rol = u.getRol();
            }
        }
    }

    public boolean isEditando() {
        return id != null;
    }

    public String guardar() {
        errores = new ArrayList<>();

        if (!Validador.esTextoValido(username, 3)) {
            errores.add(Validador.msg("val.texto.corto", "Usuario", 3));
        } else if (dao.existeUsername(username, id)) {
            errores.add(Validador.msg("val.usuario.duplicado"));
        }
        if (!Validador.esTextoValido(nombreCompleto, 3)) {
            errores.add(Validador.msg("val.texto.corto", "Nombre completo", 3));
        }
        boolean creando = id == null;
        if (creando && (password == null || password.length() < 4)) {
            errores.add(Validador.msg("val.password.corta"));
        } else if (!creando && password != null && !password.isEmpty() && password.length() < 4) {
            errores.add(Validador.msg("val.password.corta"));
        }

        if (!errores.isEmpty()) {
            usuarios = dao.listar();
            return null;
        }

        UsuarioDTO u = new UsuarioDTO();
        u.setUsername(username.trim());
        u.setNombreCompleto(nombreCompleto.trim());
        u.setRol(rol);

        boolean ok;
        if (creando) {
            ok = dao.guardar(u, password);
        } else {
            u.setId(id);
            ok = dao.actualizar(u, password);
        }

        if (!ok) {
            errores.add(Validador.msg(creando ? "msg.error.guardar" : "msg.error.actualizar"));
            usuarios = dao.listar();
            return null;
        }
        return "usuarios?faces-redirect=true";
    }

    public String eliminar(int idBorrar) {
        dao.eliminar(idBorrar);
        return "usuarios?faces-redirect=true";
    }

    public List<UsuarioDTO> getUsuarios() { return usuarios; }
    public List<String> getErrores() { return errores; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
