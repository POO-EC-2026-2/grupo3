package com.dgcrawler.view.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.dgcrawler.audio.AudioSettings;

import java.util.Locale;

public class MapRenderer {

    private static final String[] MAPAS = {
        "maps/Mapas/Exterior1.tmx",
        "maps/Mapas/Exterior2.tmx",
        "maps/Mapas/UndeadCripty-room1.tmx",
        "maps/Mapas/UndeadCrypt-HALL1.tmx",
        "maps/Mapas/UndeadCripty-room2.tmx",
        "maps/Mapas/TheDepths1.tmx",
        "maps/Mapas/TheDepths2.tmx",
        "maps/Mapas/TheDepths3.tmx",
        "maps/Mapas/TheDepthsBoss.tmx",
        "maps/Mapas/Dragon'sCave1.tmx",
        "maps/Mapas/DragonBossArena.tmx"
    };

    // Música associada a cada mapa. Integração de áudio preservada.
    private static final String[] MUSICAS_MAPAS = {
        "musicas/exterior.mp3",
        "musicas/exterior.mp3",
        "musicas/crypt.mp3",
        "musicas/crypt.mp3",
        "musicas/crypt.mp3",
        "musicas/depths.mp3",
        "musicas/depths.mp3",
        "musicas/depths.mp3",
        "musicas/boss.mp3",
        "musicas/dragon_cave.mp3",
        "musicas/boss2.mp3"
    };

    private static final String MUSICA_PADRAO = null;

    private static final String[] IDS_MAPAS = {
        "exterior1",
        "exterior2",
        "undeadcrypt-room1",
        "undeadcrypt-hall1",
        "undeadcrypt-room2",
        "thedepths1",
        "thedepths2",
        "thedepths3",
        "thedepthsboss",
        "dragonscave1",
        "dragonbossarena"
    };

    private static final String NOME_CAMADA_COLISOES = "Colisões";
    private static final String NOME_CAMADA_TRANSICOES = "Transições";
    private static final String NOME_CAMADA_TRANSICAO = "Transição";
    private static final String NOME_CAMADA_SPAWN = "SpawnInimigos";
    private static final String NOME_CAMADA_PATHING = "Pathing";
    private static final String NOME_CAMADA_FOGUEIRAS = "Fogueiras";
    private static final String NOME_CAMADA_TUTORIAL = "Tutorial";

    // Propriedades personalizadas do objeto no Tiled (todas em minúsculas).
    private static final String PROPRIEDADE_NOME_TUTORIAL = "nome";
    private static final String PROPRIEDADE_TIPO_TUTORIAL = "tipo";
    private static final String VALOR_NOME_ESPANTALHO = "espantalho";
    private static final String VALOR_TIPO_TUTORIAL = "tutorial";

    private TiledMap mapa;
    private OrthogonalTiledMapRenderer renderizadorMapa;
    private MapLayer camadaColisoes;
    private MapLayer camadaSpawnInimigos;
    private Array<Rectangle> colisoes = new Array<>();
    private Array<Rectangle> fogueiras = new Array<>();
    private Array<RectangleMapObject> transicoes = new Array<>();
    private MapLayer camadaPathing;

    private Rectangle areaEspantalhoTutorial;

    private static Music musicaAtual;
    private static String caminhoMusicaAtual;
    private float volumeMusica = 0.5f;

    private float larguraMapa;
    private float alturaMapa;
    private int mapaAtual = 0;

    public static final float[] ENTRADA_X = {
        127f, 65f, 153f, 83f, 84f, 184f, 70f, 76f, 72f, 499f, 320f
    };
    public static final float[] ENTRADA_Y = {
        341f, 283f, 169f, 218f, 294f, 150f, 251f, 330f, 336f, 568f, 570f
    };
    public static final float[] VOLTA_X = {
        726f, 382f, 894f, 872f, 868f, 884f, 897f, 719f, 549f, 498f, 0f
    };
    public static final float[] VOLTA_Y = {
        236f, 187f, 375f, 221f, 254f, 372f, 252f, 329f, 181f, 189f, 0f
    };

    public MapRenderer() {
        carregarMapa(MAPAS[0]);
        tocarMusicaDoMapa(0);
    }

    private void tocarMusicaDoMapa(int indiceMapa) {
        String caminhoDesejado = MUSICA_PADRAO;

        if (indiceMapa >= 0
            && indiceMapa < MUSICAS_MAPAS.length
            && MUSICAS_MAPAS[indiceMapa] != null) {
            caminhoDesejado = MUSICAS_MAPAS[indiceMapa];
        }

        // Se o mapa não tiver música própria, para a música atual.
        if (caminhoDesejado == null || caminhoDesejado.isBlank()) {
            pararMusica();
            return;
        }

        // Não reinicia a música quando dois mapas consecutivos usam o mesmo arquivo.
        if (caminhoDesejado.equals(caminhoMusicaAtual) && musicaAtual != null) {
            AudioSettings.registrarMusica(musicaAtual);
            if (AudioSettings.isMusicaLigada() && !musicaAtual.isPlaying()) {
                musicaAtual.play();
            }
            return;
        }

        if (!Gdx.files.internal(caminhoDesejado).exists()) {
            System.out.println("[AUDIO] Música não encontrada: " + caminhoDesejado);
            pararMusica();
            return;
        }

        pararMusica();

        musicaAtual = Gdx.audio.newMusic(Gdx.files.internal(caminhoDesejado));
        musicaAtual.setLooping(true);
        musicaAtual.setVolume(AudioSettings.getVolumeMusicaEfetivo());
        AudioSettings.registrarMusica(musicaAtual);
        if (AudioSettings.isMusicaLigada()) {
            musicaAtual.play();
        }
        caminhoMusicaAtual = caminhoDesejado;
    }

    public static void pararMusica() {
        AudioSettings.registrarMusica(null);
        if (musicaAtual != null) {
            musicaAtual.stop();
            musicaAtual.dispose();
            musicaAtual = null;
            caminhoMusicaAtual = null;
        }
    }

    public void setVolumeMusica(float volume) {
        this.volumeMusica = Math.max(0f, Math.min(1f, volume));
        AudioSettings.setVolumeMusica(this.volumeMusica);
    }

    private void carregarMapa(String caminhoMapa) {
        mapa = new TmxMapLoader().load(caminhoMapa);
        renderizadorMapa = new OrthogonalTiledMapRenderer(mapa);

        colisoes.clear();
        transicoes.clear();
        fogueiras.clear();
        areaEspantalhoTutorial = null;

        camadaColisoes = mapa.getLayers().get(NOME_CAMADA_COLISOES);

        if (camadaColisoes == null) {
            throw new IllegalStateException(
                "A camada de colisões não foi encontrada no mapa: " + caminhoMapa
            );
        }

        for (MapObject objeto : camadaColisoes.getObjects()) {
            if (objeto instanceof RectangleMapObject) {
                Rectangle retangulo = ((RectangleMapObject) objeto).getRectangle();
                colisoes.add(retangulo);
            }
        }

        camadaPathing = mapa.getLayers().get(NOME_CAMADA_PATHING);
        camadaSpawnInimigos = mapa.getLayers().get(NOME_CAMADA_SPAWN);

        // A camada de fogueiras é opcional.
        MapLayer camadaFogueiras = mapa.getLayers().get(NOME_CAMADA_FOGUEIRAS);
        if (camadaFogueiras != null) {
            for (MapObject objeto : camadaFogueiras.getObjects()) {
                if (objeto instanceof RectangleMapObject) {
                    fogueiras.add(((RectangleMapObject) objeto).getRectangle());
                }
            }
        }

        carregarAreaEspantalhoTutorial();

        // Alguns mapas usam "Transições" e outros usam "Transição".
        MapLayer camadaTransicoes = mapa.getLayers().get(NOME_CAMADA_TRANSICOES);
        if (camadaTransicoes == null) {
            camadaTransicoes = mapa.getLayers().get(NOME_CAMADA_TRANSICAO);
        }
        if (camadaTransicoes == null) {
            camadaTransicoes = mapa.getLayers().get("Transicoes");
        }

        if (camadaTransicoes != null) {
            for (MapObject objeto : camadaTransicoes.getObjects()) {
                if (objeto instanceof RectangleMapObject) {
                    transicoes.add((RectangleMapObject) objeto);
                }
            }
        } else {
            System.out.println(
                "[MAPA] Camada de transições não encontrada: " + caminhoMapa
            );
        }

        // Atualiza as dimensões do mapa atual.
        Integer larguraEmTiles = mapa.getProperties().get("width", Integer.class);
        Integer alturaEmTiles = mapa.getProperties().get("height", Integer.class);
        Integer larguraTile = mapa.getProperties().get("tilewidth", Integer.class);
        Integer alturaTile = mapa.getProperties().get("tileheight", Integer.class);

        if (larguraEmTiles == null || alturaEmTiles == null
            || larguraTile == null || alturaTile == null) {
            throw new IllegalStateException(
                "As dimensões do mapa estão incompletas: " + caminhoMapa
            );
        }

        larguraMapa = larguraEmTiles * larguraTile;
        alturaMapa = alturaEmTiles * alturaTile;

        System.out.println(
            "[MAPA] Carregado: " + caminhoMapa
                + " | Transições: " + transicoes.size
                + " | Área do espantalho: "
                + (areaEspantalhoTutorial == null ? "não configurada" : "configurada")
        );
    }

    private void carregarAreaEspantalhoTutorial() {
        MapLayer camadaTutorial = mapa.getLayers().get(NOME_CAMADA_TUTORIAL);

        if (camadaTutorial == null) {
            System.out.println("[TUTORIAL] Camada Tutorial não encontrada neste mapa.");
            return;
        }

        for (MapObject objeto : camadaTutorial.getObjects()) {
            if (!(objeto instanceof RectangleMapObject)) {
                continue;
            }

            String nome = objeto.getProperties().get(
                PROPRIEDADE_NOME_TUTORIAL,
                String.class
            );

            String tipo = objeto.getProperties().get(
                PROPRIEDADE_TIPO_TUTORIAL,
                String.class
            );

            if (VALOR_NOME_ESPANTALHO.equals(normalizarCampoTiled(nome))
                && VALOR_TIPO_TUTORIAL.equals(normalizarCampoTiled(tipo))) {

                areaEspantalhoTutorial = new Rectangle(
                    ((RectangleMapObject) objeto).getRectangle()
                );

                System.out.println(
                    "[TUTORIAL] Área do espantalho encontrada. nome="
                        + nome + " | tipo=" + tipo
                );
                return;
            }
        }

        System.out.println(
            "[TUTORIAL] Camada Tutorial encontrada, mas nenhum retângulo possui "
                + "as propriedades nome=espantalho e tipo=tutorial."
        );
    }

    private String normalizarCampoTiled(String valor) {
        return valor == null
            ? ""
            : valor.trim().toLowerCase(Locale.ROOT);
    }

    public int verificarTransicao(Rectangle hitboxJogador) {
        if (hitboxJogador == null) {
            return -1;
        }

        for (RectangleMapObject obj : transicoes) {
            if (!hitboxJogador.overlaps(obj.getRectangle())) {
                continue;
            }

            Object propriedade = obj.getProperties().get("transicao");
            if (propriedade == null) {
                continue;
            }

            int indiceDestino = localizarMapaDestino(propriedade.toString());
            if (indiceDestino >= 0) {
                System.out.println(
                    "[TRANSIÇÃO] Destino encontrado: "
                        + propriedade + " -> mapa " + indiceDestino
                );
                return indiceDestino;
            }

            System.out.println("[TRANSIÇÃO] Destino não reconhecido: " + propriedade);
        }

        return -1;
    }

    private int localizarMapaDestino(String valorPropriedade) {
        if (valorPropriedade == null || valorPropriedade.isBlank()) {
            return -1;
        }

        String destino = valorPropriedade.trim();
        int separador = destino.indexOf(':');

        if (separador >= 0) {
            String propriedade = normalizarIdentificador(
                destino.substring(0, separador)
            );
            if (!"destino".equals(propriedade)) {
                return -1;
            }
            destino = destino.substring(separador + 1).trim();
        }

        String identificador = normalizarIdentificador(destino);

        for (int i = 0; i < IDS_MAPAS.length; i++) {
            if (normalizarIdentificador(IDS_MAPAS[i]).equals(identificador)) {
                return i;
            }
        }

        switch (identificador) {
            case "undeadcriptyhall":
            case "undeadcrypthall":
                return 3;
            case "thedepthsroom1":
            case "thedephts1":
                return 5;
            case "thedepths4":
                return 8;
            case "thedragonscave1":
            case "dragoncave1":
                return 9;
            case "dragonboss":
                return 10;
            default:
                return -1;
        }
    }

    private String normalizarIdentificador(String valor) {
        return valor == null
            ? ""
            : valor.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    public boolean estaSobreTransicao(Rectangle hitboxJogador) {
        if (hitboxJogador == null) {
            return false;
        }

        for (RectangleMapObject transicao : transicoes) {
            if (hitboxJogador.overlaps(transicao.getRectangle())) {
                return true;
            }
        }
        return false;
    }

    /** Verifica se a hitbox do jogador está sobre uma área de fogueira. */
    public boolean estaSobreFogueira(Rectangle hitboxJogador) {
        if (hitboxJogador == null) {
            return false;
        }

        for (Rectangle fogueira : fogueiras) {
            if (hitboxJogador.overlaps(fogueira)) {
                return true;
            }
        }
        return false;
    }

    public boolean estaSobreEspantalhoTutorial(Rectangle hitboxJogador) {
        return hitboxJogador != null
            && areaEspantalhoTutorial != null
            && hitboxJogador.overlaps(areaEspantalhoTutorial);
    }

    public Rectangle getAreaEspantalhoTutorial() {
        return areaEspantalhoTutorial == null
            ? null
            : new Rectangle(areaEspantalhoTutorial);
    }

    public int getIndiceMapaAtual() {
        return mapaAtual;
    }

    public String getIdMapaAtual() {
        return IDS_MAPAS[mapaAtual];
    }

    public void trocarParaMapa(int indiceDestino) {
        if (indiceDestino < 0 || indiceDestino >= MAPAS.length) {
            System.out.println("[MAPA] Índice de destino inválido: " + indiceDestino);
            return;
        }

        if (indiceDestino == mapaAtual) {
            return;
        }

        trocarMapa(MAPAS[indiceDestino]);
        mapaAtual = indiceDestino;
        tocarMusicaDoMapa(mapaAtual);
    }

    public boolean verificarColisao(Rectangle hitboxJogador) {
        if (hitboxJogador == null) {
            return false;
        }

        for (Rectangle parede : colisoes) {
            if (hitboxJogador.overlaps(parede)) {
                return true;
            }
        }
        return false;
    }

    public void avancarMapa() {
        if (mapaAtual + 1 < MAPAS.length) {
            mapaAtual++;
            trocarMapa(MAPAS[mapaAtual]);
            tocarMusicaDoMapa(mapaAtual);
        }
    }

    public void voltarMapa() {
        if (mapaAtual - 1 >= 0) {
            mapaAtual--;
            trocarMapa(MAPAS[mapaAtual]);
            tocarMusicaDoMapa(mapaAtual);
        }
    }

    private void trocarMapa(String caminho) {
        if (mapa != null) {
            mapa.dispose();
        }
        if (renderizadorMapa != null) {
            renderizadorMapa.dispose();
        }
        carregarMapa(caminho);
    }

    public void render(OrthographicCamera camera) {
        float margem = 64f;

        float larguraVisivel = camera.viewportWidth * camera.zoom;
        float alturaVisivel = camera.viewportHeight * camera.zoom;

        float x = camera.position.x - (larguraVisivel / 2f) - margem;
        float y = camera.position.y - (alturaVisivel / 2f) - margem;
        float larguraTotal = larguraVisivel + (margem * 2f);
        float alturaTotal = alturaVisivel + (margem * 2f);

        renderizadorMapa.setView(
            camera.combined,
            x,
            y,
            larguraTotal,
            alturaTotal
        );
        renderizadorMapa.render();
    }

    public MapLayer getCamadaColisoes() {
        return camadaColisoes;
    }

    public MapObjects getObjetosSpawn() {
        return camadaSpawnInimigos == null
            ? new MapObjects()
            : camadaSpawnInimigos.getObjects();
    }

    public MapObjects getObjetosPathing() {
        return camadaPathing == null
            ? new MapObjects()
            : camadaPathing.getObjects();
    }

    public float getLarguraMapa() {
        return larguraMapa;
    }

    public float getAlturaMapa() {
        return alturaMapa;
    }

    public void dispose() {
        pararMusica();

        if (renderizadorMapa != null) {
            renderizadorMapa.dispose();
        }
        if (mapa != null) {
            mapa.dispose();
        }
    }

    public float getEntradaX() {
        return ENTRADA_X[mapaAtual];
    }

    public MapLayer getCamadaPathing() {
        return camadaPathing;
    }

    public float getEntradaY() {
        return alturaMapa - ENTRADA_Y[mapaAtual];
    }

    public float getVoltaX() {
        return VOLTA_X[mapaAtual];
    }

    public float getVoltaY() {
        return alturaMapa - VOLTA_Y[mapaAtual];
    }
}