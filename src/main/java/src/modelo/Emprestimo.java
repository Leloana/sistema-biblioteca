package src.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Emprestimo {

	//A partir do terceiro livro, cada um soma dias extras ao prazo
	private static final int LIVROS_SEM_ACRESCIMO = 2;
	private static final int DIAS_POR_LIVRO_EXTRA = 2;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Integer id;
	@ManyToOne
	Aluno aluno;
	LocalDate dataEmprestimo;
	LocalDate dataPrevista;
	//Cada emprestimo tem um conjunto de itens
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "emprestimo_id")
	List<Item> item = new ArrayList<Item>();

	//Construtor exigido pelo JPA
	protected Emprestimo() {
	}

	public Emprestimo(Aluno aluno, LocalDate dataEmprestimo) {
		this.aluno = aluno;
		this.dataEmprestimo = dataEmprestimo;
	}

	public Integer getId() {
		return id;
	}

	public Aluno getAluno() {
		return aluno;
	}

	public LocalDate getDataEmprestimo() {
		return dataEmprestimo;
	}

	public LocalDate getDataPrevista() {
		return dataPrevista;
	}

	public List<Item> getItens() {
		return item;
	}

	//Cria um item para cada livro, que deixa de estar disponível, e calcula a data de devolução
	public void emprestar(List<Livro> livros) {
		for (Livro livro : livros) {
			item.add(new Item(livro));
			livro.setDisponivel(false);
		}
		calculaDataDevolucao();
	}

	//Devolver Livro (Figura 9.22): o empréstimo acha o item do livro e delega a baixa a ele
	public Item devolver(int codigoLivro, LocalDate data) {
		for (Item i : item) {
			if (!i.isDevolvido() && i.getLivro().getCodigo() == codigoLivro) {
				i.devolver(data);
				return i;
			}
		}
		throw new IllegalArgumentException("O livro " + codigoLivro + " não está em aberto neste empréstimo");
	}

	//Soma o atraso dos itens devolvidos juntos e cria um único débito; sem atraso, não há débito
	public Optional<Debito> gerarDebito(List<Item> devolvidos, double valorPorDia) {
		int dias = 0;
		LocalDate data = null;
		for (Item i : devolvidos) {
			if (!item.contains(i)) {
				throw new IllegalArgumentException("O item do livro " + i.getLivro().getCodigo() + " não é deste empréstimo");
			}
			dias += i.diasAtraso();
			data = i.getDataDevolucao();
		}
		if (dias == 0) {
			return Optional.empty();
		}
		return Optional.of(new Debito(aluno, dias * valorPorDia, data));
	}

	//Caso de uso Calcular Data de Devolução: vale o maior prazo, para todos os itens
	private void calculaDataDevolucao() {
		LocalDate maior = dataEmprestimo;
		for (Item i : item) {
			LocalDate data = i.calculaDataDevolucao(dataEmprestimo);
			if (data.isAfter(maior)) {
				maior = data;
			}
		}
		dataPrevista = adicionaDias(maior, item.size());
		for (Item i : item) {
			i.setDataPrevista(dataPrevista);
		}
	}

	private static LocalDate adicionaDias(LocalDate data, int numeroLivros) {
		int extras = Math.max(0, numeroLivros - LIVROS_SEM_ACRESCIMO);
		return data.plusDays((long) extras * DIAS_POR_LIVRO_EXTRA);
	}
}
