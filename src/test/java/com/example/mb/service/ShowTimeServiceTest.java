package com.example.mb.service;

import com.example.mb.dto.ShowTimeDTO;
import com.example.mb.entity.Movie;
import com.example.mb.entity.ShowTime;
import com.example.mb.entity.Theater;
import com.example.mb.repository.MovieRepository;
import com.example.mb.repository.ShowTimeRepository;
import com.example.mb.repository.TheaterRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowTimeServiceTest {

    @Mock
    private ShowTimeRepository showTimeRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private TheaterRepository theaterRepository;

    @InjectMocks
    private ShowTimeService showTimeService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAll() {
        List<ShowTime> showTimes = new ArrayList<>();
        showTimes.add(new ShowTime());
        showTimes.add(new ShowTime());

        when(showTimeRepository.findAll()).thenReturn(showTimes);

        List<ShowTime> result = showTimeService.getAll();

        assertEquals(2, result.size());
        verify(showTimeRepository, times(1)).findAll();
    }

    @Test
    void testGetByMovieId() {
        long movieId = 1L;
        List<ShowTime> showTimes = new ArrayList<>();
        showTimes.add(new ShowTime());

        when(showTimeRepository.findByMovieId(movieId)).thenReturn(showTimes);

        List<ShowTime> result = showTimeService.getByMovieId(movieId);

        assertEquals(1, result.size());
        verify(showTimeRepository).findByMovieId(movieId);
    }

    @Test
    void testAdd_success() throws Exception {
        Movie movie = new Movie();
        movie.setId(1L);

        Theater theater = new Theater();
        theater.setId(2L);
        theater.setRows(2);
        theater.setCols(3);

        ShowTimeDTO dto = new ShowTimeDTO();
        dto.setMovieId(1L);
        dto.setTheaterId(2L);
        dto.setDate(LocalDate.now());
        dto.setTime(LocalTime.now());
        dto.setPrice(150.0);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(theaterRepository.findById(2L)).thenReturn(Optional.of(theater));
        when(showTimeRepository.save(any(ShowTime.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ShowTime savedShowTime = showTimeService.add(dto);

        assertNotNull(savedShowTime);
        assertEquals(movie, savedShowTime.getMovie());
        assertEquals(theater, savedShowTime.getTheater());
        assertEquals(dto.getDate(), savedShowTime.getDate());
        assertEquals(dto.getTime(), savedShowTime.getTime());
        assertEquals(dto.getPrice(), savedShowTime.getPrice());

        // Validate availableSeats JSON content
        String seatsJson = savedShowTime.getAvailableSeats();
        assertNotNull(seatsJson);

        List<String> seatList = objectMapper.readValue(seatsJson, new TypeReference<List<String>>() {});

        // Check rows x cols = 6 seats expected (2 rows * 3 cols)
        assertEquals(6, seatList.size());
        assertTrue(seatList.contains("A1"));
        assertTrue(seatList.contains("B3"));

        verify(movieRepository).findById(1L);
        verify(theaterRepository).findById(2L);
        verify(showTimeRepository).save(any(ShowTime.class));
    }

    @Test
    void testAdd_movieNotFound_throwsException() {
        ShowTimeDTO dto = new ShowTimeDTO();
        dto.setMovieId(999L);

        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            showTimeService.add(dto);
        });

        assertTrue(exception.getMessage().contains("Movie not found"));
        verify(movieRepository).findById(999L);
        verify(theaterRepository, never()).findById(anyLong());
        verify(showTimeRepository, never()).save(any());
    }

    @Test
    void testAdd_theaterNotFound_throwsException() {
        Movie movie = new Movie();
        movie.setId(1L);

        ShowTimeDTO dto = new ShowTimeDTO();
        dto.setMovieId(1L);
        dto.setTheaterId(999L);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(theaterRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            showTimeService.add(dto);
        });

        assertTrue(exception.getMessage().contains("Theater not found"));
        verify(movieRepository).findById(1L);
        verify(theaterRepository).findById(999L);
        verify(showTimeRepository, never()).save(any());
    }
}
