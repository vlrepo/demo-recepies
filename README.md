# Recipe App

A simple full-stack recipe website for learning Java Spring Boot, React, REST APIs, and AI-assisted development.

## Technology

- **Backend:** Java 17+ and Spring Boot
- **Build tool:** Apache Maven
- **Frontend:** React and Vite
- **Storage:** in-memory data (recipes reset when the backend restarts)

## Prerequisites

Install:

1. **Git:** <https://git-scm.com/downloads>
2. **Java JDK 17 or newer:** <https://adoptium.net/temurin/releases/>
3. **Apache Maven 3.9 or newer:** <https://maven.apache.org/download.cgi>
4. **Node.js LTS:** <https://nodejs.org/en/download>

VS Code is recommended but optional:

- Download: <https://code.visualstudio.com/>
- Recommended extensions:
  - Extension Pack for Java
  - Spring Boot Extension Pack
  - ESLint

### Windows

Add Maven's `bin` directory to the system `PATH`, for example:

```text
C:\tools\apache-maven-3.9.x\bin
```

Open a new terminal and verify:

```powershell
java -version
mvn -version
node --version
npm.cmd --version
```

If PowerShell blocks `npm`, use `npm.cmd` instead.

### macOS

You can install everything from the official links above, or use Homebrew:

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
brew install openjdk@17 maven node git
```

Verify:

```bash
java -version
mvn -version
node --version
npm --version
```

### Linux

On Ubuntu/Debian:

```bash
sudo apt update
sudo apt install openjdk-17-jdk maven nodejs npm git
```

For the newest Node.js LTS version, use:
<https://nodejs.org/en/download/package-manager>

Verify:

```bash
java -version
mvn -version
node --version
npm --version
```

## Download the project

Using Git:

```bash
git clone https://github.com/YOUR_USERNAME/recipe-app.git
cd recipe-app
```

Alternatively, download the repository as a ZIP from GitHub and extract it.

## Start the application

The backend and frontend run in separate terminals.

### Terminal 1: start the backend

Windows PowerShell, macOS, and Linux:

```bash
cd backend
mvn spring-boot:run
```

The API starts at <http://localhost:8080>.

### Terminal 2: install and start the frontend

Windows PowerShell:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

macOS/Linux:

```bash
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite, usually <http://localhost:5173>.

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/recipes` | List all recipes |
| `GET` | `/api/recipes?search=pasta` | Search recipes |
| `GET` | `/api/recipes/{id}` | Get one recipe |
| `POST` | `/api/recipes` | Create a recipe |
| `PUT` | `/api/recipes/{id}/ratings` | Submit or replace this browser's 1–5 rating |

Recipe list and detail responses include `averageRating`, `ratingCount`, and `userRating`. `averageRating` and `userRating` are `null` when unavailable; `ratingCount` is `0` for an unrated recipe. The optional `X-Rater-Id` request header identifies an anonymous browser for personalized responses. Rating submissions require this header and a JSON integer rating from 1 through 5.

Example `POST` request:

```json
{
  "title": "Vegetable Soup",
  "description": "A warm and simple soup.",
  "ingredients": ["Carrots", "Potatoes", "Onion"],
  "instructions": "Cook all ingredients until soft.",
  "category": "Dinner",
  "emoji": "🥕"
}
```

Example rating request:

```bash
curl -X PUT http://localhost:8080/api/recipes/1/ratings \
  -H 'Content-Type: application/json' \
  -H 'X-Rater-Id: browser-generated-id' \
  -d '{"rating":5}'
```

Ratings are stored in memory and reset when the backend restarts, like recipes.

## Troubleshooting

### Maven cannot find the Spring Boot plugin

Run the command from the `backend` directory:

```bash
cd backend
mvn spring-boot:run
```

### The frontend cannot connect to the backend

Make sure both applications are running:

- Backend: <http://localhost:8080>
- Frontend: <http://localhost:5173>

### Port already in use

Stop the other application using port `8080` or `5173`, then start the project again.

## Project structure

```text
recipe-app/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/example/recipeapp/
└── frontend/
    ├── package.json
    └── src/
```
