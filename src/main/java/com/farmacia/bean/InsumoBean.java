// este managed bean reemplaza a InsumoServlet: crud completo de insumos.
// el id y la accion llegan por f:viewParam (query string) y se procesan en cargar(),
// que se ejecuta via f:viewAction antes de renderizar la pagina.
package com.farmacia.bean;

import com.farmacia.dao.IInsumoDAO;
import com.farmacia.dao.InsumoDAOImpl;
import com.farmacia.dto.InsumoDTO;
import com.farmacia.util.Validador;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@Named("insumoBean")
@RequestScoped
public class InsumoBean {

    private final IInsumoDAO dao = new InsumoDAOImpl();

    private List<InsumoDTO> insumos;
    private List<String> errores = new ArrayList<>();

    // parametro que llega por la url (?id=..) cuando se edita un insumo existente
    private Integer id;

    // campos del formulario, sirven tanto para crear como para editar
    // el stock se maneja como texto y se parsea a mano en guardar(), asi evito que
    // el conversor numerico de JSF interprete el punto decimal segun el locale del navegador
    private String nombre;
    private String descripcion;
    private String stockGramos;
    private String unidad = "g";

    // se ejecuta con f:viewAction al cargar la pagina (GET), antes de renderizar
    public void cargar() {
        insumos = dao.listar();
        if (id != null) {
            InsumoDTO i = dao.buscarPorId(id);
            if (i != null) {
                nombre = i.getNombre();
                descripcion = i.getDescripcion();
                stockGramos = String.valueOf(i.getStockGramos());
                unidad = i.getUnidad();
            }
        }
    }

    public boolean isEditando() {
        return id != null;
    }

    // boton guardar/actualizar del formulario
    public String guardar() {
        errores = new ArrayList<>();
        if (!Validador.esTextoValido(nombre, 2)) {
            errores.add(Validador.msg("val.texto.corto", "Nombre del insumo", 2));
        }
        if (!Validador.esNumeroValido(stockGramos, true)) {
            errores.add(Validador.msg("val.stock.invalido", "el insumo"));
        }
        if (!Validador.esTextoValido(unidad)) {
            errores.add(Validador.msg("val.campo.requerido", "Unidad"));
        }

        if (!errores.isEmpty()) {
            insumos = dao.listar();
            return null;
        }

        InsumoDTO i = new InsumoDTO();
        i.setNombre(nombre.trim());
        i.setDescripcion(descripcion);
        i.setStockGramos(Validador.parseDoubleSeguro(stockGramos));
        i.setUnidad(unidad.trim());

        boolean ok;
        if (id != null) {
            i.setId(id);
            ok = dao.actualizar(i);
        } else {
            ok = dao.guardar(i);
        }

        if (!ok) {
            errores.add(Validador.msg(id != null ? "msg.error.actualizar" : "msg.error.guardar"));
            insumos = dao.listar();
            return null;
        }
        return "insumos?faces-redirect=true";
    }

    // boton eliminar de cada fila de la tabla, recibe el id por parametro EL
    public String eliminar(int idBorrar) {
        dao.eliminar(idBorrar);
        return "insumos?faces-redirect=true";
    }

    public List<InsumoDTO> getInsumos() { return insumos; }
    public List<String> getErrores() { return errores; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getStockGramos() { return stockGramos; }
    public void setStockGramos(String stockGramos) { this.stockGramos = stockGramos; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
}
