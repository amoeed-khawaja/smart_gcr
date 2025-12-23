import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Handle 401 errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authAPI = {
  login: (username, password) => 
    api.post('/auth/login', { username, password }),
  getCurrentUser: () => 
    api.get('/auth/me'),
}

export const dashboardAPI = {
  getHeatmap: () => 
    api.get('/dashboard/heatmap'),
  getTopInherentRisks: (limit = 5) => 
    api.get(`/dashboard/risks/top-inherent?limit=${limit}`),
  getTopResidualRisks: (limit = 5) => 
    api.get(`/dashboard/risks/top-residual?limit=${limit}`),
  getRiskStatusCounts: () => 
    api.get('/dashboard/risks/status'),
  getRiskTrend: () => 
    api.get('/dashboard/risks/trend'),
  getPolicyWorkflowCounts: () => 
    api.get('/dashboard/policies/workflow'),
  getControlEffectiveness: () => 
    api.get('/dashboard/controls/effectiveness'),
}

export const riskAPI = {
  getAll: () => api.get('/risks'),
  getById: (id) => api.get(`/risks/${id}`),
  create: (data) => api.post('/risks', data),
  update: (id, data) => api.put(`/risks/${id}`, data),
  delete: (id) => api.delete(`/risks/${id}`),
}

export const policyAPI = {
  getAll: () => api.get('/policies'),
  getById: (id) => api.get(`/policies/${id}`),
  create: (data) => api.post('/policies', data),
  update: (id, data) => api.put(`/policies/${id}`, data),
  delete: (id) => api.delete(`/policies/${id}`),
}

export const auditAPI = {
  getAll: () => api.get('/audits'),
  getById: (id) => api.get(`/audits/${id}`),
  create: (data) => api.post('/audits', data),
  getFindings: (auditId) => api.get(`/audits/${auditId}/findings`),
}

export const incidentAPI = {
  getAll: () => api.get('/incidents'),
  getById: (id) => api.get(`/incidents/${id}`),
  create: (data) => api.post('/incidents', data),
  update: (id, data) => api.put(`/incidents/${id}`, data),
}

export const programAPI = {
  getAll: () => api.get('/programs'),
  getById: (id) => api.get(`/programs/${id}`),
  create: (data) => api.post('/programs', data),
  update: (id, data) => api.put(`/programs/${id}`, data),
}

export const controlAPI = {
  getAll: () => api.get('/controls'),
  getById: (id) => api.get(`/controls/${id}`),
  create: (data) => api.post('/controls', data),
  update: (id, data) => api.put(`/controls/${id}`, data),
}

export default api

