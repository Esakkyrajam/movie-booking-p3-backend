package com.example.mb.repository;

import com.example.mb.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {
    // Custom query to find shows by movie ID, used by the ShowList component
    List<Show> findByMovieId(Long movieId);
}