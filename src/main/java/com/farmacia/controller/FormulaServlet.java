// este servlet controla el modulo principal de formulas.
// aqui recibo acciones como listar, crear, ver detalle, editar datos, cambiar estado y eliminar.
package com.farmacia.controller;

import com.farmacia.dao.FormulaDAOImpl;
import com.farmacia.dao.IFormulaDAO;
import com.farmacia.dao.IInsumoDAO;
import com.farmacia.dao.IPacienteDAO;
import com.farmacia.dao.InsumoDAOImpl;
import com.farmacia.dao.PacienteDAOImpl;
import com.farmacia.dto.FormulaDTO;
import com.farmacia.dto.FormulaDetalleDTO;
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

// servlet principal del modulo formulas, maneja listar, nuevo, guardar, ver, editar y cambiar estado
@WebServlet("/formulas")
public class FormulaServlet extends HttpServlet {

    private final IFormulaDAO formulaDao = new FormulaDAOImpl();
    private final IInsumoDAO insumoDao = new InsumoDAOImpl();
    private final IPacienteDAO pacienteDao = new PacienteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo":
                // muestro el form de nueva formula, le mando insumos y pacientes
                req.setAttribute("insumos", insumoDao.listar());
                req.setAttribute("pacientes", pacienteDao.listar());
                req.getRequestDispatcher("/jsp/formula_crear.jsp").forward(req, resp);
                break;
            case "ver": {
                // detalle de una formula
                Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
                if (id == null) {
                    resp.sendRedirect(req.getContextPath() + "/formulas");
                    return;
                }
                FormulaDTO f = formulaDao.buscarPorId(id);
                if (f == null) {
                    resp.sendRedirect(req.getContextPath() + "/formulas");
                    return;
                }
                req.setAttribute("formula", f);
                req.getRequestDispatcher("/jsp/formula_detalle.jsp").forward(req, resp);
                break;
            }
            case "editar": {
                // muestro el form de edicion de datos generales (no toca insumos ni estado)
                Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
                FormulaDTO f = id == null ? null : formulaDao.buscarPorId(id);
                if (f == null) {
                    resp.sendRedirect(req.getContextPath() + "/formulas");
                    return;
                }
                req.setAttribute("formula", f);
                req.setAttribute("pacientes", pacienteDao.listar());
                req.getRequestDispatcher("/jsp/formula_editar.jsp").forward(req, resp);
                break;
            }
            default:
                // listar todas
                req.setAttribute("formulas", formulaDao.listar());
                req.getRequestDispatcher("/jsp/formulas_listar.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (sinSesion(req, resp)) return;

        String accion = req.getParameter("accion");
        if (accion == null) accion = "guardar";

        if (accion.equals("estado")) {
            // cambio rapido de estado desde el detalle
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            Integer progreso = Validador.parseEnteroSeguro(req.getParameter("progreso"));
            String estado = req.getParameter("estado");
            if (id == null || progreso == null || estado == null || estado.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/formulas");
                return;
            }
            formulaDao.actualizarEstado(id, estado, progreso);
            resp.sendRedirect(req.getContextPath() + "/formulas?accion=ver&id=" + id);
            return;
        }

        if (accion.equals("eliminar")) {
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            if (id != null) formulaDao.eliminar(id);
            resp.sendRedirect(req.getContextPath() + "/formulas");
            return;
        }

        if (accion.equals("actualizar")) {
            // edicion de los datos generales de una formula existente
            Integer id = Validador.parseEnteroSeguro(req.getParameter("id"));
            Integer idPaciente = Validador.parseEnteroSeguro(req.getParameter("idPaciente"));
            String nombre = req.getParameter("nombre");
            String descripcion = req.getParameter("descripcion");
            String indicaciones = req.getParameter("indicaciones");

            List<String> errores = new ArrayList<>();
            if (id == null) errores.add(Validador.msg("val.campo.requerido", "Formula"));
            if (idPaciente == null) errores.add(Validador.msg("val.seleccion.requerida", "un paciente"));
            if (!Validador.esTextoValido(nombre, 3)) errores.add(Validador.msg("val.texto.corto", "Nombre del preparado", 3));

            if (!errores.isEmpty() || id == null) {
                FormulaDTO f = id == null ? null : formulaDao.buscarPorId(id);
                if (f == null) {
                    resp.sendRedirect(req.getContextPath() + "/formulas");
                    return;
                }
                req.setAttribute("errores", errores);
                req.setAttribute("formula", f);
                req.setAttribute("pacientes", pacienteDao.listar());
                req.getRequestDispatcher("/jsp/formula_editar.jsp").forward(req, resp);
                return;
            }

            FormulaDTO f = new FormulaDTO();
            f.setId(id);
            f.setNombre(nombre.trim());
            f.setDescripcion(descripcion);
            f.setIndicaciones(indicaciones);
            f.setIdPaciente(idPaciente);

            boolean ok = formulaDao.actualizarDatos(f);
            if (!ok) {
                req.setAttribute("errores", List.of(Validador.msg("msg.error.actualizar")));
                req.setAttribute("formula", formulaDao.buscarPorId(id));
                req.setAttribute("pacientes", pacienteDao.listar());
                req.getRequestDispatcher("/jsp/formula_editar.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/formulas?accion=ver&id=" + id);
            return;
        }

        // accion guardar: armo la formula con sus insumos y la guardo
        UsuarioDTO logueado = (UsuarioDTO) req.getSession().getAttribute("usuarioLogueado");

        Integer idPaciente = Validador.parseEnteroSeguro(req.getParameter("idPaciente"));
        if (idPaciente == null) {
            req.setAttribute("error", Validador.msg("val.seleccion.requerida", "un paciente"));
            req.setAttribute("insumos", insumoDao.listar());
            req.setAttribute("pacientes", pacienteDao.listar());
            req.getRequestDispatcher("/jsp/formula_crear.jsp").forward(req, resp);
            return;
        }

        FormulaDTO f = new FormulaDTO();
        f.setCodigo(req.getParameter("codigo"));
        f.setNombre(req.getParameter("nombre"));
        f.setDescripcion(req.getParameter("descripcion"));
        f.setIndicaciones(req.getParameter("indicaciones"));
        f.setIdPaciente(idPaciente);
        f.setIdUsuarioCreador(logueado.getId());

        // los insumos vienen como arrays paralelos, posicion i en uno corresponde a posicion i en el otro
        String[] idsInsumo = req.getParameterValues("idInsumo");
        String[] cantidades = req.getParameterValues("cantidad");

        List<FormulaDetalleDTO> detalle = new ArrayList<>();
        boolean filaInvalida = false;
        if (idsInsumo != null && cantidades != null) {
            for (int i = 0; i < idsInsumo.length; i++) {
                // si la fila vino vacia la salto
                if (idsInsumo[i] == null || idsInsumo[i].isEmpty()) continue;
                Integer idInsumo = Validador.parseEnteroSeguro(idsInsumo[i]);
                if (idInsumo == null || !Validador.esNumeroValido(cantidades[i], false)) {
                    filaInvalida = true;
                    continue;
                }
                FormulaDetalleDTO d = new FormulaDetalleDTO();
                d.setIdInsumo(idInsumo);
                d.setCantidad(Validador.parseDoubleSeguro(cantidades[i]));
                d.setUnidad("g");
                detalle.add(d);
            }
        }

        if (filaInvalida || detalle.isEmpty()) {
            req.setAttribute("error", Validador.msg("val.formula.sininsumos"));
            req.setAttribute("insumos", insumoDao.listar());
            req.setAttribute("pacientes", pacienteDao.listar());
            req.getRequestDispatcher("/jsp/formula_crear.jsp").forward(req, resp);
            return;
        }
        f.setDetalle(detalle);

        boolean ok = formulaDao.guardar(f);
        if (ok) {
            resp.sendRedirect(req.getContextPath() + "/formulas?accion=ver&id=" + f.getId());
        } else {
            // si fallo regreso al form con error
            req.setAttribute("error", Validador.msg("msg.error.guardar"));
            req.setAttribute("insumos", insumoDao.listar());
            req.setAttribute("pacientes", pacienteDao.listar());
            req.getRequestDispatcher("/jsp/formula_crear.jsp").forward(req, resp);
        }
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
