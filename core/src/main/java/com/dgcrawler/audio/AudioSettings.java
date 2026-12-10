package com.dgcrawler.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class AudioSettings {

    private static boolean musicaLigada = true;
    private static boolean sonsLigados = true;

    private static float volumeMusica = 0.5f;
    private static float volumeSons = 1.0f;

    private static Music musicaRegistrada;

    private static Sound somHurt;
    private static Sound somDeath;
    private static Sound somMiss;
    private static Sound somMartelo;
    private static Sound somEspada;
    private static Sound somBotoes;

    private static boolean sonsInicializados = false;

    public static boolean isMusicaLigada() {
        return musicaLigada;
    }

    public static boolean isSonsLigados() {
        return sonsLigados;
    }

    public static float getVolumeMusicaEfetivo() {
        return musicaLigada ? volumeMusica : 0f;
    }

    public static float getVolumeSonsEfetivo() {
        return sonsLigados ? volumeSons : 0f;
    }

    public static void inicializarSons() {

        if (sonsInicializados) {
            return;
        }

        try {
            somHurt = Gdx.audio.newSound(
                Gdx.files.internal("sons/Hurt.mp3")
            );

            somDeath = Gdx.audio.newSound(
                Gdx.files.internal("sons/Death.mp3")
            );

            somMiss = Gdx.audio.newSound(
                Gdx.files.internal("sons/Miss.mp3")
            );

            somMartelo = Gdx.audio.newSound(
                Gdx.files.internal("sons/Martelo.mp3")
            );

            somEspada = Gdx.audio.newSound(
                Gdx.files.internal("sons/Espada.mp3")
            );

            somBotoes = Gdx.audio.newSound(
                Gdx.files.internal("sons/Botoes.mp3")
            );

            sonsInicializados = true;

        } catch (RuntimeException e) {

            disposeSons();

            throw new RuntimeException(
                "Não foi possível carregar os efeitos sonoros.",
                e
            );
        }
    }

    public static void tocarSom(Sound som) {

        if (!sonsLigados || som == null) {
            return;
        }

        som.play(volumeSons);
    }

    public static void tocarHurt() {
        tocarSom(somHurt);
    }

    public static void tocarDeath() {
        tocarSom(somDeath);
    }

    public static void tocarMiss() {
        tocarSom(somMiss);
    }

    public static void tocarMartelo() {
        tocarSom(somMartelo);
    }

    public static void tocarEspada() {
        tocarSom(somEspada);
    }

    public static void tocarBotoes() {
        tocarSom(somBotoes);
    }

    public static void registrarMusica(Music music) {

        musicaRegistrada = music;

        aplicarEstadoMusica();
    }

    public static void liberarMusica(Music music) {

        if (music == null) {
            return;
        }

        music.stop();

        if (musicaRegistrada == music) {
            musicaRegistrada = null;
        }

        music.dispose();
    }

    public static void alternarMusica() {

        musicaLigada = !musicaLigada;

        aplicarEstadoMusica();
    }

    public static void alternarSons() {

        sonsLigados = !sonsLigados;
    }

    public static void setVolumeMusica(float volume) {

        volumeMusica = Math.clamp(volume,
            0f, 1f);

        aplicarEstadoMusica();
    }

    public static void setVolumeSons(float volume) {

        volumeSons = Math.clamp(volume,
            0f, 1f);
    }

    public static void aplicarEstadoMusica() {

        if (musicaRegistrada == null) {
            return;
        }

        musicaRegistrada.setVolume(
            getVolumeMusicaEfetivo()
        );

        if (!musicaLigada && musicaRegistrada.isPlaying()) {

            musicaRegistrada.pause();

        } else if (musicaLigada && !musicaRegistrada.isPlaying()) {

            musicaRegistrada.play();
        }
    }

    public static void disposeSons() {

        if (somHurt != null) {
            somHurt.dispose();
            somHurt = null;
        }

        if (somDeath != null) {
            somDeath.dispose();
            somDeath = null;
        }

        if (somMiss != null) {
            somMiss.dispose();
            somMiss = null;
        }

        if (somMartelo != null) {
            somMartelo.dispose();
            somMartelo = null;
        }

        if (somEspada != null) {
            somEspada.dispose();
            somEspada = null;
        }

        if (somBotoes != null) {
            somBotoes.dispose();
            somBotoes = null;
        }

        sonsInicializados = false;
    }
}
