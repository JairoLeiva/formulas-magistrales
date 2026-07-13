// interfaz del dao de bitacora (registro de actividad).
package com.farmacia.dao;

import com.farmacia.dto.BitacoraDTO;
import java.util.List;

public interface IBitacoraDAO {

    // aqui no reviso el resultado a proposito: si el log falla, no debe tumbar la accion principal.
    void registrar(String usuario, String accion, String descripcion);

    // trae las ultimas "limite" entradas, mas reciente primero
    List<BitacoraDTO> listar(int limite);
}
