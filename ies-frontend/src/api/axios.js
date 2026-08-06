import axios from 'axios';

const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Endpoints that should never carry an Authorization header (public/unauthenticated)
const PUBLIC_ENDPOINTS = [
  '/auth/login',
  '/auth/citizen',
  '/auth/forgot-password',
  '/auth/reset-password',
  '/citizens/register',
  '/payments/', // complete & regenerate are public, token itself is the auth
];

// Attach JWT token to every outgoing request (except public endpoints)
axiosInstance.interceptors.request.use(
  (config) => {
    const isPublicEndpoint = PUBLIC_ENDPOINTS.some((path) => config.url?.includes(path));

    if (!isPublicEndpoint) {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Handle expired/invalid token globally
axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    const isPublicEndpoint = PUBLIC_ENDPOINTS.some((path) => error.config?.url?.includes(path));

    if (error.response && error.response.status === 401 && !isPublicEndpoint) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;