package com.example.recipeapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class RecipeControllerRatingTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new RecipeController(new RecipeService())).build();
    }

    @Test
    void submitsRatingAndReturnsPersonalizedSummary() throws Exception {
        mockMvc.perform(put("/api/recipes/1/ratings")
                        .header("X-Rater-Id", "browser-a")
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageRating").value(4.0))
                .andExpect(jsonPath("$.ratingCount").value(1))
                .andExpect(jsonPath("$.userRating").value(4));
    }

    @Test
    void rejectsMissingIdentityAndInvalidRating() throws Exception {
        mockMvc.perform(put("/api/recipes/1/ratings")
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Rater ID is required"));

        mockMvc.perform(put("/api/recipes/1/ratings")
                        .header("X-Rater-Id", "browser-a")
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Rating must be an integer from 1 to 5"));

        mockMvc.perform(put("/api/recipes/1/ratings")
                .header("X-Rater-Id", "browser-a")
                .contentType(APPLICATION_JSON)
                .content("{\"rating\":4.5}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void reportsUnknownRecipe() throws Exception {
        mockMvc.perform(put("/api/recipes/999/ratings")
                        .header("X-Rater-Id", "browser-a")
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":4}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Recipe with id 999 was not found"));
    }
}