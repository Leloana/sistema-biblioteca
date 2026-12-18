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

import src.controle.LivroController;
import src.modelo.Livro;
import src.modelo.Titulo;

/**
 * Tela de cadastro de livros (#11): formulário, lista e ações.
 * Só mostra dados e repassa as ações; validação e gravação ficam no LivroController.
 */
public class TelaLivros extends JPanel {

    private static final String[] COLUNAS = {"Código", "Título", "Autor", "Área", "ISBN", "Prazo (dias)",
            "Exemplar da biblioteca"};

    private final JTextField campoCodigo = new JTextField(8);
    private final JTextField campoTitulo = new JTextField(30);
    private final JTextField campoAutor = new JTextField(30);
    private final JTextField campoArea = new JTextField(20);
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
                case 0, 5 -> Integer.class;
                case 6 -> Boolean.class;
                default -> String.class;
            };
        }
    };
    private final JTable tabela = new JTable(modelo);

    private final LivroController controller;
    private boolean editando;

    public TelaLivros(LivroController controller) {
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
        painel.setBorder(BorderFactory.createTitledBorder("Livro"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        linha(painel, c, 0, "Código:", campoCodigo);
        linha(painel, c, 1, "Título:", campoTitulo);
        linha(painel, c, 2, "Autor:", campoAutor);
        linha(painel, c, 3, "Área:", campoArea);
        linha(painel, c, 4, "ISBN:", campoIsbn);
        linha(painel, c, 5, "Prazo (dias):", campoPrazo);
        c.gridx = 1;
        c.gridy = 6;
        c.weightx = 1;
        painel.add(campoExemplar, c);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.add(botaoSalvar);
        botoes.add(Box.createHorizontalStrut(8));
        botoes.add(botaoNovo);
        c.gridy = 7;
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
        rolagem.setBorder(BorderFactory.createTitledBorder("Livros cadastrados"));
        return rolagem;
    }

    private void preencherComSelecionado() {
        int linha = tabela.convertRowIndexToModel(tabela.getSelectedRow());
        campoCodigo.setText(String.valueOf(modelo.getValueAt(linha, 0)));
        campoTitulo.setText((String) modelo.getValueAt(linha, 1));
        campoAutor.setText((String) modelo.getValueAt(linha, 2));
        campoArea.setText((String) modelo.getValueAt(linha, 3));
        campoIsbn.setText((String) modelo.getValueAt(linha, 4));
        campoPrazo.setValue(modelo.getValueAt(linha, 5));
        campoExemplar.setSelected((Boolean) modelo.getValueAt(linha, 6));
        editando = true;
        campoCodigo.setEditable(false);
    }

    private void salvar() {
        String codigo = campoCodigo.getText();
        String titulo = campoTitulo.getText();
        String autor = campoAutor.getText();
        String area = campoArea.getText();
        String isbn = campoIsbn.getText();
        int prazo = (Integer) campoPrazo.getValue();
        boolean exemplar = campoExemplar.isSelected();
        try {
            if (editando) {
                controller.editar(codigo, titulo, autor, area, isbn, prazo, exemplar);
            } else {
                controller.cadastrar(codigo, titulo, autor, area, isbn, prazo, exemplar);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cadastro de livros", JOptionPane.WARNING_MESSAGE);
            return;
        }
        atualizarLista();
        limpar();
    }

    private void atualizarLista() {
        modelo.setRowCount(0);
        for (Livro livro : controller.listar()) {
            Titulo t = livro.getTitulo();
            modelo.addRow(new Object[] {livro.getCodigo(), t.getNome(), Nomes.de(t.getAutor()), Nomes.de(t.getArea()),
                    t.getIsbn(), livro.verPrazo(), livro.isExemplarBiblioteca()});
        }
    }

    /** Volta o formulário para um livro novo. */
    private void limpar() {
        campoCodigo.setText("");
        campoTitulo.setText("");
        campoAutor.setText("");
        campoArea.setText("");
        campoIsbn.setText("");
        campoPrazo.setValue(7);
        campoExemplar.setSelected(false);
        campoCodigo.setEditable(true);
        editando = false;
        tabela.clearSelection();
        campoCodigo.requestFocusInWindow();
    }
}
