package src.persistencia;

import java.util.Optional;

import src.modelo.Area;

public interface AreaDAO extends GenericDAO<Area, Integer> {
    // Ignora maiúsculas e espaços nas pontas.
    Optional<Area> buscarPorNome(String nome);
}
