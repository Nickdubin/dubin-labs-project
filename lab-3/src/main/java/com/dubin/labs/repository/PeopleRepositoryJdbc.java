package com.dubin.labs.repository;

import com.dubin.labs.exception.PeopleAlreadyExistsException;
import com.dubin.labs.exception.RepositoryException;
import com.dubin.labs.model.People;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.JdbiException;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;

@Repository
public class PeopleRepositoryJdbc implements PeopleRepository {

    private static final String UNIQUE_VIOLATION_SQL_STATE = "23505";

    private final PeopleDao dao;

    public PeopleRepositoryJdbc(DataSource dataSource) {
        Jdbi jdbi = Jdbi.create(dataSource);
        jdbi.installPlugin(new SqlObjectPlugin());
        this.dao = jdbi.onDemand(PeopleDao.class);
    }

    @Override
    public int save(People people) {
        try {
            return dao.insert(people.getUsername(), people.getAge());
        } catch (JdbiException e) {
            if (isUniqueViolation(e)) {
                throw new PeopleAlreadyExistsException(
                        "Запись People с username=" + people.getUsername() + " уже существует");
            }
            throw new RepositoryException("Failed to save People: " + people, e);
        }
    }

    @Override
    public People findById(int id) {
        try {
            return dao.findById(id).orElse(null);
        } catch (JdbiException e) {
            throw new RepositoryException("Failed to find People by id=" + id, e);
        }
    }

    @Override
    public People findByField(String username) {
        try {
            return dao.findByUsername(username).orElse(null);
        } catch (JdbiException e) {
            throw new RepositoryException("Failed to find People by username=" + username, e);
        }
    }

    @Override
    public List<People> findAll() {
        try {
            return dao.findAll();
        } catch (JdbiException e) {
            throw new RepositoryException("Failed to find all People", e);
        }
    }

    @Override
    public boolean update(People people) {
        try {
            return dao.update(people.getId(), people.getUsername(), people.getAge()) > 0;
        } catch (JdbiException e) {
            if (isUniqueViolation(e)) {
                throw new PeopleAlreadyExistsException(
                        "Запись People с username=" + people.getUsername() + " уже существует");
            }
            throw new RepositoryException("Failed to update People: " + people, e);
        }
    }

    @Override
    public void deleteById(int id) {
        try {
            dao.deleteById(id);
        } catch (JdbiException e) {
            throw new RepositoryException("Failed to delete People by id=" + id, e);
        }
    }

    private static boolean isUniqueViolation(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof SQLException sql
                    && UNIQUE_VIOLATION_SQL_STATE.equals(sql.getSQLState())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}