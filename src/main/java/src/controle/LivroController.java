package src.controle;

import java.util.List;

import src.modelo.Livro;
import src.modelo.Titulo;
import src.persistencia.LivroDAO;

// Cadastro de livros: valida a entrada da tela e grava pelo DAO.
// Entrada inválida vira IllegalArgumentException com a mensagem para o usuário.
public class LivroController {

    private final LivroDAO livroDAO;

    public LivroController(LivroDAO livroDAO) {
        this.livroDAO = livroDAO;
    }

    public Livro cadastrar(String codigo, String titulo, String isbn, int prazo, boolean exemplarBiblioteca) {
        int numero = validarCodigo(codigo);
        validarTitulo(titulo, prazo);
        if (livroDAO.buscarPorId(numero).isPresent()) {
            throw new IllegalArgumentException("Já existe um livro com o código " + numero + ".");
        }
        Livro livro = new Livro(numero, new Titulo(titulo.trim(), limpar(isbn), prazo));
        livro.setExemplarBiblioteca(exemplarBiblioteca);
        return livroDAO.salvar(livro);
    }

    // Altera o livro já gravado, sem criar outro Titulo nem mexer em disponivel.
    public Livro editar(String codigo, String titulo, String isbn, int prazo, boolean exemplarBiblioteca) {
        int numero = validarCodigo(codigo);
        validarTitulo(titulo, prazo);
        Livro livro = livroDAO.buscarPorId(numero)
                .orElseThrow(() -> new IllegalArgumentException("Não existe livro com o código " + numero + "."));
        livro.getTitulo().setNome(titulo.trim());
        livro.getTitulo().setIsbn(limpar(isbn));
        livro.getTitulo().setPrazo(prazo);
        livro.setExemplarBiblioteca(exemplarBiblioteca);
        return livroDAO.salvar(livro);
    }

    public List<Livro> listar() {
        return livroDAO.listarTodos();
    }

    private static int validarCodigo(String codigo) {
        String texto = limpar(codigo);
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Informe o código do livro.");
        }
        int numero;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O código do livro deve ser um número inteiro.");
        }
        if (numero <= 0) {
            throw new IllegalArgumentException("O código do livro deve ser maior que zero.");
        }
        return numero;
    }

    private static void validarTitulo(String titulo, int prazo) {
        if (limpar(titulo).isEmpty()) {
            throw new IllegalArgumentException("Informe o título do livro.");
        }
        if (prazo <= 0) {
            throw new IllegalArgumentException("O prazo deve ser de pelo menos 1 dia.");
        }
    }

    private static String limpar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
