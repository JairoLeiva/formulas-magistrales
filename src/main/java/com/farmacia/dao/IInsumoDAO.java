// esta interfaz define las operaciones de insumos.
// crud completo: listar, buscar, crear, actualizar y eliminar.
package com.farmacia.dao;

import com.farmacia.dto.InsumoDTO;
import java.util.List;

// interfaz del dao de insumos
public interface IInsumoDAO {

    List<InsumoDTO> listar();
    InsumoDTO buscarPorId(int id);
    boolean guardar(InsumoDTO i);
    boolean actualizar(InsumoDTO i);
    boolean eliminar(int id);
}
