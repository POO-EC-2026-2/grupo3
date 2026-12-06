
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
import com.dgcrawler.model.MonstroEstado;
import com.dgcrawler.model.MonstroAnimacaoTipo;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.dgcrawler.model.PlayerModel;
import com.dgcrawler.model.MonstroDirecao;
import com.dgcrawler.view.render.MapRenderer;

public class MonstroController {

    private final List<MonstroModel> inimigos;
    private static final float VELOCIDADE_PATRULHA = 60f;
    private static final float RAIO_COLISAO = 8f;
    private static final float DISTANCIA_PONTO = 2f;
    private static final float RAIO_PERCEPCAO = 120f;
    private static final float VELOCIDADE_PERSEGUICAO = 90f;
    private static final float RAIO_COMBATE = 42f;
    private static final float RAIO_RECRUTAMENTO = 120f;
    private final List<MonstroModel> inimigosEmCombate;
    private final MonstroRepository monstroRepository;

    public MonstroController(
        MapObjects objetosSpawn,
        MapObjects objetosPathing,
        MonstroRepository monstroRepository
    ) {
        if (monstroRepository == null) {
            throw new IllegalArgumentException(
                "O repositório de monstros não pode ser nulo."
            );
        }

        this.inimigos = new ArrayList<>();
        this.inimigosEmCombate = new ArrayList<>();
        this.monstroRepository = monstroRepository;

        carregarMapa(objetosSpawn, objetosPathing);
    }

    /**
     * Carrega os inimigos e suas rotas da sala atualmente aberta.
     * Deve ser chamado sempre que o MapRenderer trocar de mapa.
     */
    public void carregarMapa(
        MapObjects objetosSpawn,
        MapObjects objetosPathing
    ) {
        inimigos.clear();
        inimigosEmCombate.clear();

        carregarInimigos(objetosSpawn, monstroRepository);
        associarRotas(objetosPathing);

        System.out.println(
            "[MONSTROS] Sala carregada. Inimigos: " + inimigos.size()
        );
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

                    // Beholders não fazem patrulha.
                    if (inimigo.getEstado() == MonstroEstado.DORMINDO) {
                        continue;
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

        if (tipo != null && tipo.trim().equalsIgnoreCase("beholder")) {

            inimigo.setEstado(MonstroEstado.DORMINDO);

            inimigo.setAnimacaoAtual(
                MonstroAnimacaoTipo.SLEEP
            );

        } else {

            inimigo.setEstado(MonstroEstado.PARADO);

            inimigo.setAnimacaoAtual(
                MonstroAnimacaoTipo.IDLE
            );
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
                    monstro.getNomeMonstro().equalsIgnoreCase(nomeMonstro)) {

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
                "Inimigo carregado: " + nomeMonstro +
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
                MonstroAnimacaoTipo.IDLE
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

        // 1. ATUALIZA A MOVIMENTAÇÃO DOS MONSTROS.
        for (MonstroModel inimigo : inimigos) {

            if (inimigo == null) {
                continue;
            }

            if (inimigo.getMonstro().getHp() <= 0) {
                inimigo.setEstado(MonstroEstado.DERROTADO);
                continue;
            }

            MonstroEstado estado = inimigo.getEstado();

            if (estado == MonstroEstado.DORMINDO
                || estado == MonstroEstado.EM_COMBATE
                || estado == MonstroEstado.DERROTADO) {
                continue;
            }

            float distancia = Vector2.dst(
                inimigo.getX(),
                inimigo.getY(),
                jogador.getX(),
                jogador.getY()
            );

            if (distancia <= RAIO_COMBATE) {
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

        // 2. VERIFICA SE ALGUM INIMIGO CONSEGUIU INICIAR O COMBATE.
        boolean existeIniciador = false;

        for (MonstroModel inimigo : inimigos) {

            if (inimigo == null
                || inimigo.getMonstro().getHp() <= 0) {
                continue;
            }

            MonstroEstado estado = inimigo.getEstado();

            if (estado == MonstroEstado.DORMINDO
                || estado == MonstroEstado.EM_COMBATE
                || estado == MonstroEstado.DERROTADO) {
                continue;
            }

            float distancia = Vector2.dst(
                inimigo.getX(),
                inimigo.getY(),
                jogador.getX(),
                jogador.getY()
            );

            if (distancia <= RAIO_COMBATE) {
                existeIniciador = true;
                break;
            }
        }

        // Ninguém chegou perto o suficiente.
        if (!existeIniciador) {
            return false;
        }

        // 3. RECRUTA OS INIMIGOS PRÓXIMOS.
        List<MonstroModel> candidatos = new ArrayList<>();

        for (MonstroModel inimigo : inimigos) {

            if (inimigo == null
                || inimigo.getMonstro().getHp() <= 0) {
                continue;
            }

            MonstroEstado estado = inimigo.getEstado();

            if (estado == MonstroEstado.DORMINDO
                || estado == MonstroEstado.EM_COMBATE
                || estado == MonstroEstado.DERROTADO) {
                continue;
            }

            float distancia = Vector2.dst(
                inimigo.getX(),
                inimigo.getY(),
                jogador.getX(),
                jogador.getY()
            );

            if (distancia <= RAIO_RECRUTAMENTO) {
                candidatos.add(inimigo);
            }
        }

        // Ordena do inimigo mais próximo ao mais distante.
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

        // Adiciona no máximo dois inimigos ao combate.
        int quantidade = Math.min(3, candidatos.size());

        for (int i = 0; i < quantidade; i++) {

            MonstroModel inimigo = candidatos.get(i);

            inimigo.setEstado(MonstroEstado.EM_COMBATE);

            inimigo.setAnimacaoAtual(
                MonstroAnimacaoTipo.IDLE
            );

            inimigosEmCombate.add(inimigo);
        }

        return !inimigosEmCombate.isEmpty();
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
            inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.WALK);
        } else {
            inimigo.setEstado(MonstroEstado.PARADO);
            inimigo.setAnimacaoAtual(MonstroAnimacaoTipo.IDLE);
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

        // Inimigos e jogador consultam os mesmos retângulos da camada Colisões.
        return !mapRenderer.verificarColisao(hitbox);
    }

    private String resolverNomeMonstro(String tipo) {

        String tipoNormalizado = tipo.trim().toLowerCase(Locale.ROOT);

        if (tipoNormalizado.isEmpty()) {
            return "";
        }

        return tipoNormalizado.substring(0, 1).toUpperCase(Locale.ROOT)
            + tipoNormalizado.substring(1);
    }

    public List<MonstroModel> getInimigos() {
        return inimigos;
    }
}
