//Este servlet carga el resumen del dashboard: contadores por estado y ultimas formulas.

package com.farmacia.controller;

import com.farmacia.dao.FormulaDAOImpl;
import com.farmacia.dao.IFormulaDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

// el panel principal, muestra los contadores y las ultimas formulas
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final IFormulaDAO dao = new FormulaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        req.setAttribute("contadores", dao.contarPorEstado());
        req.setAttribute("ultimasFormulas", dao.ultimas(5));
        req.getRequestDispatcher("/jsp/dashboard.jsp").forward(req, resp);
    }

    // helper: si no hay sesion redirijo al login
    private boolean sinSesion(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("usuarioLogueado") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return true;
        }
        return false;
    }
}
