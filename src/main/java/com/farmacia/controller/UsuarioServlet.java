// este servlet administra los usuarios del sistema: listar, crear, editar y eliminar.
// solo un usuario con rol admin puede entrar aqui.
package com.farmacia.controller;

import com.farmacia.dao.IUsuarioDAO;
import com.farmacia.dao.UsuarioDAOImpl;
import com.farmacia.dto.UsuarioDTO;
import com.farmacia.util.Validador;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// servlet de administracion de usuarios (crud completo)
@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {

    private final IUsuarioDAO dao = new UsuarioDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinAcceso(req, resp)) return;

        String accion = req.getParameter("accion");
        if ("editar".equals(accion)) {
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            UsuarioDTO u = id == null ? null : dao.buscarPorId(id);
            if (u == null) {
                resp.sendRedirect(req.getContextPath() + "/usuarios");
                return;
            }
            req.setAttribute("formUsuario", u);
            req.setAttribute("usuarios", dao.listar());
            req.getRequestDispatcher("/jsp/usuarios.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("usuarios", dao.listar());
        req.getRequestDispatcher("/jsp/usuarios.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinAcceso(req, resp)) return;

        String accion = req.getParameter("accion");
        if (accion == null) accion = "guardar";

        if (accion.equals("eliminar")) {
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            UsuarioDTO logueado = (UsuarioDTO) req.getSession().getAttribute("usuarioLogueado");
            if (id != null && logueado != null && id != logueado.getId()) {
                // no dejo que un usuario se elimine a si mismo y se quede sin sesion valida
                dao.eliminar(id);
            }
            resp.sendRedirect(req.getContextPath() + "/usuarios");
            return;
        }

        Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
        String username = req.getParameter("username");
        String nombreCompleto = req.getParameter("nombreCompleto");
        String rol = req.getParameter("rol");
        String password = req.getParameter("password");

        List<String> errores = new ArrayList<>();
        if (!Validador.esTextoValido(username, 3)) {
            errores.add(Validador.msg("val.texto.corto", "Usuario", 3));
        } else if (dao.existeUsername(username, id)) {
            errores.add(Validador.msg("val.usuario.duplicado"));
        }
        if (!Validador.esTextoValido(nombreCompleto, 2)) {
            errores.add(Validador.msg("val.texto.corto", "Nombre completo", 2));
        }
        if (id == null && !Validador.esTextoValido(password, 4)) {
            // en creacion la contrasenia es obligatoria; en edicion es opcional
            errores.add(Validador.msg("val.password.corta"));
        } else if (password != null && !password.isEmpty() && password.trim().length() < 4) {
            errores.add(Validador.msg("val.password.corta"));
        }

        if (!errores.isEmpty()) {
            UsuarioDTO tmp = new UsuarioDTO();
            tmp.setId(id == null ? 0 : id);
            tmp.setUsername(username);
            tmp.setNombreCompleto(nombreCompleto);
            tmp.setRol(rol);

            req.setAttribute("errores", errores);
            req.setAttribute("formUsuario", tmp);
            req.setAttribute("usuarios", dao.listar());
            req.getRequestDispatcher("/jsp/usuarios.jsp").forward(req, resp);
            return;
        }

        UsuarioDTO u = new UsuarioDTO();
        u.setUsername(username.trim());
        u.setNombreCompleto(nombreCompleto.trim());
        u.setRol(rol == null || rol.isEmpty() ? "farmaceutico" : rol);

        boolean ok;
        if (id != null) {
            u.setId(id);
            ok = dao.actualizar(u, password);
        } else {
            ok = dao.guardar(u, password);
        }

        if (!ok) {
            req.setAttribute("errores", List.of(Validador.msg(id != null ? "msg.error.actualizar" : "msg.error.guardar")));
            req.setAttribute("usuarios", dao.listar());
            req.getRequestDispatcher("/jsp/usuarios.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/usuarios");
    }

    // ademas de exigir sesion, exijo que el rol sea admin para entrar a este modulo
    private boolean sinAcceso(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        UsuarioDTO logueado = s == null ? null : (UsuarioDTO) s.getAttribute("usuarioLogueado");
        if (logueado == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return true;
        }
        if (!"admin".equalsIgnoreCase(logueado.getRol())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return true;
        }
        return false;
    }
}
