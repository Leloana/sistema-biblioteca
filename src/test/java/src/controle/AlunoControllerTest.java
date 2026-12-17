package src.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import src.modelo.Aluno;
import src.persistencia.AlunoDAO;

class AlunoControllerTest {

    private final AlunoDAO dao = new AlunoDAOEmMemoria();
    private final AlunoController controller = new AlunoController(dao);

    @Test
    void cadastraAluno() {
        controller.cadastrar(" 202301 ", " Ana Souza ");

        assertEquals("Ana Souza", dao.buscarPorId("202301").orElseThrow().getNome());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "abc", "12a", "-5", "1.5"})
    void recusaRaInvalido(String ra) {
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar(ra, "Ana"));
        assertTrue(dao.listarTodos().isEmpty());
    }

    @Test
    void recusaNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("1", "  "));
    }

    @Test
    void recusaRaDuplicadoSemAlterarOAluno() {
        controller.cadastrar("1", "Ana");

        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("1", "Bruno"));
        assertEquals("Ana", dao.buscarPorId("1").orElseThrow().getNome());
    }

    @Test
    void editaONome() {
        controller.cadastrar("1", "Ana");

        controller.editar("1", "Ana Maria");

        assertEquals("Ana Maria", dao.buscarPorId("1").orElseThrow().getNome());
        assertEquals(1, controller.listar().size());
    }

    @Test
    void recusaEditarAlunoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> controller.editar("99", "Ana"));
    }

    // DAO falso: testa o controlador sem banco.
    private static class AlunoDAOEmMemoria implements AlunoDAO {
        private final Map<String, Aluno> alunos = new LinkedHashMap<>();

        @Override
        public Aluno salvar(Aluno aluno) {
            alunos.put(aluno.getRa(), aluno);
            return aluno;
        }

        @Override
        public Optional<Aluno> buscarPorId(String id) {
            return Optional.ofNullable(alunos.get(id));
        }

        @Override
        public List<Aluno> listarTodos() {
            return new ArrayList<>(alunos.values());
        }

        @Override
        public void remover(Aluno aluno) {
            alunos.remove(aluno.getRa());
        }
    }
}
