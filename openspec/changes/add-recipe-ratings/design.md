# Design

## Context

`RecipeService` owns an in-memory recipe list and returns immutable `Recipe` records through list and detail endpoints. The frontend fetches that data for recipe cards and a detail modal. There is no authentication, database, or frontend test runner; see proposal.md for the change motivation and the recipe-ratings spec for required behavior.

## Goals / Non-Goals

**Goals:**
- Keep rating behavior within the existing Spring service and React app.
- Let the same browser identity view and replace its rating after reload.
- Make rating summaries available wherever recipe summaries are displayed.

**Non-Goals:**
- Establish a verified person identity or prevent deliberate rating manipulation.
- Persist ratings across backend restarts, add accounts, or add written reviews.

## Decisions

- **Use a stable anonymous browser key.** Generate a random identifier in the frontend and retain it in local storage. Send it in an `X-Rater-Id` header for recipe reads and rating writes. This supports repeat edits without accounts; a cleared or forged identifier is treated as a different browser and is not an abuse-prevention boundary.
- **Upsert ratings in the existing service.** Store integer ratings in memory, keyed by recipe ID and browser key, and synchronize rating mutations and summary reads consistently with the existing service. A repeat submission replaces the prior value. Persistent storage was not selected because recipe data itself is process-local.
- **Return personalized recipe summaries.** Project recipe data into a response that includes average, count, and the requesting browser's rating. Existing recipe fields remain present. When no ratings exist, return a zero count and no average or caller rating. This lets cards and the detail modal display aggregate and personal state without a separate request per recipe.
- **Use a rating upsert endpoint and existing error conventions.** Add a `PUT /api/recipes/{id}/ratings` endpoint accepting an integer rating. Reject missing identity or values outside 1–5 with the existing bad-request response; return not found for an unknown recipe. Recipe list/detail reads accept the same optional identity header so callers without one can still read aggregate data.
- **Keep display formatting in the UI.** Return the arithmetic mean as a number and format it to one decimal place in the frontend; use an explicit unrated state instead of displaying a numeric average when the count is zero.

## Risks / Trade-offs

- [A visitor can clear or change local storage to submit another rating] -> Treat ratings as lightweight community feedback, not verified or fraud-resistant votes; account-based voting is out of scope.
- [Ratings disappear when the backend restarts] -> Match the current recipe storage lifecycle and state this limitation in the UI/API documentation.
- [In-memory aggregation can race with concurrent submissions] -> Synchronize service mutations and summary reads, matching the existing service's synchronization approach.
- [No frontend test runner is configured] -> Verify the frontend build and exercise rating display, initial submission, and edit behavior manually; add focused backend service/controller tests using the existing Spring test dependency.

## Migration Plan

No data migration is needed. Deploy the backend and frontend together so the UI sends the anonymous identity and can render rating fields. Roll back by reverting the rating endpoint, response fields, and UI; all rating data is ephemeral.