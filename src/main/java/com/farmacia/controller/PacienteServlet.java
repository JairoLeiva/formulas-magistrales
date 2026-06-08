// este servlet maneja pacientes.
// desde aqui puedo listar, registrar, editar y eliminar pacientes, con validacion en el servidor.
package com.farmacia.controller;

import com.farmacia.dao.IPacienteDAO;
import com.farmacia.dao.PacienteDAOImpl;
import com.farmacia.dto.PacienteDTO;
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

// servlet de pacientes: lista, crea, edita y elimina
@WebServlet("/pacientes")
public class PacienteServlet extends HttpServlet {

    private final IPacienteDAO dao = new PacienteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        String accion = req.getParameter("accion");
        if ("editar".equals(accion)) {
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            PacienteDTO p = id == null ? null : dao.buscarPorId(id);
            if (p == null) {
                resp.sendRedirect(req.getContextPath() + "/pacientes");
                return;
            }
            req.setAttribute("formPaciente", p);
            req.setAttribute("pacientes", dao.listar());
            req.getRequestDispatcher("/jsp/pacientes.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("pacientes", dao.listar());
        req.getRequestDispatcher("/jsp/pacientes.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        String accion = req.getParameter("accion");
        if ("eliminar".equals(accion)) {
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            if (id != null) dao.eliminar(id);
            resp.sendRedirect(req.getContextPath() + "/pacientes");
            return;
        }

        Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
        String dni = req.getParameter("dni");
        String nombres = req.getParameter("nombres");
        String apellidos = req.getParameter("apellidos");
        Integer edad = Validador.parseEnteroSeguro(req.getParameter("edad"));
        String telefono = req.getParameter("telefono");
        String tipoPiel = req.getParameter("tipoPiel");
        String alergias = req.getParameter("alergias");

        List<String> errores = new ArrayList<>();
        if (!Validador.esDniValido(dni)) {
            errores.add(Validador.msg("val.dni.invalido"));
        } else if (dao.existeDni(dni, id)) {
            errores.add(Validador.msg("val.dni.duplicado"));
        }
        if (!Validador.esTextoValido(nombres, 2)) {
            errores.add(Validador.msg("val.texto.corto", "Nombres", 2));
        }
        if (!Validador.esTextoValido(apellidos, 2)) {
            errores.add(Validador.msg("val.texto.corto", "Apellidos", 2));
        }
        if (!Validador.esEdadValida(edad)) {
            errores.add(Validador.msg("val.edad.invalida"));
        }

        if (!errores.isEmpty()) {
            PacienteDTO tmp = new PacienteDTO();
            tmp.setId(id == null ? 0 : id);
            tmp.setDni(dni);
            tmp.setNombres(nombres);
            tmp.setApellidos(apellidos);
            tmp.setEdad(edad == null ? 0 : edad);
            tmp.setTelefono(telefono);
            tmp.setTipoPiel(tipoPiel);
            tmp.setAlergias(alergias);

            req.setAttribute("errores", errores);
            req.setAttribute("formPaciente", tmp);
            req.setAttribute("pacientes", dao.listar());
            req.getRequestDispatcher("/jsp/pacientes.jsp").forward(req, resp);
            return;
        }

        PacienteDTO p = new PacienteDTO();
        p.setDni(dni.trim());
        p.setNombres(nombres.trim());
        p.setApellidos(apellidos.trim());
        p.setEdad(edad);
        p.setTelefono(telefono);
        p.setTipoPiel(tipoPiel);
        p.setAlergias(alergias);

        boolean ok;
        if (id != null) {
            p.setId(id);
            ok = dao.actualizar(p);
        } else {
            ok = dao.guardar(p);
        }

        if (!ok) {
            req.setAttribute("errores", List.of(Validador.msg(id != null ? "msg.error.actualizar" : "msg.error.guardar")));
            req.setAttribute("pacientes", dao.listar());
            req.getRequestDispatcher("/jsp/pacientes.jsp").forward(req, resp);
            return;
        }

        // redirect para evitar reenvio del form si refrescan
        resp.sendRedirect(req.getContextPath() + "/pacientes");
    }

    private boolean sinSesion(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("usuarioLogueado") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return true;
        }
        return false;
    }
}
