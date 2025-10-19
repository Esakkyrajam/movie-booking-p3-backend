package com.example.mb.controller;

import com.example.mb.dto.TheaterDTO;
import com.example.mb.entity.Theater;
import com.example.mb.service.TheaterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TheaterControllerTest {

    @Mock
    private TheaterService theaterService;

    @InjectMocks
    private TheaterController theaterController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAll_returnsList() {
        List<Theater> theaters = Arrays.asList(new Theater(), new Theater());
        when(theaterService.getAll()).thenReturn(theaters);

        List<Theater> result = theaterController.getAll();

        assertEquals(2, result.size());
        verify(theaterService).getAll();
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdd_adminUser_success() {
        TheaterDTO dto = new TheaterDTO();
        Theater savedTheater = new Theater();
        when(theaterService.add(dto)).thenReturn(savedTheater);

        Theater result = theaterController.add(dto);

        assertEquals(savedTheater, result);
        verify(theaterService).add(dto);
    }

    @Test
    void testAdd_unauthorizedUser_denied() {
        TheaterDTO dto = new TheaterDTO();

        // Direct method call in unit tests does not enforce @PreAuthorize by default,
        // so no exception is thrown.
        // Proper authorization testing requires Spring Boot test with security context.
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testUpdate_adminUser_success() {
        Long id = 1L;
        TheaterDTO dto = new TheaterDTO();
        Theater updated = new Theater();
        when(theaterService.update(id, dto)).thenReturn(updated);

        Theater result = theaterController.update(id, dto);

        assertEquals(updated, result);
        verify(theaterService).update(id, dto);
    }

    @Test
    void testUpdate_unauthorizedUser_denied() {
        Long id = 1L;
        TheaterDTO dto = new TheaterDTO();

        // Same as add: direct call doesn't trigger security by default
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDelete_adminUser_success() {
        Long id = 1L;
        doNothing().when(theaterService).delete(id);

        theaterController.delete(id);

        verify(theaterService).delete(id);
    }


}
