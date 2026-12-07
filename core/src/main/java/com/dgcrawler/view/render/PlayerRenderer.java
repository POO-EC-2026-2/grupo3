
package com.dgcrawler.view.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.dgcrawler.model.PlayerModel;
import com.dgcrawler.backend.model.Player;

public class PlayerRenderer {

    private static final String IDLE_PATH =
        "characters/player/Knight/knight_idle.png";

    private static final String WALK_PATH =
        "characters/player/Knight/knight_walk-Sheet.png";

    private static final int TOTAL_FRAMES_WALK = 8;
    private static final float DURACAO_FRAME_WALK = 0.10f;

    private static final float OFFSET_CORPO_ESQUERDA = 0.65f;
    private static final float OFFSET_CORPO_DIREITA = 0.35f;

    private static final float DURACAO_FLASH_DANO = 0.16f;
    private static final float DURACAO_FRAME_ATAQUE = 0.08f;
    private static final float DURACAO_MISS = 0.55f;
    private static final float DURACAO_ICONE_STATUS = 1.1f;

    private static final float TAMANHO_ATAQUE = 60f;
    private static final float TAMANHO_ICONE_STATUS = 20f;
    private static final float ESPACO_ICONES = 3f;

    private Texture texturaIdle;
    private Texture texturaWalk;

    private Texture[] texturasAtaqueInimigo;

    private Texture texturaMiss;
    private Texture texturaStun;
    private Texture texturaPoison;
    private Texture texturaBurn;

    private TextureRegion frameIdle;

    private Animation<TextureRegion> animacaoWalk;
    private Animation<TextureRegion> animacaoAtaqueInimigo;

    private float tempoAnimacao;
    private float tempoFlashDano;

    private float tempoAtaqueRecebido;
    private float tempoMiss;

    private float tempoIconeStun;
    private float tempoIconePoison;
    private float tempoIconeBurn;

    private boolean estaAndando;

    public PlayerRenderer() {

        carregarTexturas();
        configurarAnimacoes();

        tempoAnimacao = 0f;
        tempoFlashDano = 0f;

        tempoAtaqueRecebido = -1f;
        tempoMiss = -1f;

        tempoIconeStun = -1f;
        tempoIconePoison = -1f;
        tempoIconeBurn = -1f;

        estaAndando = false;
    }

    private Texture carregarTextura(String caminho) {

        Texture textura = new Texture(
            Gdx.files.internal(caminho)
        );

        textura.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        return textura;
    }

    private void carregarTexturas() {

        texturaIdle = carregarTextura(IDLE_PATH);
        texturaWalk = carregarTextura(WALK_PATH);

        texturaMiss = carregarTextura("combate/MISS.png");
        texturaStun = carregarTextura("combate/stun.png");
        texturaPoison = carregarTextura("combate/poison.png");
        texturaBurn = carregarTextura("combate/burn.png");

        texturasAtaqueInimigo = new Texture[] {
            carregarTextura("combate/ataqueinimigo1.png"),
            carregarTextura("combate/ataqueinimigo2.png"),
            carregarTextura("combate/ataqueinimigo3.png")
        };
    }

    private void configurarAnimacoes() {

        frameIdle = new TextureRegion(texturaIdle);

        int larguraFrame =
            texturaWalk.getWidth() / TOTAL_FRAMES_WALK;

        int alturaFrame =
            texturaWalk.getHeight();

        TextureRegion[][] quadros = TextureRegion.split(
            texturaWalk,
            larguraFrame,
            alturaFrame
        );

        TextureRegion[] framesWalk =
            new TextureRegion[TOTAL_FRAMES_WALK];

        System.arraycopy(
            quadros[0],
            0,
            framesWalk,
            0,
            TOTAL_FRAMES_WALK
        );

        animacaoWalk = new Animation<>(
            DURACAO_FRAME_WALK,
            framesWalk
        );

        animacaoWalk.setPlayMode(Animation.PlayMode.LOOP);

        TextureRegion[] framesAtaqueInimigo =
            new TextureRegion[texturasAtaqueInimigo.length];

        for (int i = 0; i < texturasAtaqueInimigo.length; i++) {
            framesAtaqueInimigo[i] =
                new TextureRegion(texturasAtaqueInimigo[i]);
        }

        animacaoAtaqueInimigo = new Animation<>(
            DURACAO_FRAME_ATAQUE,
            framesAtaqueInimigo
        );

        animacaoAtaqueInimigo.setPlayMode(
            Animation.PlayMode.NORMAL
        );
    }

    public void update(float delta, boolean andando) {

        estaAndando = andando;

        if (estaAndando) {
            tempoAnimacao += delta;
        } else {
            tempoAnimacao = 0f;
        }

        if (tempoFlashDano > 0f) {
            tempoFlashDano -= delta;

            if (tempoFlashDano < 0f) {
                tempoFlashDano = 0f;
            }
        }

        if (tempoAtaqueRecebido >= 0f) {

            tempoAtaqueRecebido += delta;

            if (animacaoAtaqueInimigo.isAnimationFinished(
                tempoAtaqueRecebido
            )) {
                tempoAtaqueRecebido = -1f;
            }
        }

        tempoMiss = atualizarTemporizador(
            tempoMiss,
            delta,
            DURACAO_MISS
        );

        tempoIconeStun = atualizarTemporizador(
            tempoIconeStun,
            delta,
            DURACAO_ICONE_STATUS
        );

        tempoIconePoison = atualizarTemporizador(
            tempoIconePoison,
            delta,
            DURACAO_ICONE_STATUS
        );

        tempoIconeBurn = atualizarTemporizador(
            tempoIconeBurn,
            delta,
            DURACAO_ICONE_STATUS
        );
    }

    private float atualizarTemporizador(
        float tempo,
        float delta,
        float duracao
    ) {

        if (tempo < 0f) {
            return -1f;
        }

        tempo += delta;

        return tempo >= duracao ? -1f : tempo;
    }

    public void registrarDanoRecebido() {
        tempoFlashDano = DURACAO_FLASH_DANO;
    }

    public void registrarAtaqueRecebido() {
        tempoAtaqueRecebido = 0f;
        tempoMiss = -1f;
    }

    public void registrarMiss() {
        tempoMiss = 0f;
        tempoAtaqueRecebido = -1f;
    }

    public void registrarStatusStun() {
        tempoIconeStun = DURACAO_ICONE_STATUS;
    }

    public void registrarStatusPoison() {
        tempoIconePoison = DURACAO_ICONE_STATUS;
    }

    public void registrarStatusBurn() {
        tempoIconeBurn = DURACAO_ICONE_STATUS;
    }

    public void render(
        SpriteBatch batch,
        PlayerModel player,
        Player jogador
    ) {

        TextureRegion frameAtual = estaAndando
            ? animacaoWalk.getKeyFrame(tempoAnimacao)
            : frameIdle;

        float largura = frameAtual.getRegionWidth();
        float altura = frameAtual.getRegionHeight();

        float offsetCorpoX = player.isOlhandoParaDireita()
            ? largura * OFFSET_CORPO_DIREITA
            : largura * OFFSET_CORPO_ESQUERDA;

        float posDesenhoX = player.getX() - offsetCorpoX;
        float posDesenhoY = player.getY() - altura / 2f;

        batch.begin();

        if (tempoFlashDano > 0f) {
            batch.setColor(1f, 0.2f, 0.2f, 1f);
        } else {
            batch.setColor(1f, 1f, 1f, 1f);
        }

        if (player.isOlhandoParaDireita()) {

            batch.draw(
                frameAtual,
                posDesenhoX + largura,
                posDesenhoY,
                -largura,
                altura
            );

        } else {

            batch.draw(
                frameAtual,
                posDesenhoX,
                posDesenhoY,
                largura,
                altura
            );
        }

        batch.setColor(1f, 1f, 1f, 1f);

        if (tempoAtaqueRecebido >= 0f) {

            TextureRegion quadro =
                animacaoAtaqueInimigo.getKeyFrame(
                    tempoAtaqueRecebido,
                    false
                );

            batch.draw(
                quadro,
                player.getX() - TAMANHO_ATAQUE / 2f,
                player.getY() - TAMANHO_ATAQUE / 2f,
                TAMANHO_ATAQUE,
                TAMANHO_ATAQUE
            );
        }

        if (tempoMiss >= 0f) {

            float larguraMiss = texturaMiss.getWidth();
            float alturaMiss = texturaMiss.getHeight();

            batch.draw(
                texturaMiss,
                player.getX() - larguraMiss / 2f,
                player.getY() + 10f,
                larguraMiss,
                alturaMiss
            );
        }

        if (jogador != null) {

            desenharIconesStatus(
                batch,
                player.getX(),
                posDesenhoY + altura + 3f,
                jogador.getTurnosStun() > 0 || tempoIconeStun > 0f,
                jogador.getTurnosPoison() > 0 || tempoIconePoison > 0f,
                jogador.getTurnosBurn() > 0 || tempoIconeBurn > 0f
            );
        }

        batch.setColor(1f, 1f, 1f, 1f);
        batch.end();
    }

    private void desenharIconesStatus(
        SpriteBatch batch,
        float centroX,
        float posY,
        boolean stun,
        boolean poison,
        boolean burn
    ) {

        int quantidade = 0;

        if (stun) quantidade++;
        if (poison) quantidade++;
        if (burn) quantidade++;

        if (quantidade == 0) {
            return;
        }

        float larguraTotal =
            quantidade * TAMANHO_ICONE_STATUS
                + (quantidade - 1) * ESPACO_ICONES;

        float x = centroX - larguraTotal / 2f;

        if (stun) {

            batch.draw(
                texturaStun,
                x,
                posY,
                TAMANHO_ICONE_STATUS,
                TAMANHO_ICONE_STATUS
            );

            x += TAMANHO_ICONE_STATUS + ESPACO_ICONES;
        }

        if (poison) {

            batch.draw(
                texturaPoison,
                x,
                posY,
                TAMANHO_ICONE_STATUS,
                TAMANHO_ICONE_STATUS
            );

            x += TAMANHO_ICONE_STATUS + ESPACO_ICONES;
        }

        if (burn) {

            batch.draw(
                texturaBurn,
                x,
                posY,
                TAMANHO_ICONE_STATUS,
                TAMANHO_ICONE_STATUS
            );
        }
    }

    public void dispose() {

        if (texturaIdle != null) texturaIdle.dispose();
        if (texturaWalk != null) texturaWalk.dispose();

        if (texturaMiss != null) texturaMiss.dispose();
        if (texturaStun != null) texturaStun.dispose();
        if (texturaPoison != null) texturaPoison.dispose();
        if (texturaBurn != null) texturaBurn.dispose();

        if (texturasAtaqueInimigo != null) {
            for (Texture textura : texturasAtaqueInimigo) {
                if (textura != null) {
                    textura.dispose();
                }
            }
        }
    }
}
