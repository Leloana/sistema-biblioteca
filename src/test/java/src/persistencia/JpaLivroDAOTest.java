package src.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import src.controle.LivroController;
import src.modelo.Livro;
import src.modelo.Titulo;

class JpaLivroDAOTest {

    @TempDir
    Path pasta;

    private LivroDAO livroDAO;

    @BeforeEach
    void abrirBanco() {
        JpaUtil.iniciar("jdbc:sqlite:" + pasta.resolve("teste.db"));
        livroDAO = new JpaLivroDAO();
    }

    @AfterEach
    void fecharBanco() {
        JpaUtil.fechar();
    }

    @Test
    void gravaTodosOsCamposDoLivro() {
        Livro livro = new Livro(1, new Titulo("Engenharia de Software", "978-85", 7));
        livro.setExemplarBiblioteca(true);
        livroDAO.salvar(livro);

        Livro lido = livroDAO.buscarPorId(1).orElseThrow();
        assertEquals("Engenharia de Software", lido.getTitulo().getNome());
        assertEquals("978-85", lido.getTitulo().getIsbn());
        assertEquals(7, lido.verPrazo());
        assertTrue(lido.isExemplarBiblioteca());
    }

    @Test
    void editarPeloControladorAtualizaOMesmoTitulo() {
        LivroController controller = new LivroController(livroDAO, new JpaAutorDAO(), new JpaAreaDAO());
        controller.cadastrar("1", "Antigo", "", "", "", 7, false);

        controller.editar("1", "Novo", "", "", "978", 3, false);

        assertEquals("Novo", livroDAO.buscarPorId(1).orElseThrow().getTitulo().getNome());
        assertEquals(1, new JpaGenericDAO<>(Titulo.class).listarTodos().size());
    }

    @Test
    void doisLivrosDoMesmoAutorGravamUmAutorSo() {
        LivroController controller = new LivroController(livroDAO, new JpaAutorDAO(), new JpaAreaDAO());
        controller.cadastrar("1", "Engenharia de Software", "Menolli", "Computação", "", 7, false);
        controller.cadastrar("2", "UML", " menolli ", "Área Nova", "", 7, false);
        controller.cadastrar("3", "Banco de Dados", "Outro", "área nova", "", 7, false);

        assertEquals(2, new JpaAutorDAO().listarTodos().size());
        assertEquals(2, new JpaAreaDAO().listarTodos().size());
        assertEquals("Menolli", livroDAO.buscarPorId(2).orElseThrow().getTitulo().getAutor().getNome());
    }

    @Test
    void editarOAutorDeUmLivroNaoMudaOsOutros() {
        LivroController controller = new LivroController(livroDAO, new JpaAutorDAO(), new JpaAreaDAO());
        controller.cadastrar("1", "Engenharia de Software", "Menolli", "Computação", "", 7, false);
        controller.cadastrar("2", "UML", "Menolli", "Computação", "", 7, false);

        controller.editar("1", "Engenharia de Software", "André Menolli", "Computação", "", 7, false);

        assertEquals("André Menolli", livroDAO.buscarPorId(1).orElseThrow().getTitulo().getAutor().getNome());
        assertEquals("Menolli", livroDAO.buscarPorId(2).orElseThrow().getTitulo().getAutor().getNome());
        assertEquals(2, new JpaAutorDAO().listarTodos().size());
    }
}
