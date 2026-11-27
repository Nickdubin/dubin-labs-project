package com.dubin.labs.repository;

import com.dubin.labs.model.People;

import java.util.List;

public interface PeopleRepository {

    int save(People people);

    People findById(int id);

    People findByField(String username);

    List<People> findAll();

    boolean update(People people);

    void deleteById(int id);

}
