# Tasks

## 1. Backend Ratings and API

- [x] 1.1 Add in-memory per-recipe/per-browser rating upserts and summary calculation in `RecipeService`; add service tests for zero ratings, average/count, replacement, and invalid values, and verify them with `mvn test`.
- [x] 1.2 Add personalized recipe response data and `PUT /api/recipes/{id}/ratings` using the `X-Rater-Id` header; add controller tests for successful submission, missing/invalid input, and unknown recipes, and verify them with `mvn test`.
- [x] 1.3 Document the rating endpoint, identity header, response summary fields, and restart behavior in the README API section; verify the endpoint and example match the implementation.

## 2. Frontend Rating Experience

- [x] 2.1 Generate and persist an anonymous browser key in local storage and send it as `X-Rater-Id` on recipe reads; verify the same key is reused after a page reload.
- [x] 2.2 Display average/count or an unrated state on recipe cards and details, and add an accessible 1–5 star control that submits with `X-Rater-Id` and shows/updates the browser's current rating; verify with `npm run build` and manual submit/edit checks.

## 3. Integration Verification

- [x] 3.1 Run the backend and frontend together and verify a rating submission and later edit update the displayed average/count in both browsing and detail views.