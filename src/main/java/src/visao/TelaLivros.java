package src.visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Tela de cadastro de livros (#11): formulário, lista e ações.
 * Só mostra dados e repassa as ações; validação e gravação ficam no controlador.
 */
public class TelaLivros extends JPanel {

    private static final String[] COLUNAS = {"Código", "Título", "ISBN", "Prazo (dias)", "Exemplar da biblioteca"};

    private final JTextField campoCodigo = new JTextField(8);
    private final JTextField campoTitulo = new JTextField(30);
    private final JTextField campoIsbn = new JTextField(15);
    private final JSpinner campoPrazo = new JSpinner(new SpinnerNumberModel(7, 1, 365, 1));
    private final JCheckBox campoExemplar = new JCheckBox("Exemplar da biblioteca (não sai emprestado)");

    private final JButton botaoSalvar = new JButton("Salvar");
    private final JButton botaoNovo = new JButton("Novo");

    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int coluna) {
            return switch (coluna) {
                case 0, 3 -> Integer.class;
                case 4 -> Boolean.class;
                default -> String.class;
            };
        }
    };
    private final JTable tabela = new JTable(modelo);

    private boolean editando;

    public TelaLivros() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(formulario(), BorderLayout.NORTH);
        add(lista(), BorderLayout.CENTER);
        botaoNovo.addActionListener(e -> limpar());
        limpar();
    }

    private JPanel formulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Livro"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        linha(painel, c, 0, "Código:", campoCodigo);
        linha(painel, c, 1, "Título:", campoTitulo);
        linha(painel, c, 2, "ISBN:", campoIsbn);
        linha(painel, c, 3, "Prazo (dias):", campoPrazo);
        c.gridx = 1;
        c.gridy = 4;
        c.weightx = 1;
        painel.add(campoExemplar, c);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.add(botaoSalvar);
        botoes.add(javax.swing.Box.createHorizontalStrut(8));
        botoes.add(botaoNovo);
        c.gridy = 5;
        painel.add(botoes, c);
        return painel;
    }

    private static void linha(JPanel painel, GridBagConstraints c, int y, String rotulo, java.awt.Component campo) {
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
        rolagem.setBorder(BorderFactory.createTitledBorder("Livros cadastrados"));
        return rolagem;
    }

    private void preencherComSelecionado() {
        int linha = tabela.convertRowIndexToModel(tabela.getSelectedRow());
        campoCodigo.setText(String.valueOf(modelo.getValueAt(linha, 0)));
        campoTitulo.setText((String) modelo.getValueAt(linha, 1));
        campoIsbn.setText((String) modelo.getValueAt(linha, 2));
        campoPrazo.setValue(modelo.getValueAt(linha, 3));
        campoExemplar.setSelected((Boolean) modelo.getValueAt(linha, 4));
        editando = true;
        campoCodigo.setEditable(false);
    }

    /** Volta o formulário para um livro novo. */
    public void limpar() {
        campoCodigo.setText("");
        campoTitulo.setText("");
        campoIsbn.setText("");
        campoPrazo.setValue(7);
        campoExemplar.setSelected(false);
        campoCodigo.setEditable(true);
        editando = false;
        tabela.clearSelection();
        campoCodigo.requestFocusInWindow();
    }

    /** Ação do botão Salvar; o controlador lê os campos pelos getters. */
    public void aoSalvar(Consumer<TelaLivros> acao) {
        botaoSalvar.addActionListener(e -> acao.accept(this));
    }

    public void limparLista() {
        modelo.setRowCount(0);
    }

    public void adicionarNaLista(int codigo, String titulo, String isbn, int prazo, boolean exemplar) {
        modelo.addRow(new Object[] {codigo, titulo, isbn, prazo, exemplar});
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Cadastro de livros", JOptionPane.WARNING_MESSAGE);
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Cadastro de livros", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Texto do campo código, sem espaços; o controlador valida se é número. */
    public String getCodigo() {
        return campoCodigo.getText().trim();
    }

    public String getTitulo() {
        return campoTitulo.getText().trim();
    }

    public String getIsbn() {
        return campoIsbn.getText().trim();
    }

    public int getPrazo() {
        return (Integer) campoPrazo.getValue();
    }

    public boolean isExemplarBiblioteca() {
        return campoExemplar.isSelected();
    }

    /** true quando o formulário veio de um livro da lista (edição), false para livro novo. */
    public boolean isEditando() {
        return editando;
    }
}
