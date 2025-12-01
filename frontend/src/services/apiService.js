import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000, // 10 second timeout
});

// Dessert API calls
export const dessertService = {
  getAllDesserts: () => apiClient.get('/desserts'),
  getAvailableDesserts: () => apiClient.get('/desserts/available'),
  getDessertsByCategory: (category) => apiClient.get(`/desserts/category/${category}`),
  getBestSellers: () => apiClient.get('/desserts/bestsellers'),
  searchDesserts: (query) => apiClient.get(`/desserts/search?query=${query}`),
  getDessertById: (id) => apiClient.get(`/desserts/${id}`),
  createDessert: (dessertData) => apiClient.post('/desserts', dessertData),
  updateDessert: (id, dessertData) => apiClient.put(`/desserts/${id}`, dessertData),
  deleteDessert: (id) => apiClient.delete(`/desserts/${id}`),
};

// Order API calls
export const orderService = {
  getAllOrders: () => apiClient.get('/orders'),
  getTodayOrders: () => apiClient.get('/orders/today'),
  getOrdersByStatus: (status) => apiClient.get(`/orders/status/${status}`),
  createOrder: (orderData) => apiClient.post('/orders', orderData),
  updateOrderStatus: (orderId, status) => 
    apiClient.put(`/orders/${orderId}/status?status=${status}`),
};

// Shop API calls
export const shopService = {
  getMenu: () => apiClient.get('/shop/menu'),
  getMenuByCategory: (category) => apiClient.get(`/shop/menu/category/${category}`),
  getBestSellers: () => apiClient.get('/shop/bestsellers'),
  searchDesserts: (query) => apiClient.get(`/shop/search?query=${query}`),
};

// Add response interceptor for better error handling
apiClient.interceptors.response.use(
  (response) => {
    console.log('API Response:', response.config.url, response.status);
    return response;
  },
  (error) => {
    console.error('API Error Details:', {
      url: error.config?.url,
      method: error.config?.method,
      data: error.config?.data,
      status: error.response?.status,
      message: error.message,
      code: error.code
    });
    
    if (error.code === 'ECONNREFUSED') {
      error.message = 'Cannot connect to server. Make sure Spring Boot is running on port 8080.';
    } else if (error.code === 'NETWORK_ERROR') {
      error.message = 'Network error. Check your internet connection and server status.';
    } else if (error.response?.status === 404) {
      error.message = 'API endpoint not found. Check your backend routes.';
    } else if (error.response?.status >= 500) {
      error.message = 'Server error. Please try again later.';
    }
    
    return Promise.reject(error);
  }
);

export default apiClient;