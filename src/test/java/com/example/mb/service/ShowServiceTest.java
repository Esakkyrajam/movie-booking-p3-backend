package com.example.mb.service;

import com.example.mb.entity.Show;
import com.example.mb.entity.Theater;
import com.example.mb.exceptions.ResourceNotFoundException;
import com.example.mb.repository.ShowRepository;
import com.example.mb.repository.TheaterRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowServiceTest {

    @Mock
    private ShowRepository showRepository;

    @Mock
    private TheaterRepository theaterRepository;

    @InjectMocks
    private ShowService showService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateShow_success() {
        Theater theater = new Theater();
        theater.setId(1L);
        theater.setRows(3);
        theater.setCols(5);

        Show show = new Show();
        show.setTheater(theater);

        when(theaterRepository.findById(1L)).thenReturn(Optional.of(theater));
        when(showRepository.save(any(Show.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Show savedShow = showService.createShow(show);

        assertNotNull(savedShow);
        assertEquals(theater, savedShow.getTheater());

        // Verify availableSeats JSON string is generated properly with correct seats count
        String availableSeatsJson = savedShow.getAvailableSeats();
        assertNotNull(availableSeatsJson);

        try {
            ObjectMapper mapper = new ObjectMapper();
            List<String> seatsList = mapper.readValue(availableSeatsJson, List.class);

            // 3 rows x 5 columns = 15 seats expected
            assertEquals(15, seatsList.size());
            assertTrue(seatsList.contains("A1"));
            assertTrue(seatsList.contains("C5"));
        } catch (JsonProcessingException e) {
            fail("Failed to parse availableSeats JSON.");
        }

        verify(theaterRepository).findById(1L);
        verify(showRepository).save(any(Show.class));
    }

    @Test
    void testCreateShow_theaterNotFound_throwsException() {
        Show show = new Show();
        Theater theater = new Theater();
        theater.setId(999L);
        show.setTheater(theater);

        when(theaterRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            showService.createShow(show);
        });

        assertTrue(exception.getMessage().contains("Theater not found"));
        verify(theaterRepository).findById(999L);
        verify(showRepository, never()).save(any());
    }
}
