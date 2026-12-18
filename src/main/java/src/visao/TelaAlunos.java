package src.visao;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import src.controle.AlunoController;
import src.modelo.Aluno;

/**
 * Tela de cadastro de alunos (#8): formulário, lista e ações.
 * Só mostra dados e repassa as ações; validação e gravação ficam no AlunoController.
 */
public class TelaAlunos extends JPanel {

    private static final String[] COLUNAS = {"RA", "Nome"};

    private final JTextField campoRa = new JTextField(12);
    private final JTextField campoNome = new JTextField(30);

    private final JButton botaoSalvar = new JButton("Salvar");
    private final JButton botaoNovo = new JButton("Novo");

    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    private final AlunoController controller;
    private boolean editando;

    public TelaAlunos(AlunoController controller) {
        super(new BorderLayout(0, 8));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(formulario(), BorderLayout.NORTH);
        add(lista(), BorderLayout.CENTER);
        botaoSalvar.addActionListener(e -> salvar());
        botaoNovo.addActionListener(e -> limpar());
        atualizarLista();
        limpar();
    }

    private JPanel formulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Aluno"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        linha(painel, c, 0, "RA:", campoRa);
        linha(painel, c, 1, "Nome:", campoNome);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.add(botaoSalvar);
        botoes.add(Box.createHorizontalStrut(8));
        botoes.add(botaoNovo);
        c.gridx = 1;
        c.gridy = 2;
        painel.add(botoes, c);
        return painel;
    }

    private static void linha(JPanel painel, GridBagConstraints c, int y, String rotulo, Component campo) {
        c.gridx = 0;
        c.gridy = y;
        painel.add(new JLabel(rotulo), c);
        c.gridx = 1;
        c.weightx = 1;
        painel.add(campo, c);
        c.weightx = 0;
    }

    private JScrollPane lista() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                preencherComSelecionado();
            }
        });
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createTitledBorder("Alunos cadastrados"));
        return rolagem;
    }

    private void preencherComSelecionado() {
        int linha = tabela.convertRowIndexToModel(tabela.getSelectedRow());
        campoRa.setText((String) modelo.getValueAt(linha, 0));
        campoNome.setText((String) modelo.getValueAt(linha, 1));
        editando = true;
        campoRa.setEditable(false);
    }

    private void salvar() {
        try {
            if (editando) {
                controller.editar(campoRa.getText(), campoNome.getText());
            } else {
                controller.cadastrar(campoRa.getText(), campoNome.getText());
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cadastro de alunos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        atualizarLista();
        limpar();
    }

    private void atualizarLista() {
        modelo.setRowCount(0);
        for (Aluno aluno : controller.listar()) {
            modelo.addRow(new Object[] {aluno.getRa(), aluno.getNome()});
        }
    }

    /** Volta o formulário para um aluno novo. */
    private void limpar() {
        campoRa.setText("");
        campoNome.setText("");
        campoRa.setEditable(true);
        editando = false;
        tabela.clearSelection();
        campoRa.requestFocusInWindow();
    }
}
