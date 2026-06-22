package org.swtech.swtech_shefkina_uebung.movie;

import java.util.UUID;

public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException(UUID id) {
        super("Movie with id " + id + " was not found");
    }
}
