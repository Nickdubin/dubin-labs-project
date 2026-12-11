package com.dubin.labs.service;

import com.dubin.labs.exception.PeopleAlreadyExistsException;
import com.dubin.labs.exception.PeopleNotFoundException;
import com.dubin.labs.model.People;
import com.dubin.labs.repository.PeopleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PeopleServiceImpl implements PeopleService {

    private final PeopleRepository repository;

    public PeopleServiceImpl(PeopleRepository repository) {
        this.repository = repository;
    }

    @Override
    public int save(String username, Integer age) {
        if (repository.findByField(username) != null) {
            throw new PeopleAlreadyExistsException(
                    "Запись People с username=" + username + " уже существует");
        }
        return repository.save(new People(username, age));
    }

    @Override
    public People findById(int id) {
        People people = repository.findById(id);
        if (people == null) {
            throw new PeopleNotFoundException("Запись People с id=" + id + " не найдена");
        }
        return people;
    }

    @Override
    public People findByField(String username) {
        People people = repository.findByField(username);
        if (people == null) {
            throw new PeopleNotFoundException("Запись People с username=" + username + " не найдена");
        }
        return people;
    }

    @Override
    public List<People> findAll() {
        return repository.findAll();
    }

    @Override
    public void update(People people) {
        if (people.getId() == null) {
            throw new IllegalArgumentException("id must be set for update");
        }
        int id = people.getId();
        if (repository.findById(id) == null) {
            throw new PeopleNotFoundException("Запись People с id=" + id + " не найдена");
        }
        People owner = repository.findByField(people.getUsername());
        if (owner != null && !Objects.equals(owner.getId(), people.getId())) {
            throw new PeopleAlreadyExistsException(
                    "Запись People с username=" + people.getUsername() + " уже существует");
        }
        if (!repository.update(people)) {
            throw new PeopleNotFoundException("Запись People с id=" + id + " не найдена");
        }
    }

    @Override
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}