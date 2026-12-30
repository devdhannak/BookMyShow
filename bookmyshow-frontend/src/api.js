import axios from "axios";


const api = axios.create({
    baseURL:import.meta.env.VITE_API_URL || 'http://localhost:8080'
})

// attach Jwt to every request

api.interceptors.request.use((config)=>{
    const token = localStorage.getItem('token')
    if(token) config.Authorization = `Bearer ${token}`;
    return config;
});

export const errorMessage = (e)=> e.response.data?.error || e.errorMessage

export const getUser = ()=>{
    try {
        return JSON.parse(localStorage.getItem('user'));
    } catch (error) {
        return null;
    }
}

export default api;

