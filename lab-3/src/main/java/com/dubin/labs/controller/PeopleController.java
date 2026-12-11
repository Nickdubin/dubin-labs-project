package com.dubin.labs.controller;

import com.dubin.labs.dto.PeopleIdResponse;
import com.dubin.labs.dto.PeopleRequest;
import com.dubin.labs.model.People;
import com.dubin.labs.service.PeopleService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/people")
public class PeopleController {

    private static final Logger log = LoggerFactory.getLogger(PeopleController.class);

    private final PeopleService service;

    public PeopleController(PeopleService service) {
        this.service = service;
    }

    @GetMapping
    public List<People> findAll() {
        log.info("Request to get all people");
        return service.findAll();
    }

    @GetMapping("/{id}")
    public People findById(@PathVariable int id) {
        log.info("Request to get people by id: {}", id);
        return service.findById(id);
    }

    @GetMapping("/by-username/{username}")
    public People findByUsername(@PathVariable String username) {
        log.info("Request to get people by username: {}", username);
        return service.findByField(username);
    }

    @PostMapping
    public ResponseEntity<PeopleIdResponse> save(@Valid @RequestBody PeopleRequest request) {
        log.info("Request to save people with username: {}", request.username());
        int id = service.save(request.username(), request.age());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(new PeopleIdResponse(id));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable int id, @Valid @RequestBody PeopleRequest request) {
        log.info("Request to update people by id: {}", id);
        service.update(new People(id, request.username(), request.age()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable int id) {
        log.info("Request to delete people by id: {}", id);
        service.deleteById(id);
    }
}