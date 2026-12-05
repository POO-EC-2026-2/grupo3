package com.dgcrawler.view.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.dgcrawler.model.MonstroAnimacaoTipo;
import com.dgcrawler.model.MonstroDirecao;

import java.util.EnumMap;
import java.util.Map;

public class MonstroAnimacao {

    private final Map<
        MonstroAnimacaoTipo,
        EnumMap<MonstroDirecao, Animation<TextureRegion>>
        > animacoes;

    private final Texture[] texturas;

    private final float escala;

    public MonstroAnimacao(float escala, Texture... texturas) {

        if (escala <= 0) {
            throw new IllegalArgumentException(
                "A escala deve ser maior que zero."
            );
        }

        this.escala = escala;

        this.texturas = texturas == null
            ? new Texture[0]
            : texturas.clone();

        this.animacoes = new EnumMap<>(
            MonstroAnimacaoTipo.class
        );
    }

    public void adicionarAnimacao(
        MonstroAnimacaoTipo tipo,
        Animation<TextureRegion> animacao
    ) {

        adicionarAnimacao(
            tipo,
            animacao,
            animacao,
            animacao,
            animacao
        );
    }

    public void adicionarAnimacao(
        MonstroAnimacaoTipo tipo,
        Animation<TextureRegion> down,
        Animation<TextureRegion> up,
        Animation<TextureRegion> right,
        Animation<TextureRegion> left
    ) {

        if (tipo == null) {
            throw new IllegalArgumentException(
                "O tipo da animação não pode ser nulo."
            );
        }

        EnumMap<MonstroDirecao, Animation<TextureRegion>> direcoes =
            new EnumMap<>(MonstroDirecao.class);

        if (down != null) {
            direcoes.put(MonstroDirecao.DOWN, down);
        }

        if (up != null) {
            direcoes.put(MonstroDirecao.UP, up);
        }

        if (right != null) {
            direcoes.put(MonstroDirecao.RIGHT, right);
        }

        if (left != null) {
            direcoes.put(MonstroDirecao.LEFT, left);
        }

        if (direcoes.isEmpty()) {
            throw new IllegalArgumentException(
                "A animação precisa ter pelo menos uma direção disponível."
            );
        }

        animacoes.put(tipo, direcoes);
    }

    public Animation<TextureRegion> getAnimacao(
        MonstroAnimacaoTipo tipo,
        MonstroDirecao direcao
    ) {

        EnumMap<MonstroDirecao, Animation<TextureRegion>> direcoes =
            animacoes.get(tipo);

        if (direcoes == null) {
            return null;
        }

        Animation<TextureRegion> animacao = direcoes.get(direcao);

        if (animacao != null) {
            return animacao;
        }

        if (direcao == MonstroDirecao.RIGHT) {
            animacao = direcoes.get(MonstroDirecao.LEFT);
        } else if (direcao == MonstroDirecao.LEFT) {
            animacao = direcoes.get(MonstroDirecao.RIGHT);
        }

        if (animacao != null) {
            return animacao;
        }

        animacao = direcoes.get(MonstroDirecao.DOWN);

        if (animacao != null) {
            return animacao;
        }

        animacao = direcoes.get(MonstroDirecao.UP);

        if (animacao != null) {
            return animacao;
        }

        animacao = direcoes.get(MonstroDirecao.RIGHT);

        if (animacao != null) {
            return animacao;
        }

        return direcoes.get(MonstroDirecao.LEFT);
    }

    public boolean possuiAnimacao(MonstroAnimacaoTipo tipo) {
        return animacoes.containsKey(tipo);
    }

    public float getEscala() {
        return escala;
    }

    public void dispose() {

        for (Texture textura : texturas) {
            if (textura != null) {
                textura.dispose();
            }
        }
    }
}
