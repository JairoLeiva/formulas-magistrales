// managed bean para la pantalla de bitacora, el registro de actividad.
// solo lee y muestra: no tiene formularios de creacion, la bitacora se llena sola
// desde FormulaBean cada vez que se crea una formula, se cambia su estado o se elimina.
package com.farmacia.bean;

import com.farmacia.dao.BitacoraDAOImpl;
import com.farmacia.dao.IBitacoraDAO;
import com.farmacia.dto.BitacoraDTO;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named("bitacoraBean")
@RequestScoped
public class BitacoraBean implements Serializable {

    private final IBitacoraDAO bitacoraDao = new BitacoraDAOImpl();

    private List<BitacoraDTO> registros;

    // carga los datos para bitacora.xhtml
    public void cargarBitacora() {
        registros = bitacoraDao.listar(100);
    }

    public List<BitacoraDTO> getRegistros() { return registros; }
}
