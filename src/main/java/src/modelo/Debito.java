package src.modelo;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

@Entity
public class Debito {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Integer id;
	@ManyToOne
	Aluno aluno;
	double valor;
	LocalDate data;
	//Débito quitado não bloqueia novos empréstimos
	boolean pago;
	@Transient
	int codigoAluno;

	//Construtor exigido pelo JPA
	protected Debito() {
	}

	public Debito(int aluno){
		this.codigoAluno =aluno;
	}

	public Debito(Aluno aluno, double valor, LocalDate data) {
		this.aluno = aluno;
		this.valor = valor;
		this.data = data;
	}

	public Integer getId() {
		return id;
	}

	public Aluno getAluno() {
		return aluno;
	}

	public double getValor() {
		return valor;
	}

	public LocalDate getData() {
		return data;
	}

	public boolean isPago() {
		return pago;
	}

	public void setPago(boolean pago) {
		this.pago = pago;
	}
	
	public boolean verificaDebito()
	{
	//codigo aleatorio para definir se o aluno tem débito
	//é necessário fazer a verificação de forma persistente
	if(this.codigoAluno == 4)
		 return false;
	 else
		return true;
	}

}