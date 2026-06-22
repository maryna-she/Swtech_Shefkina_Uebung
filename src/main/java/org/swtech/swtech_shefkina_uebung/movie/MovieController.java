package org.swtech.swtech_shefkina_uebung.movie;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MovieController {

    private final MovieStorage movieStorage;

    public MovieController(MovieStorage movieStorage) {
        this.movieStorage = movieStorage;
    }

    @GetMapping("/movies")
    public List<Movie> getMovies() {
        return movieStorage.findAll();
    }

    @GetMapping("/movies/{id}")
    public Movie getMovieById(@PathVariable UUID id) {
        return movieStorage.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    @GetMapping("/movies/name/{name}")
    public List<Movie> getMoviesByName(@PathVariable String name) {
        return movieStorage.findByName(name);
    }

    @DeleteMapping("/movies/id/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(@PathVariable UUID id) {
        if (!movieStorage.deleteById(id)) {
            throw new MovieNotFoundException(id);
        }
    }

    @PostMapping("/movies")
    @ResponseStatus(HttpStatus.CREATED)
    public Movie createMovie(@RequestBody CreateMovieRequest request) {
        return movieStorage.save(request);
    }
}
