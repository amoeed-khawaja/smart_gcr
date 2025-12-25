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

export const userAPI = {
  getAll: () => api.get('/users'),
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
  search: (criteria, page = 0, size = 20) => 
    api.post(`/risks/search?page=${page}&size=${size}`, criteria),
  updateAssessment: (id, likelihood, impact) => 
    api.patch(`/risks/${id}/assessment`, null, { params: { likelihood, impact } }),
  updateStatus: (id, status) => 
    api.patch(`/risks/${id}/status`, null, { params: { status } }),
  updateTreatment: (id, plan, dueDate, status) => 
    api.patch(`/risks/${id}/treatment`, null, { params: { plan, dueDate, status } }),
  getCategories: () => api.get('/risks/categories'),
  createCategory: (data) => api.post('/risks/categories', data),
}

export const policyAPI = {
  getAll: () => api.get('/policies'),
  getById: (id) => api.get(`/policies/${id}`),
  create: (data) => api.post('/policies', data),
  update: (id, data) => api.put(`/policies/${id}`, data),
  delete: (id) => api.delete(`/policies/${id}`),
  search: (criteria) => api.post('/policies/search', criteria),
  getByCategory: (categoryId) => api.get(`/policies/by-category/${categoryId}`),
  getRisks: (id) => api.get(`/policies/${id}/risks`),
  addRisk: (id, riskId) => api.post(`/policies/${id}/risks`, { riskId }),
  removeRisk: (policyId, riskId) => api.delete(`/policies/${policyId}/risks/${riskId}`),
  getCategories: () => api.get('/policies/categories'),
  createCategory: (data) => api.post('/policies/categories', data),
  updateCategory: (id, data) => api.put(`/policies/categories/${id}`, data),
  deleteCategory: (id) => api.delete(`/policies/categories/${id}`),
  getVersions: (id) => api.get(`/policies/${id}/versions`),
  getVersion: (id, versionNumber) => api.get(`/policies/${id}/versions/${versionNumber}`),
  workflowAction: (data) => api.post('/policies/workflow/action', data),
  getWorkflowHistory: (id) => api.get(`/policies/workflow/history?policyId=${id}`),
}

export const auditAPI = {
  getAll: () => api.get('/audits'),
  getById: (id) => api.get(`/audits/${id}`),
  create: (data) => api.post('/audits', data),
  update: (id, data) => api.put(`/audits/${id}`, data),
  delete: (id) => api.delete(`/audits/${id}`),
  getFindings: (auditId) => api.get(`/audits/${auditId}/findings`),
  createFinding: (auditId, data) => api.post(`/audits/${auditId}/findings`, data),
  updateFinding: (auditId, findingId, data) => api.put(`/audits/${auditId}/findings/${findingId}`, data),
  deleteFinding: (auditId, findingId) => api.delete(`/audits/${auditId}/findings/${findingId}`),
  getFindingEvidence: (findingId) => api.get(`/audits/findings/${findingId}/evidence`),
  addFindingEvidence: (findingId, data) => api.post(`/audits/findings/${findingId}/evidence`, data),
  updateFindingEvidence: (findingId, evidenceId, data) => api.put(`/audits/findings/${findingId}/evidence/${evidenceId}`, data),
  deleteFindingEvidence: (findingId, evidenceId) => api.delete(`/audits/findings/${findingId}/evidence/${evidenceId}`),
}

export const incidentAPI = {
  getAll: () => api.get('/incidents'),
  getById: (id) => api.get(`/incidents/${id}`),
  create: (data) => api.post('/incidents', data),
  update: (id, data) => api.put(`/incidents/${id}`, data),
  delete: (id) => api.delete(`/incidents/${id}`),
  getTasks: (id) => api.get(`/incidents/${id}/tasks`),
  createTask: (id, data) => api.post(`/incidents/${id}/tasks`, data),
  updateTask: (incidentId, taskId, data) => api.put(`/incidents/${incidentId}/tasks/${taskId}`, data),
  deleteTask: (incidentId, taskId) => api.delete(`/incidents/${incidentId}/tasks/${taskId}`),
}

export const programAPI = {
  getAll: () => api.get('/programs'),
  getById: (id) => api.get(`/programs/${id}`),
  create: (data) => api.post('/programs', data),
  update: (id, data) => api.put(`/programs/${id}`, data),
  delete: (id) => api.delete(`/programs/${id}`),
  addStandard: (programId, standardId) => api.post(`/programs/${programId}/standards/${standardId}`),
  removeStandard: (programId, standardId) => api.delete(`/programs/${programId}/standards/${standardId}`),
  getStandards: (programId) => api.get(`/programs/${programId}/standards`),
}

export const standardAPI = {
  getAll: (activeOnly = true) => api.get(`/standards?activeOnly=${activeOnly}`),
  getById: (id) => api.get(`/standards/${id}`),
  create: (data) => api.post('/standards', data),
  update: (id, data) => api.put(`/standards/${id}`, data),
  delete: (id) => api.delete(`/standards/${id}`),
  activate: (id) => api.post(`/standards/${id}/activate`),
  deactivate: (id) => api.post(`/standards/${id}/deactivate`),
  addRequirement: (standardId, data) => api.post(`/standards/${standardId}/requirements`, data),
  updateRequirement: (standardId, requirementId, data) => api.put(`/standards/${standardId}/requirements/${requirementId}`, data),
  deleteRequirement: (standardId, requirementId) => api.delete(`/standards/${standardId}/requirements/${requirementId}`),
}

export const controlAPI = {
  getAll: () => api.get('/controls'),
  getById: (id) => api.get(`/controls/${id}`),
  create: (data) => api.post('/controls', data),
  update: (id, data) => api.put(`/controls/${id}`, data),
  delete: (id) => api.delete(`/controls/${id}`),
  getMappings: (id) => api.get(`/controls/${id}/mappings`),
  addMapping: (id, data) => api.post(`/controls/${id}/mappings`, data),
  deleteMapping: (controlId, mappingId) => api.delete(`/controls/${controlId}/mappings/${mappingId}`),
  getImplementations: (id) => api.get(`/controls/${id}/implementations`),
}

export const assessmentAPI = {
  getAll: () => api.get('/assessments'),
  getById: (id) => api.get(`/assessments/${id}`),
  create: (data) => api.post('/assessments', data),
  update: (id, data) => api.put(`/assessments/${id}`, data),
  updateItems: (id, items) => api.put(`/assessments/${id}/items`, items),
  getByProgram: (programId) => api.get(`/assessments/program/${programId}`),
  getByProgramAndStandard: (programId, standardId) => 
    api.get(`/assessments/program/${programId}/standard/${standardId}`),
  createException: (itemId, data) => api.post(`/assessments/items/${itemId}/exceptions`, data),
}

export const controlAssessmentAPI = {
  getAll: () => api.get('/assessments/controls'),
  getById: (id) => api.get(`/assessments/controls/${id}`),
  create: (data) => api.post('/assessments/controls', data),
  updateItem: (assessmentId, itemId, data) => 
    api.put(`/assessments/controls/${assessmentId}/items/${itemId}`, data),
}

export default api

