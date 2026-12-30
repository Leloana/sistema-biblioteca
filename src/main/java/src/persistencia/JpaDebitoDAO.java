package src.persistencia;

import java.util.List;

import src.modelo.Debito;

public class JpaDebitoDAO extends JpaGenericDAO<Debito, Integer> implements DebitoDAO {

    public JpaDebitoDAO() {
        super(Debito.class);
    }

    @Override
    public List<Debito> listarNaoPagos(String ra) {
        return emTransacao(em -> em
                .createQuery("select d from Debito d where d.aluno.RA = :ra and d.pago = false", Debito.class)
                .setParameter("ra", ra)
                .getResultList());
    }
}
