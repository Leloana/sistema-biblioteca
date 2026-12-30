package src.persistencia;

import java.util.Optional;

import src.modelo.Emprestimo;

public interface EmprestimoDAO extends GenericDAO<Emprestimo, Integer> {
    // Empréstimo em que o livro ainda não foi devolvido.
    Optional<Emprestimo> buscarEmAbertoPorLivro(int codigoLivro);
}
