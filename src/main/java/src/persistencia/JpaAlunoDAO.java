package src.persistencia;

import src.modelo.Aluno;

public class JpaAlunoDAO extends JpaGenericDAO<Aluno, String> implements AlunoDAO {

    public JpaAlunoDAO() {
        super(Aluno.class);
    }
}
