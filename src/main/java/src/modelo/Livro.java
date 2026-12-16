package src.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Livro {
	@Id
	int codigo;
	@ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
	Titulo titulo;
	boolean exemplarBiblioteca;
	boolean disponivel = true;

	//Construtor exigido pelo JPA
	protected Livro() {
	}

	public Livro(int codigo, Titulo titulo) {
		this.codigo = codigo;
		this.titulo = titulo;
	}

	public Livro(int codigo) {
		this.codigo = codigo;
		//instância um titulo e o associa ao livro
		titulo = new Titulo(codigo);
	}

	public int getCodigo() {
		return codigo;
	}

	public Titulo getTitulo() {
		return titulo;
	}

	public boolean isExemplarBiblioteca() {
		return exemplarBiblioteca;
	}

	public void setExemplarBiblioteca(boolean exemplarBiblioteca) {
		this.exemplarBiblioteca = exemplarBiblioteca;
	}

	public boolean isDisponivel() {
		return disponivel;
	}

	public void setDisponivel(boolean disponivel) {
		this.disponivel = disponivel;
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
