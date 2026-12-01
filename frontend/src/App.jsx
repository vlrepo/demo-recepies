import { useEffect, useState } from "react";

const API_URL = "/api/recipes";

function getRaterHeaders(headers = {}) {
  const storageKey = "recipe-app-rater-id";
  let raterId = window.localStorage.getItem(storageKey);

  if (!raterId) {
    raterId = window.crypto.randomUUID();
    window.localStorage.setItem(storageKey, raterId);
  }

  return { ...headers, "X-Rater-Id": raterId };
}

function App() {
  const [recipes, setRecipes] = useState([]);
  const [selectedRecipe, setSelectedRecipe] = useState(null);
  const [search, setSearch] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({
    title: "",
    description: "",
    ingredients: "",
    instructions: "",
    category: "Dinner",
    emoji: "🍽️",
  });
  const [error, setError] = useState("");
  const [ratingError, setRatingError] = useState("");
  const [isSubmittingRating, setIsSubmittingRating] = useState(false);

  useEffect(() => {
    loadRecipes();
  }, []);

  async function loadRecipes(searchTerm = "") {
    try {
      const suffix = searchTerm ? `?search=${encodeURIComponent(searchTerm)}` : "";
      const response = await fetch(`${API_URL}${suffix}`, {
        headers: getRaterHeaders(),
      });
      if (!response.ok) throw new Error("Could not load recipes.");
      setRecipes(await response.json());
      setError("");
    } catch (loadError) {
      setError(loadError.message);
    }
  }

  async function createRecipe(event) {
    event.preventDefault();
    const response = await fetch(API_URL, {
      method: "POST",
      headers: getRaterHeaders({ "Content-Type": "application/json" }),
      body: JSON.stringify({
        ...form,
        ingredients: form.ingredients.split(",").map((item) => item.trim()).filter(Boolean),
      }),
    });

    if (!response.ok) {
      setError("Please enter a recipe title.");
      return;
    }

    setForm({
      title: "",
      description: "",
      ingredients: "",
      instructions: "",
      category: "Dinner",
      emoji: "🍽️",
    });
    setShowForm(false);
    loadRecipes(search);
  }

  function updateForm(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function rateRecipe(rating) {
    setIsSubmittingRating(true);
    setRatingError("");

    try {
      const response = await fetch(`${API_URL}/${selectedRecipe.id}/ratings`, {
        method: "PUT",
        headers: getRaterHeaders({ "Content-Type": "application/json" }),
        body: JSON.stringify({ rating }),
      });
      const responseText = await response.text();
      let result;
      try {
        result = responseText ? JSON.parse(responseText) : {};
      } catch {
        result = { message: responseText };
      }
      if (!response.ok) throw new Error(result.message || "Could not save your rating.");

      setSelectedRecipe(result);
      setRecipes((currentRecipes) => currentRecipes.map((recipe) =>
        recipe.id === result.id ? result : recipe
      ));
    } catch (submitError) {
      setRatingError(submitError.message);
    } finally {
      setIsSubmittingRating(false);
    }
  }

  return (
    <main className="page-shell">
      <header className="hero">
        <div>
          <p className="eyebrow">YOUR EVERYDAY COOKBOOK</p>
          <h1>Good food starts here<span>.</span></h1>
          <p className="hero-copy">Discover simple recipes and make something delicious today.</p>
        </div>
        <div className="hero-art" aria-hidden="true">🥕</div>
      </header>

      <section className="toolbar">
        <input
          placeholder="Search recipes..."
          value={search}
          onChange={(event) => {
            setSearch(event.target.value);
            loadRecipes(event.target.value);
          }}
        />
        <button className="primary-button" onClick={() => setShowForm(!showForm)}>
          {showForm ? "Close form" : "+ Add recipe"}
        </button>
      </section>

      {error && <p className="error">{error}</p>}

      {showForm && (
        <form className="recipe-form" onSubmit={createRecipe}>
          <h2>Add a recipe</h2>
          <div className="form-grid">
            <input name="title" placeholder="Recipe title *" value={form.title} onChange={updateForm} required />
            <input name="category" placeholder="Category" value={form.category} onChange={updateForm} />
            <input name="emoji" placeholder="Emoji" value={form.emoji} onChange={updateForm} />
            <input name="ingredients" placeholder="Ingredients, separated by commas" value={form.ingredients} onChange={updateForm} />
          </div>
          <textarea name="description" placeholder="Short description" value={form.description} onChange={updateForm} />
          <textarea name="instructions" placeholder="Instructions" value={form.instructions} onChange={updateForm} required />
          <button className="primary-button" type="submit">Save recipe</button>
        </form>
      )}

      <section className="section-heading">
        <div>
          <p className="eyebrow">FRESH FROM THE KITCHEN</p>
          <h2>Explore recipes</h2>
        </div>
        <span className="recipe-count">{recipes.length} recipes</span>
      </section>

      <section className="recipe-grid">
        {recipes.map((recipe) => (
          <button className="recipe-card" key={recipe.id} onClick={async () => {
            const response = await fetch(`${API_URL}/${recipe.id}`, {
              headers: getRaterHeaders(),
            });
            if (response.ok) setSelectedRecipe(await response.json());
          }}>
            <div className="recipe-emoji">{recipe.emoji}</div>
            <div className="recipe-card-content">
              <span className="category">{recipe.category}</span>
              <h3>{recipe.title}</h3>
              <p>{recipe.description}</p>
              <span className="view-link">View recipe →</span>
              <span className="recipe-rating">
                {recipe.ratingCount === 0
                  ? "No ratings yet"
                  : `${recipe.averageRating.toFixed(1)} / 5 (${recipe.ratingCount} ratings)`}
              </span>
            </div>
          </button>
        ))}
      </section>

      {selectedRecipe && (
        <div className="modal-backdrop" onClick={() => setSelectedRecipe(null)}>
          <article className="modal" onClick={(event) => event.stopPropagation()}>
            <button className="close-button" onClick={() => setSelectedRecipe(null)}>×</button>
            <div className="modal-emoji">{selectedRecipe.emoji}</div>
            <span className="category">{selectedRecipe.category}</span>
            <h2>{selectedRecipe.title}</h2>
            <p>{selectedRecipe.description}</p>
            <h4>Ingredients</h4>
                        <section className="rating-section" aria-label="Recipe rating">
                          <p className="rating-summary">
                            {selectedRecipe.ratingCount === 0
                              ? "No ratings yet"
                              : `${selectedRecipe.averageRating.toFixed(1)} / 5 (${selectedRecipe.ratingCount} ratings)`}
                          </p>
                          <p className="rating-prompt">
                            {selectedRecipe.userRating ? `Your rating: ${selectedRecipe.userRating} / 5` : "Your rating"}
                          </p>
                          <div className="rating-stars" role="group" aria-label="Your rating">
                            {[1, 2, 3, 4, 5].map((rating) => (
                              <button
                                className="rating-star"
                                key={rating}
                                type="button"
                                aria-label={`Rate ${rating} out of 5 stars`}
                                aria-pressed={selectedRecipe.userRating === rating}
                                disabled={isSubmittingRating}
                                onClick={() => rateRecipe(rating)}
                              >
                                {rating <= (selectedRecipe.userRating || 0) ? "★" : "☆"}
                              </button>
                            ))}
                          </div>
                          {ratingError && <p className="error" role="alert">{ratingError}</p>}
                        </section>
            <ul>{selectedRecipe.ingredients.map((item) => <li key={item}>{item}</li>)}</ul>
            <h4>Instructions</h4>
            <p>{selectedRecipe.instructions}</p>
          </article>
        </div>
      )}
    </main>
  );
}

export default App;
