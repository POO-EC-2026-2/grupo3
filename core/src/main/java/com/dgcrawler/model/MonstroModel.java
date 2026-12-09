
package com.dgcrawler.model;

import com.badlogic.gdx.math.Vector2;
import com.dgcrawler.backend.model.Monstro;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.text.Normalizer;
import java.util.Locale;

public class MonstroModel {

    private final Monstro monstro;
    private final String spawnId;

    private float x;
    private float y;

    private MonstroEstado estado;
    private MonstroAnimacaoTipo animacaoAtual;
    private MonstroDirecao direcao;

    private float tempoAnimacao;
    private boolean revelado;
    private boolean bansheeRevelada;

    private final List<Vector2> pontosRota;
    private int indicePontoRota;
    private int sentidoRota;

    public MonstroModel(Monstro monstro, String spawnId, float x, float y) {

        if (monstro == null) {
            throw new IllegalArgumentException(
                "O monstro não pode ser nulo."
            );
        }

        this.monstro = monstro;
        this.spawnId = spawnId;

        this.x = x;
        this.y = y;

        this.estado = MonstroEstado.PARADO;
        this.animacaoAtual = MonstroAnimacaoTipo.IDLE;
        this.direcao = MonstroDirecao.DOWN;

        this.tempoAnimacao = 0;
        this.revelado = false;
        this.bansheeRevelada = false;

        this.pontosRota = new ArrayList<>();
        this.indicePontoRota = 0;
        this.sentidoRota = 1;
    }


    /**
     * Identifica o Mímico independentemente de o nome salvo ser "Mimic",
     * "Mimico" ou "Mímico".
     */
    public boolean isMimico() {
        String nome = monstro.getNomeMonstro();

        if (nome == null) {
            return false;
        }

        String normalizado = Normalizer.normalize(
            nome.trim().toLowerCase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");

        return normalizado.equals("mimic")
            || normalizado.equals("mimico");
    }

    public boolean isRevelado() {
        return revelado;
    }

    /** Indica se a Banshee já concluiu a animação de surgimento. */
    public boolean isBansheeRevelada() {
        return bansheeRevelada;
    }

    /** Atualiza a visibilidade da Banshee sem interferir no estado do Mímico. */
    public void setBansheeRevelada(boolean bansheeRevelada) {
        this.bansheeRevelada = bansheeRevelada;
    }

    /** Marca o Mímico como revelado e seleciona seu quadro de alerta. */
    public void revelar() {
        if (!isMimico() || revelado) {
            return;
        }

        revelado = true;

        if (estado != MonstroEstado.EM_COMBATE
            && estado != MonstroEstado.DERROTADO) {
            setAnimacaoAtual(MonstroAnimacaoTipo.REVELADO);
        }
    }

    public void reiniciarTempoAnimacao() {
        tempoAnimacao = 0;
    }

    public Monstro getMonstro() {
        return monstro;
    }

    public String getSpawnId() {
        return spawnId;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public MonstroEstado getEstado() {
        return estado;
    }

    public void setEstado(MonstroEstado estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                "O estado do monstro não pode ser nulo."
            );
        }

        if (this.estado == estado) {
            return;
        }

        this.estado = estado;

        if (estado == MonstroEstado.DERROTADO) {
            setAnimacaoAtual(MonstroAnimacaoTipo.DEATH);
        }
    }

    public MonstroAnimacaoTipo getAnimacaoAtual() {
        return animacaoAtual;
    }

    public void setAnimacaoAtual(MonstroAnimacaoTipo animacaoAtual) {

        if (animacaoAtual == null) {
            throw new IllegalArgumentException(
                "A animação não pode ser nula."
            );
        }

        if (this.animacaoAtual != animacaoAtual) {
            this.animacaoAtual = animacaoAtual;
            this.tempoAnimacao = 0;
        }
    }

    public MonstroDirecao getDirecao() {
        return direcao;
    }

    public void setDirecao(MonstroDirecao direcao) {

        if (direcao == null) {
            throw new IllegalArgumentException(
                "A direção não pode ser nula."
            );
        }

        this.direcao = direcao;
    }

    public float getTempoAnimacao() {
        return tempoAnimacao;
    }

    public void atualizarTempoAnimacao(float delta) {

        if (delta > 0) {
            tempoAnimacao += delta;
        }
    }

    public void definirRota(List<Vector2> pontos) {

        pontosRota.clear();

        if (pontos == null) {
            indicePontoRota = 0;
            sentidoRota = 1;
            return;
        }

        for (Vector2 ponto : pontos) {
            if (ponto != null) {
                pontosRota.add(new Vector2(ponto));
            }
        }

        indicePontoRota = pontosRota.size() > 1 ? 1 : 0;
        sentidoRota = 1;
    }

    public List<Vector2> getPontosRota() {
        return Collections.unmodifiableList(pontosRota);
    }

    public boolean possuiRota() {
        return pontosRota.size() >= 2;
    }

    public int getIndicePontoRota() {
        return indicePontoRota;
    }

    public void setIndicePontoRota(int indicePontoRota) {

        if (indicePontoRota < 0 || indicePontoRota >= pontosRota.size()) {
            throw new IllegalArgumentException(
                "Índice de ponto da rota inválido."
            );
        }

        this.indicePontoRota = indicePontoRota;
    }

    public int getSentidoRota() {
        return sentidoRota;
    }

    public void inverterSentidoRota() {
        sentidoRota *= -1;
    }
}
