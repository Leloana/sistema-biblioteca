package src.controle;

import java.util.List;

import src.modelo.Aluno;
import src.persistencia.AlunoDAO;

// Cadastro de alunos: valida a entrada da tela e grava pelo DAO.
// Entrada inválida vira IllegalArgumentException com a mensagem para o usuário.
public class AlunoController {

    private final AlunoDAO alunoDAO;

    public AlunoController(AlunoDAO alunoDAO) {
        this.alunoDAO = alunoDAO;
    }

    public Aluno cadastrar(String ra, String nome) {
        String numero = validarRa(ra);
        validarNome(nome);
        if (alunoDAO.buscarPorId(numero).isPresent()) {
            throw new IllegalArgumentException("Já existe um aluno com o RA " + numero + ".");
        }
        return alunoDAO.salvar(new Aluno(numero, nome.trim()));
    }

    // Altera o nome do aluno já gravado. O RA é a chave e não muda.
    public Aluno editar(String ra, String nome) {
        String numero = validarRa(ra);
        validarNome(nome);
        Aluno aluno = alunoDAO.buscarPorId(numero)
                .orElseThrow(() -> new IllegalArgumentException("Não existe aluno com o RA " + numero + "."));
        aluno.setNome(nome.trim());
        return alunoDAO.salvar(aluno);
    }

    public List<Aluno> listar() {
        return alunoDAO.listarTodos();
    }

    // O RA precisa ser só números: o Aluno.verificaDebito do Codigo2 converte o RA para int.
    private static String validarRa(String ra) {
        String texto = limpar(ra);
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Informe o RA do aluno.");
        }
        if (!texto.matches("\\d+")) {
            throw new IllegalArgumentException("O RA deve ter só números.");
        }
        return texto;
    }

    private static void validarNome(String nome) {
        if (limpar(nome).isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do aluno.");
        }
    }

    private static String limpar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
