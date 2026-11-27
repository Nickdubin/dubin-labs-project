package com.dubin.labs.repository;

import com.dubin.labs.model.People;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PeopleMapper implements RowMapper<People> {
    @Override
    public People map(ResultSet rs, StatementContext ctx) throws SQLException {
        return new People(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getInt("age")
        );
    }
}
