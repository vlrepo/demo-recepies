package com.example.recipeapp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RecipeServiceRatingTest {

    @Test
    void reportsEmptyRatingSummary() {
        RecipeRatingSummary summary = new RecipeService().getRatingSummary(1L, "browser-a");

        assertNull(summary.averageRating());
        assertEquals(0, summary.ratingCount());
        assertNull(summary.userRating());
    }

    @Test
    void calculatesAverageAndCountAcrossBrowsers() {
        RecipeService service = new RecipeService();
        service.submitRating(1L, "browser-a", 2);
        service.submitRating(1L, "browser-b", 5);

        RecipeRatingSummary summary = service.getRatingSummary(1L, "browser-a");

        assertEquals(3.5, summary.averageRating());
        assertEquals(2, summary.ratingCount());
        assertEquals(2, summary.userRating());
    }

    @Test
    void replacesExistingRatingFromSameBrowser() {
        RecipeService service = new RecipeService();
        service.submitRating(1L, "browser-a", 2);
        service.submitRating(1L, "browser-a", 4);

        RecipeRatingSummary summary = service.getRatingSummary(1L, "browser-a");

        assertEquals(4.0, summary.averageRating());
        assertEquals(1, summary.ratingCount());
        assertEquals(4, summary.userRating());
    }

    @Test
    void rejectsMissingOrOutOfRangeRatings() {
        RecipeService service = new RecipeService();

        assertThrows(IllegalArgumentException.class, () -> service.submitRating(1L, "browser-a", null));
        assertThrows(IllegalArgumentException.class, () -> service.submitRating(1L, "browser-a", 0));
        assertThrows(IllegalArgumentException.class, () -> service.submitRating(1L, "browser-a", 6));
    }
}