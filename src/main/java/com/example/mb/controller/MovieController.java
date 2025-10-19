package com.example.mb.controller;

import com.example.mb.dto.MovieDTO;
import com.example.mb.entity.Movie;
import com.example.mb.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @GetMapping
    public List<Movie> getAll() {
        return movieService.getAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Movie add(@RequestBody MovieDTO movieDTO) {
        return movieService.add(movieDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Movie update(@PathVariable Long id, @RequestBody MovieDTO movieDTO) {
        return movieService.update(id, movieDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        movieService.delete(id);
    }
}
