package src.persistencia;

import java.util.List;
import java.util.Optional;

// Operações de persistência comuns a todas as entidades.
public interface GenericDAO<T, ID> {
    T salvar(T entidade);
    Optional<T> buscarPorId(ID id);
    List<T> listarTodos();
    void remover(T entidade);
}
