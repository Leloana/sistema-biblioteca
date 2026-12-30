package src.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import src.modelo.Aluno;
import src.modelo.Debito;
import src.modelo.Emprestimo;
import src.modelo.Livro;
import src.modelo.Titulo;
import src.persistencia.DebitoDAO;
import src.persistencia.EmprestimoDAO;
import src.persistencia.LivroDAO;

// Fluxos do Devolver Livro no controlador, com DAOs em memória.
class DevolucaoControllerTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);
    // Livros de 7 dias, até dois por empréstimo: a data prevista é HOJE + 7
    private static final LocalDate PREVISTA = HOJE.plusDays(7);

    private final LivroDAOEmMemoria livroDAO = new LivroDAOEmMemoria();
    private final EmprestimoDAOEmMemoria emprestimoDAO = new EmprestimoDAOEmMemoria();
    private final DebitoDAOEmMemoria debitoDAO = new DebitoDAOEmMemoria();
    private final DevolucaoController controller = new DevolucaoController(livroDAO, emprestimoDAO, debitoDAO);

    private Aluno ana;
    private Emprestimo daAna;

    @BeforeEach
    void emprestar() {
        for (int codigo = 1; codigo <= 4; codigo++) {
            livroDAO.salvar(new Livro(codigo, new Titulo("Livro " + codigo, "", 7)));
        }
        ana = new Aluno("123", "Ana");
        daAna = emprestimoDAO.salvar(ana.emprestar(List.of(livro(1), livro(2)), HOJE));
        emprestimoDAO.salvos = 0;
    }

    @Test
    void verificarLivroDevolveOEmprestimoEmAberto() {
        assertSame(daAna, controller.verificarLivro(" 1 "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "abc", "1.5"})
    void recusaCodigoInvalido(String codigo) {
        assertThrows(IllegalArgumentException.class, () -> controller.verificarLivro(codigo));
    }

    @Test
    void recusaLivroNaoCadastrado() {
        assertThrows(IllegalArgumentException.class, () -> controller.verificarLivro("99"));
    }

    @Test
    void recusaLivroQueNaoEstaEmprestado() {
        assertThrows(IllegalArgumentException.class, () -> controller.verificarLivro("3"));
    }

    @Test
    void devolverNoPrazoLiberaOsLivrosSemDebito() {
        Devolucao devolucao = controller.devolver(List.of(1, 2), PREVISTA);

        assertEquals(2, devolucao.itens().size());
        assertTrue(devolucao.debitos().isEmpty());
        assertTrue(livro(1).isDisponivel());
        assertTrue(livro(2).isDisponivel());
        assertTrue(emprestimoDAO.buscarEmAbertoPorLivro(1).isEmpty());
        assertTrue(debitoDAO.debitos.isEmpty());
        assertEquals(1, emprestimoDAO.salvos);
    }

    @Test
    void atrasoGeraUmDebitoComASomaDosLivros() {
        Devolucao devolucao = controller.devolver(List.of(1, 2), PREVISTA.plusDays(3));

        assertEquals(1, devolucao.debitos().size());
        Debito debito = devolucao.debitos().get(0);
        assertSame(ana, debito.getAluno());
        assertEquals(6.0, debito.getValor());
        assertEquals(List.of(debito), debitoDAO.debitos);
    }

    @Test
    void devolucaoParcialDeixaOEmprestimoEmAberto() {
        controller.devolver(List.of(1), PREVISTA);

        assertTrue(emprestimoDAO.buscarEmAbertoPorLivro(1).isEmpty());
        assertSame(daAna, emprestimoDAO.buscarEmAbertoPorLivro(2).orElseThrow());
        assertFalse(livro(2).isDisponivel());
    }

    @Test
    void cadaEmprestimoAtrasadoGeraSeuDebito() {
        Aluno bruno = new Aluno("456", "Bruno");
        emprestimoDAO.salvar(bruno.emprestar(List.of(livro(3)), HOJE));

        Devolucao devolucao = controller.devolver(List.of(1, 3), PREVISTA.plusDays(2));

        assertEquals(2, devolucao.debitos().size());
        assertSame(ana, devolucao.debitos().get(0).getAluno());
        assertSame(bruno, devolucao.debitos().get(1).getAluno());
        assertEquals(2.0, devolucao.debitos().get(1).getValor());
    }

    @Test
    void recusaListaVazia() {
        assertThrows(IllegalArgumentException.class, () -> controller.devolver(List.of(), PREVISTA));
    }

    @Test
    void recusaLivroRepetido() {
        assertThrows(IllegalArgumentException.class, () -> controller.devolver(List.of(1, 1), PREVISTA));
    }

    @Test
    void umLivroRecusadoNaoGravaNada() {
        assertThrows(IllegalArgumentException.class, () -> controller.devolver(List.of(1, 3), PREVISTA.plusDays(5)));

        assertFalse(livro(1).isDisponivel());
        assertSame(daAna, emprestimoDAO.buscarEmAbertoPorLivro(1).orElseThrow());
        assertEquals(0, emprestimoDAO.salvos);
        assertTrue(debitoDAO.debitos.isEmpty());
    }

    private Livro livro(int codigo) {
        return livroDAO.buscarPorId(codigo).orElseThrow();
    }

    // DAOs falsos: testam o controlador sem banco.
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

    // Dá um id ao empréstimo novo, como o banco faria, e conta quantas vezes salvou.
    private static class EmprestimoDAOEmMemoria implements EmprestimoDAO {
        private final Map<Integer, Emprestimo> emprestimos = new LinkedHashMap<>();
        private int salvos;

        @Override
        public Emprestimo salvar(Emprestimo emprestimo) {
            if (emprestimo.getId() == null) {
                definirId(emprestimo, emprestimos.size() + 1);
            }
            emprestimos.put(emprestimo.getId(), emprestimo);
            salvos++;
            return emprestimo;
        }

        @Override
        public Optional<Emprestimo> buscarPorId(Integer id) {
            return Optional.ofNullable(emprestimos.get(id));
        }

        @Override
        public List<Emprestimo> listarTodos() {
            return new ArrayList<>(emprestimos.values());
        }

        @Override
        public void remover(Emprestimo emprestimo) {
            emprestimos.remove(emprestimo.getId());
        }

        @Override
        public Optional<Emprestimo> buscarEmAbertoPorLivro(int codigoLivro) {
            return emprestimos.values().stream()
                    .filter(e -> e.getItens().stream()
                            .anyMatch(i -> !i.isDevolvido() && i.getLivro().getCodigo() == codigoLivro))
                    .findFirst();
        }

        private static void definirId(Emprestimo emprestimo, int id) {
            try {
                Field campo = Emprestimo.class.getDeclaredField("id");
                campo.setAccessible(true);
                campo.set(emprestimo, id);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static class DebitoDAOEmMemoria implements DebitoDAO {
        private final List<Debito> debitos = new ArrayList<>();

        @Override
        public Debito salvar(Debito debito) {
            debitos.add(debito);
            return debito;
        }

        @Override
        public Optional<Debito> buscarPorId(Integer id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Debito> listarTodos() {
            return new ArrayList<>(debitos);
        }

        @Override
        public void remover(Debito debito) {
            debitos.remove(debito);
        }

        @Override
        public List<Debito> listarNaoPagos(String ra) {
            return debitos.stream().filter(d -> !d.isPago() && d.getAluno().getRa().equals(ra)).toList();
        }
    }
}
