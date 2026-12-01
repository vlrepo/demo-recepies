# Spec Delta

## Purpose

This capability lets visitors share a simple opinion of a recipe and compare recipes using community ratings, without requiring accounts or written reviews.

## ADDED Requirements

### Requirement: Visitors can submit and change a recipe rating
The system SHALL accept an integer rating from 1 through 5 for a recipe and SHALL allow the same anonymous browser identity to replace its existing rating for that recipe.

#### Scenario: Visitor rates a recipe
- **WHEN** a browser submits a rating from 1 through 5 for an existing recipe
- **THEN** the system records that rating for the browser and recipe

#### Scenario: Visitor changes a rating
- **WHEN** a browser submits a different valid rating for a recipe it has already rated
- **THEN** the system replaces that browser's previous rating instead of counting a second rating

#### Scenario: Rating is outside the allowed range
- **WHEN** a browser submits a non-integer rating or a rating below 1 or above 5
- **THEN** the system rejects the submission as invalid

#### Scenario: Recipe does not exist
- **WHEN** a browser submits a rating for a recipe that does not exist
- **THEN** the system reports that the recipe was not found

### Requirement: Recipe rating summaries reflect submitted ratings
The system SHALL provide each recipe's average rating and rating count based on its current ratings, and SHALL represent recipes with no ratings as having a count of zero and no average.

#### Scenario: Recipe has no ratings
- **WHEN** a recipe has no submitted ratings
- **THEN** its summary reports zero ratings and no average value

#### Scenario: Recipe has multiple ratings
- **WHEN** a recipe has one or more current ratings
- **THEN** its summary reports the arithmetic mean and count of those ratings

### Requirement: Visitors can view and identify their rating
The system SHALL display a recipe's rating summary in recipe browsing and detail views, and SHALL show the current browser's rating when that browser has rated the recipe.

#### Scenario: Visitor views an unrated recipe
- **WHEN** a visitor views a recipe with no ratings
- **THEN** the interface indicates that the recipe has not yet been rated

#### Scenario: Visitor returns to a recipe they rated
- **WHEN** a browser with a previously submitted rating views that recipe again
- **THEN** the interface shows the browser's current rating and allows it to be changed