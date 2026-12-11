package com.dgcrawler.view.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.dgcrawler.backend.model.Player;
import com.dgcrawler.model.PlayerDirecao;
import com.dgcrawler.model.PlayerModel;

import java.util.ArrayList;
import java.util.List;

public class PlayerRenderer {

    private static final String DIRETORIO_PLAYER = "characters/player/";
    private static final int QUANTIDADE_FRAMES = 8;

    private static final float DURACAO_FRAME_IDLE = 0.20f;
    private static final float DURACAO_FRAME_RUN = 0.15f;
    private static final float DURACAO_FRAME_BATALHA = 0.20f;

    private static final float DURACAO_FLASH_DANO = 0.16f;
    private static final float DURACAO_FRAME_ATAQUE = 0.08f;
    private static final float DURACAO_MISS = 0.55f;
    private static final float DURACAO_ICONE_STATUS = 1.1f;

    private static final float TAMANHO_ATAQUE = 60f;
    private static final float TAMANHO_ICONE_STATUS = 20f;
    private static final float ESPACO_ICONES = 3f;

    // Índice 0 = espada; índice 1 = martelo.
    private final Animation<TextureRegion>[][] animacoesIdle = new Animation[2][PlayerDirecao.values().length];
    private final Animation<TextureRegion>[][] animacoesRun = new Animation[2][PlayerDirecao.values().length];
    private final Animation<TextureRegion>[][] animacoesBatalha = new Animation[2][PlayerDirecao.values().length];

    private final List<Texture> texturasPlayer = new ArrayList<>();

    private Texture[] texturasAtaqueInimigo;
    private Texture texturaMiss;
    private Texture texturaStun;
    private Texture texturaPoison;
    private Texture texturaBurn;

    private Animation<TextureRegion> animacaoAtaqueInimigo;

    private float tempoAnimacao;
    private float tempoFlashDano;
    private float tempoAtaqueRecebido;
    private float tempoMiss;

    private float tempoIconeStun;
    private float tempoIconePoison;
    private float tempoIconeBurn;

    private boolean estaAndando;
    private String ultimaAnimacaoSelecionada;

    public PlayerRenderer() {
        carregarAnimacoesPlayer();
        carregarTexturasEfeitos();
        configurarAnimacaoAtaqueInimigo();

        tempoAnimacao = 0f;
        tempoFlashDano = 0f;
        tempoAtaqueRecebido = -1f;
        tempoMiss = -1f;
        tempoIconeStun = -1f;
        tempoIconePoison = -1f;
        tempoIconeBurn = -1f;
        estaAndando = false;
        ultimaAnimacaoSelecionada = "";
    }

    private Texture carregarTextura(String caminho) {
        Texture textura = new Texture(Gdx.files.internal(caminho));
        textura.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );
        return textura;
    }

    private Animation<TextureRegion> carregarAnimacaoPlayer(
        String nomeArquivo,
        float duracaoFrame
    ) {
        String caminho = DIRETORIO_PLAYER + nomeArquivo;
        Texture textura = carregarTextura(caminho);
        texturasPlayer.add(textura);

        if (textura.getWidth() % QUANTIDADE_FRAMES != 0) {
            throw new IllegalStateException(
                "A spritesheet do jogador deve conter " + QUANTIDADE_FRAMES
                    + " quadros horizontais: " + caminho
            );
        }

        int larguraFrame = textura.getWidth() / QUANTIDADE_FRAMES;
        int alturaFrame = textura.getHeight();

        TextureRegion[] quadros = new TextureRegion[QUANTIDADE_FRAMES];
        for (int i = 0; i < QUANTIDADE_FRAMES; i++) {
            quadros[i] = new TextureRegion(
                textura,
                i * larguraFrame,
                0,
                larguraFrame,
                alturaFrame
            );
        }

        Animation<TextureRegion> animacao = new Animation<>(duracaoFrame, quadros);
        animacao.setPlayMode(Animation.PlayMode.LOOP);
        return animacao;
    }

    private void carregarAnimacoesPlayer() {
        for (PlayerDirecao direcao : PlayerDirecao.values()) {
            String direcaoArquivo = direcao.getSufixoArquivo();

            // Espada: arma 0.
            animacoesIdle[0][direcao.ordinal()] = carregarAnimacaoPlayer(
                "idle_" + direcaoArquivo + "_espada.png",
                DURACAO_FRAME_IDLE
            );
            animacoesRun[0][direcao.ordinal()] = carregarAnimacaoPlayer(
                "run_" + direcaoArquivo + "_espada.png",
                DURACAO_FRAME_RUN
            );
            animacoesBatalha[0][direcao.ordinal()] = carregarAnimacaoPlayer(
                "idle_" + direcaoArquivo + "_batalhaES.png",
                DURACAO_FRAME_BATALHA
            );

            // Martelo: arma 1.
            animacoesIdle[1][direcao.ordinal()] = carregarAnimacaoPlayer(
                "idle_" + direcaoArquivo + "_martelo.png",
                DURACAO_FRAME_IDLE
            );
            animacoesRun[1][direcao.ordinal()] = carregarAnimacaoPlayer(
                "run_" + direcaoArquivo + "_martelo.png",
                DURACAO_FRAME_RUN
            );
            animacoesBatalha[1][direcao.ordinal()] = carregarAnimacaoPlayer(
                "idle_" + direcaoArquivo + "_batalhaMA.png",
                DURACAO_FRAME_BATALHA
            );
        }
    }

    private void carregarTexturasEfeitos() {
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

    private void configurarAnimacaoAtaqueInimigo() {
        TextureRegion[] quadros = new TextureRegion[texturasAtaqueInimigo.length];
        for (int i = 0; i < texturasAtaqueInimigo.length; i++) {
            quadros[i] = new TextureRegion(texturasAtaqueInimigo[i]);
        }

        animacaoAtaqueInimigo = new Animation<>(DURACAO_FRAME_ATAQUE, quadros);
        animacaoAtaqueInimigo.setPlayMode(Animation.PlayMode.NORMAL);
    }

    public void update(float delta, boolean andando) {
        estaAndando = andando;
        tempoAnimacao += delta;

        if (tempoFlashDano > 0f) {
            tempoFlashDano = Math.max(0f, tempoFlashDano - delta);
        }

        if (tempoAtaqueRecebido >= 0f) {
            tempoAtaqueRecebido += delta;
            if (animacaoAtaqueInimigo.isAnimationFinished(tempoAtaqueRecebido)) {
                tempoAtaqueRecebido = -1f;
            }
        }

        tempoMiss = atualizarTemporizador(tempoMiss, delta, DURACAO_MISS);
        tempoIconeStun = atualizarTemporizador(
            tempoIconeStun, delta, DURACAO_ICONE_STATUS
        );
        tempoIconePoison = atualizarTemporizador(
            tempoIconePoison, delta, DURACAO_ICONE_STATUS
        );
        tempoIconeBurn = atualizarTemporizador(
            tempoIconeBurn, delta, DURACAO_ICONE_STATUS
        );
    }

    private float atualizarTemporizador(float tempo, float delta, float duracao) {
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
        Player jogador,
        boolean emCombate
    ) {
        if (player == null) {
            return;
        }

        int arma = jogador != null && jogador.getArma() == 1 ? 1 : 0;
        PlayerDirecao direcao = player.getDirecao() == null
            ? PlayerDirecao.DOWN
            : player.getDirecao();
        int indiceDirecao = direcao.ordinal();

        Animation<TextureRegion> animacaoAtual;
        String chaveAnimacao;

        if (emCombate) {
            animacaoAtual = animacoesBatalha[arma][indiceDirecao];
            chaveAnimacao = "batalha-" + arma + "-" + direcao;
        } else if (estaAndando) {
            animacaoAtual = animacoesRun[arma][indiceDirecao];
            chaveAnimacao = "run-" + arma + "-" + direcao;
        } else {
            animacaoAtual = animacoesIdle[arma][indiceDirecao];
            chaveAnimacao = "idle-" + arma + "-" + direcao;
        }

        if (!chaveAnimacao.equals(ultimaAnimacaoSelecionada)) {
            tempoAnimacao = 0f;
            ultimaAnimacaoSelecionada = chaveAnimacao;
        }

        TextureRegion frameAtual = animacaoAtual.getKeyFrame(tempoAnimacao, true);
        float largura = frameAtual.getRegionWidth();
        float altura = frameAtual.getRegionHeight();
        float posDesenhoX = player.getX() - largura / 2f;
        float posDesenhoY = player.getY() - altura / 2f;

        batch.begin();

        if (tempoFlashDano > 0f) {
            batch.setColor(1f, 0.2f, 0.2f, 1f);
        } else {
            batch.setColor(1f, 1f, 1f, 1f);
        }

        batch.draw(frameAtual, posDesenhoX, posDesenhoY, largura, altura);
        batch.setColor(1f, 1f, 1f, 1f);

        if (tempoAtaqueRecebido >= 0f) {
            TextureRegion quadro = animacaoAtaqueInimigo.getKeyFrame(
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
                player.getY() + altura / 2f,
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

        float larguraTotal = quantidade * TAMANHO_ICONE_STATUS
            + (quantidade - 1) * ESPACO_ICONES;
        float x = centroX - larguraTotal / 2f;

        if (stun) {
            batch.draw(texturaStun, x, posY, TAMANHO_ICONE_STATUS, TAMANHO_ICONE_STATUS);
            x += TAMANHO_ICONE_STATUS + ESPACO_ICONES;
        }

        if (poison) {
            batch.draw(texturaPoison, x, posY, TAMANHO_ICONE_STATUS, TAMANHO_ICONE_STATUS);
            x += TAMANHO_ICONE_STATUS + ESPACO_ICONES;
        }

        if (burn) {
            batch.draw(texturaBurn, x, posY, TAMANHO_ICONE_STATUS, TAMANHO_ICONE_STATUS);
        }
    }

    public void dispose() {
        for (Texture textura : texturasPlayer) {
            if (textura != null) {
                textura.dispose();
            }
        }
        texturasPlayer.clear();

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
