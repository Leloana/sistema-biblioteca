package src.modelo;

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

public boolean verficaAluno()
{   //Se o RA é null é retorna erro - método aleatório
	if(this.RA.equals("10"))
	 return false;
else
	return true;
}

public boolean verificaDebito()
{       //instancia um objeto débito
        Debito debito = new Debito( Integer.parseInt(this.RA)); 
	return debito.verificaDebito();
}

//Metodo que delega a funcionalidade de emprestar para a classe emprestimo
public boolean emprestar(List<Livro> livros)
{   Emprestimo emprestimo = new Emprestimo();
	return emprestimo.emprestar(livros);
}
}
