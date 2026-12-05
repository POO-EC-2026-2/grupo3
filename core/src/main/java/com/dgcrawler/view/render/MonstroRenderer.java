package com.dgcrawler.view.render;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.dgcrawler.model.MonstroModel;
import com.dgcrawler.model.MonstroEstado;
import com.dgcrawler.model.MonstroAnimacaoTipo;
import com.dgcrawler.model.MonstroDirecao;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.dgcrawler.model.PlayerModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MonstroRenderer {

    private static final float DURACAO_FLASH_DANO = 0.16f;

    private static final float RAIO_DESTAQUE = 24f;

    private final ShapeRenderer destaqueRenderer;

    private MonstroModel alvoSelecionado;

    private final Map<String, MonstroAnimacao> animacoesPorTipo;

    private final Set<String> tiposSemAnimacaoAvisados;

    private List<MonstroModel> ultimosInimigosRenderizados;

    public MonstroRenderer() {

        MonstroAnimacaoFactory factory = new MonstroAnimacaoFactory();

        animacoesPorTipo = factory.criarAnimacoes();

        tiposSemAnimacaoAvisados = new HashSet<>();

        destaqueRenderer = new ShapeRenderer();

        alvoSelecionado = null;

        ultimosInimigosRenderizados = Collections.emptyList();
    }

    public void update(float delta) {

        update(delta, ultimosInimigosRenderizados);
    }

    public void update(float delta, List<MonstroModel> inimigosAtivos) {

        if (delta <= 0 || inimigosAtivos == null) {
            return;
        }

        for (MonstroModel inimigo : inimigosAtivos) {

            if (inimigo == null) {
                continue;
            }

            inimigo.atualizarTempoAnimacao(delta);
        }
    }

    public void render(
        SpriteBatch batch,
        List<MonstroModel> inimigos
    ) {

        render(batch, inimigos, null);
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

                Animation<TextureRegion> animacao =
                    configuracao.getAnimacao(tipoAnimacao, direcao);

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

                if (tipoAnimacao == MonstroAnimacaoTipo.HURT) {

                    batch.setColor(
                        1f,
                        0.25f,
                        0.25f,
                        1f
                    );

                } else {

                    batch.setColor(
                        1f,
                        1f,
                        1f,
                        1f
                    );
                }

                batch.draw(
                    quadro,
                    x,
                    y,
                    largura,
                    altura
                );

                batch.setColor(
                    1f,
                    1f,
                    1f,
                    1f
                );
            }

        } finally {

            batch.setColor(
                1f,
                1f,
                1f,
                1f
            );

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

    private MonstroDirecao obterDirecaoVisual(
        MonstroModel inimigo,
        PlayerModel player
    ) {

        if (player == null) {
            return inimigo.getDirecao();
        }

        MonstroEstado estado = inimigo.getEstado();

        boolean deveOlharParaJogador =
            estado == MonstroEstado.PARADO ||
                estado == MonstroEstado.EM_COMBATE ||
                estado == MonstroEstado.DORMINDO;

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

        return nome.trim().toLowerCase(Locale.ROOT);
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

        destaqueRenderer.dispose();

        animacoesPorTipo.clear();
    }
}
