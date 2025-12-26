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
  
  // UC-Y1: Policy Lifecycle & User Acknowledgement
  submitForApproval: (versionId) => api.post(`/policies/versions/${versionId}/submit-for-approval`),
  publishPolicy: (data) => api.post('/policies/publish', data),
  acknowledgePolicy: (versionId, data) => api.post(`/policies/versions/${versionId}/acknowledge`, data),
  getPolicyAcknowledgements: (versionId) => api.get(`/policies/versions/${versionId}/acknowledgements`),
  getUserAcknowledgements: (userId) => api.get(`/policies/users/${userId}/acknowledgements`),
  getOverdueAcknowledgements: () => api.get('/policies/acknowledgements/overdue'),
  sendAcknowledgementReminders: () => api.post('/policies/acknowledgements/send-reminders'),
  retirePolicy: (policyId, reason) => api.post(`/policies/${policyId}/retire`, null, { params: { reason } }),
  
  // UC-Y2: Versioning & Change History
  createNewVersion: (policyId, data) => api.post(`/policies/${policyId}/versions`, data),
  getVersionDiff: (fromVersionId, toVersionId) => api.get(`/policies/versions/${fromVersionId}/diff/${toVersionId}`),
  getVersionHistory: (policyId) => api.get(`/policies/${policyId}/versions`),
  archiveOldVersion: (versionId) => api.post(`/policies/versions/${versionId}/archive`),
  
  // UC-Y3: Policy Review & Approval Workflow
  createOrUpdateReviewSchedule: (policyId, data) => api.post(`/policies/${policyId}/review-schedule`, data),
  getReviewSchedule: (policyId) => api.get(`/policies/${policyId}/review-schedule`),
  getPoliciesDueForReview: () => api.get('/policies/reviews/due'),
  submitReview: (policyId, data) => api.post(`/policies/${policyId}/submit-review`, data),
  makeApprovalDecision: (versionId, data) => api.post(`/policies/versions/${versionId}/approval`, data),
  getApprovalHistory: (versionId) => api.get(`/policies/versions/${versionId}/approval-history`),
  getPendingApprovals: (approverId) => api.get(`/policies/approvals/pending/${approverId}`),
  
  // UC-Y4: Publish Policies to End Users
  createAudienceRule: (versionId, data) => api.post(`/policies/versions/${versionId}/audience-rules`, data),
  updateAudienceRule: (ruleId, data) => api.put(`/policies/audience-rules/${ruleId}`, data),
  deleteAudienceRule: (ruleId) => api.delete(`/policies/audience-rules/${ruleId}`),
  getAudienceRules: (versionId) => api.get(`/policies/versions/${versionId}/audience-rules`),
  getPublishedPoliciesForUser: (userId) => api.get(`/policies/users/${userId}/published`),
  unpublishPolicy: (versionId) => api.post(`/policies/versions/${versionId}/unpublish`),
  
  // UC-Y5: Policy Acknowledgement / Awareness
  getPoliciesRequiringAcknowledgement: (userId) => api.get(`/policies/users/${userId}/requiring-acknowledgement`),
  getAcknowledgementStatus: (versionId, userId) => api.get(`/policies/versions/${versionId}/acknowledgement-status/${userId}`),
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
  
  // UC-U1: Lock/Unlock Audit
  lockAudit: (id) => api.post(`/audits/${id}/lock`),
  unlockAudit: (id) => api.post(`/audits/${id}/unlock`),
  
  // UC-U1: Audit Control Management
  addControlToAudit: (auditId, controlId, testObjective) => 
    api.post(`/audits/${auditId}/controls/${controlId}`, null, { params: { testObjective } }),
  removeControlFromAudit: (auditId, controlId) => 
    api.delete(`/audits/${auditId}/controls/${controlId}`),
  getAuditControls: (auditId) => api.get(`/audits/${auditId}/controls`),
  
  // UC-U2: Audit Engagement Management
  createEngagement: (data) => api.post('/audits/engagements', data),
  updateEngagement: (id, data) => api.put(`/audits/engagements/${id}`, data),
  getEngagement: (id) => api.get(`/audits/engagements/${id}`),
  getAllEngagements: () => api.get('/audits/engagements'),
  deleteEngagement: (id) => api.delete(`/audits/engagements/${id}`),
  
  // UC-U3: Audit Test Management
  createTest: (auditControlId, data) => api.post(`/audits/controls/${auditControlId}/tests`, data),
  updateTest: (testId, data) => api.put(`/audits/tests/${testId}`, data),
  deleteTest: (testId) => api.delete(`/audits/tests/${testId}`),
  getTestsByAuditControl: (auditControlId) => api.get(`/audits/controls/${auditControlId}/tests`),
  getTestsByAudit: (auditId) => api.get(`/audits/${auditId}/tests`),
  
  // UC-U4: Action Item Management
  createActionItem: (findingId, data) => api.post(`/audits/findings/${findingId}/actions`, data),
  updateActionItem: (actionId, data) => api.put(`/audits/actions/${actionId}`, data),
  updateActionStatus: (actionId, status, progressPercentage, notes) => 
    api.put(`/audits/actions/${actionId}/status`, null, { 
      params: { status, progressPercentage, notes } 
    }),
  verifyActionItem: (actionId) => api.post(`/audits/actions/${actionId}/verify`),
  deleteActionItem: (actionId) => api.delete(`/audits/actions/${actionId}`),
  getActionItemsByFinding: (findingId) => api.get(`/audits/findings/${findingId}/actions`),
  getActionItemsByAudit: (auditId) => api.get(`/audits/${auditId}/actions`),
  getOverdueActionItems: () => api.get('/audits/actions/overdue'),
  getActionStatusHistory: (actionId) => api.get(`/audits/actions/${actionId}/status-history`),
  
  // UC-U5: Audit Report Generation
  generateReport: (auditId, data) => api.post(`/audits/${auditId}/reports`, data),
  getReport: (reportId) => api.get(`/audits/reports/${reportId}`),
  getReportsByAudit: (auditId) => api.get(`/audits/${auditId}/reports`),
  publishReport: (reportId) => api.post(`/audits/reports/${reportId}/publish`),
  downloadReportArtifact: (reportId) => api.get(`/audits/reports/${reportId}/download`, { responseType: 'blob' }),
  
  // UC-U1: Scope Change Approval Workflow
  requestScopeChange: (auditId, data) => api.post(`/audits/${auditId}/scope-changes`, data),
  approveScopeChange: (scopeChangeId, data) => api.post(`/audits/scope-changes/${scopeChangeId}/approve`, data),
  getScopeChanges: (auditId) => api.get(`/audits/${auditId}/scope-changes`),
  getPendingScopeChanges: (approverId) => api.get(`/audits/scope-changes/pending`, { params: { approverId } }),
  
  // UC-U1: Reopen Audit Functionality
  reopenAudit: (id, reason) => api.post(`/audits/${id}/reopen`, null, { params: { reason } }),
  
  // UC-U3: Evidence Validation
  validateEvidence: (evidenceId, fileSize, fileType, fileName) => 
    api.post(`/audits/evidence/${evidenceId}/validate`, null, { 
      params: { fileSize, fileType, fileName } 
    }),
  
  // UC-U4: Automated Overdue Alerts
  generateOverdueAlerts: () => api.post('/audits/actions/alerts/generate'),
  getActionItemAlerts: (actionItemId) => api.get(`/audits/actions/${actionItemId}/alerts`),
  acknowledgeAlert: (alertId) => api.post(`/audits/alerts/${alertId}/acknowledge`),
  resolveAlert: (alertId, resolutionNotes) => 
    api.post(`/audits/alerts/${alertId}/resolve`, null, { params: { resolutionNotes } }),
  
  // UC-U5: Report Template Customization
  createReportTemplate: (data) => api.post('/audits/report-templates', data),
  updateReportTemplate: (templateId, data) => api.put(`/audits/report-templates/${templateId}`, data),
  getReportTemplates: (reportType) => api.get('/audits/report-templates', { params: { reportType } }),
  getDefaultTemplate: (reportType) => api.get('/audits/report-templates/default', { params: { reportType } }),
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
  
  // UC-I2: Incident Workflow & Status
  updateStatus: (id, data) => api.post(`/incidents/${id}/status`, data),
  getStatusHistory: (id) => api.get(`/incidents/${id}/status-history`),
  reopenIncident: (id, reason) => api.post(`/incidents/${id}/reopen`, null, { params: { reason } }),
  
  // UC-I3: Root Cause & Lessons Learned
  createRootCauseRecord: (id, data) => api.post(`/incidents/${id}/root-cause`, data),
  updateRootCauseRecord: (recordId, data) => api.put(`/incidents/root-cause/${recordId}`, data),
  getRootCauseRecord: (id) => api.get(`/incidents/${id}/root-cause`),
  createLessonLearned: (id, data) => api.post(`/incidents/${id}/lessons-learned`, data),
  updateLessonLearned: (lessonId, data) => api.put(`/incidents/lessons-learned/${lessonId}`, data),
  deleteLessonLearned: (lessonId) => api.delete(`/incidents/lessons-learned/${lessonId}`),
  getLessonsLearned: (id) => api.get(`/incidents/${id}/lessons-learned`),
  
  // UC-I4: Exceptions Lifecycle with Incident Context
  linkExceptionToIncident: (id, data) => api.post(`/incidents/${id}/exceptions`, data),
  unlinkExceptionFromIncident: (linkId) => api.delete(`/incidents/exceptions/${linkId}`),
  getIncidentExceptions: (id) => api.get(`/incidents/${id}/exceptions`),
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

export const assetAPI = {
  // UC-S1: Asset Classifications
  getAllClassifications: () => api.get('/assets/classifications'),
  getClassification: (id) => api.get(`/assets/classifications/${id}`),
  createClassification: (data) => api.post('/assets/classifications', data),
  updateClassification: (id, data) => api.put(`/assets/classifications/${id}`, data),
  deleteClassification: (id) => api.delete(`/assets/classifications/${id}`),
  
  // UC-S1: Assets
  getAll: () => api.get('/assets'),
  getById: (id) => api.get(`/assets/${id}`),
  create: (data) => api.post('/assets', data),
  update: (id, data) => api.put(`/assets/${id}`, data),
  delete: (id) => api.delete(`/assets/${id}`),
  search: (q) => api.get('/assets/search', { params: { q } }),
  getByOwner: (ownerId) => api.get(`/assets/owner/${ownerId}`),
  getByClassification: (classificationId) => api.get(`/assets/classification/${classificationId}`),
  getByBusinessUnit: (businessUnit) => api.get(`/assets/business-unit/${businessUnit}`),
  retireAsset: (id, reason) => api.post(`/assets/${id}/retire`, null, { params: { reason } }),
  
  // UC-S2: Data Flows
  getAllDataFlows: () => api.get('/assets/data-flows'),
  getDataFlow: (id) => api.get(`/assets/data-flows/${id}`),
  createDataFlow: (data) => api.post('/assets/data-flows', data),
  updateDataFlow: (id, data) => api.put(`/assets/data-flows/${id}`, data),
  deleteDataFlow: (id) => api.delete(`/assets/data-flows/${id}`),
  searchDataFlows: (q) => api.get('/assets/data-flows/search', { params: { q } }),
  getDataFlowsRequiringReview: () => api.get('/assets/data-flows/requiring-review'),
  
  // UC-S2: Data Flow Nodes
  getNodesByFlow: (dataFlowId) => api.get(`/assets/data-flows/${dataFlowId}/nodes`),
  addNodeToFlow: (dataFlowId, data) => api.post(`/assets/data-flows/${dataFlowId}/nodes`, data),
  updateNode: (nodeId, data) => api.put(`/assets/data-flows/nodes/${nodeId}`, data),
  deleteNode: (nodeId) => api.delete(`/assets/data-flows/nodes/${nodeId}`),
  
  // UC-S2: Processors
  getProcessorsByFlow: (dataFlowId) => api.get(`/assets/data-flows/${dataFlowId}/processors`),
  addProcessorToFlow: (dataFlowId, data) => api.post(`/assets/data-flows/${dataFlowId}/processors`, data),
  updateProcessor: (processorId, data) => api.put(`/assets/data-flows/processors/${processorId}`, data),
  deleteProcessor: (processorId) => api.delete(`/assets/data-flows/processors/${processorId}`),
  
  // UC-S3: Asset Links
  getLinksByAsset: (assetId) => api.get(`/assets/${assetId}/links`),
  getLinksByEntity: (linkType, linkedEntityId) => api.get('/assets/links', { params: { linkType, linkedEntityId } }),
  getLinksByAssetAndType: (assetId, linkType) => api.get(`/assets/${assetId}/links/${linkType}`),
  createAssetLink: (data) => api.post('/assets/links', data),
  updateAssetLink: (id, data) => api.put(`/assets/links/${id}`, data),
  deleteAssetLink: (id) => api.delete(`/assets/links/${id}`),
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

export const projectAPI = {
  // UC-J1: Projects
  getAll: () => api.get('/projects'),
  getById: (id) => api.get(`/projects/${id}`),
  create: (data) => api.post('/projects', data),
  update: (id, data) => api.put(`/projects/${id}`, data),
  delete: (id) => api.delete(`/projects/${id}`),
  search: (q) => api.get('/projects/search', { params: { q } }),
  getByOwner: (ownerId) => api.get(`/projects/owner/${ownerId}`),
  getByStatus: (status) => api.get(`/projects/status/${status}`),
  getOverdue: () => api.get('/projects/overdue'),
  getTemplates: () => api.get('/projects/templates'),
  createFromTemplate: (templateId, data) => api.post(`/projects/templates/${templateId}/create`, data),
  
  // UC-J1: Project Links
  getLinksByProject: (projectId) => api.get(`/projects/${projectId}/links`),
  getLinksByEntity: (linkType, linkedEntityId) => api.get('/projects/links', { params: { linkType, linkedEntityId } }),
  createLink: (projectId, data) => api.post(`/projects/${projectId}/links`, data),
  updateLink: (id, data) => api.put(`/projects/links/${id}`, data),
  deleteLink: (id) => api.delete(`/projects/links/${id}`),
  
  // UC-J2: Tasks
  getTasksByProject: (projectId) => api.get(`/projects/${projectId}/tasks`),
  getTasksByAssignee: (assigneeId) => api.get(`/projects/tasks/assignee/${assigneeId}`),
  getOverdueTasks: () => api.get('/projects/tasks/overdue'),
  getTasksByProjectAndStatus: (projectId, status) => api.get(`/projects/${projectId}/tasks/status/${status}`),
  createTask: (projectId, data) => api.post(`/projects/${projectId}/tasks`, data),
  updateTask: (taskId, data) => api.put(`/projects/tasks/${taskId}`, data),
  updateTaskStatus: (taskId, data) => api.put(`/projects/tasks/${taskId}/status`, data),
  deleteTask: (taskId) => api.delete(`/projects/tasks/${taskId}`),
  getTaskStatusHistory: (taskId) => api.get(`/projects/tasks/${taskId}/status-history`),
  
  // UC-J2: Milestones
  getMilestonesByProject: (projectId) => api.get(`/projects/${projectId}/milestones`),
  createMilestone: (projectId, data) => api.post(`/projects/${projectId}/milestones`, data),
  updateMilestone: (milestoneId, data) => api.put(`/projects/milestones/${milestoneId}`, data),
  completeMilestone: (milestoneId) => api.post(`/projects/milestones/${milestoneId}/complete`),
  deleteMilestone: (milestoneId) => api.delete(`/projects/milestones/${milestoneId}`),
}

// UC-D1: Dashboard Layouts & Widgets
export const dashboardLayoutAPI = {
  getAllLayouts: () => api.get('/dashboard/layouts'),
  getLayout: (id) => api.get(`/dashboard/layouts/${id}`),
  getLayoutForRole: (roleName) => api.get(`/dashboard/layouts/role/${roleName}`),
  createLayout: (data) => api.post('/dashboard/layouts', data),
  updateLayout: (id, data) => api.put(`/dashboard/layouts/${id}`, data),
  deleteLayout: (id) => api.delete(`/dashboard/layouts/${id}`),
  getAllWidgets: () => api.get('/dashboard/layouts/widgets'),
  getWidget: (id) => api.get(`/dashboard/layouts/widgets/${id}`),
  createWidget: (data) => api.post('/dashboard/layouts/widgets', data),
  updateWidget: (id, data) => api.put(`/dashboard/layouts/widgets/${id}`, data),
  deleteWidget: (id) => api.delete(`/dashboard/layouts/widgets/${id}`),
  getKPIValues: (kpiNames) => api.get('/dashboard/layouts/kpis', { params: { kpiNames } }),
  getKPIValue: (kpiName) => api.get(`/dashboard/layouts/kpis/${kpiName}`),
}

// UC-X1: Import/Export
export const importExportAPI = {
  createImportJob: (file, request) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('request', new Blob([JSON.stringify(request)], { type: 'application/json' }))
    return api.post('/import-export/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  getImportJob: (id) => api.get(`/import-export/import/${id}`),
  getAllImportJobs: () => api.get('/import-export/import'),
  startImport: (id) => api.post(`/import-export/import/${id}/start`),
  cancelImport: (id) => api.post(`/import-export/import/${id}/cancel`),
  rollbackImport: (id) => api.post(`/import-export/import/${id}/rollback`),
  getImportErrors: (id) => api.get(`/import-export/import/${id}/errors`),
  exportData: (entityType, format = 'CSV') => api.get('/import-export/export', { params: { entityType, format } }),
}

// UC-X2: Integrations
export const integrationAPI = {
  getAll: () => api.get('/integrations'),
  getById: (id) => api.get(`/integrations/${id}`),
  create: (data) => api.post('/integrations', data),
  update: (id, data) => api.put(`/integrations/${id}`, data),
  delete: (id) => api.delete(`/integrations/${id}`),
  activate: (id) => api.post(`/integrations/${id}/activate`),
  deactivate: (id) => api.post(`/integrations/${id}/deactivate`),
  createApiToken: (integrationId, data) => api.post(`/integrations/${integrationId}/tokens`, data),
  updateApiToken: (tokenId, data) => api.put(`/integrations/tokens/${tokenId}`, data),
  getApiTokens: (integrationId) => api.get(`/integrations/${integrationId}/tokens`),
  deleteApiToken: (tokenId) => api.delete(`/integrations/tokens/${tokenId}`),
  triggerSync: (integrationId, syncType, entityType) => 
    api.post(`/integrations/${integrationId}/sync`, null, { params: { syncType, entityType } }),
  getSyncJobs: (integrationId) => api.get(`/integrations/${integrationId}/sync-jobs`),
  getSyncJob: (jobId) => api.get(`/integrations/sync-jobs/${jobId}`),
  processWebhook: (integrationId, eventType, payload) => 
    api.post(`/integrations/${integrationId}/webhooks`, payload, { params: { eventType } }),
  getWebhookEvents: (integrationId) => api.get(`/integrations/${integrationId}/webhooks`),
}

// UC-Z1: System Settings
export const systemSettingsAPI = {
  getAll: () => api.get('/system/settings'),
  getByKey: (key) => api.get(`/system/settings/${key}`),
  getByCategory: (category) => api.get(`/system/settings/category/${category}`),
  create: (data) => api.post('/system/settings', data),
  update: (key, data) => api.put(`/system/settings/${key}`, data),
  delete: (key) => api.delete(`/system/settings/${key}`),
  getChangeLogs: (key) => api.get(`/system/settings/${key}/change-logs`),
  getChangeLogsByDateRange: (fromDate, toDate) => 
    api.get('/system/settings/change-logs', { params: { fromDate, toDate } }),
}

export default api

