package com.dgcrawler.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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
import java.util.ArrayList;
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

        player.setPosition(
            mapRenderer.getEntradaX(),
            mapRenderer.getEntradaY()
        );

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

        camera = new OrthographicCamera();
        viewport = new FitViewport(400, 300, camera);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        explorationController = new ExplorationController(
            player,
            playerController,
            camera,
            mapRenderer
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

    private void executarTurnoInimigosComFlash() {

        if (!combatController.isCombateAtivo()) {
            tratarEncerramentoCombate();
            return;
        }

        int hpJogadorAntes = jogadorCombate.getHp();

        List<MonstroModel> inimigos =
            new ArrayList<>(combatController.getInimigos());

        int[] hpInimigosAntes = new int[inimigos.size()];

        for (int i = 0; i < inimigos.size(); i++) {
            hpInimigosAntes[i] =
                inimigos.get(i).getMonstro().getHp();
        }

        combatController.executarTurnoInimigos();

        if (jogadorCombate.getHp() < hpJogadorAntes) {
            playerRenderer.registrarDanoRecebido();
        }

        if (combatController.ultimoTurnoInimigoAcertou()) {
            playerRenderer.registrarAtaqueRecebido();

        } else if (combatController.ultimoTurnoInimigoErrou()) {
            playerRenderer.registrarMiss();
        }

        if (combatController.jogadorRecebeuStunNoUltimoTurno()) {
            playerRenderer.registrarStatusStun();
        }

        if (combatController.jogadorRecebeuPoisonNoUltimoTurno()) {
            playerRenderer.registrarStatusPoison();
        }

        if (combatController.jogadorRecebeuBurnNoUltimoTurno()) {
            playerRenderer.registrarStatusBurn();
        }

        for (int i = 0; i < inimigos.size(); i++) {

            MonstroModel inimigo = inimigos.get(i);

            if (inimigo.getMonstro().getHp() < hpInimigosAntes[i]) {
                monstroRenderer.registrarDanoRecebido(inimigo);
            }
        }

        tratarEncerramentoCombate();
    }

    private void tratarEncerramentoCombate() {

        if (combatController.isCombateAtivo()
            || jogadorCombate == null) {
            return;
        }

        if (jogadorCombate.getHp() <= 0) {
            game.setScreen(new DeathScreen(game));
            MapRenderer.pararMusica();
            return;
        }

        explorationController.encerrarCombate();

        monstroRenderer.setAlvoSelecionado(null);

        habilidadeSelecionada = null;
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
                executarTurnoInimigosComFlash();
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
                executarTurnoInimigosComFlash();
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
                executarTurnoInimigosComFlash();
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

        if (jogadorCombate == null) {
            return;
        }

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

        if (dano < 0) {
            monstroRenderer.setAlvoSelecionado(null);
            combatInterface.setAlvoSelecionado(-1);
            return;
        }

        if (dano > 0) {

            monstroRenderer.registrarAtaqueJogador(
                alvo,
                jogadorCombate.getArma()
            );

        } else if (dano == 0) {

            monstroRenderer.registrarMiss(alvo);
        }

        monstroRenderer.setAlvoSelecionado(null);

        executarTurnoInimigosComFlash();
    }

    private void executarHabilidade(MonstroModel alvo) {

        if (!combatController.isCombateAtivo()
            || habilidadeSelecionada == null) {
            return;
        }

        Habilidade habilidade = habilidadeSelecionada;
        habilidadeSelecionada = null;

        int hpAntes = alvo.getMonstro().getHp();

        int stunAntes = alvo.getMonstro().getTurnosStun();
        int poisonAntes = alvo.getMonstro().getTurnosPoison();
        int burnAntes = alvo.getMonstro().getTurnosBurn();

        int dano = combatController.usarHabilidade(
            habilidade,
            alvo
        );

        if (dano < 0) {
            monstroRenderer.setAlvoSelecionado(null);
            combatInterface.setAlvoSelecionado(-1);
            return;
        }

        boolean acertou =
            dano > 0
                || alvo.getMonstro().getTurnosStun() > stunAntes
                || alvo.getMonstro().getTurnosPoison() > poisonAntes
                || alvo.getMonstro().getTurnosBurn() > burnAntes;

        if (alvo.getMonstro().getHp() < hpAntes) {
            monstroRenderer.registrarDanoRecebido(alvo);
        }

        if (acertou) {

            if (habilidade.isStun()) {
                monstroRenderer.registrarStatusStun(alvo);
            }

            if (habilidade.isPosion()) {
                monstroRenderer.registrarStatusPoison(alvo);
            }

            if (habilidade.isBurn()) {
                monstroRenderer.registrarStatusBurn(alvo);
            }

        } else if (dano == 0) {

            monstroRenderer.registrarMiss(alvo);
        }

        monstroRenderer.setAlvoSelecionado(null);

        executarTurnoInimigosComFlash();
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
        delta = Math.min(delta, 0.1f);

        Gdx.gl.glClearColor(0.12f, 0.12f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        boolean inventarioExploracaoAberto =
            combatInterface.isPainelInventarioAberto()
                && !combatController.isCombateAtivo();

        if (!inventarioExploracaoAberto) {

            int mapaAntesDaAtualizacao = mapRenderer.getIndiceMapaAtual();

            explorationController.update(delta, viewport);

            int mapaDepoisDaAtualizacao = mapRenderer.getIndiceMapaAtual();

            // A troca de sala também precisa recarregar os spawns e as rotas.
            if (mapaDepoisDaAtualizacao != mapaAntesDaAtualizacao) {
                monstroController.carregarMapa(
                    mapRenderer.getObjetosSpawn(),
                    mapRenderer.getObjetosPathing()
                );
            }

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
                mapRenderer
            );

            if (combateIniciado) {

                List<MonstroModel> inimigos =
                    monstroController.getInimigosEmCombate();

                boolean iniciado = combatController.iniciarCombate(
                    jogadorCombate,
                    inimigos
                );

                if (iniciado) {

                    explorationController.iniciarCombate();

                    combatInterface.setVisible(true);

                } else {

                    monstroController.liberarInimigosEmCombate();
                }
            }
        }

        if (combatController.isCombateAtivo()) {

            monstroRenderer.update(
                delta,
                combatController.getInimigos()
            );

        } else if (
            explorationController.getEstado() == ExplorationState.EXPLORANDO
                && !inventarioExploracaoAberto
        ) {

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
                    inimigo.getMonstro().getNomeMonstro(),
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

        playerRenderer.render(
            batch,
            player,
            jogadorCombate
        );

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
