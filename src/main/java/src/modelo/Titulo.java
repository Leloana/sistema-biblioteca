package src.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Titulo {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
Integer id;
String nome;
String isbn;
int prazo;

//Construtor exigido pelo JPA
protected Titulo() {
}

public Titulo(int codigo)
{
	this.prazo = codigo+1;
}

public Titulo(String nome, String isbn, int prazo) {
	this.nome = nome;
	this.isbn = isbn;
	this.prazo = prazo;
}

public Integer getId() {
	return id;
}

public String getNome() {
	return nome;
}

public void setNome(String nome) {
	this.nome = nome;
}

public String getIsbn() {
	return isbn;
}

public void setIsbn(String isbn) {
	this.isbn = isbn;
}

public int getPrazo() {
	return prazo;
}

public void setPrazo(int prazo) {
	this.prazo = prazo;
}

}