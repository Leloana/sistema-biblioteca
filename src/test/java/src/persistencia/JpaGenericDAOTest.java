package src.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import src.modelo.Aluno;
import src.modelo.Emprestimo;
import src.modelo.Livro;
import src.modelo.Titulo;

class JpaGenericDAOTest {

    // Pasta temporária criada pelo JUnit e apagada no fim: cada teste tem um banco novo.
    @TempDir
    Path pasta;

    private GenericDAO<Aluno, String> alunoDAO;
    private GenericDAO<Livro, Integer> livroDAO;
    private GenericDAO<Emprestimo, Integer> emprestimoDAO;

    @BeforeEach
    void abrirBanco() {
        JpaUtil.iniciar("jdbc:sqlite:" + pasta.resolve("teste.db"));
        alunoDAO = new JpaGenericDAO<>(Aluno.class);
        livroDAO = new JpaGenericDAO<>(Livro.class);
        emprestimoDAO = new JpaGenericDAO<>(Emprestimo.class);
    }

    @AfterEach
    void fecharBanco() {
        JpaUtil.fechar();
    }

    @Test
    void salvaEBuscaPorId() {
        alunoDAO.salvar(new Aluno("123", "Ana"));

        assertEquals("Ana", alunoDAO.buscarPorId("123").orElseThrow().getNome());
    }

    @Test
    void buscarIdInexistenteDevolveVazio() {
        assertTrue(alunoDAO.buscarPorId("999").isEmpty());
    }

    @Test
    void salvarComMesmoIdAtualiza() {
        alunoDAO.salvar(new Aluno("123", "Ana"));
        alunoDAO.salvar(new Aluno("123", "Ana Maria"));

        assertEquals(1, alunoDAO.listarTodos().size());
        assertEquals("Ana Maria", alunoDAO.buscarPorId("123").orElseThrow().getNome());
    }

    @Test
    void listaTodos() {
        alunoDAO.salvar(new Aluno("123", "Ana"));
        alunoDAO.salvar(new Aluno("456", "Bruno"));

        assertEquals(2, alunoDAO.listarTodos().size());
    }

    @Test
    void removeEntidade() {
        Aluno salvo = alunoDAO.salvar(new Aluno("123", "Ana"));

        alunoDAO.remover(salvo);

        assertTrue(alunoDAO.buscarPorId("123").isEmpty());
    }

    @Test
    void salvaLivroJuntoComOTitulo() {
        livroDAO.salvar(new Livro(1, new Titulo("Engenharia de Software", "978-85", 7)));

        Livro lido = livroDAO.buscarPorId(1).orElseThrow();
        assertEquals(7, lido.verPrazo());
        assertTrue(lido.isDisponivel());
    }

    @Test
    void buscaEmprestimoComOsItens() {
        Aluno aluno = alunoDAO.salvar(new Aluno("123", "Ana"));
        Livro livro1 = livroDAO.salvar(new Livro(1, new Titulo("Engenharia de Software", "978-85", 7)));
        Livro livro2 = livroDAO.salvar(new Livro(2, new Titulo("Banco de Dados", "978-86", 5)));

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setAluno(aluno);
        emprestimo.emprestar(List.of(livro1, livro2));
        Integer id = emprestimoDAO.salvar(emprestimo).getId();

        Emprestimo lido = emprestimoDAO.buscarPorId(id).orElseThrow();
        assertEquals(2, lido.getItens().size());
        assertEquals("Ana", lido.getAluno().getNome());
    }
}
