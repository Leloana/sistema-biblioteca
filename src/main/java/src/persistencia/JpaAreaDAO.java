package src.persistencia;

import java.util.Optional;

import src.modelo.Area;

public class JpaAreaDAO extends JpaGenericDAO<Area, Integer> implements AreaDAO {

    public JpaAreaDAO() {
        super(Area.class);
    }

    // Compara em Java: o lower() do SQLite não converte letras acentuadas, como em "Área".
    @Override
    public Optional<Area> buscarPorNome(String nome) {
        String procurado = nome.trim();
        return listarTodos().stream().filter(e -> e.getNome().equalsIgnoreCase(procurado)).findFirst();
    }
}
