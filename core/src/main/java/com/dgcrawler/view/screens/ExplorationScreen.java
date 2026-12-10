package com.dgcrawler.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.dgcrawler.DGCrawlerGame;
import com.dgcrawler.audio.AudioSettings;
import com.dgcrawler.backend.model.Habilidade;
import com.dgcrawler.backend.model.Monstro;
import com.dgcrawler.backend.model.Player;
import com.dgcrawler.controller.CombatController;
import com.dgcrawler.controller.ExplorationController;
import com.dgcrawler.controller.MonstroController;
import com.dgcrawler.controller.PlayerController;
import com.dgcrawler.model.ExplorationState;
import com.dgcrawler.model.MonstroAnimacaoTipo;
import com.dgcrawler.model.MonstroEstado;
import com.dgcrawler.model.MonstroModel;
import com.dgcrawler.model.PlayerModel;
import com.dgcrawler.model.TurnoCombate;
import com.dgcrawler.view.render.MapRenderer;
import com.dgcrawler.view.render.MonstroRenderer;
import com.dgcrawler.view.render.PlayerRenderer;
import com.dgcrawler.view.render.TutorialRenderer;
import com.dgcrawler.view.ui.CombatInterface;
import com.dgcrawler.view.ui.Fogueira;
import com.dgcrawler.view.ui.PauseMenuOverlay;
import com.dgcrawler.view.ui.TutorialOverlay;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExplorationScreen extends ScreenAdapter {

    private static final float VELOCIDADE_CHEGADA_CORVO = 120f;
    private static final float DISTANCIA_INTERACAO_CORVO = 65f;
    private static final float DISTANCIA_POUSO_CORVO = 46f;
    private static final float DESLOCAMENTO_INICIAL_CORVO_X = 120f;
    private static final float DESLOCAMENTO_INICIAL_CORVO_Y = 80f;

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
    private Fogueira fogueira;
    private Habilidade habilidadeSelecionada;

    private boolean combateEnvolveDragao;

    // Tutorial Parte 1.
    private TutorialOverlay tutorialOverlay;
    private TutorialRenderer tutorialRenderer;
    private Rectangle areaEspantalhoTutorial;
    private MonstroModel espantalhoTutorial;
    private boolean tutorialParte1Concluida;
    private boolean tutorialCombateParte1;
    private int paginaTutorialParte1;

    // Tutorial Parte 2.
    private MonstroModel corvoTutorial;
    private boolean corvoChegando;
    private boolean corvoPousado;
    private boolean corvoFugindo;
    private boolean tutorialCombateParte2;
    private boolean tutorialParte2Concluida;
    private float destinoCorvoX;
    private float destinoCorvoY;

    private static final String[] PAGINAS_TUTORIAL_PARTE1 = {

        "VIDA: esta é a barra vermelha. Ela mostra os pontos de vida do personagem. "
            + "Quando a vida chega a zero, o personagem é derrotado.",

        "ESTAMINA: esta é a barra dourada. As habilidades consomem estamina, "
            + "portanto observe a quantidade disponível antes de utilizá-las.",

        "ATAQUE: este botão executa o ataque básico com a arma equipada, "
            + "ele também recupera um pouco da sua estamina a cada ataque.",

        "HABILIDADE: este botão abre a lista de habilidades disponíveis. "
            + "Cada habilidade possui seu próprio dano e custo de estamina. "
            + "Habilidades sem estamina suficiente ficam indisponíveis.",

        "INVENTÁRIO: aqui você pode escolher sua arma e usar suas poções. "
            + "A espada e o martelo possuem ataques diferentes.",

        "TROCA DE ARMA E POÇÕES: trocar entre espada e martelo altera as habilidades "
            + "disponíveis. A poção de vida recupera 16 HP e a de estamina recupera 6 STM.",

        "HORA DE PRATICAR: agora você enfrentará o espantalho. Como existe apenas "
            + "um adversário, basta apertar ATAQUE para executar o golpe contra ele."
    };

    public ExplorationScreen(DGCrawlerGame game) {
        this.game = game;
    }

    @Override
    public void show() {

        combateEnvolveDragao = false;

        mapRenderer = new MapRenderer();

        monstroController = new MonstroController(
            mapRenderer.getObjetosSpawn(),
            mapRenderer.getObjetosPathing(),
            game.getDatabaseManager().getMonstroRepository(),
            game.getGameSession(),
            mapRenderer.getIdMapaAtual()
        );

        monstroRenderer = new MonstroRenderer();

        player = new PlayerModel();

        player.setPosition(
            mapRenderer.getEntradaX(),
            mapRenderer.getEntradaY()
        );

        playerController = new PlayerController(player, mapRenderer);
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

        fogueira = new Fogueira();
        tutorialOverlay = new TutorialOverlay();
        tutorialRenderer = new TutorialRenderer();

        inicializarEspantalhoTutorial();

        combatInterface = new CombatInterface(
            this::solicitarAtaque,
            this::atualizarPainelHabilidades,
            () -> {
                // O inventário é controlado pelos callbacks abaixo.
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

            if (tutorialCombateParte2) {

                if (alvo != corvoTutorial) {

                    combatInterface.setAlvoSelecionado(-1);
                    combatInterface.setSelecaoAlvoAtiva(true);

                    tutorialOverlay.mostrarTela(
                        "Agora selecione CORVO no indicador de inimigos."
                    );

                    return;
                }

                iniciarFugaCorvo();
                return;
            }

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

        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        explorationController = new ExplorationController(
            player,
            playerController,
            camera,
            mapRenderer
        );

        pauseMenu = new PauseMenuOverlay(
            // Continuar.
            () -> setPausado(false),

            // Opções.
            () -> {
            },

            // Voltar ao menu principal.
            () -> {
                setPausado(false);

                MapRenderer.pararMusica();

                game.setScreen(new MainMenuScreen(game));
            },

            // Sair do jogo.
            () -> Gdx.app.exit()
        );

        InputProcessor pauseInput = new InputAdapter() {

            @Override
            public boolean keyDown(int keycode) {

                if (tutorialOverlay.isVisible()) {
                    return true;
                }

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

                    boolean pausado = explorationController.getEstado()
                        == ExplorationState.PAUSADO;

                    pauseMenu.setVisible(pausado);

                    return true;
                }

                if (keycode == Input.Keys.F) {

                    if (explorationController.getEstado() != ExplorationState.EXPLORANDO
                        || combatController.isCombateAtivo()
                        || combatInterface.isPainelInventarioAberto()) {

                        return true;
                    }

                    if (!tutorialParte1Concluida
                        && espantalhoTutorial != null
                        && estaSobreEspantalhoTutorial()) {

                        iniciarTutorialParte1();
                        return true;
                    }

                    if (tutorialParte1Concluida
                        && !tutorialParte2Concluida
                        && corvoPousado
                        && estaProximoDoCorvoTutorial()) {

                        iniciarTutorialParte2();
                        return true;
                    }

                    if (estaSobreFogueira()) {
                        descansarNaFogueira();
                        return true;
                    }

                    return false;
                }

                if (keycode == Input.Keys.E) {

                    if (explorationController.getEstado() == ExplorationState.PAUSADO
                        || combatController.isCombateAtivo()) {

                        return false;
                    }

                    combatInterface.alternarPainelInventario();

                    boolean aberto = combatInterface.isPainelInventarioAberto();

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

        InputProcessor bloquearInterfaceDuranteTutorial = new InputAdapter() {

            @Override
            public boolean touchDown(
                int screenX,
                int screenY,
                int pointer,
                int button
            ) {
                return tutorialOverlay.isVisible();
            }

            @Override
            public boolean touchUp(
                int screenX,
                int screenY,
                int pointer,
                int button
            ) {
                return tutorialOverlay.isVisible();
            }

            @Override
            public boolean mouseMoved(int screenX, int screenY) {
                return tutorialOverlay.isVisible();
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                return tutorialOverlay.isVisible();
            }
        };

        Gdx.input.setInputProcessor(
            new InputMultiplexer(
                pauseInput,
                tutorialOverlay.getStage(),
                bloquearInterfaceDuranteTutorial,
                combatInterface.getStage(),
                pauseMenu.getStage()
            )
        );
    }

    /**
     * Verifica se a lista de inimigos contém o dragão.
     * A normalização permite reconhecer tanto "Dragao" quanto "Dragão".
     */
    private boolean contemDragao(List<MonstroModel> inimigos) {

        if (inimigos == null) {
            return false;
        }

        for (MonstroModel inimigo : inimigos) {

            if (inimigo == null || inimigo.getMonstro() == null) {
                continue;
            }

            String nome = inimigo.getMonstro().getNomeMonstro();

            if (nome == null) {
                continue;
            }

            String nomeNormalizado = Normalizer.normalize(
                    nome.trim().toLowerCase(Locale.ROOT),
                    Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .replace('_', ' ')
                .replace('-', ' ')
                .replaceAll("\\s+", " ")
                .trim();

            if (nomeNormalizado.equals("dragao")) {
                return true;
            }
        }

        return false;
    }

    /** Cria o modelo temporário do espantalho usando a área do Tiled. */
    private void inicializarEspantalhoTutorial() {

        areaEspantalhoTutorial = null;
        espantalhoTutorial = null;

        if (mapRenderer == null || mapRenderer.getIndiceMapaAtual() != 0) {
            return;
        }

        areaEspantalhoTutorial = mapRenderer.getAreaEspantalhoTutorial();

        if (areaEspantalhoTutorial == null) {
            return;
        }

        float x = areaEspantalhoTutorial.x + areaEspantalhoTutorial.width / 2f;
        float y = areaEspantalhoTutorial.y + areaEspantalhoTutorial.height / 2f;

        Monstro espantalho = new Monstro(
            "Espantalho",
            "Impacto",
            100,
            0,
            0,
            0,
            0,
            0,
            0
        );

        espantalhoTutorial = new MonstroModel(
            espantalho,
            "tutorial_espantalho",
            x,
            y
        );

        espantalhoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
    }

    private boolean estaSobreEspantalhoTutorial() {

        if (player == null || mapRenderer == null) {
            return false;
        }

        float raio = player.getRaioColisao();

        Rectangle hitboxJogador = new Rectangle(
            player.getX() - raio,
            player.getY() - raio,
            raio * 2f,
            raio * 2f
        );

        return mapRenderer.estaSobreEspantalhoTutorial(hitboxJogador);
    }

    private void iniciarTutorialParte1() {

        if (tutorialParte1Concluida || espantalhoTutorial == null) {
            return;
        }

        paginaTutorialParte1 = 0;

        tutorialOverlay.ocultarTela();

        combatInterface.setModoInventarioExploracao(false);
        combatInterface.setQuantidadeInimigos(0);

        combatInterface.atualizarJogador(
            jogadorCombate.getHp(),
            jogadorCombate.getHpMax(),
            jogadorCombate.getStm(),
            jogadorCombate.getStmMax()
        );

        atualizarPainelInventario();

        combatInterface.setVisible(true);

        mostrarPaginaTutorialParte1();
    }

    private void mostrarPaginaTutorialParte1() {

        if (paginaTutorialParte1 < 0
            || paginaTutorialParte1 >= PAGINAS_TUTORIAL_PARTE1.length) {

            iniciarTreinoEspantalho();
            return;
        }

        boolean ultimaPagina = paginaTutorialParte1
            == PAGINAS_TUTORIAL_PARTE1.length - 1;

        tutorialOverlay.mostrar(
            PAGINAS_TUTORIAL_PARTE1[paginaTutorialParte1],
            ultimaPagina ? "COMEÇAR TREINO" : "PRÓXIMO",
            this::avancarPaginaTutorialParte1
        );
    }

    private void avancarPaginaTutorialParte1() {

        paginaTutorialParte1++;

        if (paginaTutorialParte1 >= PAGINAS_TUTORIAL_PARTE1.length) {

            tutorialOverlay.ocultar();
            iniciarTreinoEspantalho();

            return;
        }

        mostrarPaginaTutorialParte1();
    }

    private void iniciarTreinoEspantalho() {

        if (espantalhoTutorial == null || combatController.isCombateAtivo()) {

            combatInterface.setVisible(false);
            return;
        }

        combateEnvolveDragao = false;

        espantalhoTutorial.getMonstro().setHp(
            espantalhoTutorial.getMonstro().getHpMax()
        );

        espantalhoTutorial.setEstado(MonstroEstado.EM_COMBATE);

        List<MonstroModel> inimigosTreino = new ArrayList<>();
        inimigosTreino.add(espantalhoTutorial);

        boolean iniciado = combatController.iniciarCombate(
            jogadorCombate,
            inimigosTreino
        );

        if (!iniciado) {

            espantalhoTutorial.setEstado(MonstroEstado.PARADO);
            combatInterface.setVisible(false);

            Gdx.app.log(
                "TUTORIAL",
                "Não foi possível iniciar o treino com o espantalho."
            );

            return;
        }

        tutorialCombateParte1 = true;

        explorationController.iniciarCombate();

        combatInterface.setVisible(true);
        combatInterface.setQuantidadeInimigos(1);

        combatInterface.atualizarInimigo(
            0,
            espantalhoTutorial.getMonstro().getNomeMonstro(),
            espantalhoTutorial.getMonstro().getHp(),
            espantalhoTutorial.getMonstro().getHpMax()
        );
    }

    private void finalizarTutorialParte1() {

        if (combatController.isCombateAtivo()) {
            combatController.encerrarCombate();
        }

        explorationController.encerrarCombate();

        tutorialCombateParte1 = false;
        tutorialParte1Concluida = true;
        habilidadeSelecionada = null;

        combateEnvolveDragao = false;

        if (espantalhoTutorial != null) {

            espantalhoTutorial.getMonstro().setHp(
                espantalhoTutorial.getMonstro().getHpMax()
            );

            espantalhoTutorial.setEstado(MonstroEstado.PARADO);
            espantalhoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
        }

        monstroRenderer.setAlvoSelecionado(null);

        combatInterface.setAlvoSelecionado(-1);
        combatInterface.setSelecaoAlvoAtiva(false);
        combatInterface.setVisible(false);

        Gdx.app.log(
            "TUTORIAL",
            "Parte 1 concluída. O corvo está chegando."
        );

        iniciarChegadaCorvo();
    }

    private void iniciarChegadaCorvo() {

        if (espantalhoTutorial == null || corvoTutorial != null) {
            return;
        }

        destinoCorvoX = espantalhoTutorial.getX() + DISTANCIA_POUSO_CORVO;
        destinoCorvoY = espantalhoTutorial.getY();

        float inicioX = destinoCorvoX + DESLOCAMENTO_INICIAL_CORVO_X;
        float inicioY = destinoCorvoY + DESLOCAMENTO_INICIAL_CORVO_Y;

        Monstro corvo = new Monstro(
            "Corvo",
            "Impacto",
            30,
            0,
            0,
            0,
            0,
            0,
            0
        );

        corvoTutorial = new MonstroModel(
            corvo,
            "tutorial_corvo",
            inicioX,
            inicioY
        );

        corvoTutorial.setEstado(MonstroEstado.PARADO);
        corvoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.WAKE_UP);

        corvoChegando = true;
        corvoPousado = false;
        corvoFugindo = false;
    }

    private void atualizarChegadaCorvo(float delta) {

        if (!corvoChegando || corvoTutorial == null
            || mapRenderer.getIndiceMapaAtual() != 0) {

            return;
        }

        float dx = destinoCorvoX - corvoTutorial.getX();
        float dy = destinoCorvoY - corvoTutorial.getY();

        float distancia = (float) Math.sqrt(dx * dx + dy * dy);
        float deslocamento = VELOCIDADE_CHEGADA_CORVO * delta;

        if (distancia <= deslocamento || distancia <= 1f) {

            corvoTutorial.setPosition(destinoCorvoX, destinoCorvoY);
            corvoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);

            corvoChegando = false;
            corvoPousado = true;

            Gdx.app.log(
                "TUTORIAL",
                "O corvo pousou ao lado do espantalho."
            );

            return;
        }

        corvoTutorial.setPosition(
            corvoTutorial.getX() + (dx / distancia) * deslocamento,
            corvoTutorial.getY() + (dy / distancia) * deslocamento
        );
    }

    private boolean estaProximoDoCorvoTutorial() {

        if (player == null || corvoTutorial == null) {
            return false;
        }

        float dx = player.getX() - corvoTutorial.getX();
        float dy = player.getY() - corvoTutorial.getY();

        return dx * dx + dy * dy
            <= DISTANCIA_INTERACAO_CORVO * DISTANCIA_INTERACAO_CORVO;
    }

    private void iniciarTutorialParte2() {

        if (!tutorialParte1Concluida || tutorialParte2Concluida
            || !corvoPousado || corvoTutorial == null) {

            return;
        }

        tutorialOverlay.ocultarTela();

        tutorialOverlay.mostrar(
            "PARTE 2: COMBATE MÚLTIPLO: o corvo se juntou ao espantalho. "
                + "Agora existem dois inimigos na mesma batalha, cada um com seu próprio nome e barra de vida.",
            "COMEÇAR COMBATE",
            this::iniciarTreinoMultiplos
        );
    }

    private void iniciarTreinoMultiplos() {

        tutorialOverlay.ocultar();

        if (espantalhoTutorial == null || corvoTutorial == null
            || combatController.isCombateAtivo()) {

            return;
        }

        combateEnvolveDragao = false;

        espantalhoTutorial.getMonstro().setHp(
            espantalhoTutorial.getMonstro().getHpMax()
        );

        corvoTutorial.getMonstro().setHp(
            corvoTutorial.getMonstro().getHpMax()
        );

        espantalhoTutorial.setEstado(MonstroEstado.EM_COMBATE);
        espantalhoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);

        corvoTutorial.setEstado(MonstroEstado.EM_COMBATE);
        corvoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);

        List<MonstroModel> inimigosTreino = new ArrayList<>();

        inimigosTreino.add(espantalhoTutorial);
        inimigosTreino.add(corvoTutorial);

        boolean iniciado = combatController.iniciarCombate(
            jogadorCombate,
            inimigosTreino
        );

        if (!iniciado) {

            espantalhoTutorial.setEstado(MonstroEstado.PARADO);
            corvoTutorial.setEstado(MonstroEstado.PARADO);
            corvoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);

            Gdx.app.log(
                "TUTORIAL",
                "Não foi possível iniciar o combate múltiplo."
            );

            return;
        }

        tutorialCombateParte2 = true;

        explorationController.iniciarCombate();
        habilidadeSelecionada = null;

        combatInterface.setModoInventarioExploracao(false);
        combatInterface.setVisible(true);
        combatInterface.setSelecaoAlvoAtiva(false);
        combatInterface.setAlvoSelecionado(-1);
        combatInterface.setQuantidadeInimigos(2);

        tutorialOverlay.mostrar(
            "Observe os dois indicadores no alto da tela. Cada um representa um inimigo. "
                + "Para escolher quem receberá seu ataque, primeiro clique em ATAQUE e depois no nome do alvo.",
            "ENTENDI",
            () -> {
                tutorialOverlay.ocultar();

                tutorialOverlay.mostrarTela(
                    "Clique em ATAQUE para escolher qual inimigo será atingido."
                );
            }
        );

        Gdx.app.log(
            "TUTORIAL",
            "Parte 2: combate múltiplo iniciado."
        );
    }

    private void iniciarFugaCorvo() {

        if (!tutorialCombateParte2 || corvoTutorial == null) {
            return;
        }

        tutorialOverlay.ocultarTela();

        combatInterface.setSelecaoAlvoAtiva(false);
        combatInterface.setAlvoSelecionado(-1);

        monstroRenderer.setAlvoSelecionado(null);

        combatController.encerrarCombate();
        explorationController.encerrarCombate();

        tutorialCombateParte2 = false;
        habilidadeSelecionada = null;

        if (espantalhoTutorial != null) {

            espantalhoTutorial.setEstado(MonstroEstado.PARADO);
            espantalhoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);

            espantalhoTutorial.getMonstro().setHp(
                espantalhoTutorial.getMonstro().getHpMax()
            );
        }

        corvoTutorial.setEstado(MonstroEstado.PARADO);
        corvoTutorial.setAnimacaoAtual(MonstroAnimacaoTipo.VANISH);

        corvoPousado = false;
        corvoFugindo = true;

        combatInterface.setVisible(false);

        Gdx.app.log(
            "TUTORIAL",
            "O jogador selecionou o corvo. O corvo está fugindo."
        );
    }

    private void finalizarFugaCorvoSeNecessario() {

        if (!corvoFugindo || corvoTutorial == null) {
            return;
        }

        if (!monstroRenderer.animacaoTerminou(corvoTutorial)) {
            return;
        }

        corvoTutorial = null;
        corvoFugindo = false;
        corvoPousado = false;
        tutorialParte2Concluida = true;

        tutorialOverlay.mostrar(
            "TUTORIAL CONCLUÍDO! Você aprendeu a escolher um alvo em combates contra múltiplos inimigos.",
            "FECHAR",
            tutorialOverlay::ocultar
        );

        Gdx.app.log("TUTORIAL", "Tutorial concluído.");
    }

    private List<MonstroModel> obterInimigosParaRenderizacao() {

        List<MonstroModel> inimigos = new ArrayList<>(
            monstroController.getInimigos()
        );

        // O espantalho é desenhado pelo TutorialRenderer, para não aparecer duplicado.
        if (corvoTutorial != null
            && mapRenderer.getIndiceMapaAtual() == 0
            && !inimigos.contains(corvoTutorial)) {

            inimigos.add(corvoTutorial);
        }

        return inimigos;
    }

    private void executarTurnoInimigosComFlash() {

        if (!combatController.isCombateAtivo()) {
            tratarEncerramentoCombate();
            return;
        }

        int hpJogadorAntes = jogadorCombate.getHp();

        List<MonstroModel> inimigos = new ArrayList<>(
            combatController.getInimigos()
        );

        int[] hpInimigosAntes = new int[inimigos.size()];

        for (int i = 0; i < inimigos.size(); i++) {
            hpInimigosAntes[i] = inimigos.get(i).getMonstro().getHp();
        }

        combatController.executarTurnoInimigos();

        if (jogadorCombate.getHp() < hpJogadorAntes) {

            playerRenderer.registrarDanoRecebido();

            AudioSettings.tocarHurt();
        }

        if (combatController.ultimoTurnoInimigoAcertou()) {
            playerRenderer.registrarAtaqueRecebido();

        } else if (combatController.ultimoTurnoInimigoErrou()) {
            playerRenderer.registrarMiss();
        }

        // Um inimigo pode acertar enquanto outro erra.
        if (combatController.ultimoTurnoInimigoErrou()) {
            AudioSettings.tocarMiss();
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

        if (combatController.isCombateAtivo() || jogadorCombate == null) {
            return;
        }

        // Derrota do jogador sempre tem prioridade sobre os créditos.
        if (jogadorCombate.getHp() <= 0) {

            combateEnvolveDragao = false;

            MapRenderer.pararMusica();

            game.setScreen(new DeathScreen(game));

            return;
        }

        // O combate terminou e o jogador sobreviveu.
        // Só abre os créditos se esta batalha envolvia o dragão.
        if (combateEnvolveDragao) {

            combateEnvolveDragao = false;

            MapRenderer.pararMusica();

            game.setScreen(new CreditsScreen(game));

            return;
        }

        combateEnvolveDragao = false;

        explorationController.encerrarCombate();

        monstroRenderer.setAlvoSelecionado(null);
        habilidadeSelecionada = null;
    }

    private void selecionarArmaInventario(int arma) {

        if (tutorialCombateParte1 || tutorialCombateParte2) {

            tutorialOverlay.mostrarTela(
                "Durante este exercício, siga a instrução apresentada pelo tutorial."
            );

            return;
        }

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

        if (tutorialCombateParte1 || tutorialCombateParte2) {

            tutorialOverlay.mostrarTela(
                "Durante este exercício, use a ação indicada pelo tutorial."
            );

            return;
        }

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

        if (tutorialCombateParte1 || tutorialCombateParte2) {

            tutorialOverlay.mostrarTela(
                "Durante este exercício, use a ação indicada pelo tutorial."
            );

            return;
        }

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

    private boolean estaSobreFogueira() {

        float raio = player.getRaioColisao();

        Rectangle hitboxJogador = new Rectangle(
            player.getX() - raio,
            player.getY() - raio,
            raio * 2f,
            raio * 2f
        );

        return mapRenderer.estaSobreFogueira(hitboxJogador);
    }

    private void descansarNaFogueira() {

        if (jogadorCombate == null || !estaSobreFogueira()) {
            return;
        }

        jogadorCombate.setHp(jogadorCombate.getHpMax());
        jogadorCombate.setStm(jogadorCombate.getStmMax());

        jogadorCombate.setPotionsHp(Player.QUANTIDADE_MAXIMA_POCOES_HP);
        jogadorCombate.setPotionsStm(Player.QUANTIDADE_MAXIMA_POCOES_STM);

        salvarJogador();
        atualizarPainelInventario();

        Gdx.app.log(
            "FOGUEIRA",
            "Vida, estamina e poções restauradas."
        );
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

        if (tutorialCombateParte1) {

            combatInterface.fecharPainelHabilidades();

            tutorialOverlay.mostrar(
                "Neste primeiro exercício, use o botão ATAQUE para praticar o golpe básico.",
                "ENTENDI",
                tutorialOverlay::ocultar
            );

            return;
        }

        if (tutorialCombateParte2) {

            combatInterface.fecharPainelHabilidades();

            tutorialOverlay.mostrarTela(
                "Neste exercício, vamos praticar a seleção de alvo usando ATAQUE."
            );

            return;
        }

        List<Habilidade> habilidades = combatController.getHabilidadesJogador();

        if (indice < 0 || indice >= habilidades.size()) {
            return;
        }

        habilidadeSelecionada = habilidades.get(indice);

        List<MonstroModel> inimigos = combatController.getInimigos();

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

        if (tutorialCombateParte2) {

            habilidadeSelecionada = null;

            combatInterface.setAlvoSelecionado(-1);
            combatInterface.setSelecaoAlvoAtiva(true);

            tutorialOverlay.mostrarTela(
                "Agora clique no nome CORVO na parte superior da tela."
            );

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

            if (jogadorCombate.getArma() == 1) {
                AudioSettings.tocarMartelo();
            } else {
                AudioSettings.tocarEspada();
            }

            if (tutorialCombateParte1) {

                tutorialRenderer.registrarDanoEspantalho();

            } else {

                monstroRenderer.registrarAtaqueJogador(
                    alvo,
                    jogadorCombate.getArma()
                );
            }

        } else if (dano == 0) {

            AudioSettings.tocarMiss();

            if (!tutorialCombateParte1) {
                monstroRenderer.registrarMiss(alvo);
            }
        }

        monstroRenderer.setAlvoSelecionado(null);

        if (tutorialCombateParte1) {

            finalizarTutorialParte1();
            return;
        }

        executarTurnoInimigosComFlash();
    }

    private void executarHabilidade(MonstroModel alvo) {

        if (!combatController.isCombateAtivo() || habilidadeSelecionada == null) {
            return;
        }

        Habilidade habilidade = habilidadeSelecionada;
        habilidadeSelecionada = null;

        int hpAntes = alvo.getMonstro().getHp();
        int stunAntes = alvo.getMonstro().getTurnosStun();
        int poisonAntes = alvo.getMonstro().getTurnosPoison();
        int burnAntes = alvo.getMonstro().getTurnosBurn();

        int dano = combatController.usarHabilidade(habilidade, alvo);

        if (dano < 0) {

            monstroRenderer.setAlvoSelecionado(null);
            combatInterface.setAlvoSelecionado(-1);

            return;
        }

        boolean acertou = dano > 0
            || alvo.getMonstro().getTurnosStun() > stunAntes
            || alvo.getMonstro().getTurnosPoison() > poisonAntes
            || alvo.getMonstro().getTurnosBurn() > burnAntes;

        if (alvo.getMonstro().getHp() < hpAntes) {
            monstroRenderer.registrarDanoRecebido(alvo);
        }

        if (acertou) {

            if (jogadorCombate.getArma() == 1) {
                AudioSettings.tocarMartelo();
            } else {
                AudioSettings.tocarEspada();
            }

            if (habilidade.isStun()) {
                monstroRenderer.registrarStatusStun(alvo);
            }

            if (habilidade.isPoison()) {
                monstroRenderer.registrarStatusPoison(alvo);
            }

            if (habilidade.isBurn()) {
                monstroRenderer.registrarStatusBurn(alvo);
            }

        } else {

            AudioSettings.tocarMiss();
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

        Gdx.gl.glClearColor(0.12f, 0.12f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        boolean tutorialExplicacaoAberta = tutorialOverlay.isVisible();

        boolean inventarioExploracaoAberto =
            combatInterface.isPainelInventarioAberto()
                && !combatController.isCombateAtivo();

        boolean podeMostrarPromptEspantalho =
            !tutorialParte1Concluida
                && !tutorialExplicacaoAberta
                && !inventarioExploracaoAberto
                && !combatController.isCombateAtivo()
                && explorationController.getEstado() == ExplorationState.EXPLORANDO
                && mapRenderer.getIndiceMapaAtual() == 0
                && espantalhoTutorial != null
                && estaSobreEspantalhoTutorial();

        boolean podeMostrarPromptCorvo =
            tutorialParte1Concluida
                && !tutorialParte2Concluida
                && corvoPousado
                && !tutorialExplicacaoAberta
                && !inventarioExploracaoAberto
                && !combatController.isCombateAtivo()
                && explorationController.getEstado() == ExplorationState.EXPLORANDO
                && mapRenderer.getIndiceMapaAtual() == 0
                && estaProximoDoCorvoTutorial();

        if (podeMostrarPromptEspantalho) {

            if (!tutorialOverlay.isTelaVisible()) {

                tutorialOverlay.mostrarTela(
                    "Para começar o tutorial, aperte F"
                );
            }

        } else if (podeMostrarPromptCorvo) {

            if (!tutorialOverlay.isTelaVisible()) {

                tutorialOverlay.mostrarTela(
                    "O corvo está por perto. Aperte F para iniciar a Parte 2"
                );
            }

        } else if (!tutorialExplicacaoAberta
            && !tutorialCombateParte2
            && !corvoChegando
            && !corvoFugindo) {

            tutorialOverlay.ocultarTela();
        }

        if (!inventarioExploracaoAberto && !tutorialExplicacaoAberta) {

            int mapaAntesDaAtualizacao = mapRenderer.getIndiceMapaAtual();

            explorationController.update(delta, viewport);

            int mapaDepoisDaAtualizacao = mapRenderer.getIndiceMapaAtual();

            if (mapaDepoisDaAtualizacao != mapaAntesDaAtualizacao) {

                monstroController.carregarMapa(
                    mapRenderer.getObjetosSpawn(),
                    mapRenderer.getObjetosPathing(),
                    mapRenderer.getIdMapaAtual()
                );

                inicializarEspantalhoTutorial();
            }
        }

        // A chegada do corvo é uma animação independente do sistema normal de monstros.
        if (!tutorialExplicacaoAberta && !inventarioExploracaoAberto) {
            atualizarChegadaCorvo(delta);
        }

        boolean jogadorAndando = !inventarioExploracaoAberto
            && !tutorialExplicacaoAberta
            && explorationController.getEstado() == ExplorationState.EXPLORANDO
            && explorationController.isEstaAndando();

        playerRenderer.update(delta, jogadorAndando);

        if (explorationController.getEstado() == ExplorationState.EXPLORANDO
            && !inventarioExploracaoAberto
            && !tutorialExplicacaoAberta) {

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

                    // Guarda a presença do dragão antes que o CombatController
                    // limpe sua lista ao encerrar a batalha.
                    combateEnvolveDragao = contemDragao(inimigos);

                    explorationController.iniciarCombate();
                    combatInterface.setVisible(true);

                } else {

                    combateEnvolveDragao = false;

                    monstroController.liberarInimigosEmCombate();
                }
            }
        }

        if (combatController.isCombateAtivo()
            && explorationController.getEstado() == ExplorationState.EM_COMBATE
            && combatController.getTurnoAtual() == TurnoCombate.INIMIGO) {

            executarTurnoInimigosComFlash();

            if (combatInterface == null) {
                return;
            }
        }

        if (combatController.isCombateAtivo()) {

            monstroRenderer.update(
                delta,
                combatController.getInimigos()
            );

        } else if (explorationController.getEstado() == ExplorationState.EXPLORANDO
            && !inventarioExploracaoAberto
            && !tutorialExplicacaoAberta) {

            monstroRenderer.update(
                delta,
                obterInimigosParaRenderizacao()
            );
        }

        finalizarFugaCorvoSeNecessario();

        boolean combateAtivo = combatController.isCombateAtivo();
        boolean inventarioAberto = combatInterface.isPainelInventarioAberto();

        tutorialExplicacaoAberta = tutorialOverlay.isVisible();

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

        } else if (tutorialExplicacaoAberta) {

            combatInterface.setModoInventarioExploracao(false);
            combatInterface.setVisible(true);
            combatInterface.setQuantidadeInimigos(0);

            combatInterface.atualizarJogador(
                jogadorCombate.getHp(),
                jogadorCombate.getHpMax(),
                jogadorCombate.getStm(),
                jogadorCombate.getStmMax()
            );

        } else {

            combatInterface.setModoInventarioExploracao(false);
            combatInterface.setVisible(false);
        }

        atualizarPainelInventario();

        boolean fogueiraDisponivel =
            explorationController.getEstado() == ExplorationState.EXPLORANDO
                && !combateAtivo
                && !inventarioAberto
                && !tutorialExplicacaoAberta
                && estaSobreFogueira();

        fogueira.setVisible(fogueiraDisponivel);

        viewport.apply();

        mapRenderer.render(camera);

        batch.setProjectionMatrix(camera.combined);

        monstroRenderer.render(
            batch,
            obterInimigosParaRenderizacao(),
            player
        );

        tutorialRenderer.renderEspantalho(
            batch,
            mapRenderer.getIndiceMapaAtual() == 0
                ? areaEspantalhoTutorial
                : null,
            delta
        );

        playerRenderer.render(
            batch,
            player,
            jogadorCombate,
            combateAtivo
        );

        if (fogueiraDisponivel) {
            fogueira.render(delta);
        }

        if (combateAtivo || inventarioAberto || tutorialExplicacaoAberta) {
            combatInterface.render(delta);
        }

        tutorialOverlay.render(delta);

        if (explorationController.getEstado() == ExplorationState.PAUSADO) {
            pauseMenu.render(delta);
        }
    }

    @Override
    public void resize(int width, int height) {

        viewport.update(width, height, true);

        combatInterface.resize(width, height);
        pauseMenu.resize(width, height);
        fogueira.resize(width, height);
        tutorialOverlay.resize(width, height);
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {

        if (batch != null) {
            batch.dispose();
            batch = null;
        }

        if (playerRenderer != null) {
            playerRenderer.dispose();
            playerRenderer = null;
        }

        if (mapRenderer != null) {
            mapRenderer.dispose();
            mapRenderer = null;
        }

        if (pauseMenu != null) {
            pauseMenu.dispose();
            pauseMenu = null;
        }

        if (monstroRenderer != null) {
            monstroRenderer.dispose();
            monstroRenderer = null;
        }

        if (combatInterface != null) {
            combatInterface.dispose();
            combatInterface = null;
        }

        if (fogueira != null) {
            fogueira.dispose();
            fogueira = null;
        }

        if (tutorialOverlay != null) {
            tutorialOverlay.dispose();
            tutorialOverlay = null;
        }

        if (tutorialRenderer != null) {
            tutorialRenderer.dispose();
            tutorialRenderer = null;
        }
    }
}
