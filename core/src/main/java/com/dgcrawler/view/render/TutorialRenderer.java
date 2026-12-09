package com.dgcrawler.view.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class TutorialRenderer {

    private static final String CAMINHO_ESPANTALHO = "tutorial/espantalho_tutorial.png";
    private static final float LARGURA_ESPANTALHO = 32f;
    private static final float ALTURA_ESPANTALHO = 32f;
    private static final float DURACAO_FLASH = 0.16f;

    private final Texture texturaEspantalho;
    private final TextureRegion spriteEspantalho;

    private float tempoFlash;

    public TutorialRenderer() {
        if (!Gdx.files.internal(CAMINHO_ESPANTALHO).exists()) {
            System.out.println(
                "[TUTORIAL] Sprite do espantalho não encontrado em assets/"
                    + CAMINHO_ESPANTALHO
            );
            texturaEspantalho = null;
            spriteEspantalho = null;
        } else {
            texturaEspantalho = new Texture(
                Gdx.files.internal(CAMINHO_ESPANTALHO)
            );
            texturaEspantalho.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest
            );
            spriteEspantalho = new TextureRegion(texturaEspantalho);
        }

        tempoFlash = 0f;
    }

    public void renderEspantalho(
        SpriteBatch batch,
        Rectangle area,
        float delta
    ) {
        if (batch == null || area == null || spriteEspantalho == null) {
            return;
        }

        if (tempoFlash > 0f) {
            tempoFlash = Math.max(0f, tempoFlash - Math.max(0f, delta));
        }

        float centroX = area.x + area.width / 2f;
        float centroY = area.y + area.height / 2f;

        batch.begin();

        if (tempoFlash > 0f) {
            batch.setColor(1f, 0.25f, 0.25f, 1f);
        }

        batch.draw(
            spriteEspantalho,
            centroX - LARGURA_ESPANTALHO / 2f,
            centroY - ALTURA_ESPANTALHO / 2f,
            LARGURA_ESPANTALHO,
            ALTURA_ESPANTALHO
        );

        batch.setColor(1f, 1f, 1f, 1f);
        batch.end();
    }

    public void registrarDanoEspantalho() {
        tempoFlash = DURACAO_FLASH;
    }

    public void dispose() {
        if (texturaEspantalho != null) {
            texturaEspantalho.dispose();
        }
    }
}
