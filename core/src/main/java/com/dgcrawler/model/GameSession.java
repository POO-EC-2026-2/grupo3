package com.dgcrawler.model;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Mantém informações que existem somente durante a sessão atual de jogo.
 * Não utiliza persistência em banco de dados.
 */
public class GameSession {

    private final Set<String> inimigosDerrotados = new HashSet<>();

    public void registrarInimigoDerrotado(
        String idMapa,
        String spawnId
    ) {
        String chave = criarChave(idMapa, spawnId);

        if (chave != null) {
            inimigosDerrotados.add(chave);
        }
    }

    public boolean foiDerrotado(
        String idMapa,
        String spawnId
    ) {
        String chave = criarChave(idMapa, spawnId);

        return chave != null && inimigosDerrotados.contains(chave);
    }

    public void iniciarNovaSessao() {
        inimigosDerrotados.clear();
    }

    private String criarChave(
        String idMapa,
        String spawnId
    ) {
        if (idMapa == null || idMapa.isBlank()
            || spawnId == null || spawnId.isBlank()) {
            return null;
        }

        return idMapa.trim().toLowerCase(Locale.ROOT)
            + "::"
            + spawnId.trim().toLowerCase(Locale.ROOT);
    }
}
