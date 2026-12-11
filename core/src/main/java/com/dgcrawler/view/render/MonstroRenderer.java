
package com.dgcrawler.view.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.dgcrawler.model.MonstroModel;
import com.dgcrawler.model.MonstroEstado;
import com.dgcrawler.model.MonstroAnimacaoTipo;
import com.dgcrawler.model.MonstroDirecao;
import com.dgcrawler.model.PlayerModel;

import java.util.IdentityHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;
import java.util.Map;
import java.util.Set;

public class MonstroRenderer {

    private static final float DURACAO_FLASH_DANO = 0.16f;
    private static final float RAIO_DESTAQUE = 24f;

    private static final float DURACAO_FRAME_ATAQUE = 0.08f;
    private static final float DURACAO_MISS = 0.55f;
    private static final float DURACAO_ICONE_STATUS = 1.1f;

    private static final float TAMANHO_ATAQUE = 60f;
    private static final float TAMANHO_ICONE_STATUS = 20f;
    private static final float ESPACO_ICONES = 3f;

    private final ShapeRenderer destaqueRenderer;

    private MonstroModel alvoSelecionado;

    private final Map<String, MonstroAnimacao> animacoesPorTipo;

    private final Set<String> tiposSemAnimacaoAvisados;

    private final Map<MonstroModel, Float> flashesDano;

    private List<MonstroModel> ultimosInimigosRenderizados;

    private final Texture texturaMiss;
    private final Texture texturaStun;
    private final Texture texturaPoison;
    private final Texture texturaBurn;

    private final List<Texture> texturasAtaque;

    private final Animation<TextureRegion> animacaoAtaqueEspada;
    private final Animation<TextureRegion> animacaoAtaqueMartelo;

    private MonstroModel alvoAnimacaoAtaque;
    private Animation<TextureRegion> animacaoAtaqueAtual;
    private float tempoAtaqueJogador;

    private MonstroModel alvoMiss;
    private float tempoMiss;

    private final Map<MonstroModel, Float> temposStunVisual;
    private final Map<MonstroModel, Float> temposPoisonVisual;
    private final Map<MonstroModel, Float> temposBurnVisual;

    public MonstroRenderer() {

        MonstroAnimacaoFactory factory = new MonstroAnimacaoFactory();

        animacoesPorTipo = factory.criarAnimacoes();

        tiposSemAnimacaoAvisados = new HashSet<>();

        destaqueRenderer = new ShapeRenderer();

        alvoSelecionado = null;

        flashesDano = new IdentityHashMap<>();
        ultimosInimigosRenderizados = new ArrayList<>();

        texturaMiss = carregarTextura("combate/MISS.png");
        texturaStun = carregarTextura("combate/stun.png");
        texturaPoison = carregarTextura("combate/poison.png");
        texturaBurn = carregarTextura("combate/burn.png");

        texturasAtaque = new ArrayList<>();

        animacaoAtaqueEspada = carregarAnimacaoAtaque(
            "combate/ataqueespada1.png",
            "combate/ataqueespada2.png",
            "combate/ataqueespada3.png"
        );

        animacaoAtaqueMartelo = carregarAnimacaoAtaque(
            "combate/ataquemartelo1.png",
            "combate/ataquemartelo2.png",
            "combate/ataquemartelo3.png"
        );

        alvoAnimacaoAtaque = null;
        animacaoAtaqueAtual = null;
        tempoAtaqueJogador = -1f;

        alvoMiss = null;
        tempoMiss = -1f;

        temposStunVisual = new IdentityHashMap<>();
        temposPoisonVisual = new IdentityHashMap<>();
        temposBurnVisual = new IdentityHashMap<>();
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

    private Animation<TextureRegion> carregarAnimacaoAtaque(
        String... caminhos
    ) {

        TextureRegion[] quadros =
            new TextureRegion[caminhos.length];

        for (int i = 0; i < caminhos.length; i++) {

            Texture textura = carregarTextura(caminhos[i]);

            texturasAtaque.add(textura);

            quadros[i] = new TextureRegion(textura);
        }

        Animation<TextureRegion> animacao = new Animation<>(
            DURACAO_FRAME_ATAQUE,
            quadros
        );

        animacao.setPlayMode(Animation.PlayMode.NORMAL);

        return animacao;
    }

    public void update(float delta) {
        update(delta, ultimosInimigosRenderizados);
    }

    public void registrarDanoRecebido(MonstroModel inimigo) {

        if (inimigo == null) {
            return;
        }

        flashesDano.put(inimigo, DURACAO_FLASH_DANO);
    }

    public void registrarAtaqueJogador(
        MonstroModel inimigo,
        int arma
    ) {

        if (inimigo == null) {
            return;
        }

        registrarDanoRecebido(inimigo);

        alvoAnimacaoAtaque = inimigo;

        // arma == 0: espada
        // arma == 1: martelo
        animacaoAtaqueAtual = arma == 0
            ? animacaoAtaqueEspada
            : animacaoAtaqueMartelo;

        tempoAtaqueJogador = 0f;

        alvoMiss = null;
        tempoMiss = -1f;
    }

    public void registrarMiss(MonstroModel inimigo) {

        if (inimigo == null) {
            return;
        }

        alvoMiss = inimigo;
        tempoMiss = 0f;

        alvoAnimacaoAtaque = null;
        animacaoAtaqueAtual = null;
        tempoAtaqueJogador = -1f;
    }

    public void registrarStatusStun(MonstroModel inimigo) {

        if (inimigo != null) {
            temposStunVisual.put(
                inimigo,
                DURACAO_ICONE_STATUS
            );
        }
    }

    public void registrarStatusPoison(MonstroModel inimigo) {

        if (inimigo != null) {
            temposPoisonVisual.put(
                inimigo,
                DURACAO_ICONE_STATUS
            );
        }
    }

    public void registrarStatusBurn(MonstroModel inimigo) {

        if (inimigo != null) {
            temposBurnVisual.put(
                inimigo,
                DURACAO_ICONE_STATUS
            );
        }
    }

    public void update(
        float delta,
        List<MonstroModel> inimigosAtivos
    ) {

        if (delta <= 0f) {
            return;
        }

        atualizarTemposMapa(flashesDano, delta);
        atualizarTemposMapa(temposStunVisual, delta);
        atualizarTemposMapa(temposPoisonVisual, delta);
        atualizarTemposMapa(temposBurnVisual, delta);

        if (tempoAtaqueJogador >= 0f
            && animacaoAtaqueAtual != null) {

            tempoAtaqueJogador += delta;

            if (animacaoAtaqueAtual.isAnimationFinished(
                tempoAtaqueJogador
            )) {

                tempoAtaqueJogador = -1f;
                alvoAnimacaoAtaque = null;
                animacaoAtaqueAtual = null;
            }
        }

        if (tempoMiss >= 0f) {

            tempoMiss += delta;

            if (tempoMiss >= DURACAO_MISS) {
                tempoMiss = -1f;
                alvoMiss = null;
            }
        }

        if (inimigosAtivos == null) {
            return;
        }

        for (MonstroModel inimigo : inimigosAtivos) {

            if (inimigo == null) {
                continue;
            }

            inimigo.atualizarTempoAnimacao(delta);
        }
    }

    private void atualizarTemposMapa(
        Map<MonstroModel, Float> tempos,
        float delta
    ) {

        Iterator<Map.Entry<MonstroModel, Float>> iterator =
            tempos.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<MonstroModel, Float> entrada =
                iterator.next();

            float restante = entrada.getValue() - delta;

            if (restante <= 0f) {
                iterator.remove();
            } else {
                entrada.setValue(restante);
            }
        }
    }

    public void render(
        SpriteBatch batch,
        List<MonstroModel> inimigos,
        PlayerModel player
    ) {

        if (batch == null || inimigos == null) {
            return;
        }

        ultimosInimigosRenderizados = new ArrayList<>(inimigos);

        batch.begin();

        try {

            for (MonstroModel inimigo : inimigos) {

                if (inimigo == null || inimigo.getMonstro() == null) {
                    continue;
                }

                String nomeMonstro =
                    inimigo.getMonstro().getNomeMonstro();

                String chave = normalizarNome(nomeMonstro);

                MonstroAnimacao configuracao =
                    animacoesPorTipo.get(chave);

                if (configuracao == null && "zombie".equals(chave)) {
                    configuracao = animacoesPorTipo.get("zumbi");
                }

                if (configuracao == null) {

                    if (tiposSemAnimacaoAvisados.add(chave)) {
                        System.out.println(
                            "Configuração de animação não encontrada: "
                                + nomeMonstro
                        );
                    }

                    continue;
                }

                MonstroDirecao direcao =
                    obterDirecaoVisual(inimigo, player);

                MonstroAnimacaoTipo tipoAnimacao =
                    inimigo.getAnimacaoAtual();

                if (tipoAnimacao == MonstroAnimacaoTipo.DEATH
                    && direcao != MonstroDirecao.RIGHT
                    && direcao != MonstroDirecao.LEFT) {

                    direcao = MonstroDirecao.RIGHT;
                }

                Animation<TextureRegion> animacao =
                    configuracao.getAnimacao(tipoAnimacao, direcao);

                // O asset do Dragão não contém spritesheet de morte. Não o
                // desenhamos novamente com o idle depois que ele é derrotado.
                if (tipoAnimacao == MonstroAnimacaoTipo.DEATH
                    && animacao == null
                    && inimigo.getEstado() == MonstroEstado.DERROTADO) {
                    continue;
                }

                if (animacao == null) {

                    animacao = configuracao.getAnimacao(
                        MonstroAnimacaoTipo.IDLE,
                        direcao
                    );
                }

                if (animacao == null) {
                    continue;
                }

                TextureRegion quadro = animacao.getKeyFrame(
                    inimigo.getTempoAnimacao()
                );

                if (quadro == null) {
                    continue;
                }

                float largura =
                    quadro.getRegionWidth() * configuracao.getEscala();

                float altura =
                    quadro.getRegionHeight() * configuracao.getEscala();

                float x = inimigo.getX() - largura / 2f;
                float y = inimigo.getY() - altura / 2f;

                boolean estaRecebendoFlash =
                    flashesDano.containsKey(inimigo)
                        || tipoAnimacao == MonstroAnimacaoTipo.HURT;

                if (estaRecebendoFlash) {
                    batch.setColor(1f, 0.2f, 0.2f, 1f);
                } else {
                    batch.setColor(1f, 1f, 1f, 1f);
                }

                batch.draw(
                    quadro,
                    x,
                    y,
                    largura,
                    altura
                );

                batch.setColor(1f, 1f, 1f, 1f);

                if (inimigo.getEstado() == MonstroEstado.DERROTADO) {
                    desenharIconesStatus(
                        batch,
                        inimigo,
                        inimigo.getX(),
                        inimigo.getY() + altura / 2f + 3f,
                        false
                    );
                } else {
                    desenharEfeitosSobreInimigo(
                        batch,
                        inimigo,
                        largura,
                        altura
                    );
                }
            }

        } finally {

            batch.setColor(1f, 1f, 1f, 1f);
            batch.end();
        }

        if (alvoSelecionado != null
            && alvoSelecionado.getEstado() != MonstroEstado.DERROTADO) {

            destaqueRenderer.setProjectionMatrix(
                batch.getProjectionMatrix()
            );

            destaqueRenderer.begin(ShapeRenderer.ShapeType.Line);

            destaqueRenderer.setColor(
                1f,
                0.75f,
                0.1f,
                1f
            );

            destaqueRenderer.circle(
                alvoSelecionado.getX(),
                alvoSelecionado.getY(),
                RAIO_DESTAQUE,
                32
            );

            destaqueRenderer.end();
        }
    }

    private void desenharEfeitosSobreInimigo(
        SpriteBatch batch,
        MonstroModel inimigo,
        float largura,
        float altura
    ) {

        float centroX = inimigo.getX();
        float centroY = inimigo.getY();

        if (alvoAnimacaoAtaque == inimigo
            && tempoAtaqueJogador >= 0f
            && animacaoAtaqueAtual != null) {

            TextureRegion quadroAtaque =
                animacaoAtaqueAtual.getKeyFrame(
                    tempoAtaqueJogador,
                    false
                );

            batch.draw(
                quadroAtaque,
                centroX - TAMANHO_ATAQUE / 2f,
                centroY - TAMANHO_ATAQUE / 2f,
                TAMANHO_ATAQUE,
                TAMANHO_ATAQUE
            );
        }

        if (alvoMiss == inimigo && tempoMiss >= 0f) {

            float larguraMiss = texturaMiss.getWidth();
            float alturaMiss = texturaMiss.getHeight();

            batch.draw(
                texturaMiss,
                centroX - larguraMiss / 2f,
                centroY + altura / 2f,
                larguraMiss,
                alturaMiss
            );
        }

        desenharIconesStatus(
            batch,
            inimigo,
            centroX,
            centroY + altura / 2f + 3f,
            true
        );
    }

    private void desenharIconesStatus(
        SpriteBatch batch,
        MonstroModel inimigo,
        float centroX,
        float posY,
        boolean considerarStatusPersistentes
    ) {

        boolean stun = temposStunVisual.containsKey(inimigo)
            || (considerarStatusPersistentes
                && inimigo.getMonstro().getTurnosStun() > 0);

        boolean poison = temposPoisonVisual.containsKey(inimigo)
            || (considerarStatusPersistentes
                && inimigo.getMonstro().getTurnosPoison() > 0);

        boolean burn = temposBurnVisual.containsKey(inimigo)
            || (considerarStatusPersistentes
                && inimigo.getMonstro().getTurnosBurn() > 0);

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

    private MonstroDirecao obterDirecaoVisual(
        MonstroModel inimigo,
        PlayerModel player
    ) {

        if (player == null) {
            return inimigo.getDirecao();
        }

        MonstroEstado estado = inimigo.getEstado();

        boolean deveOlharParaJogador =
            estado == MonstroEstado.PARADO
                || estado == MonstroEstado.EM_COMBATE
                || estado == MonstroEstado.DORMINDO;

        if (!deveOlharParaJogador) {
            return inimigo.getDirecao();
        }

        float diferencaX = player.getX() - inimigo.getX();
        float diferencaY = player.getY() - inimigo.getY();

        if (Math.abs(diferencaX) > Math.abs(diferencaY)) {

            return diferencaX >= 0
                ? MonstroDirecao.RIGHT
                : MonstroDirecao.LEFT;
        }

        return diferencaY >= 0
            ? MonstroDirecao.UP
            : MonstroDirecao.DOWN;
    }

    private String normalizarNome(String nome) {

        if (nome == null) {
            return "";
        }

        String normalizado = Normalizer.normalize(
            nome.trim().toLowerCase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");

        // "Mimic", "Mimico" e "Mímico" usam a mesma configuração visual.
        if (normalizado.equals("mimico")) {
            return "mimic";
        }

        if (normalizado.equals("fantasma")) {
            return "banshee";
        }

        if (normalizado.equals("elemental fogo")
            || normalizado.equals("elemental de fogo")) {
            return "espirito de fogo";
        }

        return normalizado;
    }

    public boolean animacaoTerminou(MonstroModel inimigo) {

        if (inimigo == null || inimigo.getMonstro() == null) {
            return false;
        }

        String chave = normalizarNome(
            inimigo.getMonstro().getNomeMonstro()
        );

        MonstroAnimacao configuracao =
            animacoesPorTipo.get(chave);

        if (configuracao == null && "zombie".equals(chave)) {
            configuracao = animacoesPorTipo.get("zumbi");
        }

        if (configuracao == null) {
            return false;
        }

        MonstroAnimacaoTipo tipo = inimigo.getAnimacaoAtual();
        MonstroDirecao direcao = inimigo.getDirecao();

        Animation<TextureRegion> animacao =
            configuracao.getAnimacao(tipo, direcao);

        if (tipo == MonstroAnimacaoTipo.HURT && animacao == null) {
            return inimigo.getTempoAnimacao() >= DURACAO_FLASH_DANO;
        }

        if (animacao == null) {
            return false;
        }

        return animacao.getPlayMode() == Animation.PlayMode.NORMAL
            && animacao.isAnimationFinished(
            inimigo.getTempoAnimacao()
        );
    }

    public void setAlvoSelecionado(MonstroModel alvo) {
        this.alvoSelecionado = alvo;
    }

    public void dispose() {

        for (MonstroAnimacao animacao : animacoesPorTipo.values()) {
            if (animacao != null) {
                animacao.dispose();
            }
        }

        for (Texture textura : texturasAtaque) {
            if (textura != null) {
                textura.dispose();
            }
        }

        if (texturaMiss != null) texturaMiss.dispose();
        if (texturaStun != null) texturaStun.dispose();
        if (texturaPoison != null) texturaPoison.dispose();
        if (texturaBurn != null) texturaBurn.dispose();

        destaqueRenderer.dispose();

        flashesDano.clear();
        temposStunVisual.clear();
        temposPoisonVisual.clear();
        temposBurnVisual.clear();

        animacoesPorTipo.clear();
    }
}
