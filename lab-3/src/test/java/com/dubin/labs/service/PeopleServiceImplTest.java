package com.dubin.labs.service;

import com.dubin.labs.exception.PeopleAlreadyExistsException;
import com.dubin.labs.exception.PeopleNotFoundException;
import com.dubin.labs.exception.RepositoryException;
import com.dubin.labs.model.People;
import com.dubin.labs.repository.PeopleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PeopleServiceImplTest {

    private static final int ID = 1;
    private static final int OTHER_ID = 2;
    private static final String USERNAME = "Олег";
    private static final int AGE = 30;

    private static final People NEW_PEOPLE = new People(USERNAME, AGE);
    private static final People PEOPLE = new People(ID, USERNAME, AGE);
    private static final People OTHER_PEOPLE = new People(OTHER_ID, "Маша", 25);

    @Mock
    private PeopleRepository repository;

    @InjectMocks
    private PeopleServiceImpl service;

    @Test
    void saveReturnsGeneratedId() {
        when(repository.save(NEW_PEOPLE)).thenReturn(ID);

        int result = service.save(USERNAME, AGE);

        assertEquals(ID, result);
        verify(repository).findByField(USERNAME);
        verify(repository).save(NEW_PEOPLE);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void saveThrowsWhenUsernameAlreadyExists() {
        when(repository.findByField(USERNAME)).thenReturn(PEOPLE);

        PeopleAlreadyExistsException exception =
                assertThrows(PeopleAlreadyExistsException.class, () -> service.save(USERNAME, AGE));

        assertEquals(409, exception.getHttpCode());
        assertEquals("people.already.exists", exception.getCode());
        verify(repository).findByField(USERNAME);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void saveThrowsWhenRepositoryFails() {
        RepositoryException failure = new RepositoryException("Failed to save People", new RuntimeException("db"));
        when(repository.save(NEW_PEOPLE)).thenThrow(failure);

        RepositoryException exception =
                assertThrows(RepositoryException.class, () -> service.save(USERNAME, AGE));

        assertSame(failure, exception);
    }

    @Test
    void findByIdReturnsPeople() {
        when(repository.findById(ID)).thenReturn(PEOPLE);

        People result = service.findById(ID);

        assertSame(PEOPLE, result);
        verify(repository).findById(ID);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(repository.findById(ID)).thenReturn(null);

        PeopleNotFoundException exception =
                assertThrows(PeopleNotFoundException.class, () -> service.findById(ID));

        assertEquals(404, exception.getHttpCode());
        assertEquals("people.not.found", exception.getCode());
        assertTrue(exception.getMessage().contains("id=" + ID));
        verify(repository).findById(ID);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findByIdThrowsWhenRepositoryFails() {
        when(repository.findById(ID)).thenThrow(new RepositoryException("Failed to find People", new RuntimeException()));

        assertThrows(RepositoryException.class, () -> service.findById(ID));
    }

    @Test
    void findByFieldReturnsPeople() {
        when(repository.findByField(USERNAME)).thenReturn(PEOPLE);

        People result = service.findByField(USERNAME);

        assertSame(PEOPLE, result);
        verify(repository).findByField(USERNAME);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findByFieldThrowsWhenNotFound() {
        when(repository.findByField(USERNAME)).thenReturn(null);

        PeopleNotFoundException exception =
                assertThrows(PeopleNotFoundException.class, () -> service.findByField(USERNAME));

        assertEquals(404, exception.getHttpCode());
        assertEquals("people.not.found", exception.getCode());
        assertTrue(exception.getMessage().contains(USERNAME));
        verify(repository).findByField(USERNAME);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findAllReturnsAllPeople() {
        List<People> all = List.of(PEOPLE, OTHER_PEOPLE);
        when(repository.findAll()).thenReturn(all);

        List<People> result = service.findAll();

        assertEquals(all, result);
        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findAllReturnsEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        List<People> result = service.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void updateDelegatesToRepository() {
        when(repository.findById(ID)).thenReturn(PEOPLE);
        when(repository.findByField(OTHER_PEOPLE.getUsername())).thenReturn(null);
        People changed = new People(ID, OTHER_PEOPLE.getUsername(), 31);
        when(repository.update(changed)).thenReturn(true);

        service.update(changed);

        verify(repository).findById(ID);
        verify(repository).findByField(OTHER_PEOPLE.getUsername());
        verify(repository).update(changed);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void updateAllowsSameUsernameForSameId() {
        People changed = new People(ID, USERNAME, 31);
        when(repository.findById(ID)).thenReturn(PEOPLE);
        when(repository.findByField(USERNAME)).thenReturn(PEOPLE);
        when(repository.update(changed)).thenReturn(true);

        assertDoesNotThrow(() -> service.update(changed));
        verify(repository).update(changed);
    }

    @Test
    void updateThrowsWhenNotFound() {
        when(repository.findById(ID)).thenReturn(null);

        PeopleNotFoundException exception =
                assertThrows(PeopleNotFoundException.class, () -> service.update(PEOPLE));

        assertEquals(404, exception.getHttpCode());
        assertEquals("people.not.found", exception.getCode());
        verify(repository).findById(ID);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void updateThrowsWhenUsernameTakenByAnother() {
        People changed = new People(ID, OTHER_PEOPLE.getUsername(), AGE);
        when(repository.findById(ID)).thenReturn(PEOPLE);
        when(repository.findByField(OTHER_PEOPLE.getUsername())).thenReturn(OTHER_PEOPLE);

        PeopleAlreadyExistsException exception =
                assertThrows(PeopleAlreadyExistsException.class, () -> service.update(changed));

        assertEquals(409, exception.getHttpCode());
        assertEquals("people.already.exists", exception.getCode());
        verify(repository, never()).update(any(People.class));
    }

    @Test
    void updateThrowsWhenDeletedConcurrently() {
        when(repository.findById(ID)).thenReturn(PEOPLE);
        when(repository.findByField(USERNAME)).thenReturn(PEOPLE);
        when(repository.update(PEOPLE)).thenReturn(false);

        assertThrows(PeopleNotFoundException.class, () -> service.update(PEOPLE));
    }

    @Test
    void deleteByIdDelegatesToRepository() {
        service.deleteById(ID);

        verify(repository).deleteById(ID);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void deleteByIdThrowsWhenRepositoryFails() {
        doThrow(new RepositoryException("Failed to delete People", new RuntimeException()))
                .when(repository).deleteById(ID);

        assertThrows(RepositoryException.class, () -> service.deleteById(ID));
    }
}