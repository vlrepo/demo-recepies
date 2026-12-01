# Proposal

## Why

The recipe app currently offers no way for cooks to share feedback or compare recipes by community reception. Adding simple ratings gives visitors a lightweight way to express a preference and helps other visitors discover well-liked recipes.

## What Changes

- Add anonymous 1–5 star ratings for recipes, with one editable rating per browser for each recipe.
- Display each recipe's average rating and number of ratings in the recipe browsing experience.
- Validate rating submissions and aggregate ratings through the recipe API.
- Keep ratings in memory, consistent with current recipe storage; ratings reset when the backend restarts.
- Do not add user accounts, written reviews, or persistent storage.

## Capabilities

### New Capabilities
- `recipe-ratings`: Anonymous per-browser recipe ratings, aggregate summaries, and rating display.

### Modified Capabilities

## Impact

- Backend: recipe rating request/summary data, rating validation and aggregation in `RecipeService`, and rating API routes in `RecipeController`.
- Frontend: recipe cards and recipe details display average/count and allow a visitor to submit or change their rating.
- API: add rating submission and retrieval/summary behavior for recipes.
- Storage: ratings are process-local and are lost on backend restart; no external dependencies are required.