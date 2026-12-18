package src.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import src.controle.AlunoController;

class JpaAlunoDAOTest {

    @TempDir
    Path pasta;

    private AlunoDAO alunoDAO;

    @BeforeEach
    void abrirBanco() {
        JpaUtil.iniciar("jdbc:sqlite:" + pasta.resolve("teste.db"));
        alunoDAO = new JpaAlunoDAO();
    }

    @AfterEach
    void fecharBanco() {
        JpaUtil.fechar();
    }

    @Test
    void cadastrarEEditarPeloControladorGravaNoBanco() {
        AlunoController controller = new AlunoController(alunoDAO);
        controller.cadastrar("202301", "Ana");

        controller.editar("202301", "Ana Maria");

        assertEquals("Ana Maria", alunoDAO.buscarPorId("202301").orElseThrow().getNome());
        assertEquals(1, alunoDAO.listarTodos().size());
    }
}
