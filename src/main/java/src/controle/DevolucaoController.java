package src.controle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import src.modelo.Debito;
import src.modelo.Emprestimo;
import src.modelo.Item;
import src.persistencia.DebitoDAO;
import src.persistencia.EmprestimoDAO;
import src.persistencia.LivroDAO;

// Caso de uso Devolver Livro (docs/devolver-livro.md).
// O controlador busca e grava pelo DAO; a baixa, o atraso e o débito ficam no modelo.
public class DevolucaoController {

    // Multa por dia de atraso, por livro
    public static final double MULTA_POR_DIA = 1.0;

    private final LivroDAO livroDAO;
    private final EmprestimoDAO emprestimoDAO;
    private final DebitoDAO debitoDAO;

    public DevolucaoController(LivroDAO livroDAO, EmprestimoDAO emprestimoDAO, DebitoDAO debitoDAO) {
        this.livroDAO = livroDAO;
        this.emprestimoDAO = emprestimoDAO;
        this.debitoDAO = debitoDAO;
    }

    // Passos 2 e 3.1: a tela chama para cada livro, e um livro recusado não derruba os outros.
    public Emprestimo verificarLivro(String codigo) {
        try {
            return buscarEmprestimo(Integer.parseInt(codigo == null ? "" : codigo.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe o código do livro, um número inteiro.");
        }
    }

    // Passos 3.2 a 5. Confere todos os livros antes de mudar qualquer coisa:
    // se um falhar, nada é gravado.
    public Devolucao devolver(List<Integer> codigos, LocalDate data) {
        if (codigos.isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um livro.");
        }
        // Livros do mesmo empréstimo usam o mesmo objeto Emprestimo
        Map<Integer, Emprestimo> emprestimos = new LinkedHashMap<>();
        Map<Integer, Integer> emprestimoDoLivro = new LinkedHashMap<>();
        for (int codigo : codigos) {
            if (emprestimoDoLivro.containsKey(codigo)) {
                throw new IllegalArgumentException("O livro " + codigo + " está repetido.");
            }
            Emprestimo emprestimo = buscarEmprestimo(codigo);
            emprestimos.putIfAbsent(emprestimo.getId(), emprestimo);
            emprestimoDoLivro.put(codigo, emprestimo.getId());
        }

        Map<Integer, List<Item>> devolvidos = new LinkedHashMap<>();
        emprestimoDoLivro.forEach((codigo, id) -> devolvidos
                .computeIfAbsent(id, k -> new ArrayList<>())
                .add(emprestimos.get(id).devolver(codigo, data)));

        List<Item> itens = new ArrayList<>();
        List<Debito> debitos = new ArrayList<>();
        devolvidos.forEach((id, itensDoEmprestimo) -> {
            Emprestimo emprestimo = emprestimos.get(id);
            Optional<Debito> debito = emprestimo.gerarDebito(itensDoEmprestimo, MULTA_POR_DIA);
            emprestimoDAO.salvar(emprestimo);
            debito.ifPresent(d -> debitos.add(debitoDAO.salvar(d)));
            itens.addAll(itensDoEmprestimo);
        });
        return new Devolucao(itens, debitos);
    }

    // Fluxos 3.a e 3.b
    private Emprestimo buscarEmprestimo(int codigo) {
        if (livroDAO.buscarPorId(codigo).isEmpty()) {
            throw new IllegalArgumentException("O livro " + codigo + " não está cadastrado.");
        }
        return emprestimoDAO.buscarEmAbertoPorLivro(codigo)
                .orElseThrow(() -> new IllegalArgumentException("O livro " + codigo + " não está emprestado."));
    }
}
