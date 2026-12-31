package src.modelo;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Aluno {
@Id
@Column(name = "ra")
String RA;
String nome;

//Construtor exigido pelo JPA
protected Aluno() {
}

public Aluno(String ra) {
	super();
	//precisa ir no banco e criar o aluno
	this.RA = ra;
	
}

public Aluno(String ra, String nome) {
	this(ra);
	this.nome = nome;
}

public String getRa() {
	return RA;
}

public String getNome() {
	return nome;
}

public void setNome(String nome) {
	this.nome = nome;
}

//Recebe os débitos do aluno, buscados pelo controlador, e diz se ele está sem pendência
public boolean verificaDebito(List<Debito> debitos) {
	for (Debito debito : debitos) {
		if (!debito.verificaDebito()) {
			return false;
		}
	}
	return true;
}

//Metodo que delega a funcionalidade de emprestar para a classe emprestimo
public Emprestimo emprestar(List<Livro> livros, LocalDate data) {
	Emprestimo emprestimo = new Emprestimo(this, data);
	emprestimo.emprestar(livros);
	return emprestimo;
}
}
