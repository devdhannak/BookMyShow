package com.bookmyshow.movieservice.repository;

import com.bookmyshow.movieservice.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShowRepository extends JpaRepository<Show,Long> {
    List<Show> findByMovieIdOrderByShowTime(Long movieId);

    /**
     * Apply the filter in the DB instead of loading everu show
     * @param city
     * @param genre
     * @return
     */
    @Query("""
        SELECT s FROM 
            Show s
            JOIN FETCH s.movie s
            JOIN FETCH s.theatre t
            WHERE(:city IS NULL OR LOWER(t.city) = LOWER(:city)) 
             AND (:genre IS NULL OR LOWER(m.genre) = LOWER(:genre))
            ORDER BY s.showTIme
    """)
    List<Show> searchShows(@Param("city") String city, @Param("genre") String genre);

}
