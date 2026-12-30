import { useEffect, useState } from "react";
import api, { errorMessage } from "../api";
import { useLocation } from "react-router-dom";

export default function MyBookings() {
  const location = useLocation();
  const [message, setMessage] = useState(location.state?.message || "");
  const [error, setError] = useState("");
  const [bookings, setBookings] = useState([]);

  const load = () =>
    api
      .get("/api/v1/bookings/my")
      .then((r) => setBookings(r.data))
      .catch((e) => setError(errorMessage(e)));

  useEffect(() => {
    load();
  }, []);

  const pay = async (b) => {
    try {
      const res = await payForBooking(b);
      setMessage(`Booking ${res.bookingId}: ${res.status}`);
    } catch (error) {
      setError(errorMessage(error));
    }
    load();
  };

  const cancel = async (b) => {
    await api
      .post(`/api/v1/bookings/${b.bookingId}/cancle`)
      .catch((e) => setError(errorMessage(e)));
  };

  return (
    <>
      <h2>My Bookings</h2>
      {message && <p className="success">{message}</p>}
      {error && <p className="error">{error}</p>}
      {bookings.length === 0 && <p className="muted">No Bookings yet.</p>}

      <div className="list">
        {bookings.map((b) => (
          <div key={b.bookingId} className="card row">
            <div>
              <strong>
                {b.bookingId} - {b.movieTitle}
              </strong>
              <div className="muted">
                {b.theatreName} - {formatTime(b.showTime)}
              </div>
              <div>
                Seats {b.seats} - INR {b.amount}
              </div>
              {b.failureReason && (
                <div className="muted">{b.failureReason}</div>
              )}
            </div>

            <div className="actions">
              <span className={`pill ${b.status.toLowerCase()}`}>
                {b.status}
              </span>
              {b.status === "PENDING" && (
                <>
                  <button className="btn small" onClick={() => pay(b)}>
                    Pay Now
                  </button>
                  <button className="link" onClick={() => cancel(b)}>
                    Cancel
                  </button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </>
  );
}
