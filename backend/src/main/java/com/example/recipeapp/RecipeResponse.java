package com.example.recipeapp;

import java.util.List;

public record RecipeResponse(
        Long id,
        String title,
        String description,
        List<String> ingredients,
        String instructions,
        String category,
        String emoji,
        Double averageRating,
        int ratingCount,
        Integer userRating
) {
}