import { useEffect, useState } from "react"
import { Link, useParams } from "react-router-dom"
import api, { errorMessage } from "../api"


export const formatTime = (iso) =>{
    new Date(iso).toLocaleDateString('en-IN',{weekday:'short',day:'numeric',hour:'2-digit',minute:'2-digit'})
}

export default function Shows(){

    const [movie, setMovie] = useState(null)
    const [error, setError] = useState('')
    const [shows,setShows] = useState([])
    const [movieId] = useParams()

    useEffect(()=>{
        api.get(`/api/v1/movies/${movieId}`)
        .then((r)=>setMovie(r.data))
        .catch((e)=> setError(errorMessage(e)))

        api.get(`/api/v1/movies/${movieId}/shows`)
        .then((r)=>setShows(r.data))
        .catch((e)=> setError(errorMessage(e)))
        
    },[movieId])

    return (

        <>
            <h2>{movie?.title}</h2>
            {error && <p className="error">{error}</p>}
            {shows.length === 0 && !error && <p className="muted">
                No shows yet.
                </p>}
            <div>
                {shows.map((s)=>(
                    <Link key={s.showId} to={`/show/${showId}`} className="card row">
                        <div>
                            <strong>
                                {s.theatrename}, {s.city}
                            </strong>
                            <div className="muted">{formatTime(s.showTime)}</div>
                            <span className="pill"> INR{s.price}</span>
                        </div>
                    </Link>
                ))}
            </div>
        </>
    )
}