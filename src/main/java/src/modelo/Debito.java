package src.modelo;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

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

	//Construtor exigido pelo JPA
	protected Debito() {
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

	//true quando o débito não impede um novo empréstimo
	public boolean verificaDebito() {
		return pago;
	}

}
