package com.example.mb.controller;

import com.example.mb.dto.TheaterDTO;
import com.example.mb.entity.Theater;
import com.example.mb.service.TheaterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/theaters")
@CrossOrigin(origins = "https://moviebookingp3.netlify.app")
public class TheaterController {

    @Autowired
    private TheaterService theaterService;

    @GetMapping
    public List<Theater> getAll() {
        return theaterService.getAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Theater add(@RequestBody TheaterDTO theaterDTO) {
        return theaterService.add(theaterDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Theater update(@PathVariable Long id, @RequestBody TheaterDTO theaterDTO) {
        return theaterService.update(id, theaterDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        theaterService.delete(id);
    }
}
