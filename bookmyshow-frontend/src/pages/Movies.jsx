import { useEffect, useState } from "react"
import { Link } from "react-router-dom"
import api, { errorMessage } from '../api.js'

export default function Movies(){

    const[error, setError] = useState('')
    const[movies, setMovies] = useState([])

    useEffect(()=>{
        api.get(`/api/v1/movies`).then((r) => setMovies(r.data))
        .catch((e)=> setError(errorMessage(e)))
    },[])

    return(
        <>
        <h2>Now Showing</h2>
        
        {error && <p className="error">{error}</p>}
        <div className="">
            {movies.map((m)=>(
                <Link key={m.id} to={`/movies/${m.id}`} className="card movie">
                    <h3>{m.title}</h3>
                    <p className="muted">{m.genre} - {m.language} - {m.durationMinutes} min</p>
                    <p>{m.description}</p>
                </Link>
            ))}
        </div>
        </>
    )
}