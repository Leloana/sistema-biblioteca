package src.persistencia;

import java.util.Optional;

import src.modelo.Autor;

public class JpaAutorDAO extends JpaGenericDAO<Autor, Integer> implements AutorDAO {

    public JpaAutorDAO() {
        super(Autor.class);
    }

    // Compara em Java: o lower() do SQLite não converte letras acentuadas, como em "Área".
    @Override
    public Optional<Autor> buscarPorNome(String nome) {
        String procurado = nome.trim();
        return listarTodos().stream().filter(e -> e.getNome().equalsIgnoreCase(procurado)).findFirst();
    }
}
