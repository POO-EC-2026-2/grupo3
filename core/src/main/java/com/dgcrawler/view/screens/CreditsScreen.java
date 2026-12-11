package com.dgcrawler.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.dgcrawler.DGCrawlerGame;
import com.dgcrawler.audio.AudioSettings;

public class CreditsScreen extends ScreenAdapter {

    private static final float LARGURA = 640f;
    private static final float ALTURA = 360f;

    private static final int TITULO = 0;
    private static final int SECAO = 1;
    private static final int TEXTO = 2;

    private final DGCrawlerGame game;

    private SpriteBatch batch;

    private OrthographicCamera camera;
    private FitViewport viewport;

    private BitmapFont fonteTitulo;
    private BitmapFont fonteSecao;
    private BitmapFont fonteTexto;
    private BitmapFont fonteInstrucao;

    private Texture texturaPixel;
    private Music musicaCreditos;

    private final GlyphLayout layout = new GlyphLayout();

    private float alturaConteudo;

    private volatile boolean musicaTerminou;
    private boolean encerrando;

    private final LinhaCredito[] linhas = {

        new LinhaCredito("DG CRAWLER", TITULO, 2f),

        new LinhaCredito("CRÉDITOS", SECAO, 8f),

        new LinhaCredito("EQUIPE DE DESENVOLVIMENTO", SECAO, 4f),

        new LinhaCredito(
            "Felipe Silva Rego - Arquiteto de Software",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "Felipe Veloso de Oliveira - QA (Quality Assurance)",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "Jhonathan de Oliveira Silva - Líder de Equipe",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "Wictor Hugo Damasceno de Oliveira - Back-end",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "João Martins Matos - Front-end",
            TEXTO,
            6f
        ),

        new LinhaCredito(
            "TECNOLOGIAS E FERRAMENTAS",
            SECAO,
            4f
        ),

        new LinhaCredito(
            "Java - LibGDX - SQLite - ORMLite - Tiled - LibreSprite",
            TEXTO,
            6f
        ),

        new LinhaCredito(
            "RECURSOS E REFERÊNCIAS",
            SECAO,
            4f
        ),

        new LinhaCredito(
            "Sprites e imagens: itch.io e OpenGameArt.org",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "Músicas e efeitos sonoros: Pixabay",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "Assets gratuitos, com adaptações e criações artísticas próprias.",
            TEXTO,
            6f
        ),

        new LinhaCredito(
            "UFG - Engenharia de Computação",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "POO - Programação Orientada a Objetos",
            TEXTO,
            1f
        ),

        new LinhaCredito(
            "Professor: Akira - 2026",
            TEXTO,
            6f
        ),

        new LinhaCredito(
            "Obrigado por jogar!",
            TITULO,
            0f
        )
    };

    public CreditsScreen(DGCrawlerGame game) {

        if (game == null) {
            throw new IllegalArgumentException(
                "O jogo não pode ser nulo."
            );
        }

        this.game = game;
    }

    @Override
    public void show() {

        musicaTerminou = false;
        encerrando = false;

        batch = new SpriteBatch();

        camera = new OrthographicCamera();

        viewport = new FitViewport(
            LARGURA,
            ALTURA,
            camera
        );

        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        fonteTitulo = MainMenuScreen.getBitmapFont(
            "fonts/Cinzel-Bold.ttf",
            54
        );

        fonteSecao = MainMenuScreen.getBitmapFont(
            "fonts/Cinzel-Bold.ttf",
            36
        );

        fonteTexto = MainMenuScreen.getBitmapFont(
            "fonts/Cinzel-Regular.ttf",
            33
        );

        fonteInstrucao = MainMenuScreen.getBitmapFont(
            "fonts/Cinzel-Regular.ttf",
            30
        );

        configurarFonte(fonteTitulo);
        configurarFonte(fonteSecao);
        configurarFonte(fonteTexto);
        configurarFonte(fonteInstrucao);

        criarTexturaPixel();

        calcularLayout();

        iniciarMusica();

        Gdx.input.setInputProcessor(null);
    }

    private void configurarFonte(BitmapFont fonte) {

        if (fonte == null) {
            throw new IllegalStateException(
                "Não foi possível carregar uma fonte dos créditos."
            );
        }

        fonte.setColor(Color.WHITE);

        fonte.getData().setScale(1f / 3f);

        fonte.setUseIntegerPositions(false);

        fonte.getRegion()
            .getTexture()
            .setFilter(
                Texture.TextureFilter.Linear,
                Texture.TextureFilter.Linear
            );
    }

    private void criarTexturaPixel() {

        Pixmap pixmap = new Pixmap(
            1,
            1,
            Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        texturaPixel = new Texture(pixmap);

        pixmap.dispose();
    }

    private void calcularLayout() {

        alturaConteudo = 0f;

        for (LinhaCredito linha : linhas) {

            BitmapFont fonte = obterFonte(linha.tipo);

            linha.layout.setText(
                fonte,
                linha.texto
            );

            linha.altura = fonte.getLineHeight();

            linha.passo =
                linha.altura + linha.espacamentoDepois;

            alturaConteudo += linha.passo;
        }
    }

    private void iniciarMusica() {

        musicaCreditos = Gdx.audio.newMusic(
            Gdx.files.internal("musicas/Creditos.mp3")
        );

        musicaCreditos.setLooping(false);

        musicaCreditos.setOnCompletionListener(musica -> {
            musicaTerminou = true;
        });

        AudioSettings.registrarMusica(musicaCreditos);
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
            || musicaTerminou) {

            voltarAoMenu();
            return;
        }

        Gdx.gl.glClearColor(
            0f,
            0f,
            0f,
            1f
        );

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        desenharCreditos();
        desenharIndicacaoPular();

        batch.end();
    }

    private void desenharCreditos() {

        float posicaoY =
            (ALTURA + alturaConteudo) / 2f;

        for (LinhaCredito linha : linhas) {

            BitmapFont fonte = obterFonte(linha.tipo);

            float posicaoX =
                (LARGURA - linha.layout.width) / 2f;

            fonte.draw(
                batch,
                linha.layout,
                posicaoX,
                posicaoY
            );

            posicaoY -= linha.passo;
        }
    }

    private BitmapFont obterFonte(int tipo) {

        if (tipo == TITULO) {
            return fonteTitulo;
        }

        if (tipo == SECAO) {
            return fonteSecao;
        }

        return fonteTexto;
    }

    private void desenharIndicacaoPular() {

        layout.setText(fonteInstrucao, "ESC");

        float larguraTextoEsc = layout.width;
        float alturaTextoEsc = fonteInstrucao.getCapHeight();

        layout.setText(fonteInstrucao, "PULAR CRÉDITOS");

        float larguraInstrucao = layout.width;

        float paddingHorizontal = 4f;
        float paddingVertical = 3f;

        float larguraTecla =
            larguraTextoEsc + paddingHorizontal * 2f;

        float alturaTecla =
            alturaTextoEsc + paddingVertical * 2f;

        float espacamento = 7f;

        float larguraTotal =
            larguraTecla + espacamento + larguraInstrucao;

        float x = LARGURA - larguraTotal - 18f;
        float y = 12f;

        batch.setColor(Color.WHITE);

        batch.draw(
            texturaPixel,
            x,
            y,
            larguraTecla,
            alturaTecla
        );

        batch.setColor(Color.BLACK);

        batch.draw(
            texturaPixel,
            x + 1f,
            y + 1f,
            larguraTecla - 2f,
            alturaTecla - 2f
        );

        batch.setColor(Color.WHITE);

        float baseline = y + paddingVertical + alturaTextoEsc;

        layout.setText(fonteInstrucao, "ESC");

        fonteInstrucao.draw(
            batch,
            layout,
            x + (larguraTecla - layout.width) / 2f,
            baseline
        );

        fonteInstrucao.draw(
            batch,
            "PULAR CRÉDITOS",
            x + larguraTecla + espacamento,
            baseline
        );

        batch.setColor(Color.WHITE);
    }

    private void voltarAoMenu() {

        if (encerrando) {
            return;
        }

        encerrando = true;

        game.setScreen(
            new MainMenuScreen(game)
        );
    }

    @Override
    public void resize(int width, int height) {

        if (viewport != null) {

            viewport.update(
                width,
                height,
                true
            );
        }
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {

        if (musicaCreditos != null) {
            AudioSettings.liberarMusica(musicaCreditos);
            musicaCreditos = null;
        }

        if (batch != null) {
            batch.dispose();
            batch = null;
        }

        if (fonteTitulo != null) {
            fonteTitulo.dispose();
            fonteTitulo = null;
        }

        if (fonteSecao != null) {
            fonteSecao.dispose();
            fonteSecao = null;
        }

        if (fonteTexto != null) {
            fonteTexto.dispose();
            fonteTexto = null;
        }

        if (fonteInstrucao != null) {
            fonteInstrucao.dispose();
            fonteInstrucao = null;
        }

        if (texturaPixel != null) {
            texturaPixel.dispose();
            texturaPixel = null;
        }
    }

    private static class LinhaCredito {

        private final String texto;
        private final int tipo;
        private final float espacamentoDepois;

        private final GlyphLayout layout = new GlyphLayout();

        private float altura;
        private float passo;

        private LinhaCredito(
            String texto,
            int tipo,
            float espacamentoDepois
        ) {

            this.texto = texto;
            this.tipo = tipo;
            this.espacamentoDepois = espacamentoDepois;
        }
    }
}
