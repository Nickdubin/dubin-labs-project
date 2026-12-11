package com.dubin.labs.controller;

import com.dubin.labs.exception.PeopleNotFoundException;
import com.dubin.labs.service.PeopleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PeopleController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PeopleService service;

    @Test
    void findByIdReturnsInternalServerErrorOnUnexpectedException() throws Exception {
        when(service.findById(anyInt())).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/people/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("internal.server.error"))
                .andExpect(jsonPath("$.message").value("Внутренняя ошибка сервера"));

        verify(service).findById(1);
    }

    @Test
    void findByIdReturnsNotFoundOnBaseException() throws Exception {
        when(service.findById(anyInt()))
                .thenThrow(new PeopleNotFoundException("Запись People с id=1 не найдена"));

        mockMvc.perform(get("/people/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("people.not.found"))
                .andExpect(jsonPath("$.message").value("Запись People с id=1 не найдена"));

        verify(service).findById(1);
    }
}