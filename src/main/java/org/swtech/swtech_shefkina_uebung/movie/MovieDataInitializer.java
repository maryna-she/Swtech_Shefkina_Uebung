package org.swtech.swtech_shefkina_uebung.movie;

import java.util.UUID;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MovieDataInitializer implements CommandLineRunner {

    private final MovieStorage movieStorage;

    public MovieDataInitializer(MovieStorage movieStorage) {
        this.movieStorage = movieStorage;
    }

    @Override
    public void run(String... args) {
        if (movieStorage.count() > 0) {
            return;
        }

        movieStorage.save(new Movie(UUID.randomUUID(), "Inception"));
        movieStorage.save(new Movie(UUID.randomUUID(), "The Matrix"));
        movieStorage.save(new Movie(UUID.randomUUID(), "Interstellar"));
    }
}
