// este filtro reemplaza el metodo sinSesion() que antes repetiamos en cada servlet.
// se ejecuta antes de CUALQUIER pagina .xhtml y bloquea el acceso si no hay sesion.
// tambien protege /usuarios.xhtml para que solo entre un admin.
package com.farmacia.filter;

import com.farmacia.dto.UsuarioDTO;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("*.xhtml")
public class SesionFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String uri = req.getRequestURI();

        // paginas publicas: login e index, y los recursos internos de JSF (css, js)
        boolean esPublica = uri.endsWith("/login.xhtml")
                || uri.endsWith("/index.xhtml")
                || uri.contains("javax.faces.resource");

        if (esPublica) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Object usuario = session == null ? null : session.getAttribute("usuarioLogueado");

        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login.xhtml");
            return;
        }

        // el modulo de usuarios es solo para admin
        if (uri.endsWith("/usuarios.xhtml") && usuario instanceof UsuarioDTO) {
            UsuarioDTO u = (UsuarioDTO) usuario;
            if (!"admin".equalsIgnoreCase(u.getRol())) {
                resp.sendRedirect(req.getContextPath() + "/dashboard.xhtml");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
