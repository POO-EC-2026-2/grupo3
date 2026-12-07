
package com.dgcrawler.backend.repository;

import com.dgcrawler.backend.database.Database;
import com.dgcrawler.backend.model.Monstro;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

public class MonstroRepository {

    private Database database;
    private Dao<Monstro, Integer> dao;

    private List<Monstro> loadedMonstros;
    private Monstro loadedMonstro;

    public MonstroRepository(Database database) throws SQLException {
        this.database = database;

        this.loadedMonstros = new ArrayList<>();
        this.loadedMonstro = null;

        dao = DaoManager.createDao(
            database.getConnection(),
            Monstro.class
        );

        TableUtils.createTableIfNotExists(
            database.getConnection(),
            Monstro.class
        );
    }

    private void removerDoCachePorId(int id) {
        Iterator<Monstro> iterator = loadedMonstros.iterator();

        while (iterator.hasNext()) {
            Monstro atual = iterator.next();

            if (atual.getId() == id) {
                iterator.remove();
            }
        }

        if (loadedMonstro != null && loadedMonstro.getId() == id) {
            loadedMonstro = null;
        }
    }

    private void sincronizarCache(Monstro monstro) throws SQLException {
        if (monstro == null) {
            return;
        }

        int id = monstro.getId();

        for (Monstro atual : loadedMonstros) {
            if (atual.getId() == id && atual != monstro) {
                dao.refresh(atual);
            }
        }

        if (loadedMonstro != null &&
            loadedMonstro.getId() == id &&
            loadedMonstro != monstro) {
            dao.refresh(loadedMonstro);
        }
    }

    public Monstro create(Monstro monstro) {
        if (monstro == null) {
            return null;
        }

        try {
            int nrows = dao.create(monstro);

            if (nrows == 0) {
                throw new SQLException("Objeto não foi salvo!");
            }

            loadedMonstros.add(monstro);
            loadedMonstro = monstro;

            return monstro;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void update(Monstro monstro) {
        if (monstro == null) {
            return;
        }

        try {
            int nrows = dao.update(monstro);

            if (nrows > 0) {
                sincronizarCache(monstro);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(Monstro monstro) {
        if (monstro == null) {
            return;
        }

        try {
            int id = monstro.getId();

            dao.deleteById(id);

            removerDoCachePorId(id);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Monstro loadFromId(int id) {
        try {
            if (id <= 0) {
                loadedMonstro = null;
                return null;
            }

            Monstro monstro = dao.queryForId(id);

            if (monstro == null) {
                loadedMonstro = null;
                return null;
            }

            loadedMonstros.add(monstro);
            loadedMonstro = monstro;

            return monstro;

        } catch (SQLException e) {
            e.printStackTrace();
            loadedMonstro = null;
            return null;
        }
    }

    public List<Monstro> loadAll() {
        try {
            List<Monstro> encontrados = dao.queryForAll();
            List<Monstro> atualizados = new ArrayList<>();

            for (Monstro encontrado : encontrados) {
                Monstro existente = null;

                for (Monstro carregado : loadedMonstros) {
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

            loadedMonstros.clear();
            loadedMonstros.addAll(atualizados);

            if (!loadedMonstros.isEmpty()) {
                loadedMonstro = loadedMonstros.get(0);
            } else {
                loadedMonstro = null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loadedMonstros;
    }

    public List<Monstro> getLoadedMonstros() {
        return loadedMonstros;
    }

    public Monstro getLoadedMonstro() {
        return loadedMonstro;
    }
}
