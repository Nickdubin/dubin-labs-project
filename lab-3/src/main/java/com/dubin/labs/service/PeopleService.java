package com.dubin.labs.service;

import com.dubin.labs.model.People;

import java.util.List;

public interface PeopleService {

    int save(String username, Integer age);

    People findById(int id);

    People findByField(String username);

    List<People> findAll();

    void update(People people);

    void deleteById(int id);
}