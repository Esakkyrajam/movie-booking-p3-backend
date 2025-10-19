package com.example.mb.service;

import com.example.mb.dto.TheaterDTO;
import com.example.mb.entity.Theater;
import com.example.mb.repository.TheaterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TheaterServiceTest {

    @Mock
    private TheaterRepository theaterRepository;

    @InjectMocks
    private TheaterService theaterService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAll_returnsAllTheaters() {
        List<Theater> theaters = Arrays.asList(new Theater(), new Theater());
        when(theaterRepository.findAll()).thenReturn(theaters);

        List<Theater> result = theaterService.getAll();

        assertEquals(2, result.size());
        verify(theaterRepository).findAll();
    }

    @Test
    void testAdd_savesNewTheater() {
        TheaterDTO dto = new TheaterDTO();
        dto.setName("Grand Cinema");
        dto.setLocation("Downtown");
        dto.setRows(5);
        dto.setCols(10);

        Theater saved = new Theater();
        saved.setName(dto.getName());
        saved.setLocation(dto.getLocation());
        saved.setRows(dto.getRows());
        saved.setCols(dto.getCols());

        when(theaterRepository.save(any(Theater.class))).thenReturn(saved);

        Theater result = theaterService.add(dto);

        assertEquals(dto.getName(), result.getName());
        assertEquals(dto.getLocation(), result.getLocation());
        assertEquals(dto.getRows(), result.getRows());
        assertEquals(dto.getCols(), result.getCols());

        verify(theaterRepository).save(any(Theater.class));
    }

    @Test
    void testUpdate_existingTheater_updatesAndSaves() {
        Long id = 1L;
        Theater existing = new Theater();
        existing.setName("Old Name");

        TheaterDTO dto = new TheaterDTO();
        dto.setName("New Name");
        dto.setLocation("Uptown");
        dto.setRows(6);
        dto.setCols(12);

        when(theaterRepository.findById(id)).thenReturn(Optional.of(existing));
        when(theaterRepository.save(existing)).thenReturn(existing);

        Theater result = theaterService.update(id, dto);

        assertEquals(dto.getName(), result.getName());
        assertEquals(dto.getLocation(), result.getLocation());
        assertEquals(dto.getRows(), result.getRows());
        assertEquals(dto.getCols(), result.getCols());

        verify(theaterRepository).findById(id);
        verify(theaterRepository).save(existing);
    }

    @Test
    void testUpdate_theaterNotFound_throwsException() {
        Long id = 999L;
        TheaterDTO dto = new TheaterDTO();

        when(theaterRepository.findById(id)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            theaterService.update(id, dto);
        });

        assertTrue(ex.getMessage().contains("Theater not found"));
        verify(theaterRepository).findById(id);
        verify(theaterRepository, never()).save(any());
    }

    @Test
    void testDelete_callsRepositoryDeleteById() {
        Long id = 1L;

        doNothing().when(theaterRepository).deleteById(id);

        theaterService.delete(id);

        verify(theaterRepository).deleteById(id);
    }
}
