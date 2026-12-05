package com.dgcrawler.view.render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class MapRenderer {

    private static final String Mapas[] ={ 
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
       "maps/Mapas/DragonBossArena.tmx",
    };
    private static final String NOME_CAMADA_COLISOES = "Colisões";
    private static final String NOME_CAMADA_TRANSIÇÕES = "Transições";
    private static final String NOME_CAMADA_SPAWN = "SpawnInimigos";
    private static final String NOME_CAMADA_PATHING = "Pathing";

    private TiledMap mapa;
    private OrthogonalTiledMapRenderer renderizadorMapa;
    private MapLayer camadaColisoes;
    private MapLayer camadaSpawnInimigos;
    private Array<Rectangle> colisoes = new Array<>();
    private Array<RectangleMapObject> transicoes = new Array<>();
    private MapLayer camadaPathing;

    private float larguraMapa;
    private float alturaMapa;
    private int mapaAtual = 0;

    public MapRenderer() {
        carregarMapa(Mapas[0]);
    }

    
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


    private void carregarMapa(String caminhoMapa) {

        mapa = new TmxMapLoader().load(caminhoMapa);

        renderizadorMapa = new OrthogonalTiledMapRenderer(mapa);

        camadaColisoes = mapa.getLayers().get(NOME_CAMADA_COLISOES);
        colisoes.clear();

        if (camadaColisoes == null) {
            throw new IllegalStateException(
                "A camada Colisoes não foi encontrada!"
            );
        }
        for (MapObject objeto : camadaColisoes.getObjects()) {
        if (objeto instanceof RectangleMapObject) {
            Rectangle retangulo = ((RectangleMapObject) objeto).getRectangle();
            colisoes.add(retangulo);
        }

        camadaPathing = mapa.getLayers().get(NOME_CAMADA_PATHING);

        camadaPathing = mapa.getLayers().get(NOME_CAMADA_PATHING);
        int larguraEmTiles = mapa.getProperties().get("width", Integer.class);
        int alturaEmTiles = mapa.getProperties().get("height", Integer.class);
        int larguraTile = mapa.getProperties().get("tilewidth", Integer.class);
        int alturaTile = mapa.getProperties().get("tileheight", Integer.class);

        larguraMapa = larguraEmTiles * larguraTile;
        alturaMapa = alturaEmTiles * alturaTile;
    }
        transicoes.clear();
        MapLayer camadaTransicoes = mapa.getLayers().get(NOME_CAMADA_TRANSIÇÕES);
            if (camadaTransicoes != null) {
               for (MapObject obj : camadaTransicoes.getObjects()) {
                  if (obj instanceof RectangleMapObject) {
                     transicoes.add(((RectangleMapObject) obj));
                    }
                }
           }
        camadaSpawnInimigos = mapa.getLayers().get(NOME_CAMADA_SPAWN);
    
        int larguraEmTiles = mapa.getProperties().get("width", Integer.class);
        int alturaEmTiles = mapa.getProperties().get("height", Integer.class);
        int larguraTile = mapa.getProperties().get("tilewidth", Integer.class);
        int alturaTile = mapa.getProperties().get("tileheight", Integer.class);

        larguraMapa = larguraEmTiles * larguraTile;
        alturaMapa = alturaEmTiles * alturaTile;
    }

    public String verificarTransicao(Rectangle hitboxJogador) {
    for (RectangleMapObject obj : transicoes) {
        if (hitboxJogador.overlaps(obj.getRectangle())) {
             System.out.println("Encostou na transição! Propriedades: " + obj.getProperties().getKeys());
            
            if (obj.getProperties().containsKey("avancar")) return "avancar";
            if (obj.getProperties().containsKey("voltar")) return "voltar";
        }
    }
    return null;
}

    public boolean verificarColisao(Rectangle hitboxJogador) {
       for (Rectangle parede : colisoes) {
        if (hitboxJogador.overlaps(parede)) {
            return true;
        }
    }
    return false;
}

    public void avancarMapa() {
     if (mapaAtual + 1 < Mapas.length) {
        mapaAtual++;
        trocarMapa(Mapas[mapaAtual]);
    }
}

    public void voltarMapa() {
     if (mapaAtual - 1 >= 0) {
        mapaAtual--;
        trocarMapa(Mapas[mapaAtual]);
    }
}

    private void trocarMapa(String caminho) {
    if (mapa != null) mapa.dispose();
    if (renderizadorMapa != null) renderizadorMapa.dispose();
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

    renderizadorMapa.setView(camera.combined, x, y, larguraTotal, alturaTotal);
    renderizadorMapa.render();
    }

    public MapLayer getCamadaColisoes() {

        return camadaColisoes;
    }

    public MapObjects getObjetosSpawn() {
    if (camadaSpawnInimigos == null) {
        return new MapObjects(); // 
    }
    return camadaSpawnInimigos.getObjects();
}

    public MapObjects getObjetosPathing() {
         if (camadaPathing == null) {
        return new MapObjects();
    }
        return camadaPathing.getObjects();
    }

    public float getLarguraMapa() {

        return larguraMapa;
    }

    public float getAlturaMapa() {

        return alturaMapa;
    }

    public void dispose() {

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

    public TiledMapTileLayer getCamadaPathing() {
    return (TiledMapTileLayer) camadaPathing;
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
