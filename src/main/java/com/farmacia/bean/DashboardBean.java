// este managed bean reemplaza a DashboardServlet.
// carga los contadores por estado y las ultimas formulas para el panel principal.
package com.farmacia.bean;

import com.farmacia.dao.FormulaDAOImpl;
import com.farmacia.dao.IFormulaDAO;
import com.farmacia.dto.FormulaDTO;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import java.util.List;
import java.util.Map;

@Named("dashboardBean")
@RequestScoped
public class DashboardBean {

    private final IFormulaDAO dao = new FormulaDAOImpl();

    private Map<String, Integer> contadores;
    private List<FormulaDTO> ultimasFormulas;

    @PostConstruct
    public void init() {
        contadores = dao.contarPorEstado();
        ultimasFormulas = dao.ultimas(5);
    }

    public Map<String, Integer> getContadores() {
        if (contadores == null) contadores = dao.contarPorEstado();
        return contadores;
    }

    public List<FormulaDTO> getUltimasFormulas() {
        if (ultimasFormulas == null) ultimasFormulas = dao.ultimas(5);
        return ultimasFormulas;
    }
}
