const moviesResult = document.querySelector("#movies-result");

document.querySelector("#load-movies").addEventListener("click", loadMovies);
document.querySelector("#create-movie-form").addEventListener("submit", createMovie);
document.querySelector("#find-by-id-form").addEventListener("submit", findMovieById);
document.querySelector("#find-by-name-form").addEventListener("submit", findMoviesByName);
document.querySelector("#delete-movie-form").addEventListener("submit", deleteMovie);

async function loadMovies() {
    await showMoviesFromRequest("/movies", moviesResult);
}

async function createMovie(event) {
    event.preventDefault();
    const name = document.querySelector("#movie-name").value;
    const result = document.querySelector("#create-result");

    try {
        const response = await fetch("/movies", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({name})
        });
        const movie = await readJson(response);
        showMessage(result, `Film gespeichert: ${movie.name}, ID: ${movie.id}`);
        event.target.reset();
        await loadMovies();
    } catch (error) {
        showError(result, error);
    }
}

async function findMovieById(event) {
    event.preventDefault();
    const id = document.querySelector("#search-id").value;
    const result = document.querySelector("#id-result");

    try {
        const response = await fetch(`/movies/${encodeURIComponent(id)}`);
        const movie = await readJson(response);
        showMovies(result, [movie]);
    } catch (error) {
        showError(result, error);
    }
}

async function findMoviesByName(event) {
    event.preventDefault();
    const name = document.querySelector("#search-name").value;
    await showMoviesFromRequest(
        `/movies/name/${encodeURIComponent(name)}`,
        document.querySelector("#name-result")
    );
}

async function deleteMovie(event) {
    event.preventDefault();
    const id = document.querySelector("#delete-id").value;
    const result = document.querySelector("#delete-result");

    try {
        const response = await fetch(`/movies/id/${encodeURIComponent(id)}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error(await readErrorMessage(response));
        }

        showMessage(result, "Film wurde gelöscht.");
        event.target.reset();
        await loadMovies();
    } catch (error) {
        showError(result, error);
    }
}

async function showMoviesFromRequest(url, target) {
    try {
        const response = await fetch(url);
        const movies = await readJson(response);
        showMovies(target, movies);
    } catch (error) {
        showError(target, error);
    }
}

async function readJson(response) {
    if (!response.ok) {
        throw new Error(await readErrorMessage(response));
    }

    return response.json();
}

async function readErrorMessage(response) {
    const error = await response.json().catch(() => null);
    return error?.message ?? `HTTP-Fehler ${response.status}`;
}

function showMovies(target, movies) {
    if (movies.length === 0) {
        showMessage(target, "Keine Filme gefunden.");
        return;
    }

    const rows = movies.map(movie => `
        <tr>
            <td>${escapeHtml(movie.id)}</td>
            <td>${escapeHtml(movie.name)}</td>
        </tr>
    `).join("");

    target.innerHTML = `
        <table>
            <thead>
                <tr><th>ID</th><th>Name</th></tr>
            </thead>
            <tbody>${rows}</tbody>
        </table>
    `;
}

function showMessage(target, message) {
    target.innerHTML = `<p class="message">${escapeHtml(message)}</p>`;
}

function showError(target, error) {
    target.innerHTML = `<p class="message error">${escapeHtml(error.message)}</p>`;
}

function escapeHtml(value) {
    const element = document.createElement("div");
    element.textContent = String(value);
    return element.innerHTML;
}

loadMovies();
