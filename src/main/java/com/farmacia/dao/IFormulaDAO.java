// esta interfaz define que operaciones debe tener el dao de formulas.
// sirve para ordenar el codigo y separar la idea de la implementacion.
package com.farmacia.dao;

import com.farmacia.dto.FormulaDTO;
import java.util.List;
import java.util.Map;

public interface IFormulaDAO {

    List<FormulaDTO> listar();
    List<FormulaDTO> ultimas(int cantidad);
    FormulaDTO buscarPorId(int id);
    boolean guardar(FormulaDTO f);
    // actualiza los datos generales de la cabecera (no toca el detalle de insumos ni el estado)
    boolean actualizarDatos(FormulaDTO f);
    boolean actualizarEstado(int id, String estado, int progreso);
    boolean eliminar(int id);
    Map<String, Integer> contarPorEstado();

    // agregue esto porque quiero mostrar en pantalla la causa real del error, no solo "no se pudo".
    String getUltimoError();
}
