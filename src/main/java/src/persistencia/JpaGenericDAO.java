package src.persistencia;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import jakarta.persistence.EntityManager;

public class JpaGenericDAO<T, ID> implements GenericDAO<T, ID> {

    private final Class<T> classe;

    public JpaGenericDAO(Class<T> classe) {
        this.classe = classe;
    }

    // Insere ou atualiza. Use o objeto devolvido: é ele que tem o id gerado.
    @Override
    public T salvar(T entidade) {
        return emTransacao(em -> em.merge(entidade));
    }

    @Override
    public Optional<T> buscarPorId(ID id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(classe, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<T> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("select e from " + classe.getSimpleName() + " e", classe)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void remover(T entidade) {
        emTransacao(em -> {
            em.remove(em.contains(entidade) ? entidade : em.merge(entidade));
            return null;
        });
    }

    // Abre a transação, executa e faz commit; em caso de erro, desfaz tudo.
    protected <R> R emTransacao(Function<EntityManager, R> operacao) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            R resultado = operacao.apply(em);
            em.getTransaction().commit();
            return resultado;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
