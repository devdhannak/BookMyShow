import { Link, Route, Routes, useNavigate } from "react-router-dom";
import Movies from "./pages/Movies";
import Login from './pages/Login'
import SeatMap from './pages/SeatMap'
import Shows from './pages/Shows'
import MyBookings from './pages/MyBookings'


export default function App() {


  const navigate = useNavigate()
  const user = getUser();

  const logout = ()=>{
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    navigate('/login')
  };

  



  return (
    <>
      <nav className="nav">
        <Link to="/" className="brand">
          BookMyShow
        </Link>
        <Link to="/">Movies</Link>
        {user && <Link to="/bookings">My Bookings</Link>}
        <span className="spacer"></span>
        {user ? (
          <>
            <span className="muted">Hi, {user.name}</span>{" "}
            <button className="link" onClick={logout}>
              Logout
            </button>
          </>
        ) : (
          <Link to="/login">Login</Link>
        )}
      </nav>

      <main className="container">
        <Routes>
          <Route path="/" element={<Movies />} />
          <Route path="/login" element={<Login />} />

          <Route path="/movies:movieId" element={<Shows />} />
          <Route path="/shows/showId" element={<SeatMap />} />

          <Route path="/bookings" element={<MyBookings />} />
        </Routes>
      </main>
    </>
  );
}
