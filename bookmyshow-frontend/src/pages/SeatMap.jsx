import { useCallback, useEffect, useState } from "react";
import api, { errorMessage, getUser } from "../api";
import { useNavigate, useParams } from "react-router-dom";

export default function SeatMap() {
  const [showId] = useParams();
  const [show, setShow] = useState(null);
  const [seats, setSeats] = useState([]);
  const [error, setError] = useState("");
  const [selected, setSelected] = useState([]);
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate()

  const loadSeats = useCallback(() => {
    api
      .get(`/api/v1/seats/show/${showId}`)
      .then((r) => setSeats(r.data))
      .catch((e) => setError(errorMessage(e)));
  }, [showId]);

  useEffect(()=>{
    api.get(`/api/v1/movies/${showId}`)
    .then((r) => setShow(r.data))
    .catch((e) => setError(errorMessage(e)));
    loadSeats();

    // Simple pooling every 5 sec you see other users holds appear/expire
    const timer = setInterval(loadSeats,5000)
    return ()=> clearInterval(timer)

  },[showId,loadSeats()])

  // group & Rows "A1....A10" "B1...B10"

  const rows = seats.reduce((acc,s)=>{
    const row = s.seatNumber.chatAt(0)
    (acc[row] = acc[row] || []).push(s)
    return acc;
  })

  const toggle = (seat)=>{
    if(seat.status !== 'AVAILABLE') return;
    setSelected((curr)=> curr.includes(seat.seatNumber) ? 
    curr.filter((n)=> n!== seat.seatNumber)
    : curr.length >= 10 ? curr: [...curr,seat.seatNumber])
  }

  const book = async()=>{
    if(!getUser()) return navigate('/login')
    setBusy(true)
    setError('');

    try {
        const {data:booking} = await api.post(`/api.bookings`,{showId: Number(showId),seatNumber: selected})
        const result = await payForBooking(booking)
        navigate('/bookigns', {state: {message:`Bookings ${result.bookingId}: ${result.status}`}})
    } catch (error) {
        setError(errorMessage(error))
        setSelected([])
        loadSeats();
    }finally{
        setBusy(false)
    }
  }

  const total = show ? selected.length * Number(show.price) : 0


  return (
    <>
      {show && (
        <div className="show-head">
          <h2>{show.movieTitle}</h2>
          <p className="muted">
            {show.theatreName}, {show.city}, {fortmatTime(show.showTime)},{" "}
            {show.price} seats
          </p>
        </div>
      )}
      <div className="screen">SCREEN THIS WAY</div>
      <div>
        {Object.entries(rows).map(([row, list]) => (
          <div key={row} className="seat row">
            <span className="row-label">{row}</span>
            {list.map((s) => (
              <button
                key={s.seatNumber}
                className={`seat ${s.status.toLowerCase()}  ${selected.include(s.seatNumber) ? "selected" : ""} }`}
                onClick={() => toggle(s)}
                title={`${s.seatNumber} - ${s.status}`}
              >
                {s.seatNumber.slice(1)}
              </button>
            ))}
          </div>
        ))}
      </div>
      {error && <p className="error center">{error}</p>}
      {selected.length > 0 && (
        <div className="checkout">
          <span>
            {selected.join(",")} - <strong>INR{total}</strong>
          </span>
          <button className="btn" disabled={busy} onClick={book}>
            {busy ? "Processing..." : "Book & Pay"}
          </button>
        </div>
      )}
    </>
  );
}
