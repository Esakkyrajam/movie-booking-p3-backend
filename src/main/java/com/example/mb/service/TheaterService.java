package com.example.mb.service;

import com.example.mb.dto.TheaterDTO;
import com.example.mb.entity.Theater;
import com.example.mb.repository.TheaterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheaterService {

    @Autowired
    private TheaterRepository theaterRepository;

    public List<Theater> getAll() {
        return theaterRepository.findAll();
    }

    public Theater add(TheaterDTO dto) {
        Theater theater = new Theater();
        theater.setName(dto.getName());
        theater.setLocation(dto.getLocation());
        theater.setRows(dto.getRows());
        theater.setCols(dto.getCols());
        return theaterRepository.save(theater);
    }

    public Theater update(Long id, TheaterDTO dto) {
        Theater existing = theaterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Theater not found"));
        existing.setName(dto.getName());
        existing.setLocation(dto.getLocation());
        existing.setRows(dto.getRows());
        existing.setCols(dto.getCols());
        return theaterRepository.save(existing);
    }

    public void delete(Long id) {
        theaterRepository.deleteById(id);
    }
}
