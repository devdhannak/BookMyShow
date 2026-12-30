import { Link, NavLink, Route, Routes, useNavigate } from "react-router-dom";
import Movies from "./pages/Movies";
import Login from "./pages/Login";
import SeatMap from "./pages/SeatMap";
import Shows from "./pages/Shows";
import MyBookings from "./pages/MyBookings";
import { getUser } from "./api";
import "./App.css";

export default function App() {
  const navigate = useNavigate();
  const user = getUser();

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    navigate("/login");
  };

  return (
    <>
      <header className="site-header">
        <nav className="nav" aria-label="Main navigation">
          <Link to="/" className="brand">
            <span className="brand-mark" aria-hidden="true">BMS</span>
            <span>BookMyShow</span>
          </Link>
          <div className="nav-links">
            <NavLink to="/" end>Movies</NavLink>
            {user && <NavLink to="/bookings">My Bookings</NavLink>}
          </div>
          <span className="spacer"></span>
          <div className="nav-actions">
            {user ? (
              <>
                <span className="nav-user">Hi, {user.name}</span>
                <button className="btn secondary" onClick={logout}>Logout</button>
              </>
            ) : (
              <Link className="btn" to="/login">Sign in</Link>
            )}
          </div>
        </nav>
      </header>

      <main className="container">
        <Routes>
          <Route path="/" element={<Movies />} />
          <Route path="/login" element={<Login />} />
          <Route path="/movies/:movieId" element={<Shows />} />
          <Route path="/show/:showId" element={<SeatMap />} />
          <Route path="/bookings" element={<MyBookings />} />
        </Routes>
      </main>
      <footer className="footer">Good stories are better on the big screen.</footer>
    </>
  );
}
