import axios from 'axios';

// Shared Axios client configured for the Spring Boot backend API.
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
});

// Attaches the JWT token from localStorage to every outgoing request.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default api;
