package src.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import src.modelo.Aluno;
import src.modelo.Debito;
import src.modelo.Emprestimo;
import src.modelo.Livro;
import src.modelo.Titulo;
import src.persistencia.AlunoDAO;
import src.persistencia.DebitoDAO;
import src.persistencia.EmprestimoDAO;
import src.persistencia.LivroDAO;

// Casos de teste do Emprestar Livro (docs/testes-emprestar.md), com DAOs em memória.
class EmprestimoControllerTest {

    private final AlunoDAOEmMemoria alunoDAO = new AlunoDAOEmMemoria();
    private final LivroDAOEmMemoria livroDAO = new LivroDAOEmMemoria();
    private final DebitoDAOEmMemoria debitoDAO = new DebitoDAOEmMemoria();
    private final EmprestimoDAOEmMemoria emprestimoDAO = new EmprestimoDAOEmMemoria();
    private final EmprestimoController controller =
            new EmprestimoController(alunoDAO, livroDAO, debitoDAO, emprestimoDAO);

    private Aluno ana;

    // Livros 1 a 4 com prazo de 7 dias, 5 com prazo de 14 e 9 exemplar da biblioteca.
    @BeforeEach
    void cadastrar() {
        ana = alunoDAO.salvar(new Aluno("123", "Ana"));
        for (int codigo = 1; codigo <= 4; codigo++) {
            livroDAO.salvar(new Livro(codigo, new Titulo("Livro " + codigo, "", 7)));
        }
        livroDAO.salvar(new Livro(5, new Titulo("Livro 5", "", 14)));
        Livro exemplar = new Livro(9, new Titulo("Livro 9", "", 7));
        exemplar.setExemplarBiblioteca(true);
        livroDAO.salvar(exemplar);
    }

    // CT01
    @Test
    void emprestaParaAlunoSemDebito() {
        Emprestimo emprestimo = controller.emprestar("123", List.of(1, 2));

        assertSame(ana, emprestimo.getAluno());
        assertEquals(2, emprestimo.getItens().size());
        assertFalse(livro(1).isDisponivel());
        assertFalse(livro(2).isDisponivel());
        assertEquals(1, emprestimoDAO.listarTodos().size());
    }

    // CT02
    @Test
    void recusaAlunoNaoCadastrado() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.emprestar("999", List.of(1)));

        assertEquals("O aluno 999 não está cadastrado.", e.getMessage());
        assertNadaEmprestado();
    }

    // CT03
    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void recusaRaEmBranco(String ra) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.verificarAluno(ra));

        assertEquals("Informe o RA do aluno.", e.getMessage());
    }

    // CT04
    @Test
    void recusaAlunoComDebito() {
        debitoDAO.salvar(new Debito(ana, 3.0, LocalDate.of(2026, 12, 1)));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.emprestar("123", List.of(1)));

        assertEquals("O aluno 123 está em débito.", e.getMessage());
        assertNadaEmprestado();
    }

    // CT05
    @Test
    void debitoPagoNaoImpedeOEmprestimo() {
        Debito pago = new Debito(ana, 3.0, LocalDate.of(2026, 12, 1));
        pago.setPago(true);
        debitoDAO.salvar(pago);

        assertSame(ana, controller.verificarAluno("123"));
    }

    // CT06
    @Test
    void debitoDeOutroAlunoNaoImpedeOEmprestimo() {
        Aluno bruno = alunoDAO.salvar(new Aluno("456", "Bruno"));
        debitoDAO.salvar(new Debito(bruno, 3.0, LocalDate.of(2026, 12, 1)));

        assertSame(ana, controller.verificarAluno("123"));
    }

    // CT07
    @Test
    void recusaExemplarDaBiblioteca() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.emprestar("123", List.of(1, 9)));

        assertEquals("O livro 9 é exemplar da biblioteca e não pode ser emprestado.", e.getMessage());
        assertNadaEmprestado();
    }

    // CT08
    @Test
    void recusaLivroNaoCadastrado() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.verificarLivro("99"));

        assertEquals("O livro 99 não está cadastrado.", e.getMessage());
    }

    // CT09
    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "1.5"})
    void recusaCodigoInvalido(String codigo) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.verificarLivro(codigo));

        assertEquals("Informe o código do livro, um número inteiro.", e.getMessage());
    }

    // CT10
    @Test
    void recusaLivroEmprestadoInformandoADevolucao() {
        Emprestimo anterior = controller.emprestar("123", List.of(1));
        String prevista = anterior.getDataPrevista().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.verificarLivro("1"));

        assertEquals("O livro 1 não está disponível. Devolução prevista para " + prevista + ".", e.getMessage());
    }

    // CT11
    @Test
    void recusaListaVazia() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.emprestar("123", List.of()));

        assertEquals("Adicione pelo menos um livro.", e.getMessage());
    }

    // CT12
    @Test
    void recusaLivroRepetido() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.emprestar("123", List.of(1, 2, 1)));

        assertEquals("O livro 1 está repetido.", e.getMessage());
        assertNadaEmprestado();
    }

    // CT13 a CT18: vale o maior prazo, mais 2 dias por livro acima de dois.
    @ParameterizedTest(name = "livros {0}: {1} dias")
    @CsvSource({
        "'1',       7",
        "'1,2',     7",
        "'1,2,3',   9",
        "'1,2,3,4', 11",
        "'1,5',     14",
        "'1,2,5',   16",
    })
    void calculaADataDeDevolucao(String livros, int dias) {
        List<Integer> codigos = new ArrayList<>();
        for (String codigo : livros.split(",")) {
            codigos.add(Integer.valueOf(codigo));
        }

        Emprestimo emprestimo = controller.emprestar("123", codigos);

        LocalDate prevista = emprestimo.getDataEmprestimo().plusDays(dias);
        assertEquals(prevista, emprestimo.getDataPrevista());
        assertTrue(emprestimo.getItens().stream().allMatch(i -> i.getDataPrevista().equals(prevista)));
    }

    private Livro livro(int codigo) {
        return livroDAO.buscarPorId(codigo).orElseThrow();
    }

    private void assertNadaEmprestado() {
        assertTrue(emprestimoDAO.listarTodos().isEmpty());
        assertTrue(livroDAO.listarTodos().stream().filter(l -> !l.isExemplarBiblioteca())
                .allMatch(Livro::isDisponivel));
    }

    private static class AlunoDAOEmMemoria implements AlunoDAO {
        private final Map<String, Aluno> alunos = new LinkedHashMap<>();

        @Override
        public Aluno salvar(Aluno aluno) {
            alunos.put(aluno.getRa(), aluno);
            return aluno;
        }

        @Override
        public Optional<Aluno> buscarPorId(String ra) {
            return Optional.ofNullable(alunos.get(ra));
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

    private static class EmprestimoDAOEmMemoria implements EmprestimoDAO {
        private final List<Emprestimo> emprestimos = new ArrayList<>();

        @Override
        public Emprestimo salvar(Emprestimo emprestimo) {
            emprestimos.add(emprestimo);
            return emprestimo;
        }

        @Override
        public Optional<Emprestimo> buscarPorId(Integer id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Emprestimo> listarTodos() {
            return new ArrayList<>(emprestimos);
        }

        @Override
        public void remover(Emprestimo emprestimo) {
            emprestimos.remove(emprestimo);
        }

        @Override
        public Optional<Emprestimo> buscarEmAbertoPorLivro(int codigoLivro) {
            return emprestimos.stream()
                    .filter(e -> e.getItens().stream()
                            .anyMatch(i -> !i.isDevolvido() && i.getLivro().getCodigo() == codigoLivro))
                    .findFirst();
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
