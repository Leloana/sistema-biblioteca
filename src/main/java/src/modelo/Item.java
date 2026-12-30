package src.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Item {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Integer id;
    //Cada Item tem um livro associado, gravado junto para atualizar o disponivel na mesma transação
	@ManyToOne(cascade = CascadeType.MERGE)
	Livro livro;
	//Data em que o livro deve voltar (no Codigo2 se chamava dataDevolucao)
	LocalDate dataPrevista;
	//Data em que o livro voltou de fato; null enquanto não foi devolvido
	LocalDate dataDevolucao;

	//Construtor exigido pelo JPA
	protected Item() {
	}
    
    //Quando um item é criado, um livro é associado a ele
	public Item(Livro livro) {
		super();
		this.livro = livro;
		
	}


	public Integer getId() {
		return id;
	}

	public LocalDate getDataPrevista() {
		return dataPrevista;
	}

	public void setDataPrevista(LocalDate dataPrevista) {
		this.dataPrevista = dataPrevista;
	}

	public LocalDate getDataDevolucao() {
		return dataDevolucao;
	}

	public void setDataDevolucao(LocalDate dataDevolucao) {
		this.dataDevolucao = dataDevolucao;
	}

	public boolean isDevolvido() {
		return dataDevolucao != null;
	}
	
	public Livro getLivro() {
		return livro;
	}

	public void setLivro(Livro livro) {
		this.livro = livro;
	}
	
	//Data em que este livro deveria voltar, contando só o prazo dele
	public LocalDate calculaDataDevolucao(LocalDate data) {
		return data.plusDays(livro.verPrazo());
	}

	//Baixa do item: grava a data em que o livro voltou e libera o livro para novo empréstimo
	public void devolver(LocalDate data) {
		if (isDevolvido()) {
			throw new IllegalStateException("O livro " + livro.getCodigo() + " já foi devolvido");
		}
		dataDevolucao = data;
		livro.setDisponivel(true);
	}

	//Dias entre a data prevista e a de devolução; devolver no dia previsto não é atraso
	public int diasAtraso() {
		if (!isDevolvido() || !dataDevolucao.isAfter(dataPrevista)) {
			return 0;
		}
		return (int) ChronoUnit.DAYS.between(dataPrevista, dataDevolucao);
	}

}
