package com.dgcrawler.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.dgcrawler.DGCrawlerGame;
import com.dgcrawler.audio.AudioSettings;
import com.dgcrawler.view.ui.MainMenuTheme;

public class DeathScreen extends ScreenAdapter {

    private static final float LARGURA = 640f;
    private static final float ALTURA = 360f;

    private final DGCrawlerGame game;

    private SpriteBatch batch;

    private BitmapFont tituloFonte;
    private BitmapFont instrucaoFonte;

    private OrthographicCamera camera;
    private FitViewport viewport;

    private final GlyphLayout titulo;
    private final GlyphLayout instrucao;

    public DeathScreen(DGCrawlerGame game) {

        if (game == null) {
            throw new IllegalArgumentException(
                "O jogo não pode ser nulo."
            );
        }

        this.game = game;

        titulo = new GlyphLayout();
        instrucao = new GlyphLayout();
    }

    @Override
    public void show() {

        AudioSettings.tocarDeath();

        batch = new SpriteBatch();

        tituloFonte = MainMenuScreen.getBitmapFont(
            MainMenuTheme.TITLE_FONT_PATH,
            MainMenuTheme.TITLE_FONT_SIZE
        );

        instrucaoFonte = MainMenuScreen.getBitmapFont(
            MainMenuTheme.SUBTITLE_FONT_PATH,
            MainMenuTheme.SUBTITLE_FONT_SIZE
        );

        tituloFonte.getData().setScale(1f / 3f);
        instrucaoFonte.getData().setScale(1f / 3f);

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

        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(
            0.035f,
            0.025f,
            0.035f,
            1f
        );

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        tituloFonte.setColor(
            0.85f,
            0.12f,
            0.12f,
            1f
        );

        titulo.setText(
            tituloFonte,
            "VOCÊ MORREU"
        );

        tituloFonte.draw(
            batch,
            titulo,
            (LARGURA - titulo.width) / 2f,
            220f
        );

        instrucaoFonte.setColor(Color.WHITE);

        instrucao.setText(
            instrucaoFonte,
            "Pressione ENTER para voltar ao menu principal"
        );

        instrucaoFonte.draw(
            batch,
            instrucao,
            (LARGURA - instrucao.width) / 2f,
            135f
        );

        batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {

            game.setScreen(new MainMenuScreen(game));
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {

        if (batch != null) {
            batch.dispose();
        }

        if (tituloFonte != null) {
            tituloFonte.dispose();
        }

        if (instrucaoFonte != null) {
            instrucaoFonte.dispose();
        }
    }
}
