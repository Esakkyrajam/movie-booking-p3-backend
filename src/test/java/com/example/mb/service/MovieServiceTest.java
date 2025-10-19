package com.example.mb.service;

import com.example.mb.dto.MovieDTO;
import com.example.mb.entity.Movie;
import com.example.mb.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAll_returnsMovies() {
        List<Movie> movies = Arrays.asList(new Movie(), new Movie());
        when(movieRepository.findAll()).thenReturn(movies);

        List<Movie> result = movieService.getAll();
        assertEquals(2, result.size());
        verify(movieRepository).findAll();
    }

    @Test
    void testAdd_savesNewMovie() {
        MovieDTO dto = new MovieDTO();
        dto.setTitle("Test Title");
        dto.setGenre("Action");
        dto.setDuration("120");
        dto.setRating("5");
        dto.setPoster("poster.jpg");

        Movie savedMovie = new Movie();
        savedMovie.setTitle(dto.getTitle());
        savedMovie.setGenre(dto.getGenre());
        savedMovie.setDuration(dto.getDuration());
        savedMovie.setRating(dto.getRating());
        savedMovie.setPoster(dto.getPoster());

        when(movieRepository.save(any(Movie.class))).thenReturn(savedMovie);

        Movie result = movieService.add(dto);

        assertEquals(dto.getTitle(), result.getTitle());
        assertEquals(dto.getGenre(), result.getGenre());
        assertEquals(dto.getDuration(), result.getDuration());
        assertEquals(dto.getRating(), result.getRating());
        assertEquals(dto.getPoster(), result.getPoster());

        verify(movieRepository).save(any(Movie.class));
    }

    @Test
    void testUpdate_existingMovie_updatesAndSaves() {
        Long movieId = 1L;
        Movie existingMovie = new Movie();
        existingMovie.setTitle("Old Title");

        MovieDTO dto = new MovieDTO();
        dto.setTitle("New Title");
        dto.setGenre("Comedy");
        dto.setDuration("90");
        dto.setRating("37");
        dto.setPoster("newposter.png");

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(existingMovie));
        when(movieRepository.save(existingMovie)).thenReturn(existingMovie);

        Movie result = movieService.update(movieId, dto);

        assertEquals(dto.getTitle(), result.getTitle());
        assertEquals(dto.getGenre(), result.getGenre());
        assertEquals(dto.getDuration(), result.getDuration());
        assertEquals(dto.getRating(), result.getRating());
        assertEquals(dto.getPoster(), result.getPoster());

        verify(movieRepository).findById(movieId);
        verify(movieRepository).save(existingMovie);
    }

    @Test
    void testUpdate_movieNotFound_throwsException() {
        Long movieId = 1L;
        MovieDTO dto = new MovieDTO();
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            movieService.update(movieId, dto);
        });

        assertTrue(exception.getMessage().contains("Movie not found"));
        verify(movieRepository).findById(movieId);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testDelete_callsRepositoryDelete() {
        Long movieId = 1L;
        doNothing().when(movieRepository).deleteById(movieId);

        movieService.delete(movieId);

        verify(movieRepository).deleteById(movieId);
    }
}
