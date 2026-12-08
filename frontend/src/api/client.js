import axios from "axios";

const api = axios.create({ baseURL: "/api" });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("aeromaint_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err?.response?.status === 401) {
      localStorage.removeItem("aeromaint_token");
      localStorage.removeItem("aeromaint_user");
      if (!window.location.pathname.includes("/login")) window.location.href = "/login";
    }
    return Promise.reject(err);
  }
);

export const auth = {
  login: (data) => api.post("/auth/login", data).then(r => r.data),
  me: () => api.get("/auth/me").then(r => r.data),
  changePassword: (data) => api.post("/auth/change-password", data).then(r => r.data),
};
export const dashboard = { get: () => api.get("/dashboard").then(r => r.data) };
export const aircraft = {
  list: (params) => api.get("/aircraft", { params }).then(r => r.data),
  get: (id) => api.get(`/aircraft/${id}`).then(r => r.data),
  create: (data) => api.post("/aircraft", data).then(r => r.data),
  update: (id, data) => api.put(`/aircraft/${id}`, data).then(r => r.data),
  models: () => api.get("/aircraft/models").then(r => r.data),
};
export const workOrders = {
  list: (params) => api.get("/work-orders", { params }).then(r => r.data),
  get: (id) => api.get(`/work-orders/${id}`).then(r => r.data),
  create: (data) => api.post("/work-orders", data).then(r => r.data),
  updateStatus: (id, data) => api.patch(`/work-orders/${id}/status`, data).then(r => r.data),
  toggleTask: (id, taskId, completed) => api.patch(`/work-orders/${id}/tasks/${taskId}`, null, { params: { completed } }).then(r => r.data),
};
export const alerts = {
  list: (params) => api.get("/alerts", { params }).then(r => r.data),
  ack: (id) => api.post(`/alerts/${id}/acknowledge`).then(r => r.data),
  resolve: (id) => api.post(`/alerts/${id}/resolve`).then(r => r.data),
};
export const predictions = {
  list: (params) => api.get("/predictions", { params }).then(r => r.data),
  generate: (data) => api.post("/predictions/generate", data).then(r => r.data),
};
export const inventory = {
  parts: () => api.get("/inventory/parts").then(r => r.data),
};
export const inspections = {
  list: () => api.get("/inspections").then(r => r.data),
};
export const notifications = {
  feed: () => api.get("/notifications").then(r => r.data),
  read: (id) => api.post(`/notifications/${id}/read`).then(r => r.data),
  readAll: () => api.post("/notifications/read-all").then(r => r.data),
};
export const reports = {
  fleetUrl: () => "/api/reports/fleet.csv",
  workOrdersUrl: () => "/api/reports/work-orders.csv",
  predictionsUrl: () => "/api/reports/predictions.csv",
  inventoryUrl: () => "/api/reports/inventory.csv",
};
export const system = { info: () => api.get("/system/info").then(r => r.data) };

export function getUser() {
  try { return JSON.parse(localStorage.getItem("aeromaint_user") || "null"); } catch { return null; }
}
export function setSession(loginResponse) {
  localStorage.setItem("aeromaint_token", loginResponse.token);
  localStorage.setItem("aeromaint_user", JSON.stringify(loginResponse.user));
}
export function clearSession() {
  localStorage.removeItem("aeromaint_token");
  localStorage.removeItem("aeromaint_user");
}
export default api;
