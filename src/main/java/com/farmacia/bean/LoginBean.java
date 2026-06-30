// este managed bean reemplaza a LoginServlet.
// valida usuario y clave contra la bd y guarda el usuario en sesionBean si es correcto.
package com.farmacia.bean;

import com.farmacia.dao.IUsuarioDAO;
import com.farmacia.dao.UsuarioDAOImpl;
import com.farmacia.dto.UsuarioDTO;
import com.farmacia.util.Validador;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

@Named("loginBean")
@RequestScoped
public class LoginBean {

    private String username;
    private String password;
    private String error;

    private final IUsuarioDAO dao = new UsuarioDAOImpl();

    @Inject
    private SesionBean sesionBean;

    // se llama desde el commandButton de login.xhtml
    public String login() {
        UsuarioDTO u = dao.autenticar(username, password);
        if (u != null) {
            sesionBean.setUsuarioLogueado(u);
            // ademas del bean CDI, guardo una marca en la HttpSession real para que
            // el SesionFilter (un Filter comun) pueda verificarla sin depender de CDI
            FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("usuarioLogueado", u);
            return "dashboard?faces-redirect=true";
        }
        error = Validador.msg("val.login.invalido");
        return null; // se queda en login.xhtml y muestra el error
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getError() { return error; }
}
