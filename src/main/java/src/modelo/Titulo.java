package src.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Titulo {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
Integer id;
String nome;
String isbn;
int prazo;
//Autor e área são compartilhados entre títulos; os novos são gravados junto com o título
@ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
Autor autor;
@ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
Area area;

//Construtor exigido pelo JPA
protected Titulo() {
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

public Autor getAutor() {
	return autor;
}

public void setAutor(Autor autor) {
	this.autor = autor;
}

public Area getArea() {
	return area;
}

public void setArea(Area area) {
	this.area = area;
}

}