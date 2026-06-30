// esta interfaz define las operaciones de pacientes.
// crud completo: listar, buscar, guardar, actualizar y eliminar. tambien cuenta formulas por paciente
// para el modulo de reportes.
package com.farmacia.dao;

import com.farmacia.dto.PacienteDTO;
import java.util.List;
import java.util.Map;

public interface IPacienteDAO {

    List<PacienteDTO> listar();
    PacienteDTO buscarPorId(int id);
    boolean existeDni(String dni, Integer idExcluir);
    boolean guardar(PacienteDTO p);
    boolean actualizar(PacienteDTO p);
    boolean eliminar(int id);
    Map<Integer, Integer> contarFormulasPorPaciente();
}
