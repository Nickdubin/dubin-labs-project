package com.dubin.labs.controller;

import com.dubin.labs.dto.PeopleRequest;
import com.dubin.labs.model.People;
import com.dubin.labs.repository.PeopleRepository;
import com.dubin.labs.service.PeopleService;
import com.dubin.labs.support.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PeopleControllerTest extends BaseTest {

    private static final String URL = "/people";

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private static final PeopleRequest ALICE = new PeopleRequest("alice", 30);
    private static final PeopleRequest BOB = new PeopleRequest("bob", 25);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PeopleRepository repository;

    @Autowired
    private PeopleService service;

    @BeforeEach
    void cleanDatabase() {
        repository.findAll().forEach(p -> repository.deleteById(p.getId()));
    }

    private static String json(Object value) {
        return JSON_MAPPER.writeValueAsString(value);
    }

    static Stream<Arguments> invalidRequests() {
        String blankUsername = "Имя пользователя не может быть пустым";
        return Stream.of(
                Arguments.of("пустой username", """
                        {"username": "", "age": 30}""", "username: " + blankUsername),
                Arguments.of("username из пробелов", """
                        {"username": "   ", "age": 30}""", "username: " + blankUsername),
                Arguments.of("username отсутствует", """
                        {"age": 30}""", "username: " + blankUsername),
                Arguments.of("слишком длинный username", "{\"username\": \"" + "a".repeat(257) + "\", \"age\": 30}",
                        "username: Имя пользователя не может быть длиннее 256 символов"),
                Arguments.of("age отсутствует", """
                        {"username": "alice"}""", "age: Возраст обязателен"),
                Arguments.of("отрицательный age", """
                        {"username": "alice", "age": -1}""", "age: Возраст не может быть отрицательным"),
                Arguments.of("слишком большой age", """
                        {"username": "alice", "age": 151}""", "age: Возраст не может быть больше 150")
        );
    }

    @Test
    void saveReturnsCreated() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(ALICE)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(URL + "/")))
                .andExpect(jsonPath("$.id").isNumber());

        People saved = repository.findByField(ALICE.username());
        assertNotNull(saved);
        assertEquals(ALICE.age(), saved.getAge());
    }

    @Test
    void saveReturnsConflictWhenUsernameExists() throws Exception {
        service.save(ALICE.username(), ALICE.age());

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(ALICE)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("people.already.exists"));

        assertEquals(1, repository.findAll().size());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void saveReturnsBadRequestWhenBodyInvalid(String name, String body, String expectedMessage) throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation.error"))
                .andExpect(jsonPath("$.message").value(expectedMessage));

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void saveReturnsBadRequestWhenJsonMalformed() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not a json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("request.malformed"));
    }

    @Test
    void saveReturnsBadRequestWhenAgeNotNumber() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "alice", "age": "abc"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("request.malformed"));
    }

    @Test
    void saveReturnsUnsupportedMediaType() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(json(ALICE)))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("media.type.not.supported"));
    }

    @Test
    void findByIdReturnsPeople() throws Exception {
        int id = service.save(ALICE.username(), ALICE.age());

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.username").value(ALICE.username()))
                .andExpect(jsonPath("$.age").value(ALICE.age()));
    }

    @Test
    void findByIdReturnsNotFound() throws Exception {
        mockMvc.perform(get(URL + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("people.not.found"))
                .andExpect(jsonPath("$.message").value("Запись People с id=999999 не найдена"));
    }

    @Test
    void findByIdReturnsBadRequestWhenIdNotNumber() throws Exception {
        mockMvc.perform(get(URL + "/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("request.invalid.parameter"));
    }

    @Test
    void findByUsernameReturnsPeople() throws Exception {
        int id = service.save(ALICE.username(), ALICE.age());

        mockMvc.perform(get(URL + "/by-username/{username}", ALICE.username()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.username").value(ALICE.username()));
    }

    @Test
    void findByUsernameReturnsNotFound() throws Exception {
        mockMvc.perform(get(URL + "/by-username/{username}", "nobody"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("people.not.found"));
    }

    @Test
    void findAllReturnsAllPeople() throws Exception {
        service.save(ALICE.username(), ALICE.age());
        service.save(BOB.username(), BOB.age());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].username").value(ALICE.username()))
                .andExpect(jsonPath("$[1].username").value(BOB.username()));
    }

    @Test
    void findAllReturnsEmptyList() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void updateReturnsNoContent() throws Exception {
        int id = service.save(ALICE.username(), ALICE.age());

        mockMvc.perform(put(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(BOB)))
                .andExpect(status().isNoContent());

        assertEquals(new People(id, BOB.username(), BOB.age()), repository.findById(id));
    }

    @Test
    void updateAllowsSameUsernameWithChangedAge() throws Exception {
        int id = service.save(ALICE.username(), ALICE.age());
        PeopleRequest older = new PeopleRequest(ALICE.username(), 31);

        mockMvc.perform(put(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(older)))
                .andExpect(status().isNoContent());

        assertEquals(31, repository.findById(id).getAge());
    }

    @Test
    void updateReturnsNotFound() throws Exception {
        mockMvc.perform(put(URL + "/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(ALICE)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("people.not.found"));
    }

    @Test
    void updateReturnsConflictWhenUsernameTaken() throws Exception {
        service.save(ALICE.username(), ALICE.age());
        int bobId = service.save(BOB.username(), BOB.age());

        mockMvc.perform(put(URL + "/{id}", bobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(ALICE)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("people.already.exists"));

        assertEquals(BOB.username(), repository.findById(bobId).getUsername());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void updateReturnsBadRequestWhenBodyInvalid(String name, String body, String expectedMessage) throws Exception {
        int id = service.save(ALICE.username(), ALICE.age());

        mockMvc.perform(put(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation.error"))
                .andExpect(jsonPath("$.message").value(expectedMessage));

        assertEquals(new People(id, ALICE.username(), ALICE.age()), repository.findById(id));
    }

    @Test
    void deleteByIdReturnsNoContent() throws Exception {
        int id = service.save(ALICE.username(), ALICE.age());

        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNoContent());

        assertNull(repository.findById(id));
    }

    @Test
    void deleteByIdReturnsNoContentWhenNotExisting() throws Exception {
        mockMvc.perform(delete(URL + "/{id}", 999999))
                .andExpect(status().isNoContent());
    }

    @Test
    void unknownUrlReturnsNotFound() throws Exception {
        mockMvc.perform(get("/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("resource.not.found"));
    }

    @Test
    void unsupportedMethodReturnsMethodNotAllowed() throws Exception {
        mockMvc.perform(patch(URL + "/{id}", 1))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("method.not.allowed"));
    }
}