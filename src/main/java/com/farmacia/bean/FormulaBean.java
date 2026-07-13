// este managed bean reemplaza a FormulaServlet completo: listar, ver, crear, editar,
// cambiar estado y eliminar formulas. es @ViewScoped porque el formulario de creacion
// necesita recordar las filas de insumos agregadas dinamicamente entre cada postback.
package com.farmacia.bean;

import com.farmacia.dao.BitacoraDAOImpl;
import com.farmacia.dao.FormulaDAOImpl;
import com.farmacia.dao.IBitacoraDAO;
import com.farmacia.dao.IFormulaDAO;
import com.farmacia.dao.IInsumoDAO;
import com.farmacia.dao.IPacienteDAO;
import com.farmacia.dao.InsumoDAOImpl;
import com.farmacia.dao.PacienteDAOImpl;
import com.farmacia.dto.FormulaDTO;
import com.farmacia.dto.FormulaDetalleDTO;
import com.farmacia.dto.InsumoDTO;
import com.farmacia.dto.PacienteDTO;
import com.farmacia.dto.UsuarioDTO;
import com.farmacia.util.Validador;
import javax.enterprise.context.SessionScoped;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("formulaBean")
@ViewScoped
public class FormulaBean implements Serializable {

    private final IFormulaDAO formulaDao = new FormulaDAOImpl();
    private final IInsumoDAO insumoDao = new InsumoDAOImpl();
    private final IPacienteDAO pacienteDao = new PacienteDAOImpl();
    // dao de bitacora (registro de actividad): se usa desde guardarNueva(), actualizarEstado()
    // y eliminar() para dejar constancia de quien hizo que y cuando.
    private final IBitacoraDAO bitacoraDao = new BitacoraDAOImpl();

    @Inject
    private SesionBean sesionBean;

    // parametro de la url (?id=..)
    private Integer id;

    private List<String> errores = new ArrayList<>();

    // datos para el listado
    private List<FormulaDTO> formulas;

    // datos para ver o editar una formula
    private FormulaDTO formula;
    private List<PacienteDTO> pacientesDisponibles;
    private Integer idPacienteSeleccionado;
    private String nombre;
    private String descripcion;
    private String indicaciones;
    // fecha estimada de entrega (texto "yyyy-MM-dd", opcional). se usa tanto en
    // crear como en editar; al ser @ViewScoped cada vista tiene su propia instancia
    // del bean, asi que no hay riesgo de mezclar el valor entre pantallas distintas.
    private String fechaEntrega;

    // datos para cambiar el estado desde el detalle
    private String estadoNuevo;
    private String progresoNuevo;

    // datos para crear una formula nueva
    private String codigoNuevo;
    private List<InsumoDTO> insumosDisponibles;
    private List<FilaDetalle> filas = new ArrayList<>();

    // carga los datos para formulas_listar.xhtml
    public void cargarListar() {
        formulas = formulaDao.listar();
    }

    // carga los datos para formula_detalle.xhtml
    public String cargarVer() {
        if (id == null) return "formulas_listar?faces-redirect=true";
        formula = formulaDao.buscarPorId(id);
        if (formula == null) return "formulas_listar?faces-redirect=true";
        estadoNuevo = formula.getEstado();
        progresoNuevo = String.valueOf(formula.getProgreso());
        return null;
    }

    // carga los datos para formula_editar.xhtml
    public String cargarEditar() {
        if (id == null) return "formulas_listar?faces-redirect=true";
        formula = formulaDao.buscarPorId(id);
        if (formula == null) return "formulas_listar?faces-redirect=true";
        nombre = formula.getNombre();
        descripcion = formula.getDescripcion();
        indicaciones = formula.getIndicaciones();
        idPacienteSeleccionado = formula.getIdPaciente();
        fechaEntrega = formula.getFechaEntrega();
        pacientesDisponibles = pacienteDao.listar();
        return null;
    }

    // carga los datos para formula_crear.xhtml
    public void cargarCrear() {
        insumosDisponibles = insumoDao.listar();
        pacientesDisponibles = pacienteDao.listar();
        if (filas.isEmpty()) filas.add(new FilaDetalle());
    }

    // agrega una fila vacia al formulario dinamico de insumos
    public void agregarFila() {
        filas.add(new FilaDetalle());
    }

    // quita una fila, dejando siempre al menos una
    public void quitarFila(FilaDetalle fila) {
        if (filas.size() > 1) filas.remove(fila);
    }

    public List<FilaDetalle> getFilas() { return filas; }

    // guarda una formula nueva
    public String guardarNueva() {
        errores = new ArrayList<>();

        if (idPacienteSeleccionado == null) {
            errores.add(Validador.msg("val.seleccion.requerida", "un paciente"));
        }
        if (!Validador.esTextoValido(nombre, 3)) {
            errores.add(Validador.msg("val.texto.corto", "Nombre del preparado", 3));
        }
        if (!Validador.esTextoValido(codigoNuevo, 2)) {
            errores.add(Validador.msg("val.campo.requerido", "Código"));
        }
        // la fecha de entrega es opcional: si el campo viene vacio no es error,
        // pero si escribieron algo y no tiene formato yyyy-MM-dd, se avisa.
        if (fechaEntrega != null && !fechaEntrega.trim().isEmpty()
                && Validador.parseFechaSegura(fechaEntrega) == null) {
            errores.add(Validador.msg("val.numero.invalido", "Fecha de entrega (usa AAAA-MM-DD)"));
        }

        List<FormulaDetalleDTO> detalle = new ArrayList<>();
        boolean filaInvalida = false;
        for (FilaDetalle f : filas) {
            if (f.getIdInsumo() == null || f.getIdInsumo().isEmpty()) continue;
            Integer idInsumo = Validador.parseEnteroSeguro(f.getIdInsumo());
            if (idInsumo == null || !Validador.esNumeroValido(f.getCantidad(), false)) {
                filaInvalida = true;
                continue;
            }
            FormulaDetalleDTO d = new FormulaDetalleDTO();
            d.setIdInsumo(idInsumo);
            d.setCantidad(Validador.parseDoubleSeguro(f.getCantidad()));
            d.setUnidad("g");
            detalle.add(d);
        }
        if (filaInvalida || detalle.isEmpty()) {
            errores.add(Validador.msg("val.formula.sininsumos"));
        }

        if (!errores.isEmpty()) {
            insumosDisponibles = insumoDao.listar();
            pacientesDisponibles = pacienteDao.listar();
            return null;
        }

        UsuarioDTO logueado = sesionBean.getUsuarioLogueado();

        FormulaDTO f = new FormulaDTO();
        f.setCodigo(codigoNuevo.trim());
        f.setNombre(nombre.trim());
        f.setDescripcion(descripcion);
        f.setIndicaciones(indicaciones);
        f.setIdPaciente(idPacienteSeleccionado);
        f.setIdUsuarioCreador(logueado.getId());
        f.setDetalle(detalle);
        f.setFechaEntrega(fechaEntrega != null && !fechaEntrega.trim().isEmpty() ? fechaEntrega.trim() : null);

        boolean ok = formulaDao.guardar(f);
        if (!ok) {
            String detalleError = formulaDao.getUltimoError();
            errores.add(Validador.msg("msg.error.guardar") + (detalleError != null ? " Detalle: " + detalleError : ""));
            insumosDisponibles = insumoDao.listar();
            pacientesDisponibles = pacienteDao.listar();
            return null;
        }
        bitacoraDao.registrar(logueado.getNombreCompleto(), "crear_formula",
                "Se creó la fórmula " + f.getCodigo() + " (" + f.getNombre() + ")");
        return "formula_detalle?faces-redirect=true&id=" + f.getId();
    }

    // actualiza los datos generales de la formula
    public String actualizarDatos() {
        errores = new ArrayList<>();
        if (idPacienteSeleccionado == null) errores.add(Validador.msg("val.seleccion.requerida", "un paciente"));
        if (!Validador.esTextoValido(nombre, 3)) errores.add(Validador.msg("val.texto.corto", "Nombre del preparado", 3));
        if (fechaEntrega != null && !fechaEntrega.trim().isEmpty()
                && Validador.parseFechaSegura(fechaEntrega) == null) {
            errores.add(Validador.msg("val.numero.invalido", "Fecha de entrega (usa AAAA-MM-DD)"));
        }

        if (!errores.isEmpty()) {
            pacientesDisponibles = pacienteDao.listar();
            return null;
        }

        FormulaDTO f = new FormulaDTO();
        f.setId(id);
        f.setNombre(nombre.trim());
        f.setDescripcion(descripcion);
        f.setIndicaciones(indicaciones);
        f.setIdPaciente(idPacienteSeleccionado);
        f.setFechaEntrega(fechaEntrega != null && !fechaEntrega.trim().isEmpty() ? fechaEntrega.trim() : null);

        boolean ok = formulaDao.actualizarDatos(f);
        if (!ok) {
            String detalle = formulaDao.getUltimoError();
            errores.add(Validador.msg("msg.error.actualizar") + (detalle != null ? " Detalle: " + detalle : ""));
            pacientesDisponibles = pacienteDao.listar();
            return null;
        }
        return "formula_detalle?faces-redirect=true&id=" + id;
    }

    // cambia el estado y progreso desde formula_detalle.xhtml
    // aqui reviso si el dao pudo actualizar, porque antes no se revisaba y por eso
    // parecia que "actualizar" no hacia nada. si sale bien, registro en la bitacora.
    public String actualizarEstado() {
        errores = new ArrayList<>();
        if (id == null) return "formulas_listar?faces-redirect=true";

        Integer progreso = Validador.parseEnteroSeguro(progresoNuevo);
        if (estadoNuevo == null || estadoNuevo.isEmpty()) {
            errores.add(Validador.msg("val.seleccion.requerida", "un estado"));
        }
        if (progreso == null || progreso < 0 || progreso > 100) {
            errores.add(Validador.msg("val.numero.invalido", "Progreso"));
        }
        if (!errores.isEmpty()) {
            formula = formulaDao.buscarPorId(id);
            return null;
        }

        // guardo el estado/progreso de ANTES del cambio (formula ya viene cargada desde
        // cargarVer al entrar a la pantalla) para poder registrar en la bitacora de donde
        // a donde paso, no solo el valor nuevo.
        String estadoAnterior = formula != null ? formula.getEstado() : null;
        int progresoAnterior = formula != null ? formula.getProgreso() : -1;

        boolean ok = formulaDao.actualizarEstado(id, estadoNuevo, progreso);
        if (!ok) {
            String detalle = formulaDao.getUltimoError();
            errores.add(Validador.msg("msg.error.actualizar") + (detalle != null ? " Detalle: " + detalle : ""));
            formula = formulaDao.buscarPorId(id);
            return null;
        }
        String codigoFormula = formula != null ? formula.getCodigo() : ("#" + id);
        bitacoraDao.registrar(sesionBean.getUsuarioLogueado().getNombreCompleto(), "cambiar_estado",
                "Fórmula " + codigoFormula + ": " + estadoAnterior + " (" + progresoAnterior + "%) -> "
                        + estadoNuevo + " (" + progreso + "%)");
        return "formula_detalle?faces-redirect=true&id=" + id;
    }

    // elimina una formula, se llama desde el listado o el detalle
    public String eliminar(int idBorrar) {
        // busco el codigo ANTES de borrar, porque despues del delete ya no hay como
        // consultarlo (y un log que solo diga "se elimino el id 7" es poco util).
        FormulaDTO borrada = formulaDao.buscarPorId(idBorrar);
        boolean ok = formulaDao.eliminar(idBorrar);
        if (ok) {
            String codigoFormula = borrada != null ? borrada.getCodigo() : ("#" + idBorrar);
            bitacoraDao.registrar(sesionBean.getUsuarioLogueado().getNombreCompleto(), "eliminar_formula",
                    "Se eliminó la fórmula " + codigoFormula);
        }
        return "formulas_listar?faces-redirect=true";
    }

    // getters / setters

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public List<String> getErrores() { return errores; }

    public List<FormulaDTO> getFormulas() { return formulas; }

    public FormulaDTO getFormula() { return formula; }

    public List<PacienteDTO> getPacientesDisponibles() { return pacientesDisponibles; }
    public List<InsumoDTO> getInsumosDisponibles() { return insumosDisponibles; }

    public Integer getIdPacienteSeleccionado() { return idPacienteSeleccionado; }
    public void setIdPacienteSeleccionado(Integer idPacienteSeleccionado) { this.idPacienteSeleccionado = idPacienteSeleccionado; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String indicaciones) { this.indicaciones = indicaciones; }

    public String getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(String fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public String getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(String estadoNuevo) { this.estadoNuevo = estadoNuevo; }

    public String getProgresoNuevo() { return progresoNuevo; }
    public void setProgresoNuevo(String progresoNuevo) { this.progresoNuevo = progresoNuevo; }

    public String getCodigoNuevo() { return codigoNuevo; }
    public void setCodigoNuevo(String codigoNuevo) { this.codigoNuevo = codigoNuevo; }
}
