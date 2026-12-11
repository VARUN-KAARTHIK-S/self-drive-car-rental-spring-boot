import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

// Create a shared Axios instance
const api = axios.create({ baseURL: API_URL });

// Automatically attach JWT token to every request
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// Cars
export const fetchAvailableCars = () => api.get('/cars');
export const fetchPendingCars = () => api.get('/cars/pending');
export const fetchPartnerCars = (partnerId) => api.get(`/cars/partner/${partnerId}`);
export const submitCar = (carData) => api.post('/cars', carData);
export const approveCar = (id) => api.put(`/cars/approve/${id}`);
export const deleteCar = (id) => api.delete(`/cars/${id}`);
export const updateCar = (id, carData) => api.put(`/cars/${id}`, carData);

// Users
export const fetchPartners = () => api.get('/users/partners');
export const fetchCustomers = () => api.get('/users/customers');

// Auth (no token needed, use plain axios)
export const login = (credentials) => axios.post(`${API_URL}/auth/login`, credentials);
export const register = (userData) => axios.post(`${API_URL}/auth/register`, userData);

// Bookings
export const createBooking = (bookingData) => api.post('/bookings', bookingData);
export const fetchAllBookings = () => api.get('/bookings');
export const fetchUserBookings = (userId) => api.get(`/bookings/user/${userId}`);
export const completeBooking = (id) => api.put(`/bookings/complete/${id}`);
export const cancelBooking = (id) => api.put(`/bookings/cancel/${id}`);

// Orgs
export const fetchOrgs = () => api.get('/orgs');
export const createOrg = (orgData) => api.post('/orgs', orgData);
export const deleteOrg = (id) => api.delete(`/orgs/${id}`);

// RAG
export const indexRagDocuments = () => api.post('/rag/index');
export const askRag = (question) => api.post('/rag/query', { question });

export default api;
