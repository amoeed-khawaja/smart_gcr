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
  updateResidualAssessment: (id, likelihood, impact) => 
    api.patch(`/risks/${id}/residual-assessment`, null, { params: { likelihood, impact } }),
  // UC-R5: Record residual assessment with full workflow
  recordResidualAssessment: (id, data) => 
    api.post(`/risks/${id}/residual-assessment/record`, data),
  updateStatus: (id, status) => 
    api.patch(`/risks/${id}/status`, null, { params: { status } }),
  updateTreatment: (id, plan, dueDate, status) => 
    api.patch(`/risks/${id}/treatment`, null, { params: { plan, dueDate, status } }),
  // UC-R1: Enhanced lifecycle methods
  selectTreatment: (id, treatmentType, plan, dueDate, justification) => 
    api.post(`/risks/${id}/treatment/select`, null, { 
      params: { treatmentType, plan, dueDate, justification } 
    }),
  addMitigation: (id, data) => api.post(`/risks/${id}/mitigations`, data),
  removeMitigation: (riskId, mitigationId) => api.delete(`/risks/${riskId}/mitigations/${mitigationId}`),
  getMitigations: (id) => api.get(`/risks/${id}/mitigations`),
  // UC-R4: Search available implementations for mitigation
  searchAvailableImplementations: (query, controlId) => 
    api.get('/risks/mitigations/available-implementations', { 
      params: { query, controlId } 
    }),
  // UC-R6: Risk Treatment & Approval
  createTreatmentDecision: (riskId, data) => 
    api.post(`/risks/${riskId}/treatment/decision`, data),
  getCurrentTreatmentDecision: (riskId) => 
    api.get(`/risks/${riskId}/treatment/decision/current`),
  getTreatmentDecisionHistory: (riskId) => 
    api.get(`/risks/${riskId}/treatment/decision/history`),
  submitTreatmentForApproval: (riskId, decisionId, data, requestedById) => 
    api.post(`/risks/${riskId}/treatment/approval/submit`, data, { 
      params: { decisionId, requestedById } 
    }),
  makeTreatmentApprovalDecision: (approvalId, data, approverId) => 
    api.post(`/risks/treatment/approvals/${approvalId}/decide`, data, { 
      params: { approverId } 
    }),
  getPendingTreatmentApprovals: (approverId) => 
    api.get('/risks/treatment/approvals/pending', { params: { approverId } }),
  getCurrentTreatmentApproval: (riskId) => 
    api.get(`/risks/${riskId}/treatment/approval/current`),
  getTreatmentApprovalHistory: (riskId) => 
    api.get(`/risks/${riskId}/treatment/approval/history`),
  // UC-R7: Risk Review & Heatmap
  getFilteredHeatmap: (config) => 
    api.post('/risk/reports/heatmap/filtered', config),
  getRisksDueForReview: () => 
    api.get('/risks/reviews/due'),
  getCategories: () => api.get('/risks/categories'),
  createCategory: (data) => api.post('/risks/categories', data),
  // Review endpoints (if not already in riskReviewAPI)
  getReviews: (id) => api.get(`/risks/${id}/reviews`),
  createReview: (id, data) => api.post(`/risks/${id}/reviews`, data),
  // UC-R2: Risk Register Management
  closeRisk: (id, rationale) => api.post(`/risks/${id}/close`, null, { params: { rationale } }),
  archiveRisk: (id) => api.post(`/risks/${id}/archive`),
  unarchiveRisk: (id) => api.post(`/risks/${id}/unarchive`),
  addLink: (id, data) => api.post(`/risks/${id}/links`, data),
  removeLink: (riskId, linkId) => api.delete(`/risks/${riskId}/links/${linkId}`),
  getLinks: (id) => api.get(`/risks/${id}/links`),
  // UC-R3: Risk Assessment
  recordInherentAssessment: (riskId, likelihood, impact, notes, assessedById) => 
    api.post(`/risks/assessments/${riskId}/inherent`, null, { 
      params: { likelihood, impact, notes, assessedById } 
    }),
  // UC-R5: Record residual assessment
  recordResidualAssessment: (riskId, likelihood, impact, notes, assessedById) => 
    api.post(`/risks/assessments/${riskId}/residual`, null, { 
      params: { likelihood, impact, notes, assessedById } 
    }),
  getAssessmentHistory: (riskId, type) => 
    api.get(`/risks/assessments/${riskId}/history`, { params: { type } }),
  getActiveMatrixConfig: () => api.get('/risks/assessments/matrix-config/active'),
  createMatrixConfig: (config) => api.post('/risks/assessments/matrix-config', config),
  updateMatrixConfig: (id, config) => api.put(`/risks/assessments/matrix-config/${id}`, config),
  setActiveMatrixConfig: (id) => api.post(`/risks/assessments/matrix-config/${id}/activate`),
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
  // Cross-mapping (UC-P4)
  createCrossMapping: (programId, data) => api.post(`/programs/${programId}/cross-mappings`, data),
  updateCrossMapping: (programId, mappingId, data) => api.put(`/programs/${programId}/cross-mappings/${mappingId}`, data),
  deleteCrossMapping: (programId, mappingId) => api.delete(`/programs/${programId}/cross-mappings/${mappingId}`),
  getCrossMappings: (programId) => api.get(`/programs/${programId}/cross-mappings`),
  findOverlappingRequirements: (programId) => api.get(`/programs/${programId}/cross-mappings/overlaps`),
  getCrossMappingsByRequirement: (programId, requirementId) => api.get(`/programs/${programId}/cross-mappings/requirement/${requirementId}`),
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
  // Import (UC-P3)
  validateImport: (file, fieldMapping) => {
    const formData = new FormData()
    formData.append('file', file)
    if (fieldMapping) {
      formData.append('fieldMapping', JSON.stringify(fieldMapping))
    }
    return api.post('/standards/import/validate', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  executeImport: (file, options) => {
    const formData = new FormData()
    formData.append('file', file)
    if (options.dryRun !== undefined) {
      formData.append('dryRun', options.dryRun)
    }
    if (options.description) {
      formData.append('description', options.description)
    }
    if (options.fieldMapping) {
      formData.append('fieldMapping', JSON.stringify(options.fieldMapping))
    }
    if (options.importOptions) {
      formData.append('options', JSON.stringify(options.importOptions))
    }
    return api.post('/standards/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  getImportJob: (jobId) => api.get(`/standards/import/${jobId}`),
  cancelImport: (jobId) => api.post(`/standards/import/${jobId}/cancel`),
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
  // Implementations (UC-C2, UC-C3)
  getImplementations: (id) => api.get(`/controls/${id}/implementations`),
  getImplementation: (controlId, implId) => api.get(`/controls/${controlId}/implementations/${implId}`),
  createImplementation: (controlId, data) => api.post(`/controls/${controlId}/implementations`, data),
  updateImplementation: (controlId, implId, data) => api.put(`/controls/${controlId}/implementations/${implId}`, data),
  deleteImplementation: (controlId, implId) => api.delete(`/controls/${controlId}/implementations/${implId}`),
  retireImplementation: (controlId, implId, reason) => api.post(`/controls/${controlId}/implementations/${implId}/retire`, null, { params: { reason } }),
  // Approval Workflow (UC-C4)
  submitControlForApproval: (controlId, data, requestedById) => 
    api.post(`/controls/${controlId}/approvals/submit`, data, { params: { requestedById } }),
  submitImplementationForApproval: (controlId, implId, data, requestedById) => 
    api.post(`/controls/${controlId}/implementations/${implId}/approvals/submit`, data, { params: { requestedById } }),
  makeApprovalDecision: (approvalId, data, approverId) => 
    api.post(`/controls/approvals/${approvalId}/decide`, data, { params: { approverId } }),
  getPendingApprovals: (approverId) => api.get(`/controls/approvals/pending`, { params: { approverId } }),
  getControlApprovalHistory: (controlId) => api.get(`/controls/${controlId}/approvals/history`),
  getImplementationApprovalHistory: (controlId, implId) => api.get(`/controls/${controlId}/implementations/${implId}/approvals/history`),
  getCurrentControlApproval: (controlId) => api.get(`/controls/${controlId}/approvals/current`),
  getCurrentImplementationApproval: (controlId, implId) => api.get(`/controls/${controlId}/implementations/${implId}/approvals/current`),
  // Lifecycle Management (UC-C1)
  updateStatus: (id, status) => api.patch(`/controls/${id}/status`, null, { params: { status } }),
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
  // UC-M1: Finalize and reopen assessment
  finalizeAssessment: (id) => api.post(`/assessments/${id}/finalize`),
  reopenAssessment: (id) => api.post(`/assessments/${id}/reopen`),
  // UC-M1: Get compliance summary report
  getComplianceSummary: (id) => api.get(`/assessments/${id}/summary`),
  // UC-M2: Bulk update and status history
  bulkUpdateItems: (id, data) => api.post(`/assessments/${id}/items/bulk-update`, data),
  getStatusHistory: (itemId) => api.get(`/assessments/items/${itemId}/status-history`),
}

export const controlAssessmentAPI = {
  getAll: () => api.get('/assessments/controls'),
  getById: (id) => api.get(`/assessments/controls/${id}`),
  create: (data) => api.post('/assessments/controls', data),
  updateItem: (assessmentId, itemId, data) => 
    api.put(`/assessments/controls/${assessmentId}/items/${itemId}`, data),
}

export default api

