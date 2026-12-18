package src;

import javax.swing.SwingUtilities;

import src.controle.AlunoController;
import src.controle.EmprestimoController;
import src.controle.LivroController;
import src.persistencia.AlunoDAO;
import src.persistencia.JpaAlunoDAO;
import src.persistencia.JpaAreaDAO;
import src.persistencia.JpaAutorDAO;
import src.persistencia.JpaDebitoDAO;
import src.persistencia.JpaEmprestimoDAO;
import src.persistencia.JpaLivroDAO;
import src.persistencia.LivroDAO;
import src.visao.JanelaPrincipal;
import src.visao.TelaAlunos;
import src.visao.TelaEmprestimo;
import src.visao.TelaLivros;

// Monta as peças (DAO, controlador e tela) e abre a janela principal.
public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			LivroDAO livroDAO = new JpaLivroDAO();
			AlunoDAO alunoDAO = new JpaAlunoDAO();
			EmprestimoController emprestimos = new EmprestimoController(alunoDAO, livroDAO,
					new JpaDebitoDAO(), new JpaEmprestimoDAO());

			JanelaPrincipal janela = new JanelaPrincipal();
			janela.adicionarTela("Livros", new TelaLivros(new LivroController(livroDAO, new JpaAutorDAO(), new JpaAreaDAO())),
					JanelaPrincipal.Menu.CADASTROS);
			janela.adicionarTela("Alunos", new TelaAlunos(new AlunoController(alunoDAO)),
					JanelaPrincipal.Menu.CADASTROS);
			janela.adicionarTela("Emprestar livro", new TelaEmprestimo(emprestimos),
					JanelaPrincipal.Menu.EMPRESTIMOS);
			janela.setVisible(true);
		});
	}

}
