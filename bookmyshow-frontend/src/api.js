import axios from "axios";


const api = axios.create({
    baseURL:import.meta.env.VITE_API_URL || 'http://localhost:8080'
})

// attach Jwt to every request

api.interceptors.request.use((config)=>{
    const token = localStorage.getItem('token')
    if(token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

export const errorMessage = (e) =>
    e.response?.data?.error || e.response?.data?.message || e.message || 'Something went wrong. Please try again.'

export const getUser = ()=>{
    try {
        return JSON.parse(localStorage.getItem('user'));
    } catch {
        return null;
    }
}

export default api;

