import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api, { errorMessage } from "../api.js";
import { formatTime } from "../formatTime.js";

export default function Shows() {
  const { movieId } = useParams();
  const [movie, setMovie] = useState(null);
  const [error, setError] = useState("");
  const [shows, setShows] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      api.get(`/api/v1/movies/${movieId}`),
      api.get(`/api/v1/movies/${movieId}/shows`),
    ])
      .then(([movieResponse, showsResponse]) => {
        setMovie(movieResponse.data);
        setShows(showsResponse.data);
        setError("");
      })
      .catch((requestError) => setError(errorMessage(requestError)))
      .finally(() => setLoading(false));
  }, [movieId]);

  return (
    <section>
      <div className="page-heading">
        <p className="eyebrow">Choose your cinema experience</p>
        <h1>{movie?.title || "Movie showtimes"}</h1>
        <p>
          {movie?.genre ? `${movie.genre} · ` : ""}
          Pick a showtime that works for you.
        </p>
      </div>
      {error && <p className="notice error" role="alert">{error}</p>}
      {loading && <p className="muted">Finding showtimes…</p>}
      {!loading && !error && shows.length === 0 && (
        <div className="empty-state">
          <h3>No showtimes available</h3>
          <p>There are no upcoming shows for this movie yet.</p>
          <Link className="btn secondary" to="/">Browse movies</Link>
        </div>
      )}
      <div className="show-list">
        {shows.map((show) => (
          <Link key={show.showId} to={`/show/${show.showId}`} className="show-card">
            <div>
              <h3>{show.theatreName}</h3>
              <p className="muted">
                {[show.theatreLocality, show.city].filter(Boolean).join(", ")}
              </p>
              <p className="muted">{formatTime(show.showTime)}</p>
            </div>
            <div className="show-price">
              <small>Tickets from</small>
              ₹{Number(show.price).toLocaleString("en-IN")}
            </div>
          </Link>
        ))}
      </div>
    </section>
  );
}
