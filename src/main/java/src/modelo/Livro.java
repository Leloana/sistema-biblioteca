package src.modelo;

public class Livro {
	int codigo;
	Titulo titulo;

	public Livro(int codigo) {
		this.codigo = codigo;
		//instância um titulo e o associa ao livro
		titulo = new Titulo(codigo);
	}

	public int verPrazo() {
		return titulo.getPrazo();
	}

	//Verifica se o livro é exemplar da biblioteca (não pode ser emprestado)
	//ainda sem regra: a verificação entra no caso de uso Emprestar Livro
	public boolean verificaLivro() {
		return false;
	}
}
