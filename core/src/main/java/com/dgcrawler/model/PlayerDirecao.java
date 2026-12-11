package com.dgcrawler.model;

/** Direção para a qual o jogador está olhando. */
public enum PlayerDirecao {
    DOWN("down"),
    LEFT("left"),
    RIGHT("right"),
    UP("up");

    private final String sufixoArquivo;

    PlayerDirecao(String sufixoArquivo) {
        this.sufixoArquivo = sufixoArquivo;
    }

    public String getSufixoArquivo() {
        return sufixoArquivo;
    }
}
