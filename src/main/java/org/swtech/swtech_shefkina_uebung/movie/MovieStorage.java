package org.swtech.swtech_shefkina_uebung.movie;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MovieStorage {

    private final JdbcClient jdbcClient;

    public MovieStorage(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Movie> findAll() {
        return jdbcClient.sql("""
                        SELECT id, name
                        FROM movies
                        ORDER BY sequence_id
                        """)
                .query(Movie.class)
                .list();
    }

    public Movie save(CreateMovieRequest request) {
        Movie movie = new Movie(UUID.randomUUID(), request.name());
        save(movie);
        return movie;
    }

    public void save(Movie movie) {
        jdbcClient.sql("INSERT INTO movies (id, name) VALUES (:id, :name)")
                .param("id", movie.id())
                .param("name", movie.name())
                .update();
    }

    public Optional<Movie> findById(UUID id) {
        return jdbcClient.sql("SELECT id, name FROM movies WHERE id = :id")
                .param("id", id)
                .query(Movie.class)
                .optional();
    }

    public List<Movie> findByName(String name) {
        return jdbcClient.sql("""
                        SELECT id, name
                        FROM movies
                        WHERE LOWER(name) = LOWER(:name)
                        ORDER BY sequence_id
                        """)
                .param("name", name)
                .query(Movie.class)
                .list();
    }

    public boolean deleteById(UUID id) {
        return jdbcClient.sql("DELETE FROM movies WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }

    public long count() {
        return jdbcClient.sql("SELECT COUNT(*) FROM movies")
                .query(Long.class)
                .single();
    }
}
