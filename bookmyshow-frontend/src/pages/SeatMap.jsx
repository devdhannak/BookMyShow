import { useCallback, useEffect, useState } from "react";
import api, { errorMessage, getUser } from "../api.js";
import { useNavigate, useParams } from "react-router-dom";
import { formatTime } from "../formatTime.js";
import { payForBooking } from "../payment.js";

export default function SeatMap() {
  const { showId } = useParams();
  const [show, setShow] = useState(null);
  const [seats, setSeats] = useState([]);
  const [error, setError] = useState("");
  const [selected, setSelected] = useState([]);
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();

  const loadSeats = useCallback(() => {
    return api
      .get(`/api/v1/seats/${showId}`)
      .then((response) => setSeats(response.data))
      .catch((requestError) => setError(errorMessage(requestError)));
  }, [showId]);

  useEffect(() => {
    api.get(`/api/v1/movies/show/${showId}`)
      .then((response) => setShow(response.data))
      .catch((requestError) => setError(errorMessage(requestError)));
    loadSeats();
    const timer = setInterval(loadSeats, 5000);
    return () => clearInterval(timer);
  }, [showId, loadSeats]);

  const rows = seats.reduce((grouped, seat) => {
    const row = seat.seatNumber.charAt(0);
    (grouped[row] ||= []).push(seat);
    return grouped;
  }, {});

  const toggle = (seat) => {
    if (seat.status !== "AVAILABLE") return;
    setSelected((current) => current.includes(seat.seatNumber)
      ? current.filter((number) => number !== seat.seatNumber)
      : current.length >= 10 ? current : [...current, seat.seatNumber]);
  };

  const book = async () => {
    if (!getUser()) return navigate("/login");
    setBusy(true);
    setError("");
    try {
      const { data: booking } = await api.post("/api/v1/bookings", {
        showId: Number(showId),
        seatNumbers: selected,
      });
      const result = await payForBooking(booking);
      navigate("/bookings", {
        state: { message: `Booking ${result.bookingId}: ${result.status}` },
      });
    } catch (requestError) {
      setError(errorMessage(requestError));
      setSelected([]);
      loadSeats();
    } finally {
      setBusy(false);
    }
  };

  const total = show ? selected.length * Number(show.price) : 0;

  return (
    <section className="seat-page">
      {show && (
        <div className="page-heading">
          <p className="eyebrow">{show.theatreName}{show.city ? ` · ${show.city}` : ""}</p>
          <h1>{show.movieTitle}</h1>
          <p>{formatTime(show.showTime)} · ₹{Number(show.price).toLocaleString("en-IN")} per seat</p>
        </div>
      )}
      <div className="seat-legend" aria-label="Seat availability legend">
        <span className="legend-item"><span className="legend-box" /> Available</span>
        <span className="legend-item"><span className="legend-box selected" /> Selected</span>
        <span className="legend-item"><span className="legend-box booked" /> Unavailable</span>
      </div>
      <div className="screen-wrap"><div className="screen">SCREEN THIS WAY</div></div>
      <div className="seat-map" aria-label="Select your seats">
        {Object.entries(rows).map(([row, list]) => (
          <div key={row} className="seat-row">
            <span className="row-label">{row}</span>
            {list.map((seat) => {
              const isSelected = selected.includes(seat.seatNumber);
              const unavailable = seat.status !== "AVAILABLE";
              return (
                <button
                  key={seat.seatNumber}
                  type="button"
                  className={`seat ${unavailable ? "booked" : "available"}${isSelected ? " selected" : ""}`}
                  onClick={() => toggle(seat)}
                  disabled={unavailable}
                  aria-pressed={isSelected}
                  aria-label={`${seat.seatNumber}, ${isSelected ? "selected" : seat.status.toLowerCase()}`}
                  title={`${seat.seatNumber} · ${seat.status}`}
                >
                  {seat.seatNumber.slice(1)}
                </button>
              );
            })}
          </div>
        ))}
      </div>
      {error && <p className="notice error center" role="alert">{error}</p>}
      {selected.length > 0 && (
        <div className="checkout">
          <div className="checkout-summary">
            <strong>₹{total.toLocaleString("en-IN")}</strong>
            <span>{selected.length} seat{selected.length === 1 ? "" : "s"} · {selected.join(", ")}</span>
          </div>
          <button className="btn" disabled={busy} onClick={book}>
            {busy ? "Processing…" : "Continue to payment"}
          </button>
        </div>
      )}
    </section>
  );
}
