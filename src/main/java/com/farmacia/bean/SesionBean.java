// este managed bean (CDI) reemplaza la HttpSession manual que usaban los servlets.
// vive mientras dura la sesion del navegador (@SessionScoped) y guarda quien esta logueado.
package com.farmacia.bean;

import com.farmacia.dto.UsuarioDTO;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import java.io.Serializable;

@Named("sesionBean")
@SessionScoped
public class SesionBean implements Serializable {

    private UsuarioDTO usuarioLogueado;

    public boolean isLogueado() {
        return usuarioLogueado != null;
    }

    public boolean isAdmin() {
        return usuarioLogueado != null && "admin".equalsIgnoreCase(usuarioLogueado.getRol());
    }

    public UsuarioDTO getUsuarioLogueado() {
        return usuarioLogueado;
    }

    // primera letra del nombre, para el avatar circular de la barra superior
    public String getInicialUsuario() {
        if (usuarioLogueado == null || usuarioLogueado.getNombreCompleto() == null
                || usuarioLogueado.getNombreCompleto().isEmpty()) {
            return "?";
        }
        return usuarioLogueado.getNombreCompleto().substring(0, 1).toUpperCase();
    }

    public void setUsuarioLogueado(UsuarioDTO usuarioLogueado) {
        this.usuarioLogueado = usuarioLogueado;
    }

    // decide a donde mandar al usuario cuando entra a index.xhtml
    public String paginaInicial() {
        return isLogueado() ? "dashboard?faces-redirect=true" : "login?faces-redirect=true";
    }

    // usado desde el f:viewAction de login.xhtml: si ya hay sesion activa, salta directo
    // al dashboard; si no, devuelve null y se queda mostrando el formulario de login.
    // (no se puede usar un operador ternario directo en el atributo "action" de f:viewAction
    // porque JSF exige ahi una expresion de metodo, no una expresion de valor con "?:")
    public String verificarSiYaLogueado() {
        return isLogueado() ? "dashboard?faces-redirect=true" : null;
    }

    // invalida la sesion y regresa al login
    public String cerrarSesion() {
        usuarioLogueado = null;
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login?faces-redirect=true";
    }
}
