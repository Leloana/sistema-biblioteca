package src.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import src.modelo.Livro;
import src.modelo.Titulo;

// Consultas usadas pelo Emprestar Livro, com banco temporário.
class JpaEmprestimoDAOTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 16);

    @TempDir
    Path pasta;

    private EmprestimoDAO emprestimoDAO;
    private LivroDAO livroDAO;
    private DebitoDAO debitoDAO;
    private Aluno ana;

    @BeforeEach
    void abrirBanco() {
        JpaUtil.iniciar("jdbc:sqlite:" + pasta.resolve("teste.db"));
        emprestimoDAO = new JpaEmprestimoDAO();
        livroDAO = new JpaLivroDAO();
        debitoDAO = new JpaDebitoDAO();
        ana = new JpaGenericDAO<Aluno, String>(Aluno.class).salvar(new Aluno("123", "Ana"));
        livroDAO.salvar(new Livro(1, new Titulo("Engenharia de Software", "978-85", 7)));
    }

    @AfterEach
    void fecharBanco() {
        JpaUtil.fechar();
    }

    @Test
    void gravaOEmprestimoEMarcaOLivroComoIndisponivel() {
        Livro livro = livroDAO.buscarPorId(1).orElseThrow();

        Integer id = emprestimoDAO.salvar(ana.emprestar(List.of(livro), HOJE)).getId();

        Emprestimo lido = emprestimoDAO.buscarPorId(id).orElseThrow();
        assertEquals(HOJE, lido.getDataEmprestimo());
        assertEquals(HOJE.plusDays(7), lido.getDataPrevista());
        assertEquals(HOJE.plusDays(7), lido.getItens().get(0).getDataPrevista());
        assertFalse(livroDAO.buscarPorId(1).orElseThrow().isDisponivel());
        assertEquals(1, livroDAO.listarTodos().size());
    }

    @Test
    void buscaEmAbertoIgnoraLivroDevolvido() {
        Livro livro = livroDAO.buscarPorId(1).orElseThrow();
        Emprestimo salvo = emprestimoDAO.salvar(ana.emprestar(List.of(livro), HOJE));
        assertEquals(salvo.getId(), emprestimoDAO.buscarEmAbertoPorLivro(1).orElseThrow().getId());

        salvo.getItens().get(0).setDataDevolucao(HOJE.plusDays(3));
        emprestimoDAO.salvar(salvo);

        assertTrue(emprestimoDAO.buscarEmAbertoPorLivro(1).isEmpty());
    }

    @Test
    void listaSoOsDebitosNaoPagosDoAluno() {
        Aluno bruno = new JpaGenericDAO<Aluno, String>(Aluno.class).salvar(new Aluno("456", "Bruno"));
        Debito pago = new Debito(ana, 5, HOJE);
        pago.setPago(true);
        debitoDAO.salvar(pago);
        debitoDAO.salvar(new Debito(ana, 3, HOJE));
        debitoDAO.salvar(new Debito(bruno, 9, HOJE));

        List<Debito> debitos = debitoDAO.listarNaoPagos("123");

        assertEquals(1, debitos.size());
        assertEquals(3, debitos.get(0).getValor());
    }
}
