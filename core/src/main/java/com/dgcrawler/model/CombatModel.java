
package com.dgcrawler.model;

import com.dgcrawler.backend.model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CombatModel {

    private final Player jogador;
    private final List<MonstroModel> inimigos;

    private TurnoCombate turnoAtual;
    private boolean combateAtivo;

    public CombatModel(Player jogador, List<MonstroModel> inimigos) {

        if (jogador == null) {
            throw new IllegalArgumentException(
                "O jogador não pode ser nulo."
            );
        }

        if (inimigos == null || inimigos.isEmpty() || inimigos.size() > 3) {
            throw new IllegalArgumentException(
                "O combate precisa ter entre um e três inimigos."
            );
        }

        for (MonstroModel inimigo : inimigos) {
            if (inimigo == null) {
                throw new IllegalArgumentException(
                    "A lista não pode conter inimigos nulos."
                );
            }
        }

        this.jogador = jogador;
        this.inimigos = new ArrayList<>(inimigos);

        this.turnoAtual = TurnoCombate.JOGADOR;
        this.combateAtivo = true;
    }

    public Player getJogador() {
        return jogador;
    }

    public List<MonstroModel> getInimigos() {
        return Collections.unmodifiableList(inimigos);
    }

    public TurnoCombate getTurnoAtual() {
        return turnoAtual;
    }

    public void setTurnoAtual(TurnoCombate turnoAtual) {
        this.turnoAtual = turnoAtual;
    }

    public boolean isCombateAtivo() {
        return combateAtivo;
    }

    public void encerrar() {
        combateAtivo = false;
        turnoAtual = null;
    }
}
