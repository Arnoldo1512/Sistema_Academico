package co.edu.uniajc.academico.dao;

import java.util.List;
import java.util.Optional;

/** Operaciones CRUD básicas. Convención: id == 0 en una entidad nueva. */
public interface DAOOperaciones<T> {
    T insertar(T entidad);
    void actualizar(T entidad);
    void eliminar(int id);
    Optional<T> buscarPorId(int id);
    List<T> listar();
}
