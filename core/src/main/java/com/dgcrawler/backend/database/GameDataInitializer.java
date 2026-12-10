
package com.dgcrawler.backend.database;

import com.dgcrawler.backend.model.Habilidade;
import com.dgcrawler.backend.model.Player;
import com.dgcrawler.backend.model.Monstro;

import com.dgcrawler.backend.repository.HabilidadeRepository;
import com.dgcrawler.backend.repository.PlayerRepository;
import com.dgcrawler.backend.repository.MonstroRepository;

import java.util.ArrayList;
import java.util.List;

public class GameDataInitializer {

    private final HabilidadeRepository habilidadeRepository;
    private final PlayerRepository playerRepository;
    private final MonstroRepository monstroRepository;

    public GameDataInitializer(DatabaseManager databaseManager) {

        this.habilidadeRepository =
            databaseManager.getHabilidadeRepository();

        this.playerRepository =
            databaseManager.getPlayerRepository();

        this.monstroRepository =
            databaseManager.getMonstroRepository();
    }

    public void inicializarJogadorInicial() {

        List<Player> jogadores = playerRepository.loadAll();

        if (jogadores != null && !jogadores.isEmpty()) {
            System.out.println("Jogador já cadastrado.");
            return;
        }

        Habilidade corteDuplo = buscarHabilidade("Corte Duplo");
        Habilidade corteForte = buscarHabilidade("Corte Forte");
        Habilidade corteHeroico = buscarHabilidade("Corte Heroico");
        Habilidade corteEscarlate = buscarHabilidade("Corte Escarlate");

        if (corteDuplo == null ||
            corteForte == null ||
            corteHeroico == null ||
            corteEscarlate == null) {

            throw new IllegalStateException(
                "Não foi possível encontrar todas as habilidades da espada."
            );
        }

        Player player = new Player();

        player.setName("Jogador");

        player.setHpMax(20);
        player.setHp(20);

        player.setStmMax(10);
        player.setStm(10);

        player.setAgility(10);

        player.setPotionsHp(3);
        player.setPotionsStm(3);

        player.setAtaque1(corteDuplo.getIdSkill());
        player.setAtaque2(corteForte.getIdSkill());
        player.setAtaque3(corteHeroico.getIdSkill());
        player.setAtaque4(corteEscarlate.getIdSkill());

        playerRepository.create(player);

        System.out.println("Jogador inicial cadastrado.");
    }

    public Player iniciarNovoJogo() {

        Habilidade corteDuplo = buscarHabilidade("Corte Duplo");
        Habilidade corteForte = buscarHabilidade("Corte Forte");
        Habilidade corteHeroico = buscarHabilidade("Corte Heroico");
        Habilidade corteEscarlate = buscarHabilidade("Corte Escarlate");

        if (corteDuplo == null ||
            corteForte == null ||
            corteHeroico == null ||
            corteEscarlate == null) {

            throw new IllegalStateException(
                "Não foi possível encontrar todas as habilidades iniciais."
            );
        }

        List<Player> jogadores = playerRepository.loadAll();

        boolean precisaCriar = jogadores == null || jogadores.isEmpty();

        Player player;

        if (precisaCriar) {
            player = new Player();
            player.setName("Jogador");
        } else {
            player = jogadores.get(0);
        }

        player.resetarParaNovoJogo(
            corteDuplo.getIdSkill(),
            corteForte.getIdSkill(),
            corteHeroico.getIdSkill(),
            corteEscarlate.getIdSkill()
        );

        if (precisaCriar) {
            playerRepository.create(player);
        } else {
            playerRepository.update(player);
        }

        System.out.println("Novo jogo iniciado. Atributos do jogador restaurados.");

        return player;
    }

    public void inicializarMonstrosIniciais() {

        List<Monstro> monstrosExistentes = monstroRepository.loadAll();

        if (monstrosExistentes == null) {
            monstrosExistentes = new ArrayList<>();
        }

        List<Monstro> monstrosIniciais = List.of(

            new Monstro(
                "Zumbi", "Slash",
                7, 7, 7,
                9, 10, 0, 0
            ),

            new Monstro(
                "Mimic", "Blunt",
                10, 4, 10,
                11, 11, 11, 11
            ),

            new Monstro(
                "Ghoul", "Slash",
                16, 7, 10,
                12, 12, 13, 10
            ),

            new Monstro(
                "Banshee", "N/a",
                12, 9, 10,
                14, 14, 15, 14
            ),

            new Monstro(
                "Dragão", "Slash",
                105, 5, 10,
                16, 16, 17, 17
            ),

            new Monstro(
                "Espírito de fogo", "Blunt",
                22, 10, 10,
                18, 18, 19, 4
            ),

            new Monstro(
                "Esqueleto", "Blunt",
                6, 10, 10,
                20, 20, 10, 20
            ),

            new Monstro(
                "Beholder", "Blunt",
                75, 9, 10,
                21, 22, 23, 24
            ),

            new Monstro(
                "Caveira de fogo", "Slash",
                12, 13, 10,
                25, 26, 26, 27
            )
        );

        for (Monstro monstroInicial : monstrosIniciais) {

            boolean jaExiste = false;

            for (Monstro monstroExistente : monstrosExistentes) {

                if (monstroExistente != null &&
                    monstroExistente.getNomeMonstro() != null &&
                    monstroExistente.getNomeMonstro().equalsIgnoreCase(
                        monstroInicial.getNomeMonstro()
                    )) {

                    jaExiste = true;
                    break;
                }
            }

            if (!jaExiste) {
                monstroRepository.create(monstroInicial);
                monstrosExistentes.add(monstroInicial);

                System.out.println(
                    monstroInicial.getNomeMonstro() +
                    " cadastrado com sucesso."
                );
            } else {
                System.out.println(
                    monstroInicial.getNomeMonstro() +
                    " já está cadastrado."
                );
            }
        }

        System.out.println("Inicialização dos monstros concluída.");
    }

    private void corrigirEfeitosDasHabilidadesIniciais() {
        Habilidade mordida = buscarHabilidade("Mordida");
        if (mordida != null && !mordida.isPoison()) {
            mordida.setPoison(true);
            habilidadeRepository.update(mordida);
            System.out.println("[BANCO] Efeito Poison corrigido na habilidade Mordida.");
        }

        Habilidade corteEscarlate = buscarHabilidade("Corte Escarlate");
        if (corteEscarlate != null && !corteEscarlate.isBurn()) {
            corteEscarlate.setBurn(true);
            habilidadeRepository.update(corteEscarlate);
            System.out.println("[BANCO] Efeito Burning corrigido na habilidade Corte Escarlate.");
        }
    }

    private Habilidade buscarHabilidade(String nome) {

        List<Habilidade> habilidades =
            habilidadeRepository.loadAll();

        if (habilidades == null) {
            return null;
        }

        for (Habilidade habilidade : habilidades) {

            if (habilidade != null &&
                habilidade.getNomeSkill() != null &&
                habilidade.getNomeSkill().equalsIgnoreCase(nome)) {

                return habilidade;
            }
        }

        return null;
    }

    public void inicializarHabilidades(
        List<Habilidade> habilidadesIniciais
    ) {

        if (habilidadesIniciais == null ||
            habilidadesIniciais.isEmpty()) {
            return;
        }

        List<Habilidade> habilidadesExistentes =
            habilidadeRepository.loadAll();

        if (habilidadesExistentes == null) {
            habilidadesExistentes = new ArrayList<>();
        }

        for (Habilidade habilidadeInicial : habilidadesIniciais) {

            if (habilidadeInicial == null) {
                continue;
            }

            boolean jaExiste = false;

            for (Habilidade habilidadeExistente : habilidadesExistentes) {

                if (habilidadeExistente != null &&
                    habilidadeExistente.getNomeSkill() != null &&
                    habilidadeInicial.getNomeSkill() != null &&
                    habilidadeExistente.getNomeSkill().equalsIgnoreCase(
                        habilidadeInicial.getNomeSkill()
                    )) {

                    jaExiste = true;
                    break;
                }
            }

            if (!jaExiste) {
                habilidadeRepository.create(habilidadeInicial);
                habilidadesExistentes.add(habilidadeInicial);
            }
        }
    }

    public void inicializarHabilidadesIniciais() {

        List<Habilidade> habilidades = List.of(

            new Habilidade(4, false, false, false, false, false,
                "Slash", "Corte Duplo", 3),

            new Habilidade(2, false, false, false, false, false,
                "Slash", "Corte Forte", 1),

            new Habilidade(5, true, false, false, false, false,
                "Slash", "Corte Heroico", 4),

            new Habilidade(10, false, true, false, false, false,
                "Slash", "Corte Escarlate", 5),

            new Habilidade(4, false, false, false, false, false,
                "Blunt", "Golpe Esmagador", 2),

            new Habilidade(3, false, false, false, false, false,
                "Blunt", "Varredura de Impacto", 1),

            new Habilidade(5, true, false, false, false, false,
                "Blunt", "Quebra-Escudo", 4),

            new Habilidade(10, true, false, false, false, false,
                "Blunt", "Investida Brutal", 6),

            new Habilidade(1, false, false, true, false, false,
                "Slash", "Mordida", 0),

            new Habilidade(3, false, false, false, false, false,
                "Slash", "Arranhão", 0),

            new Habilidade(5, false, false, false, true, false,
                "Slash", "Surpresa", 0),

            new Habilidade(2, false, false, false, true, false,
                "Slash", "Sangria", 0),

            new Habilidade(3, false, false, false, false, false,
                "Slash", "Mastigar", 0),

            new Habilidade(3, false, false, false, false, true,
                "Slash", "Lamento", 0),

            new Habilidade(1, true, false, false, false, false,
                "Slash", "Mortalha", 0),

            new Habilidade(4, false, true, false, false, false,
                "Slash", "Cinzas de guerra", 0),

            new Habilidade(5, false, false, false, false, false,
                "Slash", "Penumbra", 0),

            new Habilidade(4, false, true, false, false, false,
                "Slash", "Estilhaços do Sol", 0),

            new Habilidade(5, false, false, false, false, true,
                "Slash", "Irradiar", 0),

            new Habilidade(3, false, false, false, false, false,
                "Slash", "Fio da morte", 0),

            new Habilidade(4, true, false, false, false, false,
                "Slash", "Mau olhado", 0),

            new Habilidade(3, false, false, true, false, false,
                "Slash", "Olhar da ruína", 0),

            new Habilidade(6, false, false, false, false, true,
                "Slash", "Entropia Pura", 0),

            new Habilidade(2, false, false, false, false, false,
                "Slash", "Olhar da Penitência", 0),

            new Habilidade(6, false, true, false, true, false,
                "Slash", "Grito do Abismo", 0),

            new Habilidade(4, false, false, false, false, false,
                "Slash", "Ossos Calcinados", 0),

            new Habilidade(3, false, false, false, false, true,
                "Slash", "Último Respiro", 0)
        );

        inicializarHabilidades(habilidades);
        corrigirEfeitosDasHabilidadesIniciais();

        List<Habilidade> cadastradas = habilidadeRepository.loadAll();

        System.out.println(
            "Habilidades cadastradas: " +
                (cadastradas == null ? 0 : cadastradas.size())
        );

        if (cadastradas != null) {
            for (Habilidade habilidade : cadastradas) {

                System.out.println(
                    habilidade.getIdSkill() + " - " +
                    habilidade.getNomeSkill()
                );
            }
        }
    }
}
