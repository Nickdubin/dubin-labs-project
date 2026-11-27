package com.dubin.labs.repository;

import com.dubin.labs.exception.RepositoryException;
import com.dubin.labs.model.People;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;

import javax.sql.DataSource;
import java.util.List;

public class JdbcPeopleRepository implements PeopleRepository {

    private final PeopleDao dao;

    public JdbcPeopleRepository(DataSource dataSource) {
        Jdbi jdbi = Jdbi.create(dataSource);
        jdbi.installPlugin(new SqlObjectPlugin());
        this.dao = jdbi.onDemand(PeopleDao.class);
    }

    @Override
    public int save(People people) {
        try {
            return dao.insert(people.getUsername(), people.getAge());
        } catch (Exception e) {
            throw new RepositoryException("Failed to save People: " + people, e);
        }
    }

    @Override
    public People findById(int id) {
        try {
            return dao.findById(id).orElse(null);
        } catch (Exception e) {
            throw new RepositoryException("Failed to find People by id=" + id, e);
        }
    }

    @Override
    public People findByField(String username) {
        try {
            return dao.findByUsername(username).orElse(null);
        } catch (Exception e) {
            throw new RepositoryException("Failed to find People by username=" + username, e);
        }
    }

    @Override
    public List<People> findAll() {
        try {
            return dao.findAll();
        } catch (Exception e) {
            throw new RepositoryException("Failed to find all People", e);
        }
    }

    @Override
    public boolean update(People people) {
        try {
            return dao.update(people.getId(), people.getUsername(), people.getAge()) > 0;
        } catch (Exception e) {
            throw new RepositoryException("Failed to update People: " + people, e);
        }
    }

    @Override
    public void deleteById(int id) {
        try {
            dao.deleteById(id);
        } catch (Exception e) {
            throw new RepositoryException("Failed to delete People by id=" + id, e);
        }
    }
}
