package src.persistencia;

import java.util.List;

import src.modelo.Debito;

public interface DebitoDAO extends GenericDAO<Debito, Integer> {
    List<Debito> listarNaoPagos(String ra);
}
