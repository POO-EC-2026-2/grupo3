package com.dgcrawler.view.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.dgcrawler.model.MonstroAnimacaoTipo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MonstroAnimacaoFactory {

    private static final String BASE_ZUMBI = "enemies/zombie/";
    private static final String BASE_MIMICO = "enemies/mimic/";
    private static final String BASE_ESQUELETO = "enemies/esqueleto/";
    private static final String BASE_GHOUL = "enemies/ghoul/";
    private static final String BASE_BANSHEE = "enemies/banshee/";
    private static final String BASE_BEHOLDER = "enemies/beholder/";
    private static final String BASE_ELEMENTAL_FOGO = "enemies/elemental de fogo/";
    private static final String BASE_CAVEIRA_FOGO = "enemies/caveira de fogo/";
    private static final String BASE_DRAGAO = "enemies/dragão/";

    private static final int TAMANHO_QUADRO_ESQUELETO = 32;
    private static final int TAMANHO_QUADRO_48 = 48;

    private static final float DURACAO_FRAME = 0.20f;
    private static final float DURACAO_FRAME_BEHOLDER_IDLE = 0.25f;
    private static final float DURACAO_FRAME_BEHOLDER_SLEEP = 0.30f;


    public Map<String, MonstroAnimacao> criarAnimacoes() {

        Map<String, MonstroAnimacao> animacoes = new HashMap<>();

        animacoes.put("zumbi", criarZumbi());

        if (spritesMimicoDisponiveis()) {
            animacoes.put("mimic", criarMimico());
        } else {
            System.out.println(
                "[MIMICO] Sprites não encontrados. Coloque mimic-idle.png, "
                    + "mimic-attack.png e mimic-death.png em assets/enemies/mimic/."
            );
        }

        if (Gdx.files.internal(BASE_ESQUELETO + "esqueleto_idle.png").exists()) {
            animacoes.put("esqueleto", criarEsqueleto());
        } else {
            System.out.println(
                "[ESQUELETO] Sprite idle não encontrado em assets/"
                    + BASE_ESQUELETO + "esqueleto_idle.png."
            );
        }

        if (Gdx.files.internal(BASE_GHOUL + "Ghoul_Big_Down_Idle-Sheet6.png").exists()) {
            animacoes.put("ghoul", criarGhoul());
        }

        if (Gdx.files.internal(BASE_BANSHEE + "Banshee_idle.png").exists()
            && Gdx.files.internal(BASE_BANSHEE + "banshee_death.png").exists()) {
            animacoes.put("banshee", criarBanshee());
        }

        if (Gdx.files.internal(BASE_BEHOLDER + "beholder_dormindo.png").exists()
            && Gdx.files.internal(BASE_BEHOLDER + "beholder_idle.png").exists()
            && Gdx.files.internal(BASE_BEHOLDER + "beholder_death.png").exists()) {
            animacoes.put("beholder", criarBeholder());
        }

        if (Gdx.files.internal(BASE_ELEMENTAL_FOGO + "elemental_fogo_idle.png").exists()
            && Gdx.files.internal(BASE_ELEMENTAL_FOGO + "elemental_fogo_death.png").exists()) {
            animacoes.put("espirito de fogo", criarElementalFogo());
        }

        // Os sprites da Caveira de Fogo já estão no projeto. A configuração
        // visual fica pronta, mas ela só poderá ser instanciada quando houver
        // um registro correspondente na tabela de monstros.
        if (Gdx.files.internal(BASE_CAVEIRA_FOGO + "caveira_fogo_idle.png").exists()
            && Gdx.files.internal(BASE_CAVEIRA_FOGO + "caveira_fogo_death.png").exists()) {
            animacoes.put("caveira de fogo", criarCaveiraFogo());
        }

        if (Gdx.files.internal(BASE_DRAGAO + "flying_dragon-red.png").exists()) {
            animacoes.put("dragao", criarDragao());
        }

        return animacoes;
    }

    private MonstroAnimacao criarZumbi() {

        // IDLE
        Texture idleDown = carregarTextura(
            "Zombie_Small_Down_Idle-Sheet6.png"
        );

        Texture idleUp = carregarTextura(
            "Zombie_Small_Up_Idle-Sheet6.png"
        );

        Texture idleRight = carregarTextura(
            "Zombie_Small_Side_Idle-Sheet6.png"
        );

        Texture idleLeft = carregarTextura(
            "Zombie_Small_Side-left_Idle-Sheet6.png"
        );

        // WALK
        Texture walkDown = carregarTextura(
            "Zombie_Small_Down_walk-Sheet6.png"
        );

        Texture walkUp = carregarTextura(
            "Zombie_Small_Up_walk-Sheet6.png"
        );

        Texture walkRight = carregarTextura(
            "Zombie_Small_Side_Walk-Sheet6.png"
        );

        Texture walkLeft = carregarTextura(
            "Zombie_Small_Side-left_Walk-Sheet6.png"
        );

        // ATTACK
        Texture attackDown = carregarTextura(
            "Zombie_Small_Down_First-Attack-Sheet4.png"
        );

        Texture attackUp = carregarTextura(
            "Zombie_Small_Up_First-Attack-Sheet4.png"
        );

        Texture attackRight = carregarTextura(
            "Zombie_Small_Side_First-Attack-Sheet4.png"
        );

        Texture attackLeft = carregarTextura(
            "Zombie_Small_Side-left_First-Attack-Sheet4.png"
        );

        // DEATH
        Texture deathRight = carregarTextura(
            "Zombie_Small_Side_First-Death-Sheet6.png"
        );

        Texture deathLeft = carregarTextura(
            "Zombie_Small_Side-left_First-Death-Sheet6.png"
        );

        MonstroAnimacao animacao = new MonstroAnimacao(
            1f,
            idleDown,
            idleUp,
            idleRight,
            idleLeft,
            walkDown,
            walkUp,
            walkRight,
            walkLeft,
            attackDown,
            attackUp,
            attackRight,
            attackLeft,
            deathRight,
            deathLeft
        );

        // IDLE
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            criarAnimacao(idleDown, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleUp, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleRight, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleLeft, 6, Animation.PlayMode.LOOP)
        );

        // WALK
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.WALK,
            criarAnimacao(walkDown, 6, Animation.PlayMode.LOOP),
            criarAnimacao(walkUp, 6, Animation.PlayMode.LOOP),
            criarAnimacao(walkRight, 6, Animation.PlayMode.LOOP),
            criarAnimacao(walkLeft, 6, Animation.PlayMode.LOOP)
        );

        // ATTACK
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.ATTACK,
            criarAnimacao(attackDown, 4, Animation.PlayMode.NORMAL),
            criarAnimacao(attackUp, 4, Animation.PlayMode.NORMAL),
            criarAnimacao(attackRight, 4, Animation.PlayMode.NORMAL),
            criarAnimacao(attackLeft, 4, Animation.PlayMode.NORMAL)
        );

        // DEATH
        // Esse spritesheet só possui as orientações laterais.
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            null,
            null,
            criarAnimacao(deathRight, 6, Animation.PlayMode.NORMAL),
            criarAnimacao(deathLeft, 6, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }




    /**
     * Ghoul: seis quadros de idle, oito de caminhada e sete de morte.
     * O spritesheet possui orientações DOWN, UP, RIGHT e LEFT separadas.
     */
    private MonstroAnimacao criarGhoul() {

        Texture idleDown = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Down_Idle-Sheet6.png"
        );
        Texture idleUp = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Up_Idle-Sheet6.png"
        );
        Texture idleRight = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Side_Idle-Sheet6.png"
        );
        Texture idleLeft = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Side-left_Idle-Sheet6.png"
        );

        Texture walkDown = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Down_Walk-Sheet8.png"
        );
        Texture walkUp = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Up_Walk-Sheet8.png"
        );
        Texture walkRight = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Side_Walk-Sheet8.png"
        );
        Texture walkLeft = carregarTexturaDiretorio(
            BASE_GHOUL, "Ghoul_Big_Side-left_Walk-Sheet8.png"
        );

        Texture deathRight = carregarSpritesheetHorizontal(
            BASE_GHOUL,
            "Ghoul_Big_Side_First-Death-Sheet7.png",
            7,
            "GHOUL-DEATH"
        );
        Texture deathLeft = carregarSpritesheetHorizontal(
            BASE_GHOUL,
            "Ghoul_Big_Side-left_First-Death-Sheet7.png",
            7,
            "GHOUL-DEATH"
        );

        MonstroAnimacao animacao = new MonstroAnimacao(
            1.5f,
            idleDown, idleUp, idleRight, idleLeft,
            walkDown, walkUp, walkRight, walkLeft,
            deathRight, deathLeft
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            criarAnimacao(idleDown, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleUp, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleRight, 6, Animation.PlayMode.LOOP),
            criarAnimacao(idleLeft, 6, Animation.PlayMode.LOOP)
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.WALK,
            criarAnimacao(walkDown, 8, Animation.PlayMode.LOOP),
            criarAnimacao(walkUp, 8, Animation.PlayMode.LOOP),
            criarAnimacao(walkRight, 8, Animation.PlayMode.LOOP),
            criarAnimacao(walkLeft, 8, Animation.PlayMode.LOOP)
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            null,
            null,
            criarAnimacao(deathRight, 7, Animation.PlayMode.NORMAL),
            criarAnimacao(deathLeft, 7, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }

    /**
     * Banshee/Fantasma: animação de idle em quatro linhas direcionais,
     * mais a sequência horizontal de morte.
     */
    private MonstroAnimacao criarBanshee() {

        Texture idle = carregarTexturaDiretorio(
            BASE_BANSHEE, "Banshee_idle.png"
        );
        Texture emergence = carregarSpritesheetHorizontal(
            BASE_BANSHEE,
            "Banshee_surgimento.png",
            3,
            "BANSHEE-EMERGENCE"
        );
        Texture death = carregarSpritesheetHorizontal(
            BASE_BANSHEE,
            "banshee_death.png",
            4,
            "BANSHEE-DEATH"
        );

        MonstroAnimacao animacao = new MonstroAnimacao(
            1f,
            idle,
            emergence,
            death
        );

        Animation<TextureRegion> down = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            0, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> left = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            1, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> right = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            2, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> up = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            3, 3, Animation.PlayMode.LOOP
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            down, up, right, left
        );

        Animation<TextureRegion> surgimento = criarAnimacao(
            emergence, 3, Animation.PlayMode.NORMAL
        );
        Animation<TextureRegion> desaparecimento = criarAnimacao(
            emergence, 3, Animation.PlayMode.REVERSED
        );
        Animation<TextureRegion> olhosFlutuantes = new Animation<>(
            DURACAO_FRAME, surgimento.getKeyFrame(0f)
        );
        olhosFlutuantes.setPlayMode(Animation.PlayMode.LOOP);
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.HIDDEN, olhosFlutuantes
        );
        animacao.adicionarAnimacao(MonstroAnimacaoTipo.WAKE_UP, surgimento);
        animacao.adicionarAnimacao(MonstroAnimacaoTipo.VANISH, desaparecimento);

        // A Banshee não tem uma spritesheet de caminhada separada.
        // Reaproveitamos os mesmos quadros animados enquanto se desloca.
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.WALK,
            down, up, right, left
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            criarAnimacao(death, 4, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }

    /**
     * Beholder: duas poses em loop enquanto dorme, quatro quadros de idle
     * depois de acordar e dois quadros na animação de morte.
     */
    private MonstroAnimacao criarBeholder() {

        Texture sleep = carregarSpritesheetHorizontal(
            BASE_BEHOLDER,
            "beholder_dormindo.png",
            2,
            "BEHOLDER-SLEEP"
        );
        Texture idle = carregarTexturaDiretorio(
            BASE_BEHOLDER, "beholder_idle.png"
        );
        Texture death = carregarSpritesheetHorizontal(
            BASE_BEHOLDER,
            "beholder_death.png",
            2,
            "BEHOLDER-DEATH"
        );

        MonstroAnimacao animacao = new MonstroAnimacao(
            1f,
            sleep,
            idle,
            death
        );

        TextureRegion[][] quadrosSleep = TextureRegion.split(
            sleep,
            sleep.getWidth() / 2,
            sleep.getHeight()
        );

        Animation<TextureRegion> sleepAnimation = new Animation<>(
            DURACAO_FRAME_BEHOLDER_SLEEP,
            quadrosSleep[0]
        );

        sleepAnimation.setPlayMode(Animation.PlayMode.LOOP);

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.SLEEP,
            sleepAnimation
        );

        TextureRegion[][] quadrosIdle = TextureRegion.split(
            idle,
            105,
            105
        );

        // As duas linhas formam o ciclo de quatro poses do idle.
        TextureRegion[] todosQuadros = new TextureRegion[] {
            quadrosIdle[0][0],
            quadrosIdle[0][1],
            quadrosIdle[1][0],
            quadrosIdle[1][1]
        };

        Animation<TextureRegion> idleAnimation = new Animation<>(
            DURACAO_FRAME_BEHOLDER_IDLE,
            todosQuadros
        );

        idleAnimation.setPlayMode(Animation.PlayMode.LOOP);

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            idleAnimation
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            criarAnimacao(death, 2, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }

    /**
     * Espírito de Fogo: a folha de idle tem três quadros por direção.
     * Não existe folha de caminhada/ataque separada, então o idle é
     * reutilizado durante o deslocamento e durante o combate.
     */
    private MonstroAnimacao criarElementalFogo() {

        Texture idle = carregarTexturaDiretorio(
            BASE_ELEMENTAL_FOGO, "elemental_fogo_idle.png"
        );
        Texture death = carregarSpritesheetHorizontal(
            BASE_ELEMENTAL_FOGO,
            "elemental_fogo_death.png",
            3,
            "ELEMENTAL-FOGO-DEATH"
        );

        MonstroAnimacao animacao = new MonstroAnimacao(
            1f,
            idle,
            death
        );

        Animation<TextureRegion> down = criarAnimacaoGrade(
            idle, 8, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            0, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> left = criarAnimacaoGrade(
            idle, 8, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            1, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> right = criarAnimacaoGrade(
            idle, 8, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            2, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> up = criarAnimacaoGrade(
            idle, 8, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            3, 3, Animation.PlayMode.LOOP
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            down, up, right, left
        );
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.WALK,
            down, up, right, left
        );
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            criarAnimacao(death, 3, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }

    /**
     * Caveira de Fogo: configuração dos sprites já presentes no projeto.
     * O cadastro no banco permanece separado e não é criado com atributos
     * arbitrários nesta implementação.
     */
    private MonstroAnimacao criarCaveiraFogo() {

        Texture idle = carregarTexturaDiretorio(
            BASE_CAVEIRA_FOGO, "caveira_fogo_idle.png"
        );
        Texture death = carregarSpritesheetHorizontal(
            BASE_CAVEIRA_FOGO,
            "caveira_fogo_death.png",
            3,
            "CAVEIRA-FOGO-DEATH"
        );

        MonstroAnimacao animacao = new MonstroAnimacao(
            1f,
            idle,
            death
        );

        Animation<TextureRegion> right = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            0, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> left = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            1, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> down = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            2, 3, Animation.PlayMode.LOOP
        );
        Animation<TextureRegion> up = criarAnimacaoGrade(
            idle, 24, 8, TAMANHO_QUADRO_48, TAMANHO_QUADRO_48,
            3, 3, Animation.PlayMode.LOOP
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            down, up, right, left
        );
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.WALK,
            down, up, right, left
        );
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            criarAnimacao(death, 3, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }

    /**
     * Dragão da arena: a spritesheet contém quatro orientações com três
     * quadros cada. Ele permanece parado no ponto de spawn; não há arquivo
     * de morte separado nos assets atuais.
     */
    private MonstroAnimacao criarDragao() {

        Texture dragon = carregarTexturaDiretorio(
            BASE_DRAGAO, "flying_dragon-red.png"
        );

        if (dragon.getWidth() % 3 != 0 || dragon.getHeight() % 4 != 0) {
            dragon.dispose();
            throw new IllegalArgumentException(
                "[DRAGAO] flying_dragon-red.png precisa ter uma grade 3x4."
            );
        }

        TextureRegion[][] linhas = TextureRegion.split(
            dragon,
            dragon.getWidth() / 3,
            dragon.getHeight() / 4
        );

        MonstroAnimacao animacao = new MonstroAnimacao(1f, dragon);

        // Ordem de direções da configuração: DOWN, UP, RIGHT, LEFT.
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            criarAnimacaoLinha(linhas, 2, 3, Animation.PlayMode.LOOP),
            criarAnimacaoLinha(linhas, 0, 3, Animation.PlayMode.LOOP),
            criarAnimacaoLinha(linhas, 1, 3, Animation.PlayMode.LOOP),
            criarAnimacaoLinha(linhas, 3, 3, Animation.PlayMode.LOOP)
        );

        return animacao;
    }

    private Texture carregarTexturaDiretorio(
        String diretorioBase,
        String nomeArquivo
    ) {
        Texture textura = new Texture(
            Gdx.files.internal(diretorioBase + nomeArquivo)
        );
        textura.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        return textura;
    }

    private Animation<TextureRegion> criarAnimacaoGrade(
        Texture textura,
        int inicioX,
        int inicioY,
        int larguraQuadro,
        int alturaQuadro,
        int linha,
        int quantidadeQuadros,
        Animation.PlayMode modo
    ) {
        if (textura == null
            || quantidadeQuadros <= 0
            || larguraQuadro <= 0
            || alturaQuadro <= 0
            || inicioX < 0
            || inicioY < 0
            || linha < 0
            || inicioX + quantidadeQuadros * larguraQuadro > textura.getWidth()
            || inicioY + (linha + 1) * alturaQuadro > textura.getHeight()) {
            throw new IllegalArgumentException(
                "Grade de animação inválida para spritesheet."
            );
        }

        TextureRegion[] quadros = new TextureRegion[quantidadeQuadros];

        for (int i = 0; i < quantidadeQuadros; i++) {
            quadros[i] = new TextureRegion(
                textura,
                inicioX + i * larguraQuadro,
                inicioY + linha * alturaQuadro,
                larguraQuadro,
                alturaQuadro
            );
        }

        Animation<TextureRegion> animacao = new Animation<>(
            DURACAO_FRAME,
            quadros
        );
        animacao.setPlayMode(modo);
        return animacao;
    }

    private String encontrarArquivoMimico(String... nomes) {
        for (String nome : nomes) {
            if (Gdx.files.internal(BASE_MIMICO + nome).exists()) {
                return nome;
            }
        }
        return null;
    }

    private boolean spritesMimicoDisponiveis() {
        return encontrarArquivoMimico("mimic_idle.png", "mimic-idle.png") != null
            && encontrarArquivoMimico("mimic_attack.png", "mimic-attack.png") != null
            && encontrarArquivoMimico("mimic_death.png", "mimic-death.png") != null;
    }

    /**
     * O Mímico possui spritesheets exportados em uma tela maior, com
     * transparência ao redor dos quadros. Por isso não podemos dividir
     * a largura total da imagem igualmente.
     *
     * Esta rotina localiza as faixas de pixels visíveis na horizontal,
     * separa os quadros e os recompõe em uma spritesheet regular.
     */
    private MonstroAnimacao criarMimico() {
        String arquivoIdle = encontrarArquivoMimico(
            "mimic_idle.png", "mimic-idle.png"
        );
        String arquivoAttack = encontrarArquivoMimico(
            "mimic_attack.png", "mimic-attack.png"
        );
        String arquivoDeath = encontrarArquivoMimico(
            "mimic_death.png", "mimic-death.png"
        );

        if (arquivoIdle == null || arquivoAttack == null || arquivoDeath == null) {
            throw new IllegalStateException(
                "[MIMICO] Não encontrei os três PNGs em assets/" + BASE_MIMICO
                + ". Use mimic_idle.png/mimic-idle.png, "
                + "mimic_attack.png/mimic-attack.png e "
                + "mimic_death.png/mimic-death.png."
            );
        }

        Texture idle = carregarSpritesheetMimico(arquivoIdle, 2);
        Texture attack = carregarSpritesheetMimico(arquivoAttack, 3);
        Texture death = carregarSpritesheetMimico(arquivoDeath, 3);

        MonstroAnimacao animacao = new MonstroAnimacao(
            1f,
            idle,
            attack,
            death
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            criarAnimacaoDeQuadro(idle, 2, 0)
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.REVELADO,
            criarAnimacaoDeQuadro(idle, 2, 1)
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.ATTACK,
            criarAnimacao(attack, 3, Animation.PlayMode.LOOP)
        );

        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.DEATH,
            criarAnimacao(death, 3, Animation.PlayMode.NORMAL)
        );

        return animacao;
    }

    private Texture carregarSpritesheetMimico(
        String nomeArquivo,
        int quantidadeQuadros
    ) {
        return carregarSpritesheetHorizontal(
            BASE_MIMICO,
            nomeArquivo,
            quantidadeQuadros,
            "MIMICO"
        );
    }

    private Texture carregarSpritesheetHorizontal(
        String diretorioBase,
        String nomeArquivo,
        int quantidadeQuadros,
        String identificador
    ) {
        Pixmap original = new Pixmap(
            Gdx.files.internal(diretorioBase + nomeArquivo)
        );

        Pixmap normalizada = null;

        try {
            List<QuadroMimico> quadros = detectarQuadrosMimico(
                original,
                quantidadeQuadros,
                nomeArquivo,
                identificador
            );

            int maiorLargura = 0;
            int maiorAltura = 0;

            for (QuadroMimico quadro : quadros) {
                maiorLargura = Math.max(maiorLargura, quadro.largura);
                maiorAltura = Math.max(maiorAltura, quadro.altura);
            }

            final int margem = 2;
            int larguraCelula = maiorLargura + margem * 2;
            int alturaCelula = maiorAltura + margem * 2;

            normalizada = new Pixmap(
                larguraCelula * quantidadeQuadros,
                alturaCelula,
                Pixmap.Format.RGBA8888
            );

            normalizada.setBlending(Pixmap.Blending.None);
            normalizada.setColor(0f, 0f, 0f, 0f);
            normalizada.fill();

            for (int i = 0; i < quadros.size(); i++) {
                QuadroMimico quadro = quadros.get(i);
                int destinoX = i * larguraCelula
                    + margem
                    + (maiorLargura - quadro.largura) / 2;
                int destinoY = margem + (maiorAltura - quadro.altura);

                normalizada.drawPixmap(
                    original,
                    destinoX,
                    destinoY,
                    quadro.x,
                    quadro.y,
                    quadro.largura,
                    quadro.altura
                );
            }

            Texture textura = new Texture(normalizada);
            textura.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
            return textura;

        } finally {
            original.dispose();
            if (normalizada != null) {
                normalizada.dispose();
            }
        }
    }

    private List<QuadroMimico> detectarQuadrosMimico(
        Pixmap imagem,
        int quantidadeQuadros,
        String nomeArquivo,
        String identificador
    ) {
        List<int[]> faixas = new ArrayList<>();

        int inicioFaixa = -1;

        for (int x = 0; x < imagem.getWidth(); x++) {
            boolean colunaVisivel = false;

            for (int y = 0; y < imagem.getHeight(); y++) {
                int pixel = imagem.getPixel(x, y);
                int alpha = pixel & 0xFF;

                if (alpha > 8) {
                    colunaVisivel = true;
                    break;
                }
            }

            if (colunaVisivel && inicioFaixa == -1) {
                inicioFaixa = x;
            } else if (!colunaVisivel && inicioFaixa != -1) {
                faixas.add(new int[] { inicioFaixa, x - 1 });
                inicioFaixa = -1;
            }
        }

        if (inicioFaixa != -1) {
            faixas.add(new int[] { inicioFaixa, imagem.getWidth() - 1 });
        }

        // Se existirem pequenas quebras dentro de um mesmo quadro, os
        // maiores espaços horizontais serão usados para separar os quadros.
        if (faixas.size() < quantidadeQuadros) {
            throw new IllegalArgumentException(
                "[" + identificador + "] Não consegui separar os quadros de " + nomeArquivo
                    + ". Imagem: " + imagem.getWidth() + "x" + imagem.getHeight()
                    + " | Faixas visíveis encontradas: " + faixas.size()
                    + " | Quadros esperados: " + quantidadeQuadros
                    + ". Verifique se o fundo do PNG é transparente."
            );
        }

        List<Integer> cortes = new ArrayList<>();

        while (cortes.size() < quantidadeQuadros - 1) {
            int maiorEspaco = -1;
            int indiceMaiorEspaco = -1;

            for (int i = 0; i < faixas.size() - 1; i++) {
                if (cortes.contains(i)) {
                    continue;
                }

                int espaco = faixas.get(i + 1)[0] - faixas.get(i)[1] - 1;

                if (espaco > maiorEspaco) {
                    maiorEspaco = espaco;
                    indiceMaiorEspaco = i;
                }
            }

            if (indiceMaiorEspaco == -1) {
                throw new IllegalArgumentException(
                    "[" + identificador + "] Não foi possível separar os quadros de "
                        + nomeArquivo + "."
                );
            }

            cortes.add(indiceMaiorEspaco);
        }

        List<QuadroMimico> resultado = new ArrayList<>();
        int inicioGrupo = 0;

        for (int grupo = 0; grupo < quantidadeQuadros; grupo++) {
            int fimGrupo;

            if (grupo == quantidadeQuadros - 1) {
                fimGrupo = faixas.size() - 1;
            } else {
                fimGrupo = -1;

                for (int corte : cortes) {
                    if (corte >= inicioGrupo
                        && (fimGrupo == -1 || corte < fimGrupo)) {
                        fimGrupo = corte;
                    }
                }
            }

            if (fimGrupo < inicioGrupo) {
                throw new IllegalArgumentException(
                    "[" + identificador + "] Separação inválida dos quadros de " + nomeArquivo
                );
            }

            int minX = faixas.get(inicioGrupo)[0];
            int maxX = faixas.get(fimGrupo)[1];
            int minY = imagem.getHeight();
            int maxY = -1;

            for (int x = minX; x <= maxX; x++) {
                for (int y = 0; y < imagem.getHeight(); y++) {
                    if ((imagem.getPixel(x, y) & 0xFF) > 8) {
                        minY = Math.min(minY, y);
                        maxY = Math.max(maxY, y);
                    }
                }
            }

            if (maxY < minY) {
                throw new IllegalArgumentException(
                    "[" + identificador + "] Quadro vazio encontrado em " + nomeArquivo
                );
            }

            resultado.add(new QuadroMimico(
                minX,
                minY,
                maxX - minX + 1,
                maxY - minY + 1
            ));

            inicioGrupo = fimGrupo + 1;
        }

        return resultado;
    }

    private static class QuadroMimico {
        private final int x;
        private final int y;
        private final int largura;
        private final int altura;

        private QuadroMimico(int x, int y, int largura, int altura) {
            this.x = x;
            this.y = y;
            this.largura = largura;
            this.altura = altura;
        }
    }

    private Animation<TextureRegion> criarAnimacaoDeQuadro(
        Texture textura,
        int totalQuadros,
        int indiceQuadro
    ) {
        if (totalQuadros <= 0
            || textura.getWidth() % totalQuadros != 0
            || indiceQuadro < 0
            || indiceQuadro >= totalQuadros) {
            throw new IllegalArgumentException(
                "Spritesheet de idle do Mímico inválido após normalização."
            );
        }

        int larguraQuadro = textura.getWidth() / totalQuadros;
        TextureRegion quadro = new TextureRegion(
            textura,
            indiceQuadro * larguraQuadro,
            0,
            larguraQuadro,
            textura.getHeight()
        );

        Animation<TextureRegion> animacao = new Animation<>(
            DURACAO_FRAME,
            quadro
        );
        animacao.setPlayMode(Animation.PlayMode.NORMAL);
        return animacao;
    }

    /**
     * O spritesheet de idle do Esqueleto possui células de 32x32 px.
     * As linhas alternam entre IDLE (4 quadros) e WALK (6 quadros),
     * seguindo a ordem DOWN, LEFT, RIGHT, UP.
     *
     * O Esqueleto ainda não recebeu um arquivo de ataque separado; durante
     * o combate ele conserva a animação IDLE, como os demais monstros sem
     * spritesheet específico de ataque.
     */
    private MonstroAnimacao criarEsqueleto() {
        Texture idle = carregarTexturaEsqueleto("esqueleto_idle.png");

        int larguraIdle = idle.getWidth();
        int alturaIdle = idle.getHeight();

        if (larguraIdle % TAMANHO_QUADRO_ESQUELETO != 0
            || alturaIdle % TAMANHO_QUADRO_ESQUELETO != 0) {
            idle.dispose();
            throw new IllegalArgumentException(
                "[ESQUELETO] esqueleto_idle.png precisa usar células de 32x32 px. "
                    + "Dimensões recebidas: " + larguraIdle + "x" + alturaIdle
            );
        }

        TextureRegion[][] linhas = TextureRegion.split(
            idle,
            TAMANHO_QUADRO_ESQUELETO,
            TAMANHO_QUADRO_ESQUELETO
        );

        if (linhas.length < 8 || linhas[0].length < 6) {
            idle.dispose();
            throw new IllegalArgumentException(
                "[ESQUELETO] esqueleto_idle.png precisa ter 8 linhas "
                    + "e pelo menos 6 colunas de 32x32 px. Encontrado: "
                    + (larguraIdle / TAMANHO_QUADRO_ESQUELETO) + " colunas e "
                    + (alturaIdle / TAMANHO_QUADRO_ESQUELETO) + " linhas."
            );
        }

        String arquivoDeath = BASE_ESQUELETO + "esqueleto_death.png";
        Texture death = null;

        if (Gdx.files.internal(arquivoDeath).exists()) {
            death = carregarSpritesheetHorizontal(
                BASE_ESQUELETO,
                "esqueleto_death.png",
                3,
                "ESQUELETO"
            );
        } else {
            System.out.println(
                "[ESQUELETO] esqueleto_death.png não encontrado em assets/"
                    + BASE_ESQUELETO
                    + ". O esqueleto será renderizado, mas sem animação de morte."
            );
        }

        MonstroAnimacao animacao = death == null
            ? new MonstroAnimacao(1f, idle)
            : new MonstroAnimacao(1f, idle, death);

        // Ordem das direções no spritesheet: DOWN, LEFT, RIGHT, UP.
        // As linhas de idle são 0, 2, 4 e 6, com quatro quadros cada.
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.IDLE,
            criarAnimacaoLinha(linhas, 0, 4, Animation.PlayMode.LOOP), // DOWN
            criarAnimacaoLinha(linhas, 6, 4, Animation.PlayMode.LOOP), // UP
            criarAnimacaoLinha(linhas, 4, 4, Animation.PlayMode.LOOP), // RIGHT
            criarAnimacaoLinha(linhas, 2, 4, Animation.PlayMode.LOOP)  // LEFT
        );

        // As linhas de caminhada são 1, 3, 5 e 7, com seis quadros.
        animacao.adicionarAnimacao(
            MonstroAnimacaoTipo.WALK,
            criarAnimacaoLinha(linhas, 1, 6, Animation.PlayMode.LOOP), // DOWN
            criarAnimacaoLinha(linhas, 7, 6, Animation.PlayMode.LOOP), // UP
            criarAnimacaoLinha(linhas, 5, 6, Animation.PlayMode.LOOP), // RIGHT
            criarAnimacaoLinha(linhas, 3, 6, Animation.PlayMode.LOOP)  // LEFT
        );

        if (death != null) {
            animacao.adicionarAnimacao(
                MonstroAnimacaoTipo.DEATH,
                criarAnimacao(death, 3, Animation.PlayMode.NORMAL)
            );
        }

        System.out.println(
            "[ESQUELETO] Animações carregadas: IDLE (4 direções), "
                + "WALK (4 direções)"
                + (death != null ? " e DEATH." : ".")
        );

        return animacao;
    }

    private Animation<TextureRegion> criarAnimacaoLinha(
        TextureRegion[][] linhas,
        int indiceLinha,
        int quantidadeQuadros,
        Animation.PlayMode modo
    ) {
        if (indiceLinha < 0 || indiceLinha >= linhas.length
            || quantidadeQuadros <= 0
            || quantidadeQuadros > linhas[indiceLinha].length) {
            throw new IllegalArgumentException(
                "[ESQUELETO] Linha ou quantidade de quadros inválida: linha "
                    + indiceLinha + ", quadros " + quantidadeQuadros
            );
        }

        TextureRegion[] quadros = new TextureRegion[quantidadeQuadros];
        for (int i = 0; i < quantidadeQuadros; i++) {
            quadros[i] = linhas[indiceLinha][i];
        }

        Animation<TextureRegion> resultado = new Animation<>(DURACAO_FRAME, quadros);
        resultado.setPlayMode(modo);
        return resultado;
    }

    private Texture carregarTexturaEsqueleto(String nomeArquivo) {
        Texture textura = new Texture(
            Gdx.files.internal(BASE_ESQUELETO + nomeArquivo)
        );
        textura.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        return textura;
    }

    private Texture carregarTextura(String nomeArquivo) {

        Texture textura = new Texture(
            Gdx.files.internal(BASE_ZUMBI + nomeArquivo)
        );

        textura.setFilter(
            TextureFilter.Nearest,
            TextureFilter.Nearest
        );

        return textura;
    }

    private Animation<TextureRegion> criarAnimacao(
        Texture textura,
        int totalQuadros,
        Animation.PlayMode modo
    ) {

        if (totalQuadros <= 0 ||
            textura.getWidth() % totalQuadros != 0) {

            throw new IllegalArgumentException(
                "Quantidade de quadros inválida para o spritesheet."
            );
        }

        int larguraQuadro = textura.getWidth() / totalQuadros;
        int alturaQuadro = textura.getHeight();

        TextureRegion[] quadros = new TextureRegion[totalQuadros];

        for (int i = 0; i < totalQuadros; i++) {

            quadros[i] = new TextureRegion(
                textura,
                i * larguraQuadro,
                0,
                larguraQuadro,
                alturaQuadro
            );
        }

        Animation<TextureRegion> animacao = new Animation<>(
            DURACAO_FRAME,
            quadros
        );

        animacao.setPlayMode(modo);

        return animacao;
    }
}
