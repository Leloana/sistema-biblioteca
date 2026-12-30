package src.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Regras do Devolver Livro no modelo: baixa no item, atraso e débito, sem banco.
class DevolucaoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);
    // Dois livros de 7 dias: sem acréscimo, a data prevista é HOJE + 7
    private static final LocalDate PREVISTA = HOJE.plusDays(7);
    private static final double MULTA = 1.0;

    private Aluno ana;
    private Livro livro1;
    private Livro livro2;
    private Emprestimo emprestimo;

    @BeforeEach
    void emprestar() {
        ana = new Aluno("123", "Ana");
        livro1 = new Livro(1, new Titulo("Engenharia de Software", "978-85", 7));
        livro2 = new Livro(2, new Titulo("Padrões de Projeto", "978-86", 7));
        emprestimo = ana.emprestar(List.of(livro1, livro2), HOJE);
    }

    @Test
    void devolverGravaADataELiberaOLivro() {
        Item item = emprestimo.devolver(1, PREVISTA);

        assertSame(livro1, item.getLivro());
        assertEquals(PREVISTA, item.getDataDevolucao());
        assertTrue(item.isDevolvido());
        assertTrue(livro1.isDisponivel());
    }

    @Test
    void devolverNoDiaPrevistoNaoEAtraso() {
        Item item = emprestimo.devolver(1, PREVISTA);

        assertEquals(0, item.diasAtraso());
    }

    @Test
    void devolverAntesDoPrazoNaoEAtraso() {
        Item item = emprestimo.devolver(1, HOJE.plusDays(2));

        assertEquals(0, item.diasAtraso());
    }

    @Test
    void contaOsDiasDepoisDaDataPrevista() {
        Item item = emprestimo.devolver(1, PREVISTA.plusDays(3));

        assertEquals(3, item.diasAtraso());
    }

    @Test
    void itemEmAbertoNaoTemAtraso() {
        assertEquals(0, emprestimo.getItens().get(0).diasAtraso());
    }

    @Test
    void devolucaoParcialDeixaOOutroLivroEmAberto() {
        emprestimo.devolver(1, PREVISTA);

        Item outro = emprestimo.getItens().get(1);
        assertFalse(outro.isDevolvido());
        assertFalse(livro2.isDisponivel());
    }

    @Test
    void livroForaDoEmprestimoNaoPodeSerDevolvido() {
        assertThrows(IllegalArgumentException.class, () -> emprestimo.devolver(99, PREVISTA));
    }

    @Test
    void livroJaDevolvidoNaoPodeSerDevolvidoDeNovo() {
        emprestimo.devolver(1, PREVISTA);

        assertThrows(IllegalArgumentException.class, () -> emprestimo.devolver(1, PREVISTA));
    }

    @Test
    void semAtrasoNaoGeraDebito() {
        Item item1 = emprestimo.devolver(1, PREVISTA);
        Item item2 = emprestimo.devolver(2, PREVISTA);

        assertEquals(Optional.empty(), emprestimo.gerarDebito(List.of(item1, item2), MULTA));
    }

    @Test
    void geraUmDebitoComASomaDosAtrasos() {
        LocalDate devolucao = PREVISTA.plusDays(3);
        Item item1 = emprestimo.devolver(1, devolucao);
        Item item2 = emprestimo.devolver(2, devolucao);

        Debito debito = emprestimo.gerarDebito(List.of(item1, item2), MULTA).orElseThrow();

        assertSame(ana, debito.getAluno());
        assertEquals(6.0, debito.getValor());
        assertEquals(devolucao, debito.getData());
        assertFalse(debito.isPago());
    }

    @Test
    void debitoContaSoOsItensDevolvidosAgora() {
        Item item1 = emprestimo.devolver(1, PREVISTA.plusDays(2));

        Debito debito = emprestimo.gerarDebito(List.of(item1), MULTA).orElseThrow();

        assertEquals(2.0, debito.getValor());
    }

    @Test
    void itemDeOutroEmprestimoNaoEntraNoDebito() {
        Livro livro3 = new Livro(3, new Titulo("Clean Code", "978-87", 7));
        Emprestimo outro = new Aluno("456", "Bruno").emprestar(List.of(livro3), HOJE);
        Item deOutro = outro.devolver(3, PREVISTA.plusDays(1));

        assertThrows(IllegalArgumentException.class,
                () -> emprestimo.gerarDebito(List.of(deOutro), MULTA));
    }
}
