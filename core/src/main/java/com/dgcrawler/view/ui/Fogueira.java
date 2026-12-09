package com.dgcrawler.view.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.dgcrawler.view.screens.MainMenuScreen;

public class Fogueira {

    private final Stage stage;
    private final BitmapFont font;

    public Fogueira() {
        stage = new Stage(new FitViewport(640, 360));

        font = MainMenuScreen.getBitmapFont(
            "fonts/Cinzel-Regular.ttf",
            48
        );
        font.getData().setScale(1f / 3f);

        Label.LabelStyle estilo = new Label.LabelStyle(
            font,
            Color.GOLD
        );

        Label texto = new Label(
            "PRESSIONE F PARA DESCANSAR",
            estilo
        );

        Table container = new Table();
        container.setFillParent(true);
        container.bottom().padBottom(22);
        container.add(texto).center();

        stage.addActor(container);
        setVisible(false);
    }

    public void setVisible(boolean visible) {
        stage.getRoot().setVisible(visible);
    }

    public void render(float delta) {
        stage.act(Math.min(delta, 0.1f));
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        font.dispose();
    }
}
