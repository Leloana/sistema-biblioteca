package src.visao;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * Janela principal do sistema. Cada funcionalidade é uma tela (JPanel)
 * registrada com {@link #adicionarTela} e aberta pelo menu.
 */
public class JanelaPrincipal extends JFrame {

    public static final String INICIO = "inicio";

    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final JMenu menuCadastros = new JMenu("Cadastros");
    private final JMenu menuEmprestimos = new JMenu("Empréstimos");

    public JanelaPrincipal() {
        super("Sistema de Biblioteca");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JMenuBar barra = new JMenuBar();
        barra.add(menuCadastros);
        barra.add(menuEmprestimos);
        setJMenuBar(barra);

        conteudo.add(telaInicial(), INICIO);
        add(conteudo, BorderLayout.CENTER);
    }

    /** Registra uma tela e cria o item de menu que abre ela. */
    public void adicionarTela(String nome, JPanel tela, Menu menu) {
        conteudo.add(tela, nome);
        JMenuItem item = new JMenuItem(nome);
        item.addActionListener(e -> mostrar(nome));
        (menu == Menu.CADASTROS ? menuCadastros : menuEmprestimos).add(item);
    }

    public void mostrar(String nome) {
        cartoes.show(conteudo, nome);
    }

    private JPanel telaInicial() {
        JPanel painel = new JPanel(new BorderLayout());
        JLabel titulo = new JLabel("Sistema de Biblioteca", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        JLabel dica = new JLabel("Escolha uma opção no menu.", SwingConstants.CENTER);
        dica.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(titulo, BorderLayout.CENTER);
        centro.add(dica, BorderLayout.SOUTH);
        painel.add(centro, BorderLayout.CENTER);
        return painel;
    }

    /** Menus onde uma tela pode ser pendurada. */
    public enum Menu { CADASTROS, EMPRESTIMOS }
}
