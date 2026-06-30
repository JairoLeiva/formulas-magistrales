// esta interfaz define las operaciones del usuario.
// se usa para el login y para el crud de administracion de usuarios.
package com.farmacia.dao;

import com.farmacia.dto.UsuarioDTO;
import java.util.List;

// interfaz del dao de usuario, sirve para cumplir el principio D de solid
public interface IUsuarioDAO {

    UsuarioDTO autenticar(String username, String password);
    List<UsuarioDTO> listar();
    UsuarioDTO buscarPorId(int id);
    boolean existeUsername(String username, Integer idExcluir);
    boolean guardar(UsuarioDTO u, String password);
    // si nuevaPassword viene null o vacia, se conserva la contrasenia actual
    boolean actualizar(UsuarioDTO u, String nuevaPassword);
    boolean eliminar(int id);
}
