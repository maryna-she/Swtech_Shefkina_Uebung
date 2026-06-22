package org.swtech.swtech_shefkina_uebung.movie;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MovieControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getMoviesReturnsStoredMovies() throws Exception {
        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").value("Inception"));
    }

    @Test
    void postMovieStoresMovieWithGeneratedId() throws Exception {
        mockMvc.perform(post("/movies")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Dune"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.id").value(matchesPattern(
                        "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
                )))
                .andExpect(jsonPath("$.name").value("Dune"));
    }

    @Test
    void getMovieByIdReturnsStoredMovie() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/movies")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Arrival"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String id = com.jayway.jsonpath.JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/movies/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Arrival"));
    }

    @Test
    void getMovieByIdReturnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(get("/movies/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie with id 00000000-0000-0000-0000-000000000000 was not found"));
    }

    @Test
    void getMoviesByNameIgnoresCaseAndReturnsAllMatches() throws Exception {
        createMovie("Prey");
        createMovie("Prey");

        mockMvc.perform(get("/movies/name/pREy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").value("Prey"))
                .andExpect(jsonPath("$[1].id").exists())
                .andExpect(jsonPath("$[1].name").value("Prey"));
    }

    @Test
    void getMoviesByNameReturnsEmptyListForUnknownName() throws Exception {
        mockMvc.perform(get("/movies/name/UnknownMovie"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deleteMovieReturnsNoContentAndRemovesMovie() throws Exception {
        String id = createMovieAndReturnId("Blade");

        mockMvc.perform(delete("/movies/id/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/movies/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMovieReturnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(delete("/movies/id/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }

    private void createMovie(String name) throws Exception {
        createMovieAndReturnId(name);
    }

    private String createMovieAndReturnId(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/movies")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "%s"
                                }
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn();

        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }
}
