package com.dubin.labs.repository;

import com.dubin.labs.model.People;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;

@RegisterRowMapper(PeopleMapper.class)
public interface PeopleDao {

    @SqlQuery("SELECT id, username, age FROM people WHERE id = :id")
    Optional<People> findById(@Bind("id") int id);

    @SqlQuery("SELECT id, username, age FROM people WHERE username = :username")
    Optional<People> findByUsername(@Bind("username") String username);

    @SqlQuery("SELECT id, username, age FROM people ORDER BY id")
    List<People> findAll();

    @SqlUpdate("INSERT INTO people (username, age) VALUES (:username, :age)")
    @GetGeneratedKeys("id")
    int insert(@Bind("username") String username, @Bind("age") int age);

    @SqlUpdate("UPDATE people SET username = :username, age = :age WHERE id = :id")
    int update(@Bind("id") int id,
               @Bind("username") String username,
               @Bind("age") int age);

    @SqlUpdate("DELETE FROM people WHERE id = :id")
    void deleteById(@Bind("id") int id);
}