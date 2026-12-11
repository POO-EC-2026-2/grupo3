package com.dgcrawler.view.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import static com.dgcrawler.view.screens.MainMenuScreen.getBitmapFont;

public class TutorialOverlay {

    private static final float LARGURA_VIEWPORT = 640f;
    private static final float ALTURA_VIEWPORT = 480f;

    private static final float LARGURA_PAINEL = 540f;
    private static final float LARGURA_TEXTO = 510f;
    private static final float MARGEM_SUPERIOR = 15f;
    private static final float ALTURA_BOTAO = 34f;
    private static final float ESPACO_TEXTO_BOTAO = 8f;
    private static final float PADDING_PAINEL = 10f;
    private static final float ALTURA_MINIMA_TEXTO = 48f;

    private static final float LARGURA_PAINEL_TELA = 350f;
    private static final float LARGURA_TEXTO_TELA = 336f;
    private static final float ALTURA_MINIMA_PAINEL_TELA = 48f;
    private static final float PADDING_PAINEL_TELA = 7f;
    private static final float MARGEM_PAINEL_TELA = 20f;

    private final Stage stage;
    private final BitmapFont font;
    private final Texture texturaFundo;
    private final Texture texturaBotao;
    private final Texture texturaBotaoPressionado;
    private final GlyphLayout medidorTexto;

    private final Table painel;
    private final Label mensagem;
    private final Cell<Label> celulaMensagem;
    private final TextButton botaoAvancar;
    private final Table painelTela;
    private final Label textoTela;
    private final Cell<Label> celulaTextoTela;

    private Runnable acaoAvancar;

    public TutorialOverlay() {
        stage = new Stage(new FitViewport(
            LARGURA_VIEWPORT,
            ALTURA_VIEWPORT
        ));

        // Mantém a fonte Bold e a escala reduzida definida para o tutorial.
        font = getBitmapFont("fonts/Cinzel-Bold.ttf", 42);
        font.getData().setScale(1f / 3f);

        medidorTexto = new GlyphLayout();

        texturaFundo = criarTextura(
            new Color(0.055f, 0.045f, 0.04f, 0.96f)
        );
        texturaBotao = criarTextura(
            new Color(0.24f, 0.19f, 0.12f, 1f)
        );
        texturaBotaoPressionado = criarTextura(
            new Color(0.42f, 0.31f, 0.15f, 1f)
        );

        Label.LabelStyle labelStyle = new Label.LabelStyle(
            font,
            Color.WHITE
        );

        mensagem = new Label("", labelStyle);
        mensagem.setWrap(true);
        mensagem.setAlignment(Align.topLeft);

        TextButton.TextButtonStyle buttonStyle =
            new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.GOLD;
        buttonStyle.downFontColor = Color.ORANGE;
        buttonStyle.up = criarDrawable(texturaBotao);
        buttonStyle.over = criarDrawable(texturaBotaoPressionado);
        buttonStyle.down = criarDrawable(texturaBotaoPressionado);

        botaoAvancar = new TextButton("PRÓXIMO", buttonStyle);
        botaoAvancar.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Runnable acao = acaoAvancar;
                if (acao != null) {
                    acao.run();
                }
            }
        });

        painel = new Table();
        painel.setBackground(criarDrawable(texturaFundo));
        painel.pad(PADDING_PAINEL);
        painel.top();
        celulaMensagem = painel.add(mensagem)
            .width(LARGURA_TEXTO)
            .height(ALTURA_MINIMA_TEXTO)
            .left()
            .top()
            .padBottom(ESPACO_TEXTO_BOTAO);
        painel.row();
        painel.add(botaoAvancar)
            .size(150f, ALTURA_BOTAO)
            .right()
            .padRight(4f);
        painel.setVisible(false);
        stage.addActor(painel);

        textoTela = new Label("", labelStyle);
        textoTela.setWrap(true);
        textoTela.setAlignment(Align.center);

        painelTela = new Table();
        painelTela.setBackground(criarDrawable(texturaFundo));
        painelTela.pad(PADDING_PAINEL_TELA);
        painelTela.center();
        celulaTextoTela = painelTela.add(textoTela)
            .width(LARGURA_TEXTO_TELA)
            .height(30f)
            .center();
        painelTela.setVisible(false);
        stage.addActor(painelTela);

        stage.getRoot().setVisible(false);
    }

    private Texture criarTextura(Color cor) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(cor);
        pixmap.fill();

        Texture textura = new Texture(pixmap);
        pixmap.dispose();
        return textura;
    }

    private TextureRegionDrawable criarDrawable(Texture textura) {
        return new TextureRegionDrawable(new TextureRegion(textura));
    }

    /**
     * Mede o texto com a mesma fonte, escala e largura utilizadas pelo Label.
     * O painel cresce verticalmente conforme a quantidade de linhas, evitando
     * que explicações maiores ultrapassem a área reservada ao texto.
     */
    private void ajustarAlturaPainel(String texto) {
        medidorTexto.setText(
            font,
            texto == null ? "" : texto,
            Color.WHITE,
            LARGURA_TEXTO,
            Align.left,
            true
        );

        float alturaTexto = Math.max(
            ALTURA_MINIMA_TEXTO,
            (float) Math.ceil(medidorTexto.height + 12f)
        );

        float alturaPainel = alturaTexto
            + ESPACO_TEXTO_BOTAO
            + ALTURA_BOTAO
            + (PADDING_PAINEL * 2f);

        painel.setBounds(
            (LARGURA_VIEWPORT - LARGURA_PAINEL) / 2f,
            ALTURA_VIEWPORT - MARGEM_SUPERIOR - alturaPainel,
            LARGURA_PAINEL,
            alturaPainel
        );

        mensagem.setHeight(alturaTexto);
        celulaMensagem.height(alturaTexto);
        painel.invalidateHierarchy();
        painel.layout();
    }

    public void mostrar(String texto, String textoBotao, Runnable acao) {
        ocultarTela();

        String textoExibido = texto == null ? "" : texto;
        mensagem.setText(textoExibido);
        botaoAvancar.setText(
            textoBotao == null ? "PRÓXIMO" : textoBotao
        );
        acaoAvancar = acao;

        ajustarAlturaPainel(textoExibido);

        stage.getRoot().setVisible(true);
        painel.setVisible(true);
        painelTela.setVisible(false);
    }

    /**
     * Ajusta o retângulo central ao tamanho real do texto, considerando a
     * mesma fonte, escala e largura utilizadas pelo Label. Assim, prompts
     * como os da chegada e da fuga do corvo podem ocupar mais de uma linha
     * sem ultrapassar o fundo do painel.
     */
    private void ajustarAlturaPainelTela(String texto) {
        medidorTexto.setText(
            font,
            texto == null ? "" : texto,
            Color.WHITE,
            LARGURA_TEXTO_TELA,
            Align.center,
            true
        );

        float alturaTexto = Math.max(
            30f,
            (float) Math.ceil(medidorTexto.height + 12f)
        );

        float alturaPainel = Math.max(
            ALTURA_MINIMA_PAINEL_TELA,
            alturaTexto + (PADDING_PAINEL_TELA * 2f)
        );

        // Mantém uma margem vertical para o painel nunca sair da viewport.
        float alturaMaxima = ALTURA_VIEWPORT - (MARGEM_PAINEL_TELA * 2f);
        alturaPainel = Math.min(alturaPainel, alturaMaxima);

        celulaTextoTela.height(alturaTexto);
        painelTela.setBounds(
            (LARGURA_VIEWPORT - LARGURA_PAINEL_TELA) / 2f,
            (ALTURA_VIEWPORT - alturaPainel) / 2f,
            LARGURA_PAINEL_TELA,
            alturaPainel
        );

        painelTela.invalidateHierarchy();
        painelTela.layout();
    }

    public void mostrarTela(String texto) {
        if (isVisible()) {
            return;
        }

        String textoExibido = texto == null ? "" : texto;
        textoTela.setText(textoExibido);
        ajustarAlturaPainelTela(textoExibido);

        painelTela.setVisible(true);
        stage.getRoot().setVisible(true);
    }

    public void ocultarTela() {
        painelTela.setVisible(false);
        if (!painel.isVisible()) {
            stage.getRoot().setVisible(false);
        }
    }

    public void ocultar() {
        acaoAvancar = null;
        painel.setVisible(false);
        painelTela.setVisible(false);
        stage.getRoot().setVisible(false);
    }

    public boolean isVisible() {
        return painel.isVisible() && stage.getRoot().isVisible();
    }

    public boolean isTelaVisible() {
        return painelTela.isVisible() && stage.getRoot().isVisible();
    }

    public void render(float delta) {
        if (!stage.getRoot().isVisible()) {
            return;
        }

        stage.act(Math.min(delta, 0.1f));
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public Stage getStage() {
        return stage;
    }

    public void dispose() {
        stage.dispose();
        texturaFundo.dispose();
        texturaBotao.dispose();
        texturaBotaoPressionado.dispose();
        font.dispose();
    }
}
