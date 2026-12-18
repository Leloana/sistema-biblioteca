package src.controle;

import java.util.List;

import src.modelo.Area;
import src.modelo.Autor;
import src.modelo.Livro;
import src.modelo.Titulo;
import src.persistencia.AreaDAO;
import src.persistencia.AutorDAO;
import src.persistencia.LivroDAO;

// Cadastro de livros: valida a entrada da tela e grava pelo DAO.
// Entrada inválida vira IllegalArgumentException com a mensagem para o usuário.
public class LivroController {

    private final LivroDAO livroDAO;
    private final AutorDAO autorDAO;
    private final AreaDAO areaDAO;

    public LivroController(LivroDAO livroDAO, AutorDAO autorDAO, AreaDAO areaDAO) {
        this.livroDAO = livroDAO;
        this.autorDAO = autorDAO;
        this.areaDAO = areaDAO;
    }

    public Livro cadastrar(String codigo, String titulo, String autor, String area, String isbn, int prazo,
            boolean exemplarBiblioteca) {
        int numero = validarCodigo(codigo);
        validarTitulo(titulo, prazo);
        if (livroDAO.buscarPorId(numero).isPresent()) {
            throw new IllegalArgumentException("Já existe um livro com o código " + numero + ".");
        }
        Titulo novo = new Titulo(titulo.trim(), limpar(isbn), prazo);
        novo.setAutor(autor(autor));
        novo.setArea(area(area));
        Livro livro = new Livro(numero, novo);
        livro.setExemplarBiblioteca(exemplarBiblioteca);
        return livroDAO.salvar(livro);
    }

    // Altera o livro já gravado, sem criar outro Titulo nem mexer em disponivel.
    // Autor e área trocam de referência, sem renomear o que outros livros usam.
    public Livro editar(String codigo, String titulo, String autor, String area, String isbn, int prazo,
            boolean exemplarBiblioteca) {
        int numero = validarCodigo(codigo);
        validarTitulo(titulo, prazo);
        Livro livro = livroDAO.buscarPorId(numero)
                .orElseThrow(() -> new IllegalArgumentException("Não existe livro com o código " + numero + "."));
        livro.getTitulo().setNome(titulo.trim());
        livro.getTitulo().setIsbn(limpar(isbn));
        livro.getTitulo().setPrazo(prazo);
        livro.getTitulo().setAutor(autor(autor));
        livro.getTitulo().setArea(area(area));
        livro.setExemplarBiblioteca(exemplarBiblioteca);
        return livroDAO.salvar(livro);
    }

    public List<Livro> listar() {
        return livroDAO.listarTodos();
    }

    // Reaproveita o autor com o mesmo nome; campo vazio deixa sem autor.
    private Autor autor(String nome) {
        String texto = limpar(nome);
        return texto.isEmpty() ? null : autorDAO.buscarPorNome(texto).orElseGet(() -> new Autor(texto));
    }

    private Area area(String nome) {
        String texto = limpar(nome);
        return texto.isEmpty() ? null : areaDAO.buscarPorNome(texto).orElseGet(() -> new Area(texto));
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
