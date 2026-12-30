package src.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import src.modelo.Aluno;
import src.modelo.Debito;
import src.modelo.Emprestimo;
import src.modelo.Item;
import src.modelo.Livro;
import src.modelo.Titulo;
import src.persistencia.DebitoDAO;
import src.persistencia.EmprestimoDAO;
import src.persistencia.JpaDebitoDAO;
import src.persistencia.JpaEmprestimoDAO;
import src.persistencia.JpaGenericDAO;
import src.persistencia.JpaLivroDAO;
import src.persistencia.JpaUtil;
import src.persistencia.LivroDAO;

// Passo 5 do Devolver Livro de ponta a ponta: o que o controlador grava chega ao banco.
class DevolucaoControllerJpaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    @TempDir
    Path pasta;

    private LivroDAO livroDAO;
    private EmprestimoDAO emprestimoDAO;
    private DebitoDAO debitoDAO;
    private DevolucaoController controller;
    private Integer idEmprestimo;

    @BeforeEach
    void emprestar() {
        JpaUtil.iniciar("jdbc:sqlite:" + pasta.resolve("teste.db"));
        livroDAO = new JpaLivroDAO();
        emprestimoDAO = new JpaEmprestimoDAO();
        debitoDAO = new JpaDebitoDAO();
        controller = new DevolucaoController(livroDAO, emprestimoDAO, debitoDAO);

        Aluno ana = new JpaGenericDAO<Aluno, String>(Aluno.class).salvar(new Aluno("123", "Ana"));
        livroDAO.salvar(new Livro(1, new Titulo("Engenharia de Software", "978-85", 7)));
        livroDAO.salvar(new Livro(2, new Titulo("Padrões de Projeto", "978-86", 7)));
        List<Livro> livros = List.of(livroDAO.buscarPorId(1).orElseThrow(), livroDAO.buscarPorId(2).orElseThrow());
        idEmprestimo = emprestimoDAO.salvar(ana.emprestar(livros, HOJE)).getId();
    }

    @AfterEach
    void fecharBanco() {
        JpaUtil.fechar();
    }

    @Test
    void gravaABaixaOsLivrosEODebito() {
        LocalDate devolucao = HOJE.plusDays(10);

        controller.devolver(List.of(1, 2), devolucao);

        Emprestimo lido = emprestimoDAO.buscarPorId(idEmprestimo).orElseThrow();
        for (Item item : lido.getItens()) {
            assertEquals(devolucao, item.getDataDevolucao());
        }
        assertTrue(livroDAO.buscarPorId(1).orElseThrow().isDisponivel());
        assertTrue(livroDAO.buscarPorId(2).orElseThrow().isDisponivel());
        assertTrue(emprestimoDAO.buscarEmAbertoPorLivro(1).isEmpty());

        List<Debito> debitos = debitoDAO.listarNaoPagos("123");
        assertEquals(1, debitos.size());
        assertEquals(6.0, debitos.get(0).getValor());
    }

    @Test
    void devolucaoParcialGravaSoOLivroDevolvido() {
        controller.devolver(List.of(1), HOJE.plusDays(7));

        assertTrue(livroDAO.buscarPorId(1).orElseThrow().isDisponivel());
        assertEquals(idEmprestimo, emprestimoDAO.buscarEmAbertoPorLivro(2).orElseThrow().getId());
        assertTrue(debitoDAO.listarNaoPagos("123").isEmpty());
    }
}
