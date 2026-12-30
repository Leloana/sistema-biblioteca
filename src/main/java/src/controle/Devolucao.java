package src.controle;

import java.util.List;

import src.modelo.Debito;
import src.modelo.Item;

// Resultado do Devolver Livro para a tela (passo 6): os itens devolvidos e os débitos gerados.
public record Devolucao(List<Item> itens, List<Debito> debitos) {
}
