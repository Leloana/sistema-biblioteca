package src.visao;

import src.modelo.Area;
import src.modelo.Autor;

// Texto mostrado nas tabelas para autor e área, que podem estar vazios.
final class Nomes {

    private Nomes() {
    }

    static String de(Autor autor) {
        return autor == null ? "" : autor.getNome();
    }

    static String de(Area area) {
        return area == null ? "" : area.getNome();
    }
}
