
package com.dgcrawler.controller;

import com.dgcrawler.backend.model.Habilidade;
import com.dgcrawler.backend.model.Monstro;
import com.dgcrawler.backend.model.Player;
import com.dgcrawler.backend.repository.HabilidadeRepository;
import com.dgcrawler.model.MonstroEstado;
import com.dgcrawler.model.CombatModel;
import com.dgcrawler.model.MonstroModel;
import com.dgcrawler.model.TurnoCombate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CombatController {

    private final HabilidadeRepository habilidadeRepository;

    private CombatModel combate;
    private boolean ultimoTurnoInimigoAcertou;
    private boolean ultimoTurnoInimigoErrou;

    private boolean jogadorRecebeuStunNoUltimoTurno;
    private boolean jogadorRecebeuPoisonNoUltimoTurno;
    private boolean jogadorRecebeuBurnNoUltimoTurno;


    public CombatController(
        HabilidadeRepository habilidadeRepository
    ) {

        if (habilidadeRepository == null) {
            throw new IllegalArgumentException(
                "O repositório de habilidades não pode ser nulo."
            );
        }

        this.habilidadeRepository = habilidadeRepository;
    }

    public boolean iniciarCombate(
        Player jogador,
        MonstroModel inimigo
    ) {

        if (inimigo == null) {
            return false;
        }

        return iniciarCombate(jogador, List.of(inimigo));
    }

    public boolean iniciarCombate(
        Player jogador,
        List<MonstroModel> inimigos
    ) {

        if (combate != null && combate.isCombateAtivo()) {
            return false;
        }

        try {
            combate = new CombatModel(jogador, inimigos);

            prepararTurnoJogador();

            return true;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public boolean prepararTurnoJogador() {

        if (!isCombateAtivo() ||
            getTurnoAtual() != TurnoCombate.JOGADOR) {
            return false;
        }

        Player jogador = combate.getJogador();

        jogador.processarEfeitosTurno();

        if (jogador.getHp() <= 0) {
            encerrarCombate();
            return false;
        }

        if (jogador.estaAtordoado()) {
            finalizarTurnoJogador();
            return false;
        }

        return true;
    }

    public List<Habilidade> getHabilidadesJogador() {

        if (!isCombateAtivo()) {
            return List.of();
        }

        Player jogador = combate.getJogador();

        return buscarHabilidades(
            jogador.getAtaque1(),
            jogador.getAtaque2(),
            jogador.getAtaque3(),
            jogador.getAtaque4()
        );
    }

    public List<Habilidade> getHabilidadesInimigo(
        MonstroModel inimigo
    ) {

        if (!isCombateAtivo() ||
            inimigo == null ||
            !combate.getInimigos().contains(inimigo)) {
            return List.of();
        }

        Monstro monstro = inimigo.getMonstro();

        return buscarHabilidades(
            monstro.getAtaque1(),
            monstro.getAtaque2(),
            monstro.getAtaque3(),
            monstro.getAtaque4()
        );
    }

    private List<Habilidade> buscarHabilidades(int... ids) {

        List<Habilidade> habilidades = new ArrayList<>();

        for (int id : ids) {

            if (id <= 0) {
                continue;
            }

            Habilidade habilidade =
                habilidadeRepository.loadFromId(id);

            if (habilidade != null) {
                habilidades.add(habilidade);
            }
        }

        return Collections.unmodifiableList(habilidades);
    }

    public void finalizarTurnoJogador() {

        if (!isCombateAtivo() ||
            getTurnoAtual() != TurnoCombate.JOGADOR) {
            return;
        }

        combate.setTurnoAtual(TurnoCombate.INIMIGO);
    }

    public void finalizarTurnoInimigo() {

        if (!isCombateAtivo() ||
            getTurnoAtual() != TurnoCombate.INIMIGO) {
            return;
        }

        combate.setTurnoAtual(TurnoCombate.JOGADOR);
    }

    public void encerrarCombate() {

        if (combate != null) {
            combate.encerrar();
            combate = null;
        }
    }

    public CombatModel getCombate() {
        return combate;
    }

    public Player getJogador() {
        return combate == null ? null : combate.getJogador();
    }

    public List<MonstroModel> getInimigos() {
        return combate == null ? List.of() : combate.getInimigos();
    }

    public MonstroModel getInimigo() {

        if (combate == null || combate.getInimigos().isEmpty()) {
            return null;
        }

        return combate.getInimigos().get(0);
    }

    public TurnoCombate getTurnoAtual() {
        return combate == null ? null : combate.getTurnoAtual();
    }

    public boolean isCombateAtivo() {
        return combate != null && combate.isCombateAtivo();
    }

    public boolean ultimoTurnoInimigoAcertou() {
        return ultimoTurnoInimigoAcertou;
    }

    public boolean ultimoTurnoInimigoErrou() {
        return ultimoTurnoInimigoErrou;
    }

    public boolean jogadorRecebeuStunNoUltimoTurno() {
        return jogadorRecebeuStunNoUltimoTurno;
    }

    public boolean jogadorRecebeuPoisonNoUltimoTurno() {
        return jogadorRecebeuPoisonNoUltimoTurno;
    }

    public boolean jogadorRecebeuBurnNoUltimoTurno() {
        return jogadorRecebeuBurnNoUltimoTurno;
    }

    public int atacar(MonstroModel alvo) {

        if (!podeExecutarAcao(alvo)) {
            return -1;
        }

        Player jogador = combate.getJogador();

        int dano = jogador.atacar(alvo.getMonstro());

        verificarInimigoDerrotado(alvo);

        if (!verificarVitoria()) {
            finalizarTurnoJogador();
        }

        return dano;
    }

    public int usarHabilidade(
        Habilidade habilidade,
        MonstroModel alvo
    ) {

        if (!podeExecutarAcao(alvo) ||
            habilidade == null ||
            !habilidadeEstaEquipada(habilidade)) {
            return -1;
        }

        Player jogador = combate.getJogador();

        if (jogador.getStm() < habilidade.getCusto()) {
            return -1;
        }

        int dano = jogador.usarHabilidade(
            habilidade,
            alvo.getMonstro()
        );

        verificarInimigoDerrotado(alvo);

        if (!verificarVitoria()) {
            finalizarTurnoJogador();
        }

        return dano;
    }

    private boolean podeExecutarAcao(MonstroModel alvo) {

        if (!isCombateAtivo() ||
            getTurnoAtual() != TurnoCombate.JOGADOR ||
            alvo == null) {
            return false;
        }

        if (combate.getJogador().getHp() <= 0) {
            return false;
        }

        if (!combate.getInimigos().contains(alvo)) {
            return false;
        }

        return alvo.getMonstro().getHp() > 0;
    }

    private void verificarInimigoDerrotado(MonstroModel inimigo) {

        if (inimigo.getMonstro().getHp() <= 0) {
            inimigo.setEstado(MonstroEstado.DERROTADO);
        }
    }

    private boolean verificarVitoria() {

        for (MonstroModel inimigo : combate.getInimigos()) {

            if (inimigo.getMonstro().getHp() > 0) {
                return false;
            }

            inimigo.setEstado(MonstroEstado.DERROTADO);
        }

        encerrarCombate();

        return true;
    }

    public void executarTurnoInimigos() {

        if (!isCombateAtivo() ||
            getTurnoAtual() != TurnoCombate.INIMIGO) {
            return;
        }

        ultimoTurnoInimigoAcertou = false;
        ultimoTurnoInimigoErrou = false;

        jogadorRecebeuStunNoUltimoTurno = false;
        jogadorRecebeuPoisonNoUltimoTurno = false;
        jogadorRecebeuBurnNoUltimoTurno = false;

        Player jogador = combate.getJogador();

        for (MonstroModel inimigo : combate.getInimigos()) {

            if (jogador.getHp() <= 0) {
                break;
            }

            Monstro monstro = inimigo.getMonstro();

            if (monstro.getHp() <= 0) {
                inimigo.setEstado(MonstroEstado.DERROTADO);
                continue;
            }

            monstro.processarEfeitosTurno();

            if (monstro.getHp() <= 0) {
                inimigo.setEstado(MonstroEstado.DERROTADO);
                continue;
            }

            if (monstro.estaAtordoado()) {
                continue;
            }

            List<Habilidade> habilidades =
                getHabilidadesInimigo(inimigo);

            if (!habilidades.isEmpty()) {

                int stunAntes = jogador.getTurnosStun();
                int poisonAntes = jogador.getTurnosPoison();
                int burnAntes = jogador.getTurnosBurn();

                int dano = monstro.atacar(jogador, habilidades);

                boolean aplicouStatus =
                    jogador.getTurnosStun() > stunAntes
                        || jogador.getTurnosPoison() > poisonAntes
                        || jogador.getTurnosBurn() > burnAntes;

                boolean acertou = dano > 0 || aplicouStatus;

                if (acertou) {
                    ultimoTurnoInimigoAcertou = true;
                } else {
                    ultimoTurnoInimigoErrou = true;
                }

                if (jogador.getTurnosStun() > stunAntes) {
                    jogadorRecebeuStunNoUltimoTurno = true;
                }

                if (jogador.getTurnosPoison() > poisonAntes) {
                    jogadorRecebeuPoisonNoUltimoTurno = true;
                }

                if (jogador.getTurnosBurn() > burnAntes) {
                    jogadorRecebeuBurnNoUltimoTurno = true;
                }
            }
        }

        if (jogador.getHp() <= 0) {
            encerrarCombate();
            return;
        }

        boolean todosDerrotados = true;

        for (MonstroModel inimigo : combate.getInimigos()) {

            if (inimigo.getMonstro().getHp() > 0) {
                todosDerrotados = false;
                break;
            }

            inimigo.setEstado(MonstroEstado.DERROTADO);
        }

        if (todosDerrotados) {
            encerrarCombate();
            return;
        }

        combate.setTurnoAtual(TurnoCombate.JOGADOR);

        prepararTurnoJogador();
    }

    private boolean habilidadeEstaEquipada(Habilidade habilidade) {

        List<Habilidade> habilidades = getHabilidadesJogador();

        for (Habilidade atual : habilidades) {

            if (atual.getIdSkill() == habilidade.getIdSkill()) {
                return true;
            }
        }

        return false;
    }

    public boolean trocarArma() {

        if (!isCombateAtivo()
            || getTurnoAtual() != TurnoCombate.JOGADOR) {
            return false;
        }

        combate.getJogador().trocarArma();

        finalizarTurnoJogador();

        return true;
    }

    public boolean usarPocaoHp() {

        if (!isCombateAtivo()
            || getTurnoAtual() != TurnoCombate.JOGADOR) {
            return false;
        }

        Player jogador = combate.getJogador();

        if (jogador.getPotionsHp() <= 0
            || jogador.getHp() >= jogador.getHpMax()) {
            return false;
        }

        jogador.potionHp();

        finalizarTurnoJogador();

        return true;
    }

    public boolean usarPocaoStm() {

        if (!isCombateAtivo()
            || getTurnoAtual() != TurnoCombate.JOGADOR) {
            return false;
        }

        Player jogador = combate.getJogador();

        if (jogador.getPotionsStm() <= 0
            || jogador.getStm() >= jogador.getStmMax()) {
            return false;
        }

        jogador.potionStm();

        finalizarTurnoJogador();

        return true;
    }

}
