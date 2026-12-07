package com.dgcrawler.view.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.dgcrawler.model.MonstroAnimacaoTipo;

import java.util.HashMap;
import java.util.Map;

public class MonstroAnimacaoFactory {

    private static final String BASE_ZUMBI = "enemies/zombie/";

    private static final float DURACAO_FRAME = 0.15f;

    public Map<String, MonstroAnimacao> criarAnimacoes() {

        Map<String, MonstroAnimacao> animacoes = new HashMap<>();

        animacoes.put("zumbi", criarZumbi());

        /*
         * As demais espécies serão registradas aqui.
         *
         * Exemplo:
         *
         * animacoes.put("beholder", criarBeholder());
         * animacoes.put("mimico", criarMimico());
         * animacoes.put("dragao", criarDragao());
         *
         * Não estamos inventando caminhos de arquivos.
         * Cada configuração será adicionada quando os spritesheets
         * correspondentes estiverem exportados.
         */

        return animacoes;
    }

    private MonstroAnimacao criarZumbi() {

        // IDLE
        Texture idleDown = carregarTextura(
            "Zombie_Small_Down_Idle-Sheet6.png"
        );

        Texture idleUp = carregarTextura(
            "Zombie_Small_Up_Idle-Sheet6.png"
        );

        Texture idleRight = carregarTextura(
            "Zombie_Small_Side_Idle-Sheet6.png"
        );

        Texture idleLeft = carregarTextura(
            "Zombie_Small_Side-left_Idle-Sheet6.png"
        );

        // WALK
        Texture walkDown = carregarTextura(
            "Zombie_Small_Down_walk-Sheet6.png"
        );

        Texture walkUp = carregarTextura(
            "Zombie_Small_Up_walk-Sheet6.png"
        );

        Texture walkRight = carregarTextura(
            "Zombie_Small_Side_Walk-Sheet6.png"
        );

        Texture walkLeft = carregarTextura(
            "Zombie_Small_Side-left_Walk-Sheet6.png"
        );

        // ATTACK
        Texture attackDown = carregarTextura(
            "Zombie_Small_Down_First-Attack-Sheet4.png"
        );

        Texture attackUp = carregarTextura(
            "Zombie_Small_Up_First-Attack-Sheet4.png"
        );

        Texture attackRight = carregarTextura(
            "Zombie_Small_Side_First-Attack-Sheet4.png"
        );

        Texture attackLeft = carregarTextura(
            "Zombie_Small_Side-left_First-Attack-Sheet4.png"
        );

        // DEATH
        Texture deathRight = carregarTextura(
            "Zombie_Small_Side_First-Death-Sheet6.png"
        );

        Texture deathLeft = carregarTextura(
            "Zombie_Small_Side-left_First-Death-Sheet6.png"
        );

        MonstroAnimacao animacao = new MonstroAnimacao(
            1f,
            idleDown,
            idleUp,
            idleRight,
            idleLeft,
            walkDown,
            walkUp,
            walkRight,
            walkLeft,
            attackDown,
            attackUp,
            attackRight,
            attackLeft,
            deathRight,
            deathLeft
        );

        // IDLE
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            criarAnimacao(idleDown, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleUp, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleRight, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleLeft, 6, Animation.PlayMode.LOOP)
        );

        // WALK
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.WALK,
            criarAnimacao(walkDown, 6, Animation.PlayMode.LOOP),
            criarAnimacao(walkUp, 6, Animation.PlayMode.LOOP),
            criarAnimacao(walkRight, 6, Animation.PlayMode.LOOP),
            criarAnimacao(walkLeft, 6, Animation.PlayMode.LOOP)
        );

        // ATTACK
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.ATTACK,
            criarAnimacao(attackDown, 4, Animation.PlayMode.NORMAL),
            criarAnimacao(attackUp, 4, Animation.PlayMode.NORMAL),
            criarAnimacao(attackRight, 4, Animation.PlayMode.NORMAL),
            criarAnimacao(attackLeft, 4, Animation.PlayMode.NORMAL)
        );

        // DEATH
        // Esse spritesheet só possui as orientações laterais.
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            null,
            null,
            criarAnimacao(deathRight, 6, Animation.PlayMode.NORMAL),
            criarAnimacao(deathLeft, 6, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }

    private Texture carregarTextura(String nomeArquivo) {

        Texture textura = new Texture(
            Gdx.files.internal(BASE_ZUMBI + nomeArquivo)
        );

        textura.setFilter(
            TextureFilter.Nearest,
            TextureFilter.Nearest
        );

        return textura;
    }

    private Animation<TextureRegion> criarAnimacao(
        Texture textura,
        int totalQuadros,
        Animation.PlayMode modo
    ) {

        if (totalQuadros <= 0 ||
            textura.getWidth() % totalQuadros != 0) {

            throw new IllegalArgumentException(
                "Quantidade de quadros inválida para o spritesheet."
            );
        }

        int larguraQuadro = textura.getWidth() / totalQuadros;
        int alturaQuadro = textura.getHeight();

        TextureRegion[] quadros = new TextureRegion[totalQuadros];

        for (int i = 0; i < totalQuadros; i++) {

            quadros[i] = new TextureRegion(
                textura,
                i * larguraQuadro,
                0,
                larguraQuadro,
                alturaQuadro
            );
        }

        Animation<TextureRegion> animacao = new Animation<>(
            DURACAO_FRAME,
            quadros
        );

        animacao.setPlayMode(modo);

        return animacao;
    }
}
