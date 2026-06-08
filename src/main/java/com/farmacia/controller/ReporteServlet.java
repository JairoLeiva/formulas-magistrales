// este servlet arma los reportes del sistema: formulas por estado, stock de insumos
// y pacientes con su historial de formulas. tambien puede exportar todo como un
// archivo .html estatico que el usuario se descarga (independiente del servidor).
package com.farmacia.controller;

import com.farmacia.dao.FormulaDAOImpl;
import com.farmacia.dao.IFormulaDAO;
import com.farmacia.dao.IInsumoDAO;
import com.farmacia.dao.IPacienteDAO;
import com.farmacia.dao.InsumoDAOImpl;
import com.farmacia.dao.PacienteDAOImpl;
import com.farmacia.dto.FormulaDTO;
import com.farmacia.dto.InsumoDTO;
import com.farmacia.dto.PacienteDTO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@WebServlet("/reportes")
public class ReporteServlet extends HttpServlet {

    private final IFormulaDAO formulaDao = new FormulaDAOImpl();
    private final IInsumoDAO insumoDao = new InsumoDAOImpl();
    private final IPacienteDAO pacienteDao = new PacienteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        List<FormulaDTO> formulas = formulaDao.listar();
        Map<String, Integer> contadores = formulaDao.contarPorEstado();
        List<InsumoDTO> insumos = insumoDao.listar();
        List<PacienteDTO> pacientes = pacienteDao.listar();
        Map<Integer, Integer> formulasPorPaciente = pacienteDao.contarFormulasPorPaciente();

        if ("exportar".equals(req.getParameter("accion"))) {
            exportarHtml(resp, formulas, contadores, insumos, pacientes, formulasPorPaciente);
            return;
        }

        req.setAttribute("formulas", formulas);
        req.setAttribute("contadores", contadores);
        req.setAttribute("insumos", insumos);
        req.setAttribute("pacientes", pacientes);
        req.setAttribute("formulasPorPaciente", formulasPorPaciente);
        req.getRequestDispatcher("/jsp/reportes.jsp").forward(req, resp);
    }

    // genera un archivo .html independiente (sin depender del servidor) con los 3 reportes
    // y lo manda como descarga usando Content-Disposition: attachment.
    private void exportarHtml(HttpServletResponse resp, List<FormulaDTO> formulas, Map<String, Integer> contadores,
                               List<InsumoDTO> insumos, List<PacienteDTO> pacientes, Map<Integer, Integer> formulasPorPaciente)
            throws IOException {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String nombreArchivo = "reporte_formulas_magistrales_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".html";

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\"/>");
        html.append("<title>Reporte - Farmacia Dermatologica</title>");
        html.append("<link rel=\"preconnect\" href=\"https://fonts.googleapis.com\">");
        html.append("<link href=\"https://fonts.googleapis.com/css2?family=Fraunces:wght@600&family=Inter:wght@400;600&display=swap\" rel=\"stylesheet\">");
        html.append("<style>");
        html.append("body{font-family:'Inter',Arial,sans-serif;background:#f7f3ea;color:#22261f;padding:0;}");
        html.append(".masthead{background:#21362a;color:#f3ede0;padding:32px 40px;}");
        html.append(".masthead h1{font-family:'Fraunces',Georgia,serif;margin:0 0 4px;font-size:26px;}");
        html.append(".masthead .meta{color:#b9c4b4;font-size:13px;}");
        html.append(".body-wrap{padding:32px 40px 48px;}");
        html.append("h2{font-family:'Fraunces',Georgia,serif;border-bottom:1px solid #e6ddc8;padding-bottom:8px;margin-top:34px;color:#22261f;font-size:19px;}");
        html.append("table{width:100%;border-collapse:collapse;margin-top:12px;background:#ffffff;}");
        html.append("th,td{padding:10px 12px;border-bottom:1px solid #e6ddc8;text-align:left;}");
        html.append("th{color:#6f6a5a;text-transform:uppercase;font-size:11px;letter-spacing:.06em;}");
        html.append(".bajo{color:#a8432a;font-weight:600;} .ok{color:#6f8a68;font-weight:600;}");
        html.append("</style></head><body>");
        html.append("<div class=\"masthead\"><h1>Reporte de Fórmulas Magistrales</h1>");
        html.append("<p class=\"meta\">Generado el ").append(escapar(fecha)).append("</p></div>");
        html.append("<div class=\"body-wrap\">");

        html.append("<h2>Formulas por estado</h2><table><thead><tr><th>Estado</th><th>Total</th></tr></thead><tbody>");
        for (Map.Entry<String, Integer> e : contadores.entrySet()) {
            html.append("<tr><td>").append(escapar(e.getKey())).append("</td><td>").append(e.getValue()).append("</td></tr>");
        }
        html.append("</tbody></table>");

        html.append("<h2>Listado de formulas</h2><table><thead><tr><th>Codigo</th><th>Nombre</th><th>Paciente</th><th>Estado</th><th>Progreso</th></tr></thead><tbody>");
        for (FormulaDTO f : formulas) {
            html.append("<tr><td>").append(escapar(f.getCodigo())).append("</td><td>").append(escapar(f.getNombre()))
                .append("</td><td>").append(escapar(f.getNombrePaciente())).append("</td><td>").append(escapar(f.getEstadoLabel()))
                .append("</td><td>").append(f.getProgreso()).append("%</td></tr>");
        }
        html.append("</tbody></table>");

        html.append("<h2>Stock de insumos</h2><table><thead><tr><th>Insumo</th><th>Stock</th><th>Unidad</th><th>Estado</th></tr></thead><tbody>");
        for (InsumoDTO i : insumos) {
            boolean bajo = i.getStockGramos() < 50;
            html.append("<tr><td>").append(escapar(i.getNombre())).append("</td><td>").append(i.getStockGramos())
                .append("</td><td>").append(escapar(i.getUnidad())).append("</td><td class=\"")
                .append(bajo ? "bajo" : "ok").append("\">").append(bajo ? "Stock bajo" : "Disponible").append("</td></tr>");
        }
        html.append("</tbody></table>");

        html.append("<h2>Pacientes y formulas asignadas</h2><table><thead><tr><th>DNI</th><th>Nombre</th><th>Formulas</th></tr></thead><tbody>");
        for (PacienteDTO p : pacientes) {
            int total = formulasPorPaciente.getOrDefault(p.getId(), 0);
            html.append("<tr><td>").append(escapar(p.getDni())).append("</td><td>").append(escapar(p.getNombreCompleto()))
                .append("</td><td>").append(total).append("</td></tr>");
        }
        html.append("</tbody></table>");

        html.append("</div></body></html>");

        resp.setContentType("text/html;charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");
        try (PrintWriter out = resp.getWriter()) {
            out.write(html.toString());
        }
    }

    // escapa caracteres basicos de html para que un nombre con < o & no rompa el archivo generado
    private String escapar(String valor) {
        if (valor == null) return "";
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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
