
package com.dgcrawler.backend.repository;

import com.dgcrawler.backend.database.Database;
import com.dgcrawler.backend.model.Habilidade;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

public class HabilidadeRepository {

    private Database database;
    private Dao<Habilidade, Integer> dao;

    private List<Habilidade> loadedHabilidades;
    private Habilidade loadedHabilidade;

    public HabilidadeRepository(Database database) throws SQLException {
        this.database = database;
        this.loadedHabilidades = new ArrayList<>();
        this.loadedHabilidade = null;

        dao = DaoManager.createDao(
            database.getConnection(),
            Habilidade.class
        );

        TableUtils.createTableIfNotExists(
            database.getConnection(),
            Habilidade.class
        );
    }

    private void removerDoCachePorId(int id) {
        Iterator<Habilidade> iterator = loadedHabilidades.iterator();

        while (iterator.hasNext()) {
            Habilidade atual = iterator.next();

            if (atual.getIdSkill() == id) {
                iterator.remove();
            }
        }

        if (loadedHabilidade != null &&
            loadedHabilidade.getIdSkill() == id) {
            loadedHabilidade = null;
        }
    }

    private void adicionarOuAtualizarCache(Habilidade habilidade) {
        if (habilidade == null) {
            return;
        }

        int id = habilidade.getIdSkill();

        removerDoCachePorId(id);

        loadedHabilidades.add(habilidade);
        loadedHabilidade = habilidade;
    }

    public Habilidade create(Habilidade habilidade) {
        if (habilidade == null) {
            return null;
        }

        try {
            int nrows = dao.create(habilidade);

            if (nrows == 0) {
                throw new SQLException("Objeto não foi salvo!");
            }

            adicionarOuAtualizarCache(habilidade);

            return habilidade;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void update(Habilidade habilidade) {
        if (habilidade == null) {
            return;
        }

        try {
            dao.update(habilidade);
            adicionarOuAtualizarCache(habilidade);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(Habilidade habilidade) {
        if (habilidade == null) {
            return;
        }

        try {
            int id = habilidade.getIdSkill();

            dao.deleteById(id);

            removerDoCachePorId(id);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Habilidade loadFromId(int id) {
        try {
            Habilidade habilidade = dao.queryForId(id);

            if (habilidade == null) {
                loadedHabilidade = null;
                return null;
            }

            adicionarOuAtualizarCache(habilidade);

            return habilidade;

        } catch (SQLException e) {
            e.printStackTrace();
            loadedHabilidade = null;
            return null;
        }
    }

    public List<Habilidade> loadAll() {
        try {
            loadedHabilidades = dao.queryForAll();

            if (!loadedHabilidades.isEmpty()) {
                loadedHabilidade = loadedHabilidades.get(0);
            } else {
                loadedHabilidade = null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loadedHabilidades;
    }

    public List<Habilidade> getLoadedHabilidades() {
        return loadedHabilidades;
    }

    public Habilidade getLoadedHabilidade() {
        return loadedHabilidade;
    }
}
