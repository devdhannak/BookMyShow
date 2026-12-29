package com.bookmyshow.movieservice.service;

import com.bookmyshow.movieservice.dto.ShowResponse;
import com.bookmyshow.movieservice.entity.Movie;
import com.bookmyshow.movieservice.entity.Show;
import com.bookmyshow.movieservice.exception.ApiException;
import com.bookmyshow.movieservice.repository.MovieRepository;
import com.bookmyshow.movieservice.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;

    @Cacheable("movies")
    public List<Movie> getAllMovies(){
        return movieRepository.findAll();
    }

    public Movie getMovie(Long id){
        return movieRepository.findById(id)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Movie not found. "+id));
    }

    @Cacheable(value = "movieShows",key = "#movieId")
    public List<ShowResponse> getShowForMovie(Long movieId){
        return new ArrayList<>(showRepository.findByMovieIdOrderByShowTime(movieId))
                .stream()
                .map(this::mapToShowResponse)
                .toList();
    }

    public ShowResponse getShow(Long showId){
        return showRepository.findById(showId)
                .map(this::mapToShowResponse)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Show not found."+showId));
    }

    public List<ShowResponse> searchShows(String city, String genre){
        String normalizeCity = normalizeFilter(city);
        String normalizeGenre = normalizeFilter(genre);

        return showRepository.searchShows(normalizeCity,normalizeGenre)
                .stream()
                .map(this::mapToShowResponse).toList();
    }

    private String normalizeFilter(String value){
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ShowResponse mapToShowResponse(Show show){
        return ShowResponse.builder()
                .showId(show.getId())
                .movieId(show.getMovie().getId())
                .movieTitle(show.getMovie().getTitle())
                .movieGenre(show.getMovie().getGenre())
                .theatreName(show.getTheatre().getName())
                .city(show.getTheatre().getCity())
                .theatreName(show.getTheatre().getName())
                .theatreAddress(show.getTheatre().getAddress())
                .theatreLocality(show.getTheatre().getLocality())
                .showTime(show.getShowTime().toString())
                .price(show.getPrice())
                .build();
    }

}
