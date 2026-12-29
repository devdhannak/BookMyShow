
import {Link} from 'react-router-dom'

export default function App(){

  return (
      <>
        <nav className="nav">
          <Link to="/" className="brand">
            BookMyShow
          </Link>
          <Link to="/">Movies</Link>
        </nav>
      </>
  )
}