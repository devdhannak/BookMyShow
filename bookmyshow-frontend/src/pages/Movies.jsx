import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../api.js";

export default function Movies() {
  const [error, setError] = useState("");
  const [movies, setMovies] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get("/api/v1/movies")
      .then((response) => setMovies(response.data))
      .catch((requestError) => setError(errorMessage(requestError)))
      .finally(() => setLoading(false));
  }, []);

  return (
    <>
      <section className="hero">
        <div className="hero-copy">
          <p className="eyebrow">The big screen is calling</p>
          <h1>Make it a<br /><span className="hero-highlight">movie kind of day.</span></h1>
          <p>Find the films everyone is talking about and make your next outing one to remember.</p>
          <a className="btn" href="#now-showing">Explore movies</a>
        </div>
        <div className="hero-art" aria-hidden="true">
          <div className="reel-card">
            <span className="poster-category">Tonight's feature</span>
            <span className="poster-play">▶</span>
            <span className="poster-copy"><small>YOUR NEXT BIG NIGHT</small><strong>starts here.</strong></span>
          </div>
          <div className="hero-ticket">
            <span className="ticket-spark">✦</span>
            <span><strong>Make it memorable</strong><small>Find your next show</small></span>
          </div>
        </div>
      </section>

      <section id="now-showing" aria-labelledby="movies-heading">
        <div className="section-heading">
          <div>
            <p className="eyebrow">Find your next favourite</p>
            <h2 id="movies-heading">Now showing</h2>
            <p>Big stories. Great seats. Your kind of night out.</p>
          </div>
        </div>
        {error && <p className="notice error" role="alert">{error}</p>}
        {loading && <p className="muted">Finding what’s on…</p>}
        {!loading && !error && movies.length === 0 && (
          <div className="empty-state">
            <h3>No movies just yet</h3>
            <p>Check back soon for the latest releases and showtimes.</p>
          </div>
        )}
        <div className="movie-grid">
          {movies.map((movie, index) => (
            <Link key={movie.id} to={`/movies/${movie.id}`} className="movie-card">
              <div className={`movie-poster poster-${index % 5}`} aria-hidden="true">
                <span className="poster-label">{movie.genre || "Now showing"}</span>
              </div>
              <div className="movie-info">
                <h3>{movie.title}</h3>
                <p className="muted">
                  {[movie.language, movie.durationMinutes && `${movie.durationMinutes} min`]
                    .filter(Boolean)
                    .join(" · ")}
                </p>
                {movie.description && <p className="description">{movie.description}</p>}
              </div>
            </Link>
          ))}
        </div>
      </section>
    </>
  );
}