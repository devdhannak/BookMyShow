package com.bookmyshow.movieservice.controller;

import com.bookmyshow.movieservice.dto.ShowResponse;
import com.bookmyshow.movieservice.entity.Movie;
import com.bookmyshow.movieservice.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public List<Movie> getMovies(){
        return movieService.getAllMovies();
    }

    @GetMapping("/{movieId}")
    public Movie getMovie(@PathVariable Long movieId){
        return movieService.getMovie(movieId);
    }

    @GetMapping("/{id}/shows")
    public List<ShowResponse> getShows(@PathVariable Long id){
        return movieService.getShowForMovie(id);
    }

    @GetMapping("/show/{showId}")
    public ShowResponse getShow(@PathVariable Long showId){
        return movieService.getShow(showId);
    }

    @GetMapping("/search/shows")
    public List<ShowResponse> searchShows(@RequestParam(required = false) String city,
                                          @RequestParam(required = false) String genre){
        return movieService.searchShows(city,genre);
    }


}
