package com.dgcrawler;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;

import com.dgcrawler.audio.AudioSettings;
import com.dgcrawler.view.screens.MainMenuScreen;
import com.dgcrawler.model.GameSession;
import com.dgcrawler.backend.database.DatabaseManager;
import com.dgcrawler.backend.database.GameDataInitializer;

import java.sql.SQLException;

public class DGCrawlerGame extends Game {

    private DatabaseManager databaseManager;
    private GameDataInitializer gameDataInitializer;

    private final GameSession gameSession = new GameSession();

    @Override
    public void create() {

        databaseManager = new DatabaseManager(
            Gdx.files.local("data/rpg.db").file().getAbsolutePath()
        );

        try {

            databaseManager.initialize();

            System.out.println(
                "Banco de dados inicializado com sucesso!"
            );

            gameDataInitializer =
                new GameDataInitializer(databaseManager);

            gameDataInitializer.inicializarHabilidadesIniciais();

            gameDataInitializer.inicializarMonstrosIniciais();

            gameDataInitializer.inicializarJogadorInicial();

        } catch (SQLException e) {

            System.err.println(
                "Erro ao inicializar o banco de dados:"
            );

            e.printStackTrace();

            Gdx.app.exit();
            return;
        }

        try {

            AudioSettings.inicializarSons();

        } catch (RuntimeException e) {

            System.err.println(
                "Erro ao inicializar os efeitos sonoros:"
            );

            e.printStackTrace();

            Gdx.app.exit();
            return;
        }

        setScreen(new MainMenuScreen(this));
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public GameSession getGameSession() {
        return gameSession;
    }

    public void iniciarNovoJogo() {

        if (gameDataInitializer == null) {

            throw new IllegalStateException(
                "GameDataInitializer ainda não foi inicializado."
            );
        }

        gameDataInitializer.iniciarNovoJogo();

        gameSession.iniciarNovaSessao();
    }

    @Override
    public void dispose() {

        super.dispose();

        AudioSettings.disposeSons();

        if (databaseManager != null) {
            databaseManager.close();
        }
    }
}
