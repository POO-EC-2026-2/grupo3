package com.dgcrawler.audio;

import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class AudioSettings {

    private static boolean musicaLigada = true;
    private static boolean sonsLigados = true;
    private static float volumeMusica = 0.5f;
    private static float volumeSons = 1.0f;

    private static Music musicaRegistrada;

    public static boolean isMusicaLigada() {
        return musicaLigada;
    }

    public static boolean isSonsLigados() {
        return sonsLigados;
    }

    public static float getVolumeMusicaEfetivo() {
        return musicaLigada ? volumeMusica : 0f;
    }

    public static void registrarMusica(Music music) {
        musicaRegistrada = music;
        aplicarEstadoMusica();
    }

    public static void alternarMusica() {
        musicaLigada = !musicaLigada;
        aplicarEstadoMusica();
    }

    public static void alternarSons() {
        sonsLigados = !sonsLigados;
    }

    public static void setVolumeMusica(float volume) {
        volumeMusica = Math.max(0f, Math.min(1f, volume));
        aplicarEstadoMusica();
    }

    public static void aplicarEstadoMusica() {
        if (musicaRegistrada == null) {
            return;
        }
        musicaRegistrada.setVolume(getVolumeMusicaEfetivo());
        if (!musicaLigada && musicaRegistrada.isPlaying()) {
            musicaRegistrada.pause();
        } else if (musicaLigada && !musicaRegistrada.isPlaying()) {
            musicaRegistrada.play();
        }
    }

    public static void tocarSom(Sound som) {
        if (sonsLigados && som != null) {
            som.play(volumeSons);
        }
    }
}