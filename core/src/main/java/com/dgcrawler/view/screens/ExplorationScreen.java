package com.dgcrawler.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.dgcrawler.model.ExplorationState;
import com.dgcrawler.model.PlayerModel;
import com.dgcrawler.controller.PlayerController;
import com.dgcrawler.view.render.PlayerRenderer;
import com.dgcrawler.view.render.MapRenderer;
import com.dgcrawler.controller.ExplorationController;
import com.dgcrawler.DGCrawlerGame;
import com.dgcrawler.controller.CombatController;
import com.dgcrawler.view.ui.PauseMenuOverlay;
import com.dgcrawler.controller.MonstroController;
import com.dgcrawler.view.render.MonstroRenderer;
import com.dgcrawler.model.MonstroModel;
import com.dgcrawler.backend.model.Player;
import java.util.List;
import com.dgcrawler.view.ui.CombatInterface;
import com.dgcrawler.backend.model.Habilidade;

public class ExplorationScreen extends ScreenAdapter {

    private MapRenderer mapRenderer;
    private ExplorationController explorationController;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private MonstroController monstroController;
    private MonstroRenderer monstroRenderer;
    private SpriteBatch batch;
    private PlayerRenderer playerRenderer;
    private CombatController combatController;
    private PlayerModel player;
    private PlayerController playerController;
    private Player jogadorCombate;
    private float larguraMapa;
    private float alturaMapa;
    private final DGCrawlerGame game;
    private PauseMenuOverlay pauseMenu;
    private CombatInterface combatInterface;
    private Habilidade habilidadeSelecionada;

    public ExplorationScreen(DGCrawlerGame game) {
        this.game = game;
    }

    @Override
    public void show() {

        mapRenderer = new MapRenderer();

        monstroController = new MonstroController(
            mapRenderer.getObjetosSpawn(),
            mapRenderer.getObjetosPathing(),
            game.getDatabaseManager().getMonstroRepository()
        );
        monstroRenderer = new MonstroRenderer();

        player = new PlayerModel();
        player.setPosition(mapRenderer.getEntradaX(), mapRenderer.getEntradaY());

        playerController = new PlayerController(
            player,
            mapRenderer
        );

        playerRenderer = new PlayerRenderer();

        jogadorCombate = game.getDatabaseManager()
            .getPlayerRepository()
            .getLoadedPlayer();

        if (jogadorCombate == null) {
            throw new IllegalStateException(
                "Não foi possível carregar o jogador do banco de dados."
            );
        }

        jogadorCombate.setPotionsHp(3);
        jogadorCombate.setPotionsStm(3);

        game.getDatabaseManager()
            .getPlayerRepository()
            .update(jogadorCombate);

        combatController = new CombatController(
            game.getDatabaseManager().getHabilidadeRepository()
        );

        combatInterface = new CombatInterface(
            this::solicitarAtaque,
            this::atualizarPainelHabilidades,
            () -> {
                // Inventário: implementaremos depois.
            }
        );

        combatInterface.setOnSkillSelected(this::solicitarHabilidade);
        combatInterface.setOnWeaponSelected(this::selecionarArmaInventario);
        combatInterface.setOnHpPotionSelected(this::usarPocaoHpInventario);
        combatInterface.setOnStmPotionSelected(this::usarPocaoStmInventario);

        combatInterface.setOnTargetSelected(indice -> {
            if (!combatController.isCombateAtivo()) {
                return;
            }

            if (indice < 0 || indice >= combatController.getInimigos().size()) {
                return;
            }

            MonstroModel alvo = combatController.getInimigos().get(indice);

            monstroRenderer.setAlvoSelecionado(alvo);

            if (habilidadeSelecionada != null) {
                executarHabilidade(alvo);
            } else {
                executarAtaque(alvo);
            }
        });

        batch = new SpriteBatch();

        larguraMapa = mapRenderer.getLarguraMapa();
        alturaMapa = mapRenderer.getAlturaMapa();

        camera = new OrthographicCamera();
        viewport = new FitViewport(400, 300, camera);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        explorationController = new ExplorationController(
            player,
            playerController,
            camera,
            larguraMapa,
            alturaMapa
        );

        pauseMenu = new PauseMenuOverlay(
            // Continuar
            () -> setPausado(false),

            // Opções (implementaremos futuramente)
            () -> {
            },

            // Voltar ao menu principal
            () -> {
                setPausado(false);
                game.setScreen(new MainMenuScreen(game));
            },

            // Sair do jogo
            () -> Gdx.app.exit()
        );

        InputProcessor pauseInput = new InputAdapter() {

            @Override
            public boolean keyDown(int keycode) {

                if (keycode == Input.Keys.ESCAPE) {

                    if (combatInterface.isPainelInventarioAberto()) {

                        combatInterface.fecharPainelInventario();

                        if (!combatController.isCombateAtivo()) {
                            combatInterface.setModoInventarioExploracao(false);
                            combatInterface.setVisible(false);
                        }

                        return true;
                    }

                    explorationController.alternarPausa();

                    boolean pausado =
                        explorationController.getEstado()
                            == ExplorationState.PAUSADO;

                    pauseMenu.setVisible(pausado);

                    return true;
                }

                if (keycode == Input.Keys.E) {

                    if (explorationController.getEstado()
                        == ExplorationState.PAUSADO
                        || combatController.isCombateAtivo()) {
                        return false;
                    }

                    combatInterface.alternarPainelInventario();

                    boolean aberto =
                        combatInterface.isPainelInventarioAberto();

                    combatInterface.setModoInventarioExploracao(aberto);
                    combatInterface.setVisible(aberto);

                    if (aberto) {
                        atualizarPainelInventario();
                    }

                    return true;
                }

                return false;
            }
        };

        Gdx.input.setInputProcessor(
            new InputMultiplexer(
                pauseInput,
                combatInterface.getStage(),
                pauseMenu.getStage()
            )
        );

    }

    private void selecionarArmaInventario(int arma) {

        if (jogadorCombate.getArma() == arma) {
            return;
        }

        if (combatController.isCombateAtivo()) {

            if (!combatController.trocarArma()) {
                return;
            }

            combatInterface.fecharPainelInventario();

            if (combatController.isCombateAtivo()) {
                combatController.executarTurnoInimigos();
            }

        } else {
            jogadorCombate.trocarArma();
        }

        salvarJogador();
    }

    private void usarPocaoHpInventario() {

        if (combatController.isCombateAtivo()) {

            if (!combatController.usarPocaoHp()) {
                return;
            }

            combatInterface.fecharPainelInventario();

            if (combatController.isCombateAtivo()) {
                combatController.executarTurnoInimigos();
            }

        } else {

            if (jogadorCombate.getPotionsHp() <= 0
                || jogadorCombate.getHp() >= jogadorCombate.getHpMax()) {
                return;
            }

            jogadorCombate.potionHp();
        }

        salvarJogador();
    }

    private void usarPocaoStmInventario() {

        if (combatController.isCombateAtivo()) {

            if (!combatController.usarPocaoStm()) {
                return;
            }

            combatInterface.fecharPainelInventario();

            if (combatController.isCombateAtivo()) {
                combatController.executarTurnoInimigos();
            }

        } else {

            if (jogadorCombate.getPotionsStm() <= 0
                || jogadorCombate.getStm() >= jogadorCombate.getStmMax()) {
                return;
            }

            jogadorCombate.potionStm();
        }

        salvarJogador();
    }

    private void salvarJogador() {
        game.getDatabaseManager()
            .getPlayerRepository()
            .update(jogadorCombate);
    }

    private void atualizarPainelInventario() {

        combatInterface.atualizarInventario(
            jogadorCombate.getArma(),
            jogadorCombate.getPotionsHp(),
            jogadorCombate.getPotionsStm(),
            jogadorCombate.getPotionsHp() > 0
                && jogadorCombate.getHp() < jogadorCombate.getHpMax(),
            jogadorCombate.getPotionsStm() > 0
                && jogadorCombate.getStm() < jogadorCombate.getStmMax()
        );
    }

    private void atualizarPainelHabilidades() {
        if (!combatController.isCombateAtivo()) {
            return;
        }

        combatInterface.atualizarHabilidades(
            combatController.getHabilidadesJogador(),
            jogadorCombate.getStm()
        );
    }

    private void solicitarHabilidade(int indice) {
        if (!combatController.isCombateAtivo()) {
            return;
        }

        List<Habilidade> habilidades =
            combatController.getHabilidadesJogador();

        if (indice < 0 || indice >= habilidades.size()) {
            return;
        }

        habilidadeSelecionada = habilidades.get(indice);

        List<MonstroModel> inimigos =
            combatController.getInimigos();

        if (inimigos.isEmpty()) {
            habilidadeSelecionada = null;
            return;
        }

        if (inimigos.size() == 1) {
            executarHabilidade(inimigos.get(0));
            return;
        }

        combatInterface.setSelecaoAlvoAtiva(true);
    }

    private void solicitarAtaque() {
        if (!combatController.isCombateAtivo()) {
            return;
        }

        List<MonstroModel> inimigos = combatController.getInimigos();

        if (inimigos.isEmpty()) {
            return;
        }

        if (inimigos.size() == 1) {
            executarAtaque(inimigos.get(0));
            return;
        }

        combatInterface.setSelecaoAlvoAtiva(true);
    }

    private void executarAtaque(MonstroModel alvo) {
        if (!combatController.isCombateAtivo()) {
            return;
        }

        int dano = combatController.atacar(alvo);

        monstroRenderer.setAlvoSelecionado(null);

        if (combatController.isCombateAtivo()) {
            combatController.executarTurnoInimigos();
        }

    }

    private void executarHabilidade(MonstroModel alvo) {
        if (!combatController.isCombateAtivo()
            || habilidadeSelecionada == null) {
            return;
        }

        Habilidade habilidade = habilidadeSelecionada;

        habilidadeSelecionada = null;

        combatController.usarHabilidade(habilidade, alvo);

        monstroRenderer.setAlvoSelecionado(null);

        if (combatController.isCombateAtivo()) {
            combatController.executarTurnoInimigos();
        }
    }

    private void setPausado(boolean pausado) {

        if (pausado) {
            explorationController.pausar();
        } else {
            explorationController.retomar();
        }

        pauseMenu.setVisible(pausado);
    }

    @Override
    public void render(float delta) {
        larguraMapa = mapRenderer.getLarguraMapa();
        alturaMapa = mapRenderer.getAlturaMapa();

        delta = Math.min(delta, 0.1f);

        Gdx.gl.glClearColor(0.12f, 0.12f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        boolean inventarioExploracaoAberto =
            combatInterface.isPainelInventarioAberto()
                && !combatController.isCombateAtivo();

         if (!inventarioExploracaoAberto) {
            explorationController.update(delta, viewport);

            // Atualiza largura e altura novamente caso o player tenha acabado de trocar de mapa neste frame
            larguraMapa = mapRenderer.getLarguraMapa();
            alturaMapa = mapRenderer.getAlturaMapa();

            float metadeLargura = viewport.getWorldWidth() / 2f;
            float metadeAltura = viewport.getWorldHeight() / 2f;
            float camX = MathUtils.clamp(player.getX(), metadeLargura, Math.max(metadeLargura, larguraMapa - metadeLargura));
            float camY = MathUtils.clamp(player.getY(), metadeAltura, Math.max(metadeAltura, alturaMapa - metadeAltura));

            camera.position.set(Math.round(camX), Math.round(camY), 0);
            camera.update();

            playerRenderer.update(
                delta,
                explorationController.isEstaAndando()
            );
        }

        if (explorationController.getEstado() == ExplorationState.EXPLORANDO
            && !inventarioExploracaoAberto) {

            boolean combateIniciado = monstroController.update(
                delta,
                player,
                mapRenderer.getCamadaPathing()
            );

            if (combateIniciado) {
                MonstroModel inimigo = monstroController.getInimigoEmCombate();

                boolean iniciado = combatController.iniciarCombate(
                    jogadorCombate,
                    inimigo
                );

                if (iniciado) {
                    explorationController.iniciarCombate();
                    combatInterface.setVisible(true);
                }
            }

            monstroRenderer.update(
                delta,
                monstroController.getInimigos()
            );
        }

        boolean combateAtivo = combatController.isCombateAtivo();
        boolean inventarioAberto = combatInterface.isPainelInventarioAberto();

        if (combateAtivo) {

            combatInterface.setModoInventarioExploracao(false);
            combatInterface.setVisible(true);

            combatInterface.atualizarJogador(
                jogadorCombate.getHp(),
                jogadorCombate.getHpMax(),
                jogadorCombate.getStm(),
                jogadorCombate.getStmMax()
            );

            combatInterface.setQuantidadeInimigos(
                combatController.getInimigos().size()
            );

            for (int i = 0; i < combatController.getInimigos().size(); i++) {

                MonstroModel inimigo = combatController.getInimigos().get(i);

                combatInterface.atualizarInimigo(
                    i,
                    "INIMIGO " + (i + 1),
                    inimigo.getMonstro().getHp(),
                    inimigo.getMonstro().getHpMax()
                );
            }

        } else if (inventarioAberto) {

            combatInterface.setModoInventarioExploracao(true);
            combatInterface.setVisible(true);

        } else {

            combatInterface.setModoInventarioExploracao(false);
            combatInterface.setVisible(false);
        }

        atualizarPainelInventario();

        viewport.apply();

        mapRenderer.render(camera);

        batch.setProjectionMatrix(camera.combined);

        monstroRenderer.render(
            batch,
            monstroController.getInimigos(),
            player
        );

        playerRenderer.render(batch, player);

        if (combateAtivo || inventarioAberto) {
            combatInterface.render(delta);
        }

        if (explorationController.getEstado()
            == ExplorationState.PAUSADO) {

            pauseMenu.render(delta);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);

        viewport.update(width, height, true);
        combatInterface.resize(width, height);
        pauseMenu.resize(width, height);
    }

        @Override
        public void dispose() {

            if (batch != null) {
                batch.dispose();
            }

            if (playerRenderer != null) {
                playerRenderer.dispose();
            }

            if (mapRenderer != null) {
                mapRenderer.dispose();
            }

            if (pauseMenu != null) {
                pauseMenu.dispose();
            }

            if (monstroRenderer != null) {
                monstroRenderer.dispose();
            }

            if (combatInterface != null) {
                combatInterface.dispose();
            }

        }
}
