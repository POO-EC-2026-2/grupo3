
package com.dgcrawler.controller;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.dgcrawler.view.render.MapRenderer;
import com.dgcrawler.model.PlayerModel;


public class PlayerController {

    private final PlayerModel player;
    private final MapRenderer mapRenderer;
    private boolean estaAndando;


    public PlayerController(
        PlayerModel player,
         MapRenderer mapRenderer
    ) {

        this.player = player;
        this.mapRenderer = mapRenderer;
        this.estaAndando = false;
    }

    public void update(float delta) {
   
    float direcaoX = 0;
    float direcaoY = 0;

    if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) direcaoX = -1;
    if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) direcaoX = 1;
    if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) direcaoY = 1;
    if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) direcaoY = -1;

    estaAndando = (direcaoX != 0 || direcaoY != 0);

    float velocidade = 150f;
    float novoX = player.getX() + direcaoX * velocidade * delta;
    float novoY = player.getY() + direcaoY * velocidade * delta;

    if (podeMover(novoX, player.getY())) {
    player.setPosition(novoX, player.getY());
   }

    if (podeMover(player.getX(), novoY)) {
    player.setPosition(player.getX(), novoY);
   }

    float raio = player.getRaioColisao();
    Rectangle hitboxAtual = new Rectangle(player.getX() - raio, player.getY() - raio, raio * 2, raio * 2);
    String acao = mapRenderer.verificarTransicao(hitboxAtual);

    if ("avancar".equals(acao)) {
        mapRenderer.avancarMapa();
        player.setPosition(mapRenderer.getEntradaX(), mapRenderer.getEntradaY());
    } else if ("voltar".equals(acao)) {
        mapRenderer.voltarMapa();
        player.setPosition(mapRenderer.getVoltaX(), mapRenderer.getVoltaY());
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
