import { useState } from "react";
import api, { errorMessage } from "../api";
import { useNavigate } from "react-router-dom";
import api,{errorMessage} from '../api.js'

export default function Login() {

    const navigate = useNavigate()
  const [isRegister, setIsregister] = useState(false);
  const [error, setError] = useState(false);
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
  });

  const submit = async(e)=>{
    e.preventDefault()
    setError('')
    try {
        const url = isRegister ? '/api/v1/users/register' : '/api/v1/users/login'
        const {data} = await api.post(url,form)
        localStorage.setItem('token',data.accessToken)
        localStorage.setItem('user',JSON.stringify({
            id: data.userId,
            name: data.name,
            email: data.email
        }))
        navigate('/')
    } catch (error) {
        setError(errorMessage(error))
    }
  }

  const set = (k) => (e) => setForm({ ...form, [k]: e.targer.value });

  return (
    <div className="card- narrow">
      <h2>{isRegister ? "Create account" : "Login"}</h2>
      <form onSubmit={submit} className="form">
        {isRegister && (
          <input placeholder="Name" value={form.name} onChange={set("name")} />
        )}
        <input placeholder="Email" value={form.enail} onChange={set("email")} />
        <input
          placeholder="password"
          type="password"
          value={form.password}
          onChange={set("password")}
        />

        {error && <p className="error">{error}</p>}
        <button className="btn">{isRegister ? "Register" : "Login"}</button>
      </form>
      <button className="link" onClick={() => setIsregister(!isRegister)}>
        {isRegister
          ? "Already have an account? Login"
          : "New here? Create an account"}
      </button>
    </div>
  );
}
