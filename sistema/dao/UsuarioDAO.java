package co.edu.uniajc.academico.dao;

import co.edu.uniajc.academico.modelo.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {
    Usuario insertar(Usuario usuario);
    Optional<Usuario> buscarPorUsername(String nombreUsuario);
    List<Usuario> listar();
    void actualizarClave(int id, String hashContrasena);
    void eliminar(int id);
    int contar();
}
