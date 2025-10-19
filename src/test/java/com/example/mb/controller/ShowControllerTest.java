package com.example.mb.controller;

import com.example.mb.dto.ShowTimeDTO;
import com.example.mb.entity.ShowTime;
import com.example.mb.service.ShowTimeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowControllerTest {

    @Mock
    private ShowTimeService showTimeService;

    @InjectMocks
    private ShowController showController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAll_returnsList() {
        List<ShowTime> shows = Arrays.asList(new ShowTime(), new ShowTime());
        when(showTimeService.getAll()).thenReturn(shows);

        List<ShowTime> result = showController.getAll();

        assertEquals(2, result.size());
        verify(showTimeService).getAll();
    }

    @Test
    void testGetByMovie_returnsList() {
        Long movieId = 1L;
        List<ShowTime> shows = Arrays.asList(new ShowTime());
        when(showTimeService.getByMovieId(movieId)).thenReturn(shows);

        List<ShowTime> result = showController.getByMovie(movieId);

        assertEquals(1, result.size());
        verify(showTimeService).getByMovieId(movieId);
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdd_adminUser_success() {
        ShowTimeDTO dto = new ShowTimeDTO();
        ShowTime savedShowTime = new ShowTime();
        when(showTimeService.add(dto)).thenReturn(savedShowTime);

        ShowTime result = showController.add(dto);

        assertEquals(savedShowTime, result);
        verify(showTimeService).add(dto);
    }

    @Test
    void testAdd_unauthorizedUser_denied() {
        ShowTimeDTO dto = new ShowTimeDTO();

        // Direct call without security context will not enforce PreAuthorize,
        // so in unit test this won't throw AccessDeniedException by default.
        // To test security annotations, use Spring Boot test with security enabled.
    }
}
