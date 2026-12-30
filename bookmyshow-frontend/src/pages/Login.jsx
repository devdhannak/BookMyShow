import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api, { errorMessage } from "../api.js";

export default function Login() {
  const navigate = useNavigate();
  const [isRegister, setIsRegister] = useState(false);
  const [error, setError] = useState("");
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
  });

  const submit = async (event) => {
    event.preventDefault();
    setError("");
    try {
      const url = isRegister ? "/api/v1/users/register" : "/api/v1/users/login";
      const { data } = await api.post(url, form);
      localStorage.setItem("token", data.accessToken);
      localStorage.setItem("user", JSON.stringify({
        id: data.userId,
        name: data.name,
        email: data.email,
      }));
      navigate("/");
    } catch (error) {
      setError(errorMessage(error));
    }
  };

  const set = (key) => (event) => setForm({ ...form, [key]: event.target.value });

  return (
    <section className="auth-layout">
      <div className="auth-intro">
        <p className="eyebrow">Your next night out starts here</p>
        <h1>More movies.<br />More memories.</h1>
        <p>Sign in to pick your seats, keep your tickets together, and get back to the stories you love.</p>
      </div>
      <div className="auth-card">
        <h2>{isRegister ? "Create your account" : "Welcome back"}</h2>
        <p>{isRegister ? "A great movie night is just a few details away." : "Sign in to continue to BookMyShow."}</p>
        <form onSubmit={submit} className="form">
          {isRegister && (
            <label className="field">
              Name
              <input autoComplete="name" required placeholder="Your name" value={form.name} onChange={set("name")} />
            </label>
          )}
          <label className="field">
            Email address
            <input autoComplete="email" required type="email" placeholder="you@example.com" value={form.email} onChange={set("email")} />
          </label>
          <label className="field">
            Password
            <input autoComplete={isRegister ? "new-password" : "current-password"} required minLength={6} type="password" placeholder="At least 6 characters" value={form.password} onChange={set("password")} />
          </label>
          {error && <p className="notice error" role="alert">{error}</p>}
          <button className="btn">{isRegister ? "Create account" : "Sign in"}</button>
        </form>
        <p className="auth-switch">
          <button className="link" type="button" onClick={() => {
            setIsRegister(!isRegister);
            setError("");
          }}>
            {isRegister ? "Already have an account? Sign in" : "New to BookMyShow? Create an account"}
          </button>
        </p>
      </div>
    </section>
  );
}
