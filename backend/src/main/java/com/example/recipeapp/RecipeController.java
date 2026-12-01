package com.example.recipeapp;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://localhost:5173")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public List<RecipeResponse> findAll(
            @RequestParam(required = false) String search,
            @RequestHeader(value = "X-Rater-Id", required = false) String raterId) {
        return recipeService.findAll(search).stream()
                .map(recipe -> toResponse(recipe, raterId))
                .toList();
    }

    @GetMapping("/{id}")
    public RecipeResponse findById(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rater-Id", required = false) String raterId) {
        return toResponse(recipeService.findById(id), raterId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeResponse create(
            @RequestBody CreateRecipeRequest request,
            @RequestHeader(value = "X-Rater-Id", required = false) String raterId) {
        return toResponse(recipeService.create(request), raterId);
    }

    @PutMapping("/{id}/ratings")
    public RecipeResponse submitRating(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rater-Id", required = false) String raterId,
            @RequestBody SubmitRecipeRatingRequest request) {
        recipeService.submitRating(id, raterId, toIntegerRating(request));
        return toResponse(recipeService.findById(id), raterId);
    }

    private Integer toIntegerRating(SubmitRecipeRatingRequest request) {
        if (request.rating() == null) {
            return null;
        }
        try {
            return request.rating().intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Rating must be an integer from 1 to 5");
        }
    }

    private RecipeResponse toResponse(Recipe recipe, String raterId) {
        RecipeRatingSummary ratingSummary = recipeService.getRatingSummary(recipe.id(), raterId);
        return new RecipeResponse(
                recipe.id(),
                recipe.title(),
                recipe.description(),
                recipe.ingredients(),
                recipe.instructions(),
                recipe.category(),
                recipe.emoji(),
                ratingSummary.averageRating(),
                ratingSummary.ratingCount(),
                ratingSummary.userRating()
        );
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(RecipeNotFoundException.class)
    public ErrorResponse handleNotFound(RecipeNotFoundException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ErrorResponse handleBadRequest(IllegalArgumentException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    public record ErrorResponse(String message) {
    }
}
