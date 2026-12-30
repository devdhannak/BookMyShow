import { useCallback, useEffect, useState } from "react";
import api, { errorMessage } from "../api.js";
import { useLocation } from "react-router-dom";
import { formatTime } from "../formatTime.js";
import { payForBooking } from "../payment.js";

export default function MyBookings() {
  const location = useLocation();
  const [message, setMessage] = useState(location.state?.message || "");
  const [error, setError] = useState("");
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(() => api
    .get("/api/v1/bookings/mybookings")
    .then((response) => setBookings(response.data))
    .catch((requestError) => setError(errorMessage(requestError)))
    .finally(() => setLoading(false)), []);

  useEffect(() => {
    load();
  }, [load]);

  const pay = async (booking) => {
    setError("");
    try {
      const result = await payForBooking(booking);
      setMessage(`Booking ${result.bookingId}: ${result.status}`);
      await load();
    } catch (requestError) {
      setError(errorMessage(requestError));
    }
  };

  const cancel = async (booking) => {
    setError("");
    try {
      await api.post(`/api/v1/bookings/${booking.bookingId}/cancle`);
      setMessage(`Booking ${booking.bookingId} has been cancelled.`);
      await load();
    } catch (requestError) {
      setError(errorMessage(requestError));
    }
  };

  return (
    <section>
      <div className="page-heading">
        <p className="eyebrow">Your movie plans, all in one place</p>
        <h1>My bookings</h1>
        <p>Review your tickets and keep your next outing close.</p>
      </div>
      {message && <p className="notice success" role="status">{message}</p>}
      {error && <p className="notice error" role="alert">{error}</p>}
      {loading && <p className="muted">Loading your bookings…</p>}
      {!loading && bookings.length === 0 && (
        <div className="empty-state">
          <h3>No bookings yet</h3>
          <p>Your next great movie night is waiting.</p>
          <a className="btn" href="/">Explore movies</a>
        </div>
      )}
      <div className="booking-list">
        {bookings.map((booking) => (
          <article key={booking.bookingId} className="booking-card">
            <div>
              <p className="eyebrow">Booking #{booking.bookingId}</p>
              <h3>{booking.movieTitle}</h3>
              <div className="booking-meta">
                <span>{booking.theatreName}</span>
                <span>{formatTime(booking.showTime)}</span>
                <span>Seats {booking.seats} · ₹{Number(booking.amount).toLocaleString("en-IN")}</span>
                {booking.failureReason && <span className="muted">{booking.failureReason}</span>}
              </div>
            </div>
            <div className="booking-actions">
              <span className={`pill ${booking.status.toLowerCase()}`}>{booking.status}</span>
              {booking.status === "PENDING" && (
                <>
                  <button className="btn small" onClick={() => pay(booking)}>Pay now</button>
                  <button className="link" onClick={() => cancel(booking)}>Cancel</button>
                </>
              )}
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
