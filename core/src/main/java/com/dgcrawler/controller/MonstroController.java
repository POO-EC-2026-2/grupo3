
package com.dgcrawler.controller;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.dgcrawler.backend.model.Monstro;
import com.dgcrawler.backend.repository.MonstroRepository;
import com.dgcrawler.model.MonstroModel;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;
import com.dgcrawler.model.MonstroEstado;
import com.dgcrawler.model.MonstroAnimacaoTipo;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.dgcrawler.model.PlayerModel;
import com.dgcrawler.model.MonstroDirecao;
import com.dgcrawler.model.GameSession;
import com.dgcrawler.view.render.MapRenderer;

public class MonstroController {

    private final List<MonstroModel> inimigos;
    private static final float VELOCIDADE_PATRULHA = 60f;
    private static final float RAIO_COLISAO = 8f;
    private static final float DISTANCIA_PONTO = 2f;
    private static final float RAIO_PERCEPCAO = 120f;
    private static final float VELOCIDADE_PERSEGUICAO = 90f;
    private static final float RAIO_COMBATE = 42f;
    private static final float RAIO_COMBATE_BOSS = 90f;
    private static final float RAIO_REVELACAO_MIMICO = 70f;
    private static final float RAIO_REVELACAO_BEHOLDER = 140f;
    // A animação de surgimento/desaparecimento da Banshee possui 3 quadros
    // com DURACAO_FRAME = 0.20 s na MonstroAnimacaoFactory.
    private static final float DURACAO_TRANSICAO_BANSHEE = 0.60f;
    private static final float RAIO_RECRUTAMENTO = 120f;
    private final List<MonstroModel> inimigosEmCombate;
    private final MonstroRepository monstroRepository;
    private final GameSession gameSession;
    private String mapaIdAtual;

    public MonstroController(
        MapObjects objetosSpawn,
        MapObjects objetosPathing,
        MonstroRepository monstroRepository,
        GameSession gameSession,
        String mapaIdAtual
    ) {
        if (monstroRepository == null || gameSession == null) {
            throw new IllegalArgumentException(
                "O repositório de monstros e a sessão não podem ser nulos."
            );
        }

        if (mapaIdAtual == null || mapaIdAtual.isBlank()) {
            throw new IllegalArgumentException(
                "O identificador do mapa não pode ser vazio."
            );
        }

        this.inimigos = new ArrayList<>();
        this.inimigosEmCombate = new ArrayList<>();
        this.monstroRepository = monstroRepository;
        this.gameSession = gameSession;
        this.mapaIdAtual = mapaIdAtual;

        carregarMapa(objetosSpawn, objetosPathing);
    }

    public void carregarMapa(
        MapObjects objetosSpawn,
        MapObjects objetosPathing
    ) {
        registrarInimigosDerrotadosDaSalaAtual();
        carregarMapaInterno(objetosSpawn, objetosPathing);
    }

    public void carregarMapa(
        MapObjects objetosSpawn,
        MapObjects objetosPathing,
        String novoMapaId
    ) {
        if (novoMapaId == null || novoMapaId.isBlank()) {
            throw new IllegalArgumentException(
                "O identificador do mapa não pode ser vazio."
            );
        }

        // Registra os inimigos derrotados antes de descartar a sala anterior.
        registrarInimigosDerrotadosDaSalaAtual();
        mapaIdAtual = novoMapaId;

        carregarMapaInterno(objetosSpawn, objetosPathing);
    }

    private void carregarMapaInterno(
        MapObjects objetosSpawn,
        MapObjects objetosPathing
    ) {
        inimigos.clear();
        inimigosEmCombate.clear();

        carregarInimigos(objetosSpawn, monstroRepository);
        associarRotas(objetosPathing);

        System.out.println(
            "[MONSTROS] Sala carregada: " + mapaIdAtual +
                ". Inimigos: " + inimigos.size()
        );
    }

    private void registrarInimigosDerrotadosDaSalaAtual() {
        for (MonstroModel inimigo : inimigos) {
            if (inimigo == null || inimigo.getMonstro() == null) {
                continue;
            }

            if (inimigo.getMonstro().getHp() <= 0
                || inimigo.getEstado() == MonstroEstado.DERROTADO) {
                gameSession.registrarInimigoDerrotado(
                    mapaIdAtual,
                    inimigo.getSpawnId()
                );
            }
        }
    }


    private void associarRotas(MapObjects objetosPathing) {

        if (objetosPathing == null) {
            System.out.println("Camada Pathing não encontrada.");
            return;
        }

        for (MapObject objeto : objetosPathing) {

            if (!(objeto instanceof PolylineMapObject)) {
                continue;
            }

            String spawnId = objeto.getProperties().get(
                "spawnId",
                String.class
            );

            if (spawnId == null || spawnId.isBlank()) {
                System.out.println(
                    "Rota ignorada: propriedade spawnId ausente."
                );
                continue;
            }

            PolylineMapObject objetoRota = (PolylineMapObject) objeto;

            float[] vertices =
                objetoRota.getPolyline().getTransformedVertices();

            if (vertices == null || vertices.length < 4 || vertices.length % 2 != 0) {
                System.out.println("Rota inválida para spawnId: " + spawnId);
                continue;
            }

            List<Vector2> pontos = new ArrayList<>();

            for (int i = 0; i < vertices.length; i += 2) {
                pontos.add(new Vector2(vertices[i], vertices[i + 1]));
            }

            boolean rotaAssociada = false;

            for (MonstroModel inimigo : inimigos) {

                if (spawnId.equals(inimigo.getSpawnId())) {

                    // Mímicos são imóveis e não utilizam rotas de Pathing.
                    if (inimigo.isMimico()) {
                        rotaAssociada = true;
                        System.out.println(
                            "Pathing ignorado para o Mímico (inimigo imóvel): " + spawnId
                        );
                        break;
                    }

                    // Beholder e Dragão são bosses imóveis: não utilizam Pathing.
                    if (isBoss(inimigo)) {
                        rotaAssociada = true;
                        System.out.println(
                            "Pathing ignorado para boss imóvel: " + spawnId
                        );
                        break;
                    }

                    inimigo.definirRota(pontos);
                    rotaAssociada = true;

                    System.out.println(
                        "Rota associada ao inimigo: " + spawnId +
                            " | Pontos: " + pontos.size()
                    );

                    break;
                }
            }

            if (!rotaAssociada) {
                System.out.println(
                    "Nenhum inimigo encontrado para a rota: " + spawnId
                );
            }
        }
    }


    private void configurarEstadoInicial(
        MonstroModel inimigo,
        String tipo
    ) {

        if (isBanshee(inimigo)) {

            inimigo.setEstado(MonstroEstado.PARADO);
            inimigo.setBansheeRevelada(false);
            inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.HIDDEN);

        } else if (isBeholder(inimigo)) {

            inimigo.setEstado(MonstroEstado.DORMINDO);

            inimigo.setAnimacaoAtual(
                MonstroAnimacaoTipo.SLEEP
            );

        } else if (inimigo.isMimico()) {

            inimigo.setEstado(MonstroEstado.PARADO);
            inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);

        } else {

            inimigo.setEstado(MonstroEstado.PARADO);
            inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
        }
    }

    private void carregarInimigos(
        MapObjects objetosSpawn,
        MonstroRepository monstroRepository
    ) {

        if (objetosSpawn == null || monstroRepository == null) {
            throw new IllegalArgumentException(
                "Os objetos de spawn e o repositório não podem ser nulos."
            );
        }

        List<Monstro> monstrosDisponiveis =
            monstroRepository.loadAll();

        if (monstrosDisponiveis == null) {
            throw new IllegalStateException(
                "Não foi possível carregar os monstros do banco."
            );
        }

        for (MapObject objeto : objetosSpawn) {

            String tipo = objeto.getProperties().get(
                "tipo",
                String.class
            );

            String spawnId = objeto.getProperties().get(
                "spawnId",
                String.class
            );

            if (spawnId != null && gameSession.foiDerrotado(mapaIdAtual, spawnId)) {
                System.out.println(
                    "Inimigo não carregado: já derrotado nesta sessão. " +
                        "Mapa: " + mapaIdAtual + " | Spawn: " + spawnId
                );
                continue;
            }

            if (tipo == null || tipo.isBlank()) {
                System.out.println(
                    "Objeto de spawn ignorado: propriedade tipo ausente."
                );
                continue;
            }

            String nomeMonstro = resolverNomeMonstro(tipo);

            Monstro monstroEncontrado = null;

            for (Monstro monstro : monstrosDisponiveis) {

                if (monstro != null &&
                    monstro.getNomeMonstro() != null &&
                    normalizarNomeMonstro(monstro.getNomeMonstro())
                        .equals(normalizarNomeMonstro(tipo))) {

                    monstroEncontrado = monstro;
                    break;
                }
            }

            if (monstroEncontrado == null) {
                System.out.println(
                    "Monstro não encontrado no banco: " + nomeMonstro
                );
                continue;
            }

            if (!(objeto instanceof PointMapObject)) {
                System.out.println("Objeto de spawn ignorado: não é um ponto.");
                continue;
            }

            PointMapObject objetoPonto = (PointMapObject) objeto;

            Vector2 posicao = objetoPonto.getPoint();

            float x = posicao.x;
            float y = posicao.y;

            Monstro monstroInstancia =
                monstroEncontrado.criarInstanciaParaSpawn();

            MonstroModel inimigo = new MonstroModel(
                monstroInstancia,
                spawnId,
                x,
                y
            );

            configurarEstadoInicial(inimigo, tipo);

            inimigos.add(inimigo);

            System.out.println(
                "Inimigo carregado: " + monstroEncontrado.getNomeMonstro() +
                    " | Spawn: " + spawnId +
                    " | X: " + x +
                    " | Y: " + y
            );
        }
    }

    public List<MonstroModel> getInimigosEmCombate() {
        return new ArrayList<>(inimigosEmCombate);
    }

    public MonstroModel getInimigoEmCombate() {

        if (inimigosEmCombate.isEmpty()) {
            return null;
        }

        return inimigosEmCombate.get(0);
    }

    public void liberarInimigosEmCombate() {

        for (MonstroModel inimigo : inimigosEmCombate) {

            if (inimigo == null || inimigo.getMonstro().getHp() <= 0) {
                continue;
            }

            inimigo.setEstado(MonstroEstado.PARADO);

            inimigo.setAnimacaoAtual(
                inimigo.isMimico() && inimigo.isRevelado()
                    ? MonstroAnimacaoTipo.REVELADO
                    : MonstroAnimacaoTipo.IDLE
            );
        }

        inimigosEmCombate.clear();
    }

    public boolean update(
        float delta,
        PlayerModel jogador,
        MapRenderer mapRenderer
    ) {
        if (delta <= 0 || jogador == null || mapRenderer == null) {
            return false;
        }

        inimigosEmCombate.clear();

        for (MonstroModel inimigo : inimigos) {

            if (inimigo == null) {
                continue;
            }

            if (inimigo.getMonstro().getHp() <= 0) {
                inimigo.setEstado(MonstroEstado.DERROTADO);
                gameSession.registrarInimigoDerrotado(
                    mapaIdAtual,
                    inimigo.getSpawnId()
                );
                continue;
            }

            MonstroEstado estado = inimigo.getEstado();

            if (estado == MonstroEstado.EM_COMBATE
                || estado == MonstroEstado.DERROTADO) {
                continue;
            }

            float distancia = Vector2.dst(
                inimigo.getX(),
                inimigo.getY(),
                jogador.getX(),
                jogador.getY()
            );

            if (inimigo.isMimico()) {
                if (distancia <= RAIO_REVELACAO_MIMICO) {
                    inimigo.revelar();
                }

                inimigo.setEstado(MonstroEstado.PARADO);
                inimigo.setAnimacaoAtual(
                    inimigo.isRevelado()
                        ? MonstroAnimacaoTipo.REVELADO
                        : MonstroAnimacaoTipo.IDLE
                );
                continue;
            }

            if (isBanshee(inimigo)) {
                atualizarBanshee(
                    inimigo,
                    jogador,
                    distancia,
                    delta,
                    mapRenderer
                );
                continue;
            }

            // O Beholder acorda por proximidade, mas permanece imóvel.
            if (isBeholder(inimigo)) {
                atualizarBeholder(inimigo, distancia);
                continue;
            }

            // O Dragão também permanece no ponto de spawn até iniciar o combate.
            if (isDragao(inimigo)) {
                inimigo.setEstado(MonstroEstado.PARADO);
                inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
                continue;
            }

            if (estado == MonstroEstado.DORMINDO) {
                continue;
            }

            if (distancia <= obterRaioCombate(inimigo)) {
                continue;
            }

            if (distancia <= RAIO_PERCEPCAO) {

                inimigo.setEstado(MonstroEstado.PERSEGUINDO);

                atualizarPerseguicao(
                    inimigo,
                    jogador,
                    delta,
                    mapRenderer
                );

                continue;
            }

            if (estado == MonstroEstado.PERSEGUINDO) {

                if (inimigo.possuiRota()) {

                    retornarParaRota(inimigo);

                } else {

                    inimigo.setEstado(MonstroEstado.PARADO);

                    inimigo.setAnimacaoAtual(
                        MonstroAnimacaoTipo.IDLE
                    );

                    continue;
                }
            }

            if (inimigo.possuiRota()) {

                atualizarPatrulha(
                    inimigo,
                    delta,
                    mapRenderer
                );

            } else {

                inimigo.setEstado(MonstroEstado.PARADO);

                inimigo.setAnimacaoAtual(
                    MonstroAnimacaoTipo.IDLE
                );
            }
        }

        boolean existeIniciador = false;

        for (MonstroModel inimigo : inimigos) {

            if (inimigo == null
                || inimigo.getMonstro().getHp() <= 0) {
                continue;
            }

            MonstroEstado estado = inimigo.getEstado();

            if (estado == MonstroEstado.DORMINDO
                || estado == MonstroEstado.EM_COMBATE
                || estado == MonstroEstado.DERROTADO
                || bansheeNaoPodeCombater(inimigo)) {
                continue;
            }

            float distancia = Vector2.dst(
                inimigo.getX(),
                inimigo.getY(),
                jogador.getX(),
                jogador.getY()
            );

            if (distancia <= obterRaioCombate(inimigo)) {
                existeIniciador = true;
                break;
            }
        }

        if (!existeIniciador) {
            return false;
        }

        List<MonstroModel> candidatos = new ArrayList<>();

        for (MonstroModel inimigo : inimigos) {

            if (inimigo == null
                || inimigo.getMonstro().getHp() <= 0) {
                continue;
            }

            MonstroEstado estado = inimigo.getEstado();

            if (estado == MonstroEstado.DORMINDO
                || estado == MonstroEstado.EM_COMBATE
                || estado == MonstroEstado.DERROTADO
                || bansheeNaoPodeCombater(inimigo)) {
                continue;
            }

            float distancia = Vector2.dst(
                inimigo.getX(),
                inimigo.getY(),
                jogador.getX(),
                jogador.getY()
            );

            float raioRecrutamento = isBoss(inimigo)
                ? RAIO_COMBATE_BOSS
                : RAIO_RECRUTAMENTO;

            if (distancia <= raioRecrutamento) {
                candidatos.add(inimigo);
            }
        }

        candidatos.sort((a, b) -> Float.compare(
            Vector2.dst(
                a.getX(),
                a.getY(),
                jogador.getX(),
                jogador.getY()
            ),
            Vector2.dst(
                b.getX(),
                b.getY(),
                jogador.getX(),
                jogador.getY()
            )
        ));

        int quantidade = Math.min(3, candidatos.size());

        for (int i = 0; i < quantidade; i++) {

            MonstroModel inimigo = candidatos.get(i);

            inimigo.setEstado(MonstroEstado.EM_COMBATE);

            inimigo.setAnimacaoAtual(
                inimigo.isMimico()
                    ? MonstroAnimacaoTipo.ATTACK
                    : MonstroAnimacaoTipo.IDLE
            );

            inimigosEmCombate.add(inimigo);
        }

        return !inimigosEmCombate.isEmpty();
    }

    /**
     * O Beholder desperta quando o jogador entra no raio de revelação.
     * Depois de acordar, permanece parado e usa o idle até ser combatido.
     */
    private void atualizarBeholder(
        MonstroModel inimigo,
        float distancia
    ) {
        if (inimigo.getEstado() == MonstroEstado.DORMINDO) {
            if (distancia <= RAIO_REVELACAO_BEHOLDER) {
                inimigo.setEstado(MonstroEstado.PARADO);
                inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
            } else {
                inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.SLEEP);
            }
            return;
        }

        inimigo.setEstado(MonstroEstado.PARADO);
        inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
    }

    private boolean isBeholder(MonstroModel inimigo) {
        return inimigo != null
            && inimigo.getMonstro() != null
            && "beholder".equals(
                normalizarNomeMonstro(inimigo.getMonstro().getNomeMonstro())
            );
    }

    private boolean isDragao(MonstroModel inimigo) {
        return inimigo != null
            && inimigo.getMonstro() != null
            && "dragao".equals(
                normalizarNomeMonstro(inimigo.getMonstro().getNomeMonstro())
            );
    }

    private boolean isBoss(MonstroModel inimigo) {
        return isBeholder(inimigo) || isDragao(inimigo);
    }

    private float obterRaioCombate(MonstroModel inimigo) {
        return isBoss(inimigo) ? RAIO_COMBATE_BOSS : RAIO_COMBATE;
    }

    /**
     * Controla o ciclo próprio da Banshee:
     * olhos durante a patrulha -> surgimento -> perseguição -> desaparecimento.
     * Retorna imediatamente ao fluxo principal para não aplicar a lógica comum
     * de caminhada/idle sobre as animações especiais.
     */
    private void atualizarBanshee(
        MonstroModel inimigo,
        PlayerModel jogador,
        float distancia,
        float delta,
        MapRenderer mapRenderer
    ) {
        MonstroAnimacaoTipo animacao = inimigo.getAnimacaoAtual();

        // Aguarda o término da animação de surgimento antes de permitir combate.
        if (animacao == MonstroAnimacaoTipo.WAKE_UP) {
            if (inimigo.getTempoAnimacao() < DURACAO_TRANSICAO_BANSHEE) {
                return;
            }
            inimigo.setBansheeRevelada(true);
        }

        // Se o jogador voltar durante o desaparecimento, a Banshee reinicia o surgimento.
        if (animacao == MonstroAnimacaoTipo.VANISH) {
            if (distancia <= RAIO_PERCEPCAO) {
                inimigo.setBansheeRevelada(false);
                inimigo.setEstado(MonstroEstado.PARADO);
                inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.WAKE_UP);
                return;
            }

            if (inimigo.getTempoAnimacao() < DURACAO_TRANSICAO_BANSHEE) {
                return;
            }

            inimigo.setBansheeRevelada(false);
            inimigo.setEstado(MonstroEstado.PARADO);
            inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.HIDDEN);

            if (inimigo.possuiRota()) {
                retornarParaRota(inimigo);
                atualizarPatrulha(inimigo, delta, mapRenderer, true);
            }
            return;
        }

        // Ainda está oculta: patrulha somente com os olhos flutuantes.
        if (!inimigo.isBansheeRevelada()) {
            if (distancia <= RAIO_PERCEPCAO) {
                inimigo.setEstado(MonstroEstado.PARADO);
                inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.WAKE_UP);
                return;
            }

            if (inimigo.possuiRota()) {
                atualizarPatrulha(inimigo, delta, mapRenderer, true);
            } else {
                inimigo.setEstado(MonstroEstado.PARADO);
                inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.HIDDEN);
            }
            return;
        }

        // Já revelada: persegue enquanto o jogador estiver no raio de percepção.
        if (distancia <= RAIO_PERCEPCAO) {
            inimigo.setEstado(MonstroEstado.PERSEGUINDO);

            if (distancia > RAIO_COMBATE) {
                atualizarPerseguicao(inimigo, jogador, delta, mapRenderer);
            } else {
                inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
            }
            return;
        }

        // Perdeu o jogador: toca a sequência reversa e só depois volta aos olhos.
        inimigo.setEstado(MonstroEstado.PARADO);
        inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.VANISH);
    }

    private boolean isBanshee(MonstroModel inimigo) {
        if (inimigo == null || inimigo.getMonstro() == null
            || inimigo.getMonstro().getNomeMonstro() == null) {
            return false;
        }

        String nome = normalizarNomeMonstro(
            inimigo.getMonstro().getNomeMonstro()
        );

        return nome.equals("banshee") || nome.equals("fantasma");
    }

    private boolean bansheeNaoPodeCombater(MonstroModel inimigo) {
        if (!isBanshee(inimigo)) {
            return false;
        }

        MonstroAnimacaoTipo animacao = inimigo.getAnimacaoAtual();
        return !inimigo.isBansheeRevelada()
            || animacao == MonstroAnimacaoTipo.WAKE_UP
            || animacao == MonstroAnimacaoTipo.VANISH;
    }

    private void atualizarPerseguicao(
        MonstroModel inimigo,
        PlayerModel jogador,
        float delta,
        MapRenderer mapRenderer
    ) {

        float diferencaX = jogador.getX() - inimigo.getX();
        float diferencaY = jogador.getY() - inimigo.getY();

        Vector2 movimento = new Vector2(diferencaX, diferencaY);

        if (movimento.isZero()) {
            inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
            return;
        }

        movimento.nor().scl(VELOCIDADE_PERSEGUICAO * delta);

        atualizarDirecao(inimigo, diferencaX, diferencaY);

        float xAnterior = inimigo.getX();
        float yAnterior = inimigo.getY();

        float novaX = inimigo.getX() + movimento.x;

        if (podeMover(novaX, inimigo.getY(), mapRenderer)) {
            inimigo.setPosition(novaX, inimigo.getY());
        }

        float novaY = inimigo.getY() + movimento.y;

        if (podeMover(inimigo.getX(), novaY, mapRenderer)) {
            inimigo.setPosition(inimigo.getX(), novaY);
        }

        boolean estaAndando =
            inimigo.getX() != xAnterior ||
                inimigo.getY() != yAnterior;

        inimigo.setAnimacaoAtual(
            estaAndando
                ? MonstroAnimacaoTipo.WALK
                : MonstroAnimacaoTipo.IDLE
        );
    }

    private void retornarParaRota(MonstroModel inimigo) {

        List<Vector2> pontos = inimigo.getPontosRota();

        int indiceMaisProximo = 0;
        float menorDistancia = Float.MAX_VALUE;

        for (int i = 0; i < pontos.size(); i++) {

            Vector2 ponto = pontos.get(i);

            float distancia = Vector2.dst(
                inimigo.getX(),
                inimigo.getY(),
                ponto.x,
                ponto.y
            );

            if (distancia < menorDistancia) {
                menorDistancia = distancia;
                indiceMaisProximo = i;
            }
        }

        inimigo.setIndicePontoRota(indiceMaisProximo);
    }

    private void atualizarPatrulha(
        MonstroModel inimigo,
        float delta,
        MapRenderer mapRenderer
    ) {
        atualizarPatrulha(inimigo, delta, mapRenderer, false);
    }

    private void atualizarPatrulha(
        MonstroModel inimigo,
        float delta,
        MapRenderer mapRenderer,
        boolean manterBansheeOculta
    ) {

        List<Vector2> rota = inimigo.getPontosRota();

        int indice = inimigo.getIndicePontoRota();

        if (indice < 0 || indice >= rota.size()) {
            return;
        }

        Vector2 destino = rota.get(indice);

        float dx = destino.x - inimigo.getX();
        float dy = destino.y - inimigo.getY();

        float distancia = (float) Math.sqrt(dx * dx + dy * dy);

        if (distancia <= DISTANCIA_PONTO) {

            inimigo.setPosition(destino.x, destino.y);

            avancarPontoRota(inimigo);

            destino = rota.get(inimigo.getIndicePontoRota());

            dx = destino.x - inimigo.getX();
            dy = destino.y - inimigo.getY();

            distancia = (float) Math.sqrt(dx * dx + dy * dy);
        }

        if (distancia <= 0) {
            return;
        }

        float movimentoX = (dx / distancia) *
            VELOCIDADE_PATRULHA * delta;

        float movimentoY = (dy / distancia) *
            VELOCIDADE_PATRULHA * delta;

        float distanciaMovimento =
            VELOCIDADE_PATRULHA * delta;

        if (distanciaMovimento > distancia) {

            movimentoX = dx;
            movimentoY = dy;
        }

        atualizarDirecao(inimigo, dx, dy);

        float xAnterior = inimigo.getX();
        float yAnterior = inimigo.getY();

        float novaX = inimigo.getX() + movimentoX;

        if (podeMover(novaX, inimigo.getY(), mapRenderer)) {
            inimigo.setPosition(novaX, inimigo.getY());
        }

        float novaY = inimigo.getY() + movimentoY;

        if (podeMover(inimigo.getX(), novaY, mapRenderer)) {
            inimigo.setPosition(inimigo.getX(), novaY);
        }

        boolean estaAndando =
            inimigo.getX() != xAnterior ||
                inimigo.getY() != yAnterior;

        if (estaAndando) {
            inimigo.setEstado(MonstroEstado.PATRULHANDO);
            inimigo.setAnimacaoAtual(
                manterBansheeOculta
                    ? MonstroAnimacaoTipo.HIDDEN
                    : MonstroAnimacaoTipo.WALK
            );
        } else {
            inimigo.setEstado(MonstroEstado.PARADO);
            inimigo.setAnimacaoAtual(
                manterBansheeOculta
                    ? MonstroAnimacaoTipo.HIDDEN
                    : MonstroAnimacaoTipo.IDLE
            );
        }
    }

    private void avancarPontoRota(MonstroModel inimigo) {

        int proximoIndice =
            inimigo.getIndicePontoRota() + inimigo.getSentidoRota();

        if (proximoIndice >= inimigo.getPontosRota().size()) {

            inimigo.inverterSentidoRota();
            proximoIndice = inimigo.getIndicePontoRota() - 1;

        } else if (proximoIndice < 0) {

            inimigo.inverterSentidoRota();
            proximoIndice = inimigo.getIndicePontoRota() + 1;
        }

        inimigo.setIndicePontoRota(proximoIndice);
    }

    private void atualizarDirecao(
        MonstroModel inimigo,
        float dx,
        float dy
    ) {

        if (Math.abs(dx) > Math.abs(dy)) {

            inimigo.setDirecao(
                dx > 0
                    ? com.dgcrawler.model.MonstroDirecao.RIGHT
                    : com.dgcrawler.model.MonstroDirecao.LEFT
            );

        } else {

            inimigo.setDirecao(
                dy > 0
                    ? com.dgcrawler.model.MonstroDirecao.UP
                    : com.dgcrawler.model.MonstroDirecao.DOWN
            );
        }
    }

    private boolean podeMover(
        float x,
        float y,
        MapRenderer mapRenderer
    ) {
        Rectangle hitbox = new Rectangle(
            x - RAIO_COLISAO,
            y - RAIO_COLISAO,
            RAIO_COLISAO * 2f,
            RAIO_COLISAO * 2f
        );

        return !mapRenderer.verificarColisao(hitbox);
    }

    private String resolverNomeMonstro(String tipo) {
        String tipoNormalizado = normalizarNomeMonstro(tipo);
        if (tipoNormalizado.isEmpty()) {
            return "";
        }
        return tipoNormalizado.substring(0, 1).toUpperCase(Locale.ROOT)
            + tipoNormalizado.substring(1);
    }

    /**
     * Normaliza os nomes vindos do Tiled e do banco usando a mesma regra.
     * Também resolve o nome alternativo do Elemental de Fogo.
     */
    private String normalizarNomeMonstro(String nome) {
        if (nome == null) {
            return "";
        }

        String normalizado = Normalizer.normalize(
            nome.trim().toLowerCase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "")
            .replace('_', ' ')
            .replace('-', ' ')
            .replaceAll("\\s+", " ")
            .trim();

        if (normalizado.equals("mimico")) {
            return "mimic";
        }

        if (normalizado.equals("elemental fogo")
            || normalizado.equals("elemental de fogo")
            || normalizado.equals("espirito fogo")) {
            return "espirito de fogo";
        }

        if (normalizado.equals("caveira fogo")) {
            return "caveira de fogo";
        }

        return normalizado;
    }

    public List<MonstroModel> getInimigos() {
        return inimigos;
    }
}
