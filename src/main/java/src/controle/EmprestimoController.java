package src.controle;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import src.modelo.Aluno;
import src.modelo.Emprestimo;
import src.modelo.Livro;
import src.persistencia.DebitoDAO;
import src.persistencia.EmprestimoDAO;
import src.persistencia.GenericDAO;
import src.persistencia.LivroDAO;

// Caso de uso Emprestar Livro (era a classe Controle do Codigo2).
// Cada fluxo alternativo vira IllegalArgumentException com a mensagem para o usuário.
public class EmprestimoController {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final GenericDAO<Aluno, String> alunoDAO;
    private final LivroDAO livroDAO;
    private final DebitoDAO debitoDAO;
    private final EmprestimoDAO emprestimoDAO;

    public EmprestimoController(GenericDAO<Aluno, String> alunoDAO, LivroDAO livroDAO, DebitoDAO debitoDAO,
            EmprestimoDAO emprestimoDAO) {
        this.alunoDAO = alunoDAO;
        this.livroDAO = livroDAO;
        this.debitoDAO = debitoDAO;
        this.emprestimoDAO = emprestimoDAO;
    }

    // Passos 3 e 4: o aluno precisa estar cadastrado e sem débito.
    public Aluno verificarAluno(String ra) {
        String texto = ra == null ? "" : ra.trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Informe o RA do aluno.");
        }
        Aluno aluno = alunoDAO.buscarPorId(texto)
                .orElseThrow(() -> new IllegalArgumentException("O aluno " + texto + " não está cadastrado."));
        if (!aluno.verificaDebito(debitoDAO.listarNaoPagos(texto))) {
            throw new IllegalArgumentException("O aluno " + texto + " está em débito.");
        }
        return aluno;
    }

    // Passo 6.1: a tela chama para cada livro, e um livro recusado não derruba os outros.
    public Livro verificarLivro(String codigo) {
        try {
            return verificarLivro(Integer.parseInt(codigo == null ? "" : codigo.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe o código do livro, um número inteiro.");
        }
    }

    // Passos 5 a 8. Confere tudo de novo, porque os dados podem ter mudado desde a tela.
    public Emprestimo emprestar(String ra, List<Integer> codigos) {
        Aluno aluno = verificarAluno(ra);
        if (codigos.isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um livro.");
        }
        Set<Integer> vistos = new HashSet<>();
        List<Livro> livros = new ArrayList<>();
        for (int codigo : codigos) {
            if (!vistos.add(codigo)) {
                throw new IllegalArgumentException("O livro " + codigo + " está repetido.");
            }
            livros.add(verificarLivro(codigo));
        }
        return emprestimoDAO.salvar(aluno.emprestar(livros, LocalDate.now()));
    }

    private Livro verificarLivro(int codigo) {
        Livro livro = livroDAO.buscarPorId(codigo)
                .orElseThrow(() -> new IllegalArgumentException("O livro " + codigo + " não está cadastrado."));
        if (livro.verificaLivro()) {
            throw new IllegalArgumentException(
                    "O livro " + codigo + " é exemplar da biblioteca e não pode ser emprestado.");
        }
        if (!livro.isDisponivel()) {
            String devolucao = emprestimoDAO.buscarEmAbertoPorLivro(codigo)
                    .map(e -> " Devolução prevista para " + e.getDataPrevista().format(DATA) + ".")
                    .orElse("");
            throw new IllegalArgumentException("O livro " + codigo + " não está disponível." + devolucao);
        }
        return livro;
    }
}
