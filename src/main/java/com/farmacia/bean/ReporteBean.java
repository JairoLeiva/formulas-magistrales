// este managed bean reemplaza a ReporteServlet: arma los 3 reportes (formulas por estado,
// stock de insumos, pacientes con su historial) y permite exportarlos como un .html
// estatico descargable, independiente del servidor.
package com.farmacia.bean;

import com.farmacia.dao.FormulaDAOImpl;
import com.farmacia.dao.IFormulaDAO;
import com.farmacia.dao.IInsumoDAO;
import com.farmacia.dao.IPacienteDAO;
import com.farmacia.dao.InsumoDAOImpl;
import com.farmacia.dao.PacienteDAOImpl;
import com.farmacia.dto.FormulaDTO;
import com.farmacia.dto.InsumoDTO;
import com.farmacia.dto.PacienteDTO;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Named("reporteBean")
@RequestScoped
public class ReporteBean {

    private final IFormulaDAO formulaDao = new FormulaDAOImpl();
    private final IInsumoDAO insumoDao = new InsumoDAOImpl();
    private final IPacienteDAO pacienteDao = new PacienteDAOImpl();

    private List<FormulaDTO> formulas;
    private Map<String, Integer> contadores;
    private List<InsumoDTO> insumos;
    private List<PacienteDTO> pacientes;
    private Map<Integer, Integer> formulasPorPaciente;

    @PostConstruct
    public void init() {
        formulas = formulaDao.listar();
        contadores = formulaDao.contarPorEstado();
        insumos = insumoDao.listar();
        pacientes = pacienteDao.listar();
        formulasPorPaciente = pacienteDao.contarFormulasPorPaciente();
    }

    // devuelve cuantas formulas tiene asignadas un paciente (0 si no tiene ninguna)
    public int totalFormulas(int idPaciente) {
        Integer total = formulasPorPaciente.get(idPaciente);
        return total == null ? 0 : total;
    }

    // genera el mismo reporte pero como archivo .html independiente para descargar.
    // se escribe directo sobre el HttpServletResponse crudo y se corta el ciclo normal
    // de renderizado de JSF con responseComplete(), asi no intenta ademas dibujar la vista.
    public void exportar() {
        FacesContext fc = FacesContext.getCurrentInstance();
        HttpServletResponse resp = (HttpServletResponse) fc.getExternalContext().getResponse();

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
            html.append("<tr><td>").append(escapar(p.getDni())).append("</td><td>").append(escapar(p.getNombreCompleto()))
                .append("</td><td>").append(totalFormulas(p.getId())).append("</td></tr>");
        }
        html.append("</tbody></table>");

        html.append("</div></body></html>");

        try {
            resp.setContentType("text/html;charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");
            PrintWriter out = resp.getWriter();
            out.write(html.toString());
            out.flush();
        } catch (Exception e) {
            System.err.println("error exportando reporte: " + e.getMessage());
            e.printStackTrace();
        }
        // corta el ciclo de vida normal de jsf: ya escribimos la respuesta a mano,
        // asi que no debe intentar renderizar ninguna vista xhtml despues de esto.
        fc.responseComplete();
    }

    // escapa caracteres basicos de html para que un nombre con &lt; o &amp; no rompa el archivo generado
    private String escapar(String valor) {
        if (valor == null) return "";
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public List<FormulaDTO> getFormulas() { return formulas; }
    public Map<String, Integer> getContadores() { return contadores; }
    public List<InsumoDTO> getInsumos() { return insumos; }
    public List<PacienteDTO> getPacientes() { return pacientes; }
}
