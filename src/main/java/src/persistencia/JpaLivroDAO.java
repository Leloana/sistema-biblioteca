package src.persistencia;

import src.modelo.Livro;

public class JpaLivroDAO extends JpaGenericDAO<Livro, Integer> implements LivroDAO {

    public JpaLivroDAO() {
        super(Livro.class);
    }
}
