package src.persistencia;

import java.util.Optional;

import src.modelo.Autor;

public interface AutorDAO extends GenericDAO<Autor, Integer> {
    // Ignora maiúsculas e espaços nas pontas.
    Optional<Autor> buscarPorNome(String nome);
}
