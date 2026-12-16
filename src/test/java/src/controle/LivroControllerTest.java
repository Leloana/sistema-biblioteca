package src.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

import src.modelo.Livro;
import src.persistencia.LivroDAO;

class LivroControllerTest {

    private final LivroDAO dao = new LivroDAOEmMemoria();
    private final LivroController controller = new LivroController(dao);

    @Test
    void cadastraLivroDisponivel() {
        controller.cadastrar(" 10 ", " Engenharia de Software ", "978-85", 7, true);

        Livro livro = dao.buscarPorId(10).orElseThrow();
        assertEquals("Engenharia de Software", livro.getTitulo().getNome());
        assertEquals(7, livro.verPrazo());
        assertTrue(livro.isExemplarBiblioteca());
        assertTrue(livro.isDisponivel());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "abc", "1.5", "0", "-3"})
    void recusaCodigoInvalido(String codigo) {
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar(codigo, "Título", "", 7, false));
        assertTrue(dao.listarTodos().isEmpty());
    }

    @Test
    void recusaTituloVazio() {
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("1", "  ", "", 7, false));
    }

    @Test
    void recusaPrazoZero() {
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("1", "Título", "", 0, false));
    }

    @Test
    void recusaCodigoDuplicadoSemAlterarOLivro() {
        controller.cadastrar("1", "Primeiro", "", 7, false);

        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("1", "Segundo", "", 3, false));
        assertEquals("Primeiro", dao.buscarPorId(1).orElseThrow().getTitulo().getNome());
    }

    @Test
    void editaMantendoDisponibilidade() {
        controller.cadastrar("1", "Antigo", "", 7, false).setDisponivel(false);

        controller.editar("1", "Novo", "978", 3, true);

        Livro livro = dao.buscarPorId(1).orElseThrow();
        assertEquals("Novo", livro.getTitulo().getNome());
        assertEquals(3, livro.verPrazo());
        assertTrue(livro.isExemplarBiblioteca());
        assertFalse(livro.isDisponivel());
    }

    @Test
    void recusaEditarLivroInexistente() {
        assertThrows(IllegalArgumentException.class, () -> controller.editar("99", "Título", "", 7, false));
    }

    // DAO falso: testa o controlador sem banco.
    private static class LivroDAOEmMemoria implements LivroDAO {
        private final Map<Integer, Livro> livros = new LinkedHashMap<>();

        @Override
        public Livro salvar(Livro livro) {
            livros.put(livro.getCodigo(), livro);
            return livro;
        }

        @Override
        public Optional<Livro> buscarPorId(Integer id) {
            return Optional.ofNullable(livros.get(id));
        }

        @Override
        public List<Livro> listarTodos() {
            return new ArrayList<>(livros.values());
        }

        @Override
        public void remover(Livro livro) {
            livros.remove(livro.getCodigo());
        }
    }
}
