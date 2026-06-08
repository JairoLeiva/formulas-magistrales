// este servlet maneja el crud completo de insumos: listar, ver, crear, editar y eliminar.
// tambien valida los datos en el servidor antes de tocar la base de datos.
package com.farmacia.controller;

import com.farmacia.dao.IInsumoDAO;
import com.farmacia.dao.InsumoDAOImpl;
import com.farmacia.dto.InsumoDTO;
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

// servlet de insumos: stock disponible + crud
@WebServlet("/insumos")
public class InsumoServlet extends HttpServlet {

    private final IInsumoDAO dao = new InsumoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        String accion = req.getParameter("accion");
        if ("editar".equals(accion)) {
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            InsumoDTO i = id == null ? null : dao.buscarPorId(id);
            if (i == null) {
                resp.sendRedirect(req.getContextPath() + "/insumos");
                return;
            }
            req.setAttribute("insumoEditar", i);
            req.setAttribute("insumos", dao.listar());
            req.getRequestDispatcher("/jsp/insumos.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("insumos", dao.listar());
        req.getRequestDispatcher("/jsp/insumos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        String accion = req.getParameter("accion");
        if (accion == null) accion = "guardar";

        if (accion.equals("eliminar")) {
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            if (id != null) dao.eliminar(id);
            resp.sendRedirect(req.getContextPath() + "/insumos");
            return;
        }

        // accion guardar o actualizar: mismo formulario para ambos casos
        Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
        String nombre = req.getParameter("nombre");
        String descripcion = req.getParameter("descripcion");
        String stock = req.getParameter("stockGramos");
        String unidad = req.getParameter("unidad");

        List<String> errores = new ArrayList<>();
        if (!Validador.esTextoValido(nombre, 2)) {
            errores.add(Validador.msg("val.texto.corto", "Nombre del insumo", 2));
        }
        if (!Validador.esNumeroValido(stock, true)) {
            errores.add(Validador.msg("val.stock.invalido", "el insumo"));
        }
        if (!Validador.esTextoValido(unidad)) {
            errores.add(Validador.msg("val.campo.requerido", "Unidad"));
        }

        if (!errores.isEmpty()) {
            req.setAttribute("errores", errores);
            req.setAttribute("insumos", dao.listar());
            if (id != null) {
                // reconstruyo el dto con lo que el usuario escribio para no perder los datos del form
                InsumoDTO tmp = new InsumoDTO();
                tmp.setId(id);
                tmp.setNombre(nombre);
                tmp.setDescripcion(descripcion);
                tmp.setUnidad(unidad);
                req.setAttribute("insumoEditar", tmp);
            }
            req.getRequestDispatcher("/jsp/insumos.jsp").forward(req, resp);
            return;
        }

        InsumoDTO i = new InsumoDTO();
        i.setNombre(nombre.trim());
        i.setDescripcion(descripcion);
        i.setStockGramos(Validador.parseDoubleSeguro(stock));
        i.setUnidad(unidad.trim());

        boolean ok;
        if (id != null) {
            i.setId(id);
            ok = dao.actualizar(i);
        } else {
            ok = dao.guardar(i);
        }

        if (!ok) {
            req.setAttribute("errores", List.of(Validador.msg(id != null ? "msg.error.actualizar" : "msg.error.guardar")));
            req.setAttribute("insumos", dao.listar());
            req.getRequestDispatcher("/jsp/insumos.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/insumos");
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
