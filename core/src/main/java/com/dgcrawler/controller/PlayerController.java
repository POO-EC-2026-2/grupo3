
package com.dgcrawler.controller;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.dgcrawler.view.render.MapRenderer;
import com.dgcrawler.model.PlayerModel;
import com.dgcrawler.model.PlayerDirecao;


public class PlayerController {

    private final PlayerModel player;
    private final MapRenderer mapRenderer;
    private boolean estaAndando;
    private boolean transicaoBloqueada;


    public PlayerController(
        PlayerModel player,
         MapRenderer mapRenderer
    ) {

        this.player = player;
        this.mapRenderer = mapRenderer;
        this.estaAndando = false;
        this.transicaoBloqueada = false;
    }

    public void update(float delta) {

        float direcaoX = 0;
        float direcaoY = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.A)
            || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            direcaoX = -1;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.D)
            || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            direcaoX = 1;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.W)
            || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            direcaoY = 1;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.S)
            || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            direcaoY = -1;
        }

        // Registra a última direção solicitada, mesmo quando há uma parede à frente.
        if (direcaoX < 0) {
            player.setDirecao(PlayerDirecao.LEFT);
        } else if (direcaoX > 0) {
            player.setDirecao(PlayerDirecao.RIGHT);
        } else if (direcaoY > 0) {
            player.setDirecao(PlayerDirecao.UP);
        } else if (direcaoY < 0) {
            player.setDirecao(PlayerDirecao.DOWN);
        }

        float xAnterior = player.getX();
        float yAnterior = player.getY();

        if (direcaoX != 0 && direcaoY != 0) {
            direcaoX *= 0.70710678f;
            direcaoY *= 0.70710678f;
        }

        float velocidade = player.getVelocidade();

        float novoX = player.getX() + direcaoX * velocidade * delta;
        float novoY = player.getY() + direcaoY * velocidade * delta;

        if (podeMover(novoX, player.getY())) {
            player.setPosition(novoX, player.getY());
        }

        if (podeMover(player.getX(), novoY)) {
            player.setPosition(player.getX(), novoY);
        }

        estaAndando =
            player.getX() != xAnterior || player.getY() != yAnterior;

        float raio = player.getRaioColisao();

        Rectangle hitboxAtual = new Rectangle(
            player.getX() - raio,
            player.getY() - raio,
            raio * 2,
            raio * 2
        );

        // Depois de trocar de mapa, impede que o ponto de chegada
        // acione imediatamente outra transição enquanto o jogador ainda
        // estiver sobre a área de passagem.
        if (transicaoBloqueada) {

            if (!mapRenderer.estaSobreTransicao(hitboxAtual)) {
                transicaoBloqueada = false;
            }

        } else {

            int mapaOrigem = mapRenderer.getIndiceMapaAtual();
            int indiceDestino = mapRenderer.verificarTransicao(hitboxAtual);

            if (indiceDestino >= 0 && indiceDestino != mapaOrigem) {

                mapRenderer.trocarParaMapa(indiceDestino);

                // Ao avançar, usa a entrada do novo mapa.
                // Ao voltar, usa o ponto de retorno do mapa anterior.
                if (indiceDestino > mapaOrigem) {
                    player.setPosition(
                        mapRenderer.getEntradaX(),
                        mapRenderer.getEntradaY()
                    );
                } else {
                    player.setPosition(
                        mapRenderer.getVoltaX(),
                        mapRenderer.getVoltaY()
                    );
                }

                estaAndando = false;
                transicaoBloqueada = true;
            }
        }
    }

        private boolean podeMover(float x, float y) {

            return !temColisao(x, y);
        }

        private boolean temColisao(float x, float y) {
        float raio = player.getRaioColisao();
        Rectangle hitboxFutura = new Rectangle(
            x - raio,
            y - raio,
            raio * 2,
            raio * 2
        );
        return mapRenderer.verificarColisao(hitboxFutura);
       }

        public boolean isEstaAndando() {
            return estaAndando;
        }


        public PlayerModel getPlayer() {
            return player;
        }
    }
