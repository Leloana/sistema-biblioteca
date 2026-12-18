package src.visao;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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

import src.controle.EmprestimoController;
import src.modelo.Aluno;
import src.modelo.Emprestimo;
import src.modelo.Item;
import src.modelo.Livro;
import src.modelo.Titulo;

/**
 * Tela do caso de uso Emprestar Livro (#12): identifica o aluno, junta os livros e empresta.
 * As verificações ficam no EmprestimoController.
 */
public class TelaEmprestimo extends JPanel {

    private static final String[] COLUNAS = {"Código", "Título", "Autor", "Área", "ISBN", "Prazo (dias)"};
    private static final String SEM_ALUNO = "Nenhum aluno selecionado";
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JTextField campoRa = new JTextField(12);
    private final JButton botaoBuscar = new JButton("Buscar aluno");
    private final JLabel nomeAluno = new JLabel(SEM_ALUNO);

    private final JTextField campoLivro = new JTextField(8);
    private final JButton botaoAdicionar = new JButton("Adicionar livro");
    private final JButton botaoRemover = new JButton("Remover selecionado");

    private final JButton botaoEmprestar = new JButton("Emprestar");
    private final JButton botaoLimpar = new JButton("Limpar");

    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    private final EmprestimoController controller;
    private String raSelecionado;

    public TelaEmprestimo(EmprestimoController controller) {
        super(new BorderLayout(0, 8));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.add(faixa("Aluno", new JLabel("RA:"), campoRa, botaoBuscar, nomeAluno));
        topo.add(faixa("Livro", new JLabel("Código:"), campoLivro, botaoAdicionar, botaoRemover));
        add(topo, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createTitledBorder("Livros do empréstimo"));
        add(rolagem, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.add(botaoLimpar);
        acoes.add(botaoEmprestar);
        add(acoes, BorderLayout.SOUTH);

        campoRa.addActionListener(e -> tentar(this::buscarAluno));
        botaoBuscar.addActionListener(e -> tentar(this::buscarAluno));
        campoLivro.addActionListener(e -> tentar(this::adicionarLivro));
        botaoAdicionar.addActionListener(e -> tentar(this::adicionarLivro));
        botaoRemover.addActionListener(e -> removerLivro());
        botaoEmprestar.addActionListener(e -> tentar(this::emprestar));
        botaoLimpar.addActionListener(e -> limpar());
        limpar();
    }

    private static JPanel faixa(String titulo, Component... componentes) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painel.setBorder(BorderFactory.createTitledBorder(titulo));
        for (Component componente : componentes) {
            painel.add(componente);
        }
        return painel;
    }

    private void buscarAluno() {
        selecionar(null);
        selecionar(controller.verificarAluno(campoRa.getText()));
        campoLivro.requestFocusInWindow();
    }

    private void selecionar(Aluno aluno) {
        raSelecionado = aluno == null ? null : aluno.getRa();
        nomeAluno.setText(aluno == null ? SEM_ALUNO : aluno.getNome() + " (RA " + aluno.getRa() + ")");
        botaoEmprestar.setEnabled(aluno != null);
    }

    private void adicionarLivro() {
        Livro livro = controller.verificarLivro(campoLivro.getText());
        if (codigos().contains(livro.getCodigo())) {
            throw new IllegalArgumentException("O livro " + livro.getCodigo() + " já está na lista.");
        }
        Titulo t = livro.getTitulo();
        modelo.addRow(new Object[] {livro.getCodigo(), t.getNome(), Nomes.de(t.getAutor()), Nomes.de(t.getArea()),
                t.getIsbn(), livro.verPrazo()});
        campoLivro.setText("");
        campoLivro.requestFocusInWindow();
    }

    private void removerLivro() {
        if (tabela.getSelectedRow() >= 0) {
            modelo.removeRow(tabela.getSelectedRow());
        }
    }

    private void emprestar() {
        Emprestimo emprestimo = controller.emprestar(raSelecionado, codigos());
        limpar();
        JOptionPane.showMessageDialog(this, comprovante(emprestimo), "Empréstimo gravado",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private List<Integer> codigos() {
        List<Integer> codigos = new ArrayList<>();
        for (int linha = 0; linha < modelo.getRowCount(); linha++) {
            codigos.add((Integer) modelo.getValueAt(linha, 0));
        }
        return codigos;
    }

    /** Passo 9 do caso de uso: os dados do empréstimo gravado. */
    static String comprovante(Emprestimo emprestimo) {
        StringBuilder texto = new StringBuilder();
        texto.append("Empréstimo nº ").append(emprestimo.getId()).append('\n');
        texto.append("Aluno: ").append(emprestimo.getAluno().getNome())
                .append(" (RA ").append(emprestimo.getAluno().getRa()).append(")\n");
        texto.append("Data: ").append(emprestimo.getDataEmprestimo().format(DATA)).append('\n');
        texto.append("Devolver até: ").append(emprestimo.getDataPrevista().format(DATA)).append("\n\nLivros:");
        for (Item item : emprestimo.getItens()) {
            texto.append("\n- ").append(item.getLivro().getCodigo()).append(", ")
                    .append(item.getLivro().getTitulo().getNome());
        }
        return texto.toString();
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Empréstimo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpar() {
        campoRa.setText("");
        campoLivro.setText("");
        modelo.setRowCount(0);
        selecionar(null);
        campoRa.requestFocusInWindow();
    }
}
