// este servlet valida el usuario y la clave del login.
// si los datos son correctos, crea la sesion del usuario.
package com.farmacia.controller;

import com.farmacia.dao.IUsuarioDAO;
import com.farmacia.dao.UsuarioDAOImpl;
import com.farmacia.dto.UsuarioDTO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

// servlet de login, doGet muestra el form y doPost valida y crea la sesion
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final IUsuarioDAO dao = new UsuarioDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // si ya hay sesion lo mando directo al dashboard
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("usuarioLogueado") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        UsuarioDTO u = dao.autenticar(username, password);
        if (u != null) {
            // creo la sesion y guardo el usuario
            HttpSession s = req.getSession(true);
            s.setAttribute("usuarioLogueado", u);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } else {
            // si fallo regreso al login con un mensaje
            req.setAttribute("error", "Usuario o contraseña incorrectos");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
