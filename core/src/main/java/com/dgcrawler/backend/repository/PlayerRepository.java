
package com.dgcrawler.backend.repository;

import com.dgcrawler.backend.database.Database;
import com.dgcrawler.backend.model.Player;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

public class PlayerRepository {

    private Database database;
    private Dao<Player, Integer> dao;

    private List<Player> loadedPlayers;
    private Player loadedPlayer;

    public PlayerRepository(Database database) throws SQLException {
        this.database = database;

        this.loadedPlayers = new ArrayList<>();
        this.loadedPlayer = null;

        dao = DaoManager.createDao(
            database.getConnection(),
            Player.class
        );

        TableUtils.createTableIfNotExists(
            database.getConnection(),
            Player.class
        );
    }

    private void removerDoCachePorId(int id) {
        Iterator<Player> iterator = loadedPlayers.iterator();

        while (iterator.hasNext()) {
            Player atual = iterator.next();

            if (atual.getId() == id) {
                iterator.remove();
            }
        }

        if (loadedPlayer != null && loadedPlayer.getId() == id) {
            loadedPlayer = null;
        }
    }

    private void sincronizarCache(Player player) throws SQLException {
        if (player == null) {
            return;
        }

        int id = player.getId();

        for (Player atual : loadedPlayers) {
            if (atual.getId() == id && atual != player) {
                dao.refresh(atual);
            }
        }

        if (loadedPlayer != null &&
            loadedPlayer.getId() == id &&
            loadedPlayer != player) {
            dao.refresh(loadedPlayer);
        }
    }

    public Player create(Player player) {
        if (player == null) {
            return null;
        }

        try {
            int nrows = dao.create(player);

            if (nrows == 0) {
                throw new SQLException("Objeto não foi salvo!");
            }

            loadedPlayers.add(player);
            loadedPlayer = player;

            return player;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void update(Player player) {
        if (player == null) {
            return;
        }

        try {
            int nrows = dao.update(player);

            if (nrows > 0) {
                sincronizarCache(player);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(Player player) {
        if (player == null) {
            return;
        }

        try {
            int id = player.getId();

            dao.deleteById(id);

            removerDoCachePorId(id);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Player loadFromId(int id) {
        try {
            if (id <= 0) {
                loadedPlayer = null;
                return null;
            }

            Player player = dao.queryForId(id);

            if (player == null) {
                loadedPlayer = null;
                return null;
            }

            loadedPlayers.add(player);
            loadedPlayer = player;

            return player;

        } catch (SQLException e) {
            e.printStackTrace();
            loadedPlayer = null;
            return null;
        }
    }

    public List<Player> loadAll() {
        try {
            List<Player> encontrados = dao.queryForAll();
            List<Player> atualizados = new ArrayList<>();

            for (Player encontrado : encontrados) {
                Player existente = null;

                for (Player carregado : loadedPlayers) {
                    if (carregado.getId() == encontrado.getId()) {
                        existente = carregado;
                        break;
                    }
                }

                if (existente != null) {
                    dao.refresh(existente);
                    atualizados.add(existente);
                } else {
                    atualizados.add(encontrado);
                }
            }

            loadedPlayers.clear();
            loadedPlayers.addAll(atualizados);

            if (!loadedPlayers.isEmpty()) {
                loadedPlayer = loadedPlayers.get(0);
            } else {
                loadedPlayer = null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loadedPlayers;
    }

    public List<Player> getLoadedPlayers() {
        return loadedPlayers;
    }

    public Player getLoadedPlayer() {
        return loadedPlayer;
    }
}
