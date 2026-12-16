package src.persistencia;

import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

// Cria o EntityManagerFactory uma vez só e entrega EntityManagers para os DAOs.
public final class JpaUtil {

    private static final String UNIDADE = "biblioteca";
    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    // Usado pelos testes para apontar para outro banco.
    public static synchronized void iniciar(String urlBanco) {
        fechar();
        emf = Persistence.createEntityManagerFactory(UNIDADE,
                Map.of("jakarta.persistence.jdbc.url", urlBanco));
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(UNIDADE);
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static synchronized void fechar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }
}
