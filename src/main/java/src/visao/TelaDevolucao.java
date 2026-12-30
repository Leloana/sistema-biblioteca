package src.visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import src.controle.Devolucao;
import src.controle.DevolucaoController;
import src.modelo.Aluno;
import src.modelo.Debito;
import src.modelo.Emprestimo;
import src.modelo.Item;

/**
 * Tela do caso de uso Devolver Livro (#9): junta os livros entregues e dá baixa.
 * As verificações e o cálculo do débito ficam no DevolucaoController e no modelo.
 */
public class TelaDevolucao extends JPanel {

    private static final String[] COLUNAS = {"Código", "Título", "Aluno", "RA", "Devolver até"};
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale BRASIL = Locale.of("pt", "BR");

    private final JTextField campoLivro = new JTextField(8);
    private final JButton botaoAdicionar = new JButton("Adicionar livro");
    private final JButton botaoRemover = new JButton("Remover selecionado");

    private final JButton botaoDevolver = new JButton("Devolver");
    private final JButton botaoLimpar = new JButton("Limpar");

    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    private final DevolucaoController controller;

    public TelaDevolucao(DevolucaoController controller) {
        super(new BorderLayout(0, 8));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.setBorder(BorderFactory.createTitledBorder("Livro entregue"));
        topo.add(new JLabel("Código:"));
        topo.add(campoLivro);
        topo.add(botaoAdicionar);
        topo.add(botaoRemover);
        add(topo, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createTitledBorder("Livros da devolução"));
        add(rolagem, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.add(botaoLimpar);
        acoes.add(botaoDevolver);
        add(acoes, BorderLayout.SOUTH);

        campoLivro.addActionListener(e -> tentar(this::adicionarLivro));
        botaoAdicionar.addActionListener(e -> tentar(this::adicionarLivro));
        botaoRemover.addActionListener(e -> removerLivro());
        botaoDevolver.addActionListener(e -> tentar(this::devolver));
        botaoLimpar.addActionListener(e -> limpar());
        limpar();
    }

    // Passos 2 e 3.1: cada livro entra na lista com o aluno e a data prevista do empréstimo
    private void adicionarLivro() {
        String texto = campoLivro.getText().trim();
        Emprestimo emprestimo = controller.verificarLivro(texto);
        int codigo = Integer.parseInt(texto);
        if (codigos().contains(codigo)) {
            throw new IllegalArgumentException("O livro " + codigo + " já está na lista.");
        }
        Item item = itemEmAberto(emprestimo, codigo);
        Aluno aluno = emprestimo.getAluno();
        modelo.addRow(new Object[] {codigo, item.getLivro().getTitulo().getNome(), aluno.getNome(), aluno.getRa(),
                item.getDataPrevista().format(DATA)});
        botaoDevolver.setEnabled(true);
        campoLivro.setText("");
        campoLivro.requestFocusInWindow();
    }

    private static Item itemEmAberto(Emprestimo emprestimo, int codigo) {
        for (Item item : emprestimo.getItens()) {
            if (!item.isDevolvido() && item.getLivro().getCodigo() == codigo) {
                return item;
            }
        }
        throw new IllegalArgumentException("O livro " + codigo + " não está emprestado.");
    }

    private void removerLivro() {
        if (tabela.getSelectedRow() >= 0) {
            modelo.removeRow(tabela.getSelectedRow());
            botaoDevolver.setEnabled(modelo.getRowCount() > 0);
        }
    }

    // Passo 6: a lista com os alunos fica na tela enquanto o comprovante está aberto
    private void devolver() {
        Devolucao devolucao = controller.devolver(codigos(), LocalDate.now());
        JOptionPane.showMessageDialog(this, comprovante(devolucao), "Devolução gravada",
                JOptionPane.INFORMATION_MESSAGE);
        limpar();
    }

    private List<Integer> codigos() {
        List<Integer> codigos = new ArrayList<>();
        for (int linha = 0; linha < modelo.getRowCount(); linha++) {
            codigos.add((Integer) modelo.getValueAt(linha, 0));
        }
        return codigos;
    }

    /** Passo 6 do caso de uso: livros, dias de atraso e débito gerado. */
    static String comprovante(Devolucao devolucao) {
        StringBuilder texto = new StringBuilder("Livros devolvidos:");
        for (Item item : devolucao.itens()) {
            int dias = item.diasAtraso();
            texto.append("\n- ").append(item.getLivro().getCodigo()).append(", ")
                    .append(item.getLivro().getTitulo().getNome()).append(": ")
                    .append(dias == 0 ? "no prazo" : dias + (dias == 1 ? " dia" : " dias") + " de atraso");
        }
        if (devolucao.debitos().isEmpty()) {
            texto.append("\n\nSem débito.");
        }
        for (Debito debito : devolucao.debitos()) {
            texto.append("\n\nDébito de ").append(String.format(BRASIL, "R$ %.2f", debito.getValor()))
                    .append(" para ").append(debito.getAluno().getNome())
                    .append(" (RA ").append(debito.getAluno().getRa()).append(')');
        }
        return texto.toString();
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Devolução", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpar() {
        campoLivro.setText("");
        modelo.setRowCount(0);
        botaoDevolver.setEnabled(false);
        campoLivro.requestFocusInWindow();
    }
}
