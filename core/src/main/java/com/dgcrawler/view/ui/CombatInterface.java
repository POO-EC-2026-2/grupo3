package com.dgcrawler.view.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.dgcrawler.backend.model.Habilidade;

import java.util.List;
import java.util.function.IntConsumer;

import static com.dgcrawler.view.screens.MainMenuScreen.getBitmapFont;

public class CombatInterface {

    private final Stage stage;

    private BitmapFont font;

    private Texture texturaMarcador;
    private Texture texturaPainel;
    private Texture texturaHp;
    private Texture texturaStm;
    private Texture texturaVazio;
    private Texture texturaInventario;

    // Ícones usados no painel de detalhes das habilidades.
    private Texture texturaEfeitoBurn;
    private Texture texturaEfeitoPoison;
    private Texture texturaEfeitoStun;

    private Sound somAcerto;

    private BarraSegmentada barraHp;
    private BarraSegmentada barraStm;

    private final Label[] nomesInimigos = new Label[3];
    private final BarraSegmentada[] barrasInimigos = new BarraSegmentada[3];
    private final Table[] indicadoresInimigos = new Table[3];
    private final boolean[] inimigosVivos = new boolean[3];

    private final TextButton[] botoesHabilidades = new TextButton[4];
    private final Habilidade[] habilidadesAtuais = new Habilidade[4];

    private final Table painelHabilidades = new Table();
    private final Table painelDetalhesHabilidade = new Table();

    private Label.LabelStyle estiloDetalhes;

    private Image imagemInventario;
    private TextButton botaoFecharInventario;
    private Table painelInferior;
    private Table painelInimigos;

    private Image imagemEspada;
    private Image imagemMartelo;
    private Image imagemPocaoHp;
    private Image imagemPocaoStm;
    private Image marcadorArma;

    private Label quantidadePocaoHp;
    private Label quantidadePocaoStm;

    private IntConsumer onWeaponSelected;
    private Runnable onHpPotionSelected;
    private Runnable onStmPotionSelected;

    private int armaEquipada = 0;

    private boolean podeUsarPocaoHp;
    private boolean podeUsarPocaoStm;
    private boolean inventarioAberto;
    private boolean modoInventarioExploracao;

    private IntConsumer onTargetSelected;
    private IntConsumer onSkillSelected;

    private boolean selecaoAlvoAtiva;
    private int alvoSelecionado = -1;

    private final Runnable onAttack;
    private final Runnable onSkill;
    private final Runnable onInventory;

    public CombatInterface(
        Runnable onAttack,
        Runnable onSkill,
        Runnable onInventory
    ) {
        this.onAttack = onAttack;
        this.onSkill = onSkill;
        this.onInventory = onInventory;

        stage = new Stage(new FitViewport(640, 480));

        carregarRecursos();
        criarInterface();

        stage.getRoot().setVisible(false);
    }

    private void carregarRecursos() {

        font = getBitmapFont("fonts/Cinzel-Regular.ttf", 48);
        font.getData().setScale(1f / 3f);

        texturaPainel = criarTextura(
            new Color(0.08f, 0.06f, 0.05f, 0.92f)
        );

        texturaHp = criarTextura(Color.RED);
        texturaStm = criarTextura(Color.GOLD);
        texturaVazio = criarTextura(Color.DARK_GRAY);

        texturaInventario = new Texture(
            Gdx.files.internal("inventario/inv1.0.png")
        );

        texturaInventario.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        // Carrega a imagem personalizada do marcador.
        texturaMarcador = new Texture(
            Gdx.files.internal("inventario/marcador.png")
        );

        texturaMarcador.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        // Estes são os mesmos ícones de status utilizados no jogo.
        texturaEfeitoBurn = carregarIconeEfeito("combate/burn.png");
        texturaEfeitoPoison = carregarIconeEfeito("combate/poison.png");
        texturaEfeitoStun = carregarIconeEfeito("combate/stun.png");

        // Mantém intacta a integração de áudio já existente.
        somAcerto = Gdx.audio.newSound(
            Gdx.files.internal("sons/acerto.ogg")
        );
    }

    private Texture carregarIconeEfeito(String caminho) {
        Texture textura = new Texture(Gdx.files.internal(caminho));
        textura.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );
        return textura;
    }

    public void tocarSomAcerto() {
        if (somAcerto != null) {
            somAcerto.play();
        }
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

        return new TextureRegionDrawable(
            new TextureRegion(textura)
        );
    }

    public void setOnTargetSelected(IntConsumer callback) {
        this.onTargetSelected = callback;
    }

    public void setOnSkillSelected(IntConsumer callback) {
        this.onSkillSelected = callback;
    }

    private void criarInterface() {

        TextureRegionDrawable fundo = criarDrawable(texturaPainel);

        Label.LabelStyle labelStyle = new Label.LabelStyle(
            font,
            Color.WHITE
        );

        TextButton.TextButtonStyle buttonStyle =
            new TextButton.TextButtonStyle();

        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.GOLD;
        buttonStyle.downFontColor = Color.ORANGE;

        criarPainelInferior(labelStyle, buttonStyle, fundo);
        criarPainelInimigos(labelStyle, fundo);

        criarPainelHabilidades(
            labelStyle,
            buttonStyle,
            fundo
        );

        criarPainelInventario(buttonStyle);
    }

    private void criarPainelInferior(
        Label.LabelStyle labelStyle,
        TextButton.TextButtonStyle buttonStyle,
        TextureRegionDrawable fundo
    ) {

        painelInferior = new Table();

        painelInferior.setBackground(fundo);
        painelInferior.setSize(640, 105);
        painelInferior.setPosition(0, 12);

        painelInferior.left().bottom();
        painelInferior.setTouchable(Touchable.childrenOnly);

        Table atributos = new Table();
        atributos.setTouchable(Touchable.childrenOnly);

        Label nomeJogador = new Label(
            "JOGADOR",
            labelStyle
        );

        barraHp = new BarraSegmentada(
            20,
            criarDrawable(texturaHp),
            criarDrawable(texturaVazio)
        );

        barraStm = new BarraSegmentada(
            10,
            criarDrawable(texturaStm),
            criarDrawable(texturaVazio)
        );

        atributos.add(nomeJogador)
            .left()
            .padBottom(5);

        atributos.row();

        atributos.add(barraHp.getTable())
            .left();

        atributos.row();

        atributos.add(barraStm.getTable())
            .left();

        Table botoes = new Table();
        botoes.setTouchable(Touchable.childrenOnly);
        botoes.left();

        TextButton ataque = criarBotao(
            "ATAQUE",
            buttonStyle,
            () -> {
                tocarSomAcerto();
                if (onAttack != null) {
                    onAttack.run();
                }
            }
        );

        TextButton habilidade = criarBotao(
            "HABILIDADE",
            buttonStyle,
            this::abrirPainelHabilidades
        );

        TextButton inventario = criarBotao(
            "INVENTÁRIO",
            buttonStyle,
            this::abrirPainelInventario
        );

        ataque.setName("ATAQUE");
        habilidade.setName("HABILIDADE");
        inventario.setName("INVENTARIO");

        botoes.add(ataque)
            .size(100, 40)
            .padRight(8);

        botoes.add(habilidade)
            .size(110, 40)
            .padRight(8);

        botoes.add(inventario)
            .size(110, 40);

        painelInferior.add(atributos)
            .width(210)
            .left()
            .padLeft(15)
            .padBottom(32);

        painelInferior.add(botoes)
            .width(383)
            .left()
            .padLeft(32)
            .padBottom(32);

        stage.addActor(painelInferior);
    }

    private TextButton criarBotao(
        String texto,
        TextButton.TextButtonStyle estilo,
        Runnable acao
    ) {

        TextButton botao = new TextButton(texto, estilo);

        botao.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {

                if (acao != null) {
                    acao.run();
                }
            }
        });

        return botao;
    }

    private void criarPainelInimigos(
        Label.LabelStyle labelStyle,
        TextureRegionDrawable fundo
    ) {

        painelInimigos = new Table();

        painelInimigos.setFillParent(true);
        painelInimigos.top();
        painelInimigos.setTouchable(Touchable.childrenOnly);

        for (int i = 0; i < 3; i++) {

            final int indice = i;

            Table indicador = new Table();

            indicador.setBackground(fundo);
            indicador.setTouchable(Touchable.disabled);

            indicador.padTop(8);
            indicador.padLeft(10);
            indicador.padRight(10);
            indicador.padBottom(14);

            indicador.addListener(new ClickListener() {

                @Override
                public void clicked(InputEvent event, float x, float y) {

                    if (!selecaoAlvoAtiva || !inimigosVivos[indice]) {
                        return;
                    }

                    alvoSelecionado = indice;

                    setSelecaoAlvoAtiva(false);
                    tocarSomAcerto();

                    if (onTargetSelected != null) {
                        onTargetSelected.accept(indice);
                    }
                }
            });

            indicadoresInimigos[i] = indicador;

            nomesInimigos[i] = new Label(
                "INIMIGO",
                labelStyle
            );

            nomesInimigos[i].setAlignment(Align.center);

            barrasInimigos[i] = new BarraSegmentada(
                10,
                criarDrawable(texturaHp),
                criarDrawable(texturaVazio)
            );

            indicador.add(nomesInimigos[i])
                .width(170)
                .center()
                .padBottom(6);

            indicador.row();

            indicador.add(barrasInimigos[i].getTable())
                .center()
                .padBottom(8);

            painelInimigos.add(indicador)
                .width(190)
                .height(64)
                .pad(10);
        }

        stage.addActor(painelInimigos);
    }

    private void criarPainelHabilidades(
        Label.LabelStyle labelStyle,
        TextButton.TextButtonStyle buttonStyle,
        TextureRegionDrawable fundo
    ) {

        painelHabilidades.setBackground(fundo);
        painelHabilidades.setSize(300, 210);
        painelHabilidades.setPosition(170, 135);

        painelHabilidades.top().pad(10);
        painelHabilidades.setTouchable(Touchable.childrenOnly);

        painelHabilidades.add(
            new Label("HABILIDADES", labelStyle)
        ).padBottom(8);

        painelHabilidades.row();

        estiloDetalhes = new Label.LabelStyle(font, Color.WHITE);

        for (int i = 0; i < botoesHabilidades.length; i++) {

            final int indice = i;

            TextButton botao = new TextButton(
                "Habilidade",
                buttonStyle
            );

            botao.setDisabled(true);

            botao.addListener(new ClickListener() {

                @Override
                public void enter(
                    InputEvent event,
                    float x,
                    float y,
                    int pointer,
                    Actor fromActor
                ) {
                    // pointer == -1 representa a movimentação do mouse.
                    if (pointer == -1) {
                        mostrarDetalhesHabilidade(indice);
                    }
                }

                @Override
                public void exit(
                    InputEvent event,
                    float x,
                    float y,
                    int pointer,
                    Actor toActor
                ) {
                    if (pointer == -1) {
                        ocultarDetalhesHabilidade();
                    }
                }

                @Override
                public void clicked(InputEvent event, float x, float y) {

                    if (botao.isDisabled()) {
                        return;
                    }

                    ocultarDetalhesHabilidade();
                    painelHabilidades.setVisible(false);
                    tocarSomAcerto();

                    if (onSkillSelected != null) {
                        onSkillSelected.accept(indice);
                    }
                }
            });

            botoesHabilidades[i] = botao;

            painelHabilidades.add(botao)
                .width(260)
                .height(30)
                .padBottom(4);

            painelHabilidades.row();
        }

        TextButton voltar = new TextButton(
            "VOLTAR",
            buttonStyle
        );

        voltar.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {
                fecharPainelHabilidades();
            }
        });

        painelHabilidades.add(voltar)
            .width(100)
            .height(30)
            .padTop(5);

        painelHabilidades.setVisible(false);
        stage.addActor(painelHabilidades);

        criarPainelDetalhesHabilidade(fundo);
    }

    private void criarPainelDetalhesHabilidade(TextureRegionDrawable fundo) {

        painelDetalhesHabilidade.setBackground(fundo);
        painelDetalhesHabilidade.setSize(180, 190);
        painelDetalhesHabilidade.setPosition(450, 145);
        painelDetalhesHabilidade.top().left().pad(9);
        painelDetalhesHabilidade.setTouchable(Touchable.disabled);
        painelDetalhesHabilidade.setVisible(false);

        // É adicionado depois do painel de habilidades para ficar desenhado à frente.
        stage.addActor(painelDetalhesHabilidade);
    }

    private void mostrarDetalhesHabilidade(int indice) {

        if (indice < 0 || indice >= habilidadesAtuais.length) {
            return;
        }

        Habilidade habilidade = habilidadesAtuais[indice];

        if (habilidade == null || !painelHabilidades.isVisible()) {
            ocultarDetalhesHabilidade();
            return;
        }

        painelDetalhesHabilidade.clearChildren();

        painelDetalhesHabilidade.add()
            .width(162)
            .left()
            .padBottom(7);
        painelDetalhesHabilidade.row();

        adicionarLinhaDetalhe("Dano: " + habilidade.getDano());
        adicionarLinhaDetalhe("Custo: " + habilidade.getCusto() + " STM");

        String tipo = habilidade.getTipo();
        if (tipo != null && !tipo.isBlank()) {
            adicionarLinhaDetalhe("Tipo: " + tipo);
        }

        boolean possuiEfeito = false;

        if (habilidade.isBurn()) {
            adicionarEfeitoDetalhe(texturaEfeitoBurn, "Queimadura");
            possuiEfeito = true;
        }

        if (habilidade.isPoison()) {
            adicionarEfeitoDetalhe(texturaEfeitoPoison, "Veneno");
            possuiEfeito = true;
        }

        if (habilidade.isStun()) {
            adicionarEfeitoDetalhe(texturaEfeitoStun, "Atordoamento");
            possuiEfeito = true;
        }

        if (habilidade.isLifesteal()) {
            adicionarLinhaDetalhe("Roubo de vida");
            possuiEfeito = true;
        }

        if (habilidade.isStmSteal()) {
            adicionarLinhaDetalhe("Roubo de STM");
            possuiEfeito = true;
        }

        if (!possuiEfeito) {
            adicionarLinhaDetalhe("Sem efeitos adicionais");
        }

        painelDetalhesHabilidade.setVisible(true);
        painelDetalhesHabilidade.toFront();
    }

    private void adicionarLinhaDetalhe(String texto) {

        Label linha = new Label(texto, estiloDetalhes);
        linha.setWrap(true);
        linha.setAlignment(Align.left);

        painelDetalhesHabilidade.add(linha)
            .width(162)
            .left()
            .padBottom(5);
        painelDetalhesHabilidade.row();
    }

    private void adicionarEfeitoDetalhe(Texture textura, String nome) {

        Table linha = new Table();
        linha.left();
        linha.setTouchable(Touchable.disabled);

        Image icone = new Image(criarDrawable(textura));
        icone.setSize(16, 16);

        Label texto = new Label(nome, estiloDetalhes);
        texto.setWrap(true);

        linha.add(icone)
            .size(16, 16)
            .padRight(6)
            .left();
        linha.add(texto)
            .width(138)
            .left();

        painelDetalhesHabilidade.add(linha)
            .width(162)
            .left()
            .padBottom(5);
        painelDetalhesHabilidade.row();
    }

    private void ocultarDetalhesHabilidade() {
        painelDetalhesHabilidade.setVisible(false);
    }

    private void abrirPainelHabilidades() {

        fecharPainelInventario();

        if (onSkill != null) {
            onSkill.run();
        }

        ocultarDetalhesHabilidade();
        painelHabilidades.setVisible(true);
    }

    public void fecharPainelHabilidades() {
        ocultarDetalhesHabilidade();
        painelHabilidades.setVisible(false);
    }

    private void criarPainelInventario(
        TextButton.TextButtonStyle buttonStyle
    ) {

        TextureRegion regiaoPainel = new TextureRegion(
            texturaInventario,
            220,
            15,
            230,
            230
        );

        imagemInventario = new Image(
            new TextureRegionDrawable(regiaoPainel)
        );

        imagemInventario.setSize(240, 240);
        imagemInventario.setPosition(200, 60);
        imagemInventario.setVisible(false);
        imagemInventario.setTouchable(Touchable.disabled);

        stage.addActor(imagemInventario);

        imagemEspada = criarItemInventario(
            new TextureRegion(texturaInventario, 15, 207, 33, 144),
            219, 75, 46, 174,
            () -> {
                if (onWeaponSelected != null) {
                    onWeaponSelected.accept(0);
                }
            }
        );

        imagemMartelo = criarItemInventario(
            new TextureRegion(texturaInventario, 54, 207, 57, 148),
            271, 75, 66, 174,
            () -> {
                if (onWeaponSelected != null) {
                    onWeaponSelected.accept(1);
                }
            }
        );

        imagemPocaoHp = criarItemInventario(
            new TextureRegion(texturaInventario, 135, 280, 18, 29),
            363, 222, 22, 35,
            () -> {
                if (onHpPotionSelected != null) {
                    onHpPotionSelected.run();
                }
            }
        );

        imagemPocaoStm = criarItemInventario(
            new TextureRegion(texturaInventario, 139, 318, 9, 30),
            365, 167, 18, 36,
            () -> {
                if (onStmPotionSelected != null) {
                    onStmPotionSelected.run();
                }
            }
        );

        // Marcador visual usando a imagem personalizada.
        marcadorArma = new Image(
            criarDrawable(texturaMarcador)
        );

        marcadorArma.setSize(24, 24);
        marcadorArma.setTouchable(Touchable.disabled);
        marcadorArma.setVisible(false);

        stage.addActor(marcadorArma);

        Label.LabelStyle quantidadeStyle = new Label.LabelStyle(
            font,
            Color.LIGHT_GRAY
        );

        quantidadePocaoHp = new Label("0", quantidadeStyle);
        quantidadePocaoHp.setAlignment(Align.center);
        quantidadePocaoHp.setBounds(390, 243, 20, 26);
        quantidadePocaoHp.setVisible(false);

        quantidadePocaoStm = new Label("0", quantidadeStyle);
        quantidadePocaoStm.setAlignment(Align.center);
        quantidadePocaoStm.setBounds(388, 184, 20, 26);
        quantidadePocaoStm.setVisible(false);

        stage.addActor(quantidadePocaoHp);
        stage.addActor(quantidadePocaoStm);

        botaoFecharInventario = new TextButton(
            "X",
            buttonStyle
        );

        botaoFecharInventario.setSize(28, 28);
        botaoFecharInventario.setPosition(410, 270);
        botaoFecharInventario.setVisible(false);

        botaoFecharInventario.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {
                fecharPainelInventario();
            }
        });

        stage.addActor(botaoFecharInventario);
    }

    private Image criarItemInventario(
        TextureRegion regiao,
        float x,
        float y,
        float largura,
        float altura,
        Runnable acao
    ) {

        Image imagem = new Image(
            new TextureRegionDrawable(regiao)
        );

        imagem.setBounds(x, y, largura, altura);
        imagem.setTouchable(Touchable.enabled);
        imagem.setVisible(false);

        imagem.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {

                if (imagem.getTouchable() == Touchable.enabled
                    && acao != null) {

                    acao.run();
                }
            }
        });

        stage.addActor(imagem);

        return imagem;
    }

    public void setOnWeaponSelected(IntConsumer callback) {
        onWeaponSelected = callback;
    }

    public void setOnHpPotionSelected(Runnable callback) {
        onHpPotionSelected = callback;
    }

    public void setOnStmPotionSelected(Runnable callback) {
        onStmPotionSelected = callback;
    }

    public void atualizarInventario(
        int arma,
        int quantidadeHp,
        int quantidadeStm,
        boolean podeUsarHp,
        boolean podeUsarStm
    ) {

        armaEquipada = arma;

        quantidadePocaoHp.setText(String.valueOf(quantidadeHp));
        quantidadePocaoStm.setText(String.valueOf(quantidadeStm));

        podeUsarPocaoHp = podeUsarHp;
        podeUsarPocaoStm = podeUsarStm;

        imagemPocaoHp.setTouchable(
            podeUsarHp ? Touchable.enabled : Touchable.disabled
        );

        imagemPocaoStm.setTouchable(
            podeUsarStm ? Touchable.enabled : Touchable.disabled
        );

        atualizarVisualInventario();
    }

    private void atualizarVisualInventario() {

        if (imagemEspada == null || marcadorArma == null) {
            return;
        }

        // Os desenhos dos itens já existem na textura de fundo.
        // As imagens ficam transparentes para preservar as hitboxes.
        imagemEspada.setColor(1f, 1f, 1f, 0f);
        imagemMartelo.setColor(1f, 1f, 1f, 0f);
        imagemPocaoHp.setColor(1f, 1f, 1f, 0f);
        imagemPocaoStm.setColor(1f, 1f, 1f, 0f);

        // Posiciona o marcador sobre a arma equipada.
        if (armaEquipada == 0) {
            marcadorArma.setPosition(213, 260);
        } else {
            marcadorArma.setPosition(266, 267);
        }

        marcadorArma.setVisible(inventarioAberto);
    }

    private void abrirPainelInventario() {

        fecharPainelHabilidades();

        inventarioAberto = true;

        imagemInventario.setVisible(true);
        botaoFecharInventario.setVisible(true);

        imagemEspada.setVisible(true);
        imagemMartelo.setVisible(true);
        imagemPocaoHp.setVisible(true);
        imagemPocaoStm.setVisible(true);

        quantidadePocaoHp.setVisible(true);
        quantidadePocaoStm.setVisible(true);

        atualizarVisualInventario();

        if (onInventory != null) {
            onInventory.run();
        }
    }

    public void fecharPainelInventario() {

        inventarioAberto = false;

        imagemInventario.setVisible(false);
        botaoFecharInventario.setVisible(false);
        marcadorArma.setVisible(false);

        imagemEspada.setVisible(false);
        imagemMartelo.setVisible(false);
        imagemPocaoHp.setVisible(false);
        imagemPocaoStm.setVisible(false);

        quantidadePocaoHp.setVisible(false);
        quantidadePocaoStm.setVisible(false);
    }

    public void alternarPainelInventario() {

        if (inventarioAberto) {
            fecharPainelInventario();
        } else {
            abrirPainelInventario();
        }
    }

    public boolean isPainelInventarioAberto() {
        return inventarioAberto;
    }

    public void setModoInventarioExploracao(boolean ativo) {

        modoInventarioExploracao = ativo;

        if (painelInferior != null) {
            painelInferior.setVisible(!ativo);
        }

        if (painelInimigos != null) {
            painelInimigos.setVisible(!ativo);
        }

        if (ativo) {
            fecharPainelHabilidades();
        }
    }

    public void atualizarJogador(
        int hp,
        int hpMax,
        int stm,
        int stmMax
    ) {

        barraHp.atualizar(hp, hpMax);
        barraStm.atualizar(stm, stmMax);
    }

    public void atualizarInimigo(
        int indice,
        String nome,
        int hp,
        int hpMax
    ) {

        if (indice < 0 || indice >= indicadoresInimigos.length) {
            return;
        }

        inimigosVivos[indice] = hp > 0;

        nomesInimigos[indice].setText(
            nome == null || nome.isBlank()
                ? "INIMIGO"
                : nome
        );

        barrasInimigos[indice].atualizar(hp, hpMax);

        atualizarCorIndicador(indice);
    }

    private void atualizarCorIndicador(int indice) {

        if (!inimigosVivos[indice]) {

            indicadoresInimigos[indice].setColor(Color.GRAY);
            nomesInimigos[indice].setColor(Color.GRAY);

        } else if (indice == alvoSelecionado) {

            indicadoresInimigos[indice].setColor(Color.GOLD);
            nomesInimigos[indice].setColor(Color.GOLD);

        } else {

            indicadoresInimigos[indice].setColor(Color.WHITE);
            nomesInimigos[indice].setColor(Color.WHITE);
        }
    }

    public void setQuantidadeInimigos(int quantidade) {

        int quantidadeVisivel = MathUtils.clamp(
            quantidade,
            0,
            indicadoresInimigos.length
        );

        for (int i = 0; i < indicadoresInimigos.length; i++) {

            boolean visivel = i < quantidadeVisivel;

            Table indicador = indicadoresInimigos[i];

            if (indicador == null) {
                continue;
            }

            indicador.setVisible(visivel);

            if (!visivel) {

                inimigosVivos[i] = false;

                indicador.setTouchable(
                    Touchable.disabled
                );
            }
        }
    }

    public void setSelecaoAlvoAtiva(boolean ativa) {

        selecaoAlvoAtiva = ativa;

        for (int i = 0; i < indicadoresInimigos.length; i++) {

            if (indicadoresInimigos[i] == null) {
                continue;
            }

            boolean disponivel =
                ativa
                    && indicadoresInimigos[i].isVisible()
                    && inimigosVivos[i];

            indicadoresInimigos[i].setTouchable(
                disponivel
                    ? Touchable.enabled
                    : Touchable.disabled
            );

            atualizarCorIndicador(i);
        }
    }

    public void setAlvoSelecionado(int indice) {

        alvoSelecionado = indice;

        for (int i = 0; i < indicadoresInimigos.length; i++) {
            atualizarCorIndicador(i);
        }
    }

    public void atualizarHabilidades(
        List<Habilidade> habilidades,
        int stmAtual
    ) {

        for (int i = 0; i < botoesHabilidades.length; i++) {

            TextButton botao = botoesHabilidades[i];

            if (i >= habilidades.size()) {

                habilidadesAtuais[i] = null;
                botao.setVisible(false);
                botao.setDisabled(true);

                continue;
            }

            Habilidade habilidade = habilidades.get(i);
            habilidadesAtuais[i] = habilidade;

            botao.setVisible(true);

            botao.setText(
                habilidade.getNomeSkill()
                    + " - STM "
                    + habilidade.getCusto()
            );

            botao.setDisabled(
                stmAtual < habilidade.getCusto()
            );
        }

        // Se a lista mudou enquanto o cursor estava sobre um botão, atualiza
        // os dados exibidos para não deixar informações antigas na tela.
        if (painelDetalhesHabilidade.isVisible()) {
            ocultarDetalhesHabilidade();
        }
    }

    public void setVisible(boolean visible) {
        stage.getRoot().setVisible(visible);
        if (!visible) {
            ocultarDetalhesHabilidade();
        }
    }

    public void render(float delta) {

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

        texturaPainel.dispose();
        texturaHp.dispose();
        texturaStm.dispose();
        texturaVazio.dispose();

        font.dispose();

        if (texturaInventario != null) {
            texturaInventario.dispose();
        }

        if (texturaMarcador != null) {
            texturaMarcador.dispose();
        }

        if (texturaEfeitoBurn != null) {
            texturaEfeitoBurn.dispose();
        }

        if (texturaEfeitoPoison != null) {
            texturaEfeitoPoison.dispose();
        }

        if (texturaEfeitoStun != null) {
            texturaEfeitoStun.dispose();
        }

        if (somAcerto != null) {
            somAcerto.dispose();
        }
    }

    private static class BarraSegmentada {

        private final Table table;
        private final Image[] segmentos;

        private final TextureRegionDrawable cheio;
        private final TextureRegionDrawable vazio;

        BarraSegmentada(
            int quantidade,
            TextureRegionDrawable cheio,
            TextureRegionDrawable vazio
        ) {

            this.cheio = cheio;
            this.vazio = vazio;

            table = new Table();
            segmentos = new Image[quantidade];

            for (int i = 0; i < quantidade; i++) {

                segmentos[i] = new Image(vazio);

                table.add(segmentos[i])
                    .size(7, 8)
                    .padRight(2);
            }
        }

        void atualizar(int atual, int maximo) {

            int preenchidos = 0;

            if (maximo > 0) {

                preenchidos = Math.round(
                    (float) atual / maximo * segmentos.length
                );
            }

            preenchidos = MathUtils.clamp(
                preenchidos,
                0,
                segmentos.length
            );

            for (int i = 0; i < segmentos.length; i++) {

                segmentos[i].setDrawable(
                    i < preenchidos ? cheio : vazio
                );
            }
        }

        Table getTable() {
            return table;
        }
    }
}
