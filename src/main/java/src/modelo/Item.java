package src.modelo;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
public class Item {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Integer id;
    //Cada Item tem um livro associado
	@ManyToOne
	Livro livro;
	//Data em que o livro deve voltar (no Codigo2 se chamava dataDevolucao)
	@Temporal(TemporalType.DATE)
    Date dataPrevista;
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

	public Date getDataPrevista() {
		return dataPrevista;
	}

	public void setDataPrevista(Date dataPrevista) {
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
	
	//Metodo para calcular a data de Devolucao de cada Item
	public Date calculaDataDevolucao(Date data)
	{  dataPrevista=data;
	   Calendar calendar = Calendar.getInstance();
	   calendar.setTime(data);
	   calendar.add(Calendar.DATE, livro.verPrazo());
           dataPrevista = calendar.getTime();
	   return dataPrevista;
	}

}
