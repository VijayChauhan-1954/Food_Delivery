import axios from "axios";

export const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api"
).replace(/\/$/, "");

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: Number(import.meta.env.VITE_API_TIMEOUT || 15000),
  headers: {
    "Content-Type": "application/json",
    Accept: "application/json",
  },
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("quickbite_token");

    if (token) {
      config.headers = config.headers || {};

      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => Promise.reject(error),
);

api.interceptors.response.use(
  (response) => response,

  (error) => {
    const status = error?.response?.status;

    if (status === 401 || status === 403) {
      localStorage.removeItem("quickbite_token");

      localStorage.removeItem("quickbite_user");
    }

    return Promise.reject(error);
  },
);

export function getApiError(
  error,
  fallback = "Something went wrong. Please try again.",
) {
  const data = error?.response?.data;

  if (typeof data === "string" && data.trim()) {
    return data;
  }

  return (
    data?.message || data?.error || data?.detail || error?.message || fallback
  );
}

const endpoint = (name, fallback) => import.meta.env[name] || fallback;

export const authApi = {
  login: (payload) =>
    api.post(endpoint("VITE_AUTH_LOGIN_ENDPOINT", "/auth/login"), payload),

  register: (payload) =>
    api.post(
      endpoint("VITE_AUTH_REGISTER_ENDPOINT", "/auth/register"),
      payload,
    ),
};

export const restaurantApi = {
  all: () => api.get("/restaurants"),

  search: (keyword) =>
    api.get("/restaurants/search", {
      params: {
        keyword,
      },
    }),

  filter: (params) =>
    api.get("/restaurants/filter", {
      params,
    }),

  get: (id) => api.get(`/restaurants/${id}`),

  menu: (id) => api.get(`/restaurants/${id}/menu`),

  categories: (id) => api.get(`/restaurants/${id}/categories`),
};

export const restaurantOwnerApi = {
  restaurants: () => api.get("/restaurant-owner/restaurants"),

  createRestaurant: (payload) =>
    api.post("/restaurant-owner/restaurants", payload),

  updateRestaurant: (id, payload) =>
    api.put(`/restaurant-owner/restaurants/${id}`, payload),

  deleteRestaurant: (id) => api.delete(`/restaurant-owner/restaurants/${id}`),

  categories: (restaurantId) =>
    api.get(`/restaurant-owner/restaurants/${restaurantId}/categories`),

  createCategory: (restaurantId, payload) =>
    api.post(
      `/restaurant-owner/restaurants/${restaurantId}/categories`,
      payload,
    ),

  updateCategory: (categoryId, payload) =>
    api.put(`/restaurant-owner/categories/${categoryId}`, payload),

  deleteCategory: (categoryId) =>
    api.delete(`/restaurant-owner/categories/${categoryId}`),

  menu: (restaurantId) =>
    api.get(`/restaurant-owner/restaurants/${restaurantId}/menu`),

  createMenuItem: (restaurantId, payload) =>
    api.post(
      `/restaurant-owner/restaurants/${restaurantId}/menu-items`,
      payload,
    ),

  updateMenuItem: (menuItemId, payload) =>
    api.put(`/restaurant-owner/menu-items/${menuItemId}`, payload),

  deleteMenuItem: (menuItemId) =>
    api.delete(`/restaurant-owner/menu-items/${menuItemId}`),

  orders: (restaurantId) =>
    api.get(`/restaurant/orders/restaurant/${restaurantId}`),

  updateOrderStatus: (orderId, status) =>
    api.patch(`/restaurant/orders/${orderId}/status`, null, {
      params: {
        status,
      },
    }),
};

const cartPath = () => endpoint("VITE_CART_ENDPOINT", "/cart");

export const cartApi = {
  get: () => api.get(cartPath()),

  add: (payload) => api.post(`${cartPath()}/items`, payload),

  update: (itemId, quantity) =>
    api.put(`${cartPath()}/items/${itemId}`, null, {
      params: {
        quantity,
      },
    }),

  remove: (itemId) => api.delete(`${cartPath()}/items/${itemId}`),

  clear: () => api.delete(cartPath()),
};

export const orderApi = {
  create: (payload) =>
    api.post(
      endpoint("VITE_ORDER_CREATE_ENDPOINT", "/orders/checkout"),
      payload,
    ),

  mine: () => api.get(endpoint("VITE_MY_ORDERS_ENDPOINT", "/orders")),

  byId: (id) => api.get(`${endpoint("VITE_ORDER_ENDPOINT", "/orders")}/${id}`),

  track: (id) =>
    api.get(
      `${endpoint("VITE_ORDER_TRACK_ENDPOINT", "/orders")}/${id}/tracking`,
    ),
};

export const adminApi = {
  dashboard: () => api.get("/admin/dashboard"),

  pendingRestaurants: () => api.get("/admin/restaurants/pending"),

  approveRestaurant: (id, approved) =>
    api.patch(`/admin/restaurants/${id}/approval`, null, {
      params: {
        approved,
      },
    }),

  coupons: () => api.get("/admin/coupons"),

  createCoupon: (payload) => api.post("/admin/coupons", payload),

  setCouponActive: (id, active) =>
    api.patch(`/admin/coupons/${id}/active`, null, {
      params: {
        active,
      },
    }),
};

export default api;