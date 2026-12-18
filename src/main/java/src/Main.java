package src;

import javax.swing.SwingUtilities;

import src.controle.AlunoController;
import src.controle.LivroController;
import src.persistencia.JpaAlunoDAO;
import src.persistencia.JpaLivroDAO;
import src.visao.JanelaPrincipal;
import src.visao.TelaAlunos;
import src.visao.TelaLivros;

// Monta as peças (DAO, controlador e tela) e abre a janela principal.
public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			JanelaPrincipal janela = new JanelaPrincipal();
			janela.adicionarTela("Livros", new TelaLivros(new LivroController(new JpaLivroDAO())),
					JanelaPrincipal.Menu.CADASTROS);
			janela.adicionarTela("Alunos", new TelaAlunos(new AlunoController(new JpaAlunoDAO())),
					JanelaPrincipal.Menu.CADASTROS);
			janela.setVisible(true);
		});
	}

}
