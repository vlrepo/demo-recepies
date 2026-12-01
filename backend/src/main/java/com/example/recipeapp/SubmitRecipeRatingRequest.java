package com.example.recipeapp;

import java.math.BigDecimal;

public record SubmitRecipeRatingRequest(BigDecimal rating) {
}