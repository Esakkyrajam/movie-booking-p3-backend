package com.example.mb.controller;

import com.example.mb.dto.MovieDTO;
import com.example.mb.entity.Movie;
import com.example.mb.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovieControllerTest {

    @Mock
    private MovieService movieService;

    @InjectMocks
    private MovieController movieController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAll_returnsMovies() {
        List<Movie> movies = Arrays.asList(new Movie(), new Movie());
        when(movieService.getAll()).thenReturn(movies);

        List<Movie> result = movieController.getAll();

        assertEquals(2, result.size());
        verify(movieService).getAll();
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdd_adminUser_success() {
        MovieDTO dto = new MovieDTO();
        Movie savedMovie = new Movie();
        when(movieService.add(dto)).thenReturn(savedMovie);

        Movie result = movieController.add(dto);

        assertEquals(savedMovie, result);
        verify(movieService).add(dto);
    }


    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testUpdate_adminUser_success() {
        Long id = 1L;
        MovieDTO dto = new MovieDTO();
        Movie updated = new Movie();
        when(movieService.update(id, dto)).thenReturn(updated);

        Movie result = movieController.update(id, dto);

        assertEquals(updated, result);
        verify(movieService).update(id, dto);
    }


    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDelete_adminUser_success() {
        Long id = 1L;
        doNothing().when(movieService).delete(id);

        movieController.delete(id);

        verify(movieService).delete(id);
    }



}
