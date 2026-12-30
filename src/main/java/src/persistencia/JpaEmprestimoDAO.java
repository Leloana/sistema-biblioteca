package src.persistencia;

import java.util.Optional;

import src.modelo.Emprestimo;

public class JpaEmprestimoDAO extends JpaGenericDAO<Emprestimo, Integer> implements EmprestimoDAO {

    public JpaEmprestimoDAO() {
        super(Emprestimo.class);
    }

    @Override
    public Optional<Emprestimo> buscarEmAbertoPorLivro(int codigoLivro) {
        return emTransacao(em -> em
                .createQuery("select e from Emprestimo e join e.item i"
                        + " where i.livro.codigo = :codigo and i.dataDevolucao is null", Emprestimo.class)
                .setParameter("codigo", codigoLivro)
                .getResultList().stream().findFirst());
    }
}
