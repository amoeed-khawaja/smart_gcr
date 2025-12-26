import { useState, useEffect } from 'react'
import { 
  Plus, Edit, Trash2, Search, FileText, Eye, Lock, Unlock, 
  Shield, TestTube, CheckCircle, AlertCircle, Clock, Download,
  X, Settings, Users, Calendar, Target, TrendingUp, FileCheck
} from 'lucide-react'
import { auditAPI, controlAPI, programAPI, standardAPI, userAPI } from '../services/api'

const AuditManagement = () => {
  const [audits, setAudits] = useState([])
  const [engagements, setEngagements] = useState([])
  const [controls, setControls] = useState([])
  const [programs, setPrograms] = useState([])
  const [standards, setStandards] = useState([])
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [activeTab, setActiveTab] = useState('audits') // 'audits', 'engagements', 'reports'
  const [detailTab, setDetailTab] = useState('overview') // 'overview', 'controls', 'tests', 'findings', 'actions'
  const [selectedAudit, setSelectedAudit] = useState(null)
  const [selectedEngagement, setSelectedEngagement] = useState(null)
  const [auditControls, setAuditControls] = useState([])
  const [auditTests, setAuditTests] = useState([])
  const [findings, setFindings] = useState([])
  const [actionItems, setActionItems] = useState([])
  const [reports, setReports] = useState([])
  const [searchTerm, setSearchTerm] = useState('')
  
  // New state for enhancements
  const [scopeChanges, setScopeChanges] = useState([])
  const [pendingScopeChanges, setPendingScopeChanges] = useState([])
  const [actionItemAlerts, setActionItemAlerts] = useState([])
  const [reportTemplates, setReportTemplates] = useState([])
  
  // Modal states
  const [showAuditModal, setShowAuditModal] = useState(false)
  const [showEngagementModal, setShowEngagementModal] = useState(false)
  const [showControlModal, setShowControlModal] = useState(false)
  const [showTestModal, setShowTestModal] = useState(false)
  const [showFindingModal, setShowFindingModal] = useState(false)
  const [showActionModal, setShowActionModal] = useState(false)
  const [showReportModal, setShowReportModal] = useState(false)
  const [showDetailsModal, setShowDetailsModal] = useState(false)
  const [showScopeChangeModal, setShowScopeChangeModal] = useState(false)
  const [showReopenModal, setShowReopenModal] = useState(false)
  const [showAlertModal, setShowAlertModal] = useState(false)
  const [showTemplateModal, setShowTemplateModal] = useState(false)
  
  const [editingAudit, setEditingAudit] = useState(null)
  const [editingEngagement, setEditingEngagement] = useState(null)
  const [selectedControlId, setSelectedControlId] = useState(null)
  const [selectedTestId, setSelectedTestId] = useState(null)
  const [selectedFindingId, setSelectedFindingId] = useState(null)
  
  const [formData, setFormData] = useState({
    code: '',
    title: '',
    description: '',
    type: 'INTERNAL',
    status: 'PLANNED',
    scope: '',
    objectives: '',
    criteria: '',
    standard: '',
    plannedStartDate: '',
    plannedEndDate: '',
    leadAuditorId: null,
    auditeeOwnerId: null,
    teamMemberIds: [],
    engagementId: null,
  })
  
  const [engagementFormData, setEngagementFormData] = useState({
    name: '',
    description: '',
    programId: null,
    standardId: null,
    scopeDescription: '',
    ownerId: null,
    plannedStartDate: '',
    plannedEndDate: '',
    teamMemberIds: [],
    controlIds: [],
  })
  
  const [testFormData, setTestFormData] = useState({
    testName: '',
    testProcedure: '',
    sampleSize: '',
    testResult: 'PASS',
    testResultDetails: '',
    evidence: '',
    evidenceUnavailable: false,
    followUpNotes: '',
  })
  
  const [findingFormData, setFindingFormData] = useState({
    referenceCode: '',
    clauseRef: '',
    type: 'MINOR',
    severity: 'MEDIUM',
    status: 'OPEN',
    statement: '',
    rootCause: '',
    correctiveAction: '',
    correctiveActionPlan: '',
    recommendation: '',
    targetClosureDate: '',
    controlId: null,
    auditTestId: null,
  })
  
  const [actionFormData, setActionFormData] = useState({
    title: '',
    description: '',
    ownerId: null,
    dueDate: '',
    progressPercentage: 0,
    progressNotes: '',
    projectReference: '',
    requiresVerification: false,
  })
  
  const [reportFormData, setReportFormData] = useState({
    name: '',
    reportType: 'DETAILED',
    fileFormat: 'PDF',
  })
  
  const [scopeChangeFormData, setScopeChangeFormData] = useState({
    proposedScope: '',
    justification: '',
    approverId: null,
  })
  
  const [reopenFormData, setReopenFormData] = useState({
    reason: '',
  })
  
  const [templateFormData, setTemplateFormData] = useState({
    name: '',
    description: '',
    reportType: 'DETAILED',
    isDefault: false,
    isActive: true,
    templateContent: '',
    templateConfig: '',
    fileFormat: 'PDF',
  })
  
  const [selectedAlert, setSelectedAlert] = useState(null)
  const [selectedScopeChange, setSelectedScopeChange] = useState(null)

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    if (selectedAudit) {
      loadAuditDetails(selectedAudit.id)
    }
  }, [selectedAudit])

  const loadData = async () => {
    try {
      setLoading(true)
      await Promise.all([
        loadAudits(),
        loadEngagements(),
        loadControls(),
        loadPrograms(),
        loadStandards(),
        loadUsers(),
      ])
    } catch (err) {
      console.error('Failed to load data:', err)
      setError('Failed to load data. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const loadAudits = async () => {
    try {
      const response = await auditAPI.getAll()
      setAudits(response.data || [])
    } catch (err) {
      console.error('Failed to load audits:', err)
    }
  }

  const loadEngagements = async () => {
    try {
      const response = await auditAPI.getAllEngagements()
      setEngagements(response.data || [])
    } catch (err) {
      console.error('Failed to load engagements:', err)
    }
  }

  const loadControls = async () => {
    try {
      const response = await controlAPI.getAll()
      setControls(response.data || [])
    } catch (err) {
      console.error('Failed to load controls:', err)
    }
  }

  const loadPrograms = async () => {
    try {
      const response = await programAPI.getAll()
      setPrograms(response.data || [])
    } catch (err) {
      console.error('Failed to load programs:', err)
    }
  }

  const loadStandards = async () => {
    try {
      const response = await standardAPI.getAll()
      setStandards(response.data || [])
    } catch (err) {
      console.error('Failed to load standards:', err)
    }
  }

  const loadUsers = async () => {
    try {
      const response = await userAPI.getAll()
      setUsers(response.data || [])
    } catch (err) {
      console.error('Failed to load users:', err)
    }
  }

  const loadAuditDetails = async (auditId) => {
    try {
      const [controlsRes, testsRes, findingsRes, actionsRes, reportsRes] = await Promise.all([
        auditAPI.getAuditControls(auditId),
        auditAPI.getTestsByAudit(auditId),
        auditAPI.getFindings(auditId),
        auditAPI.getActionItemsByAudit(auditId),
        auditAPI.getReportsByAudit(auditId),
      ])
      setAuditControls(controlsRes.data || [])
      setAuditTests(testsRes.data || [])
      setFindings(findingsRes.data || [])
      setActionItems(actionsRes.data || [])
      setReports(reportsRes.data || [])
    } catch (err) {
      console.error('Failed to load audit details:', err)
    }
  }

  const handleCreateAudit = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.create(formData)
      setShowAuditModal(false)
      resetAuditForm()
      loadAudits()
    } catch (err) {
      console.error('Failed to create audit:', err)
      alert('Failed to create audit. Please try again.')
    }
  }

  const handleCreateEngagement = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.createEngagement(engagementFormData)
      setShowEngagementModal(false)
      resetEngagementForm()
      loadEngagements()
    } catch (err) {
      console.error('Failed to create engagement:', err)
      alert('Failed to create engagement. Please try again.')
    }
  }

  const handleAddControl = async (auditId, controlId, testObjective) => {
    try {
      await auditAPI.addControlToAudit(auditId, controlId, testObjective)
      loadAuditDetails(auditId)
      setShowControlModal(false)
    } catch (err) {
      console.error('Failed to add control:', err)
      alert('Failed to add control. Please try again.')
    }
  }

  const handleCreateTest = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.createTest(selectedControlId, testFormData)
      setShowTestModal(false)
      resetTestForm()
      if (selectedAudit) loadAuditDetails(selectedAudit.id)
    } catch (err) {
      console.error('Failed to create test:', err)
      alert('Failed to create test. Please try again.')
    }
  }

  const handleCreateFinding = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.createFinding(selectedAudit.id, findingFormData)
      setShowFindingModal(false)
      resetFindingForm()
      loadAuditDetails(selectedAudit.id)
    } catch (err) {
      console.error('Failed to create finding:', err)
      alert('Failed to create finding. Please try again.')
    }
  }

  const handleCreateAction = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.createActionItem(selectedFindingId, actionFormData)
      setShowActionModal(false)
      resetActionForm()
      if (selectedAudit) loadAuditDetails(selectedAudit.id)
    } catch (err) {
      console.error('Failed to create action item:', err)
      alert('Failed to create action item. Please try again.')
    }
  }

  const handleGenerateReport = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.generateReport(selectedAudit.id, reportFormData)
      setShowReportModal(false)
      resetReportForm()
      loadAuditDetails(selectedAudit.id)
      alert('Report generation started. Check back in a few moments.')
    } catch (err) {
      console.error('Failed to generate report:', err)
      alert('Failed to generate report. Please try again.')
    }
  }

  const handleLockAudit = async (auditId) => {
    if (!window.confirm('Are you sure you want to lock this audit? Locked audits cannot be modified.')) return
    try {
      await auditAPI.lockAudit(auditId)
      loadAudits()
      if (selectedAudit?.id === auditId) {
        const response = await auditAPI.getById(auditId)
        setSelectedAudit(response.data)
      }
    } catch (err) {
      console.error('Failed to lock audit:', err)
      alert('Failed to lock audit. Please try again.')
    }
  }

  const handleUnlockAudit = async (auditId) => {
    if (!window.confirm('Are you sure you want to unlock this audit?')) return
    try {
      await auditAPI.unlockAudit(auditId)
      loadAudits()
      if (selectedAudit?.id === auditId) {
        const response = await auditAPI.getById(auditId)
        setSelectedAudit(response.data)
      }
    } catch (err) {
      console.error('Failed to unlock audit:', err)
      alert('Failed to unlock audit. Please try again.')
    }
  }

  // UC-U1: Scope Change Approval Workflow
  const handleRequestScopeChange = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.requestScopeChange(selectedAudit.id, scopeChangeFormData)
      setShowScopeChangeModal(false)
      setScopeChangeFormData({ proposedScope: '', justification: '', approverId: null })
      loadScopeChanges(selectedAudit.id)
      alert('Scope change request submitted successfully.')
    } catch (err) {
      console.error('Failed to request scope change:', err)
      alert(err.response?.data?.message || 'Failed to request scope change. Please try again.')
    }
  }

  const handleApproveScopeChange = async (scopeChangeId, decision, comments) => {
    try {
      await auditAPI.approveScopeChange(scopeChangeId, { decision, comments })
      loadScopeChanges(selectedAudit.id)
      loadPendingScopeChanges()
      alert(`Scope change ${decision.toLowerCase()}d successfully.`)
    } catch (err) {
      console.error('Failed to approve scope change:', err)
      alert(err.response?.data?.message || 'Failed to approve scope change. Please try again.')
    }
  }

  const loadScopeChanges = async (auditId) => {
    try {
      const response = await auditAPI.getScopeChanges(auditId)
      setScopeChanges(response.data || [])
    } catch (err) {
      console.error('Failed to load scope changes:', err)
    }
  }

  const loadPendingScopeChanges = async () => {
    try {
      const currentUserId = 1 // TODO: Get from auth context
      const response = await auditAPI.getPendingScopeChanges(currentUserId)
      setPendingScopeChanges(response.data || [])
    } catch (err) {
      console.error('Failed to load pending scope changes:', err)
    }
  }

  // UC-U1: Reopen Audit Functionality
  const handleReopenAudit = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.reopenAudit(selectedAudit.id, reopenFormData.reason)
      setShowReopenModal(false)
      setReopenFormData({ reason: '' })
      loadAudits()
      if (selectedAudit) {
        const response = await auditAPI.getById(selectedAudit.id)
        setSelectedAudit(response.data)
      }
      alert('Audit reopened successfully.')
    } catch (err) {
      console.error('Failed to reopen audit:', err)
      alert(err.response?.data?.message || 'Failed to reopen audit. Please try again.')
    }
  }

  // UC-U3: Evidence Validation
  const handleValidateEvidence = async (evidenceId, file) => {
    try {
      const fileSize = file.size
      const fileType = file.type
      const fileName = file.name
      
      const response = await auditAPI.validateEvidence(evidenceId, fileSize, fileType, fileName)
      
      if (response.data.validationStatus === 'VALID') {
        alert('Evidence validated successfully.')
      } else {
        alert(`Evidence validation failed: ${response.data.validationError}`)
      }
    } catch (err) {
      console.error('Failed to validate evidence:', err)
      alert('Failed to validate evidence. Please try again.')
    }
  }

  // UC-U4: Automated Overdue Alerts
  const handleGenerateAlerts = async () => {
    try {
      await auditAPI.generateOverdueAlerts()
      alert('Overdue alerts generated successfully.')
      if (selectedAudit) {
        loadActionItemAlerts()
      }
    } catch (err) {
      console.error('Failed to generate alerts:', err)
      alert('Failed to generate alerts. Please try again.')
    }
  }

  const loadActionItemAlerts = async () => {
    try {
      const allAlerts = []
      for (const item of actionItems) {
        const response = await auditAPI.getActionItemAlerts(item.id)
        allAlerts.push(...(response.data || []))
      }
      setActionItemAlerts(allAlerts)
    } catch (err) {
      console.error('Failed to load alerts:', err)
    }
  }

  const handleAcknowledgeAlert = async (alertId) => {
    try {
      await auditAPI.acknowledgeAlert(alertId)
      loadActionItemAlerts()
      alert('Alert acknowledged successfully.')
    } catch (err) {
      console.error('Failed to acknowledge alert:', err)
      alert('Failed to acknowledge alert. Please try again.')
    }
  }

  const handleResolveAlert = async (alertId, resolutionNotes) => {
    try {
      await auditAPI.resolveAlert(alertId, resolutionNotes)
      loadActionItemAlerts()
      alert('Alert resolved successfully.')
    } catch (err) {
      console.error('Failed to resolve alert:', err)
      alert('Failed to resolve alert. Please try again.')
    }
  }

  // UC-U5: Report Template Customization
  const handleCreateTemplate = async (e) => {
    e.preventDefault()
    try {
      await auditAPI.createReportTemplate(templateFormData)
      setShowTemplateModal(false)
      resetTemplateForm()
      loadReportTemplates(templateFormData.reportType)
      alert('Report template created successfully.')
    } catch (err) {
      console.error('Failed to create template:', err)
      alert('Failed to create template. Please try again.')
    }
  }

  const loadReportTemplates = async (reportType) => {
    try {
      const response = await auditAPI.getReportTemplates(reportType)
      setReportTemplates(response.data || [])
    } catch (err) {
      console.error('Failed to load templates:', err)
    }
  }

  const resetTemplateForm = () => {
    setTemplateFormData({
      name: '',
      description: '',
      reportType: 'DETAILED',
      isDefault: false,
      isActive: true,
      templateContent: '',
      templateConfig: '',
      fileFormat: 'PDF',
    })
  }

  const handleDownloadReport = async (reportId) => {
    try {
      const response = await auditAPI.downloadReportArtifact(reportId)
      const blob = new Blob([response.data], { type: 'application/pdf' })
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `audit-report-${reportId}.pdf`
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
    } catch (err) {
      console.error('Failed to download report:', err)
      alert('Failed to download report. Please try again.')
    }
  }

  const resetAuditForm = () => {
    setFormData({
      code: '',
      title: '',
      description: '',
      type: 'INTERNAL',
      status: 'PLANNED',
      scope: '',
      objectives: '',
      criteria: '',
      standard: '',
      plannedStartDate: '',
      plannedEndDate: '',
      leadAuditorId: null,
      auditeeOwnerId: null,
      teamMemberIds: [],
      engagementId: null,
    })
    setEditingAudit(null)
  }

  const resetEngagementForm = () => {
    setEngagementFormData({
      name: '',
      description: '',
      programId: null,
      standardId: null,
      scopeDescription: '',
      ownerId: null,
      plannedStartDate: '',
      plannedEndDate: '',
      teamMemberIds: [],
      controlIds: [],
    })
    setEditingEngagement(null)
  }

  const resetTestForm = () => {
    setTestFormData({
      testName: '',
      testProcedure: '',
      sampleSize: '',
      testResult: 'PASS',
      testResultDetails: '',
      evidence: '',
      evidenceUnavailable: false,
      followUpNotes: '',
    })
    setSelectedControlId(null)
  }

  const resetFindingForm = () => {
    setFindingFormData({
      referenceCode: '',
      clauseRef: '',
      type: 'MINOR',
      severity: 'MEDIUM',
      status: 'OPEN',
      statement: '',
      rootCause: '',
      correctiveAction: '',
      correctiveActionPlan: '',
      recommendation: '',
      targetClosureDate: '',
      controlId: null,
      auditTestId: null,
    })
  }

  const resetActionForm = () => {
    setActionFormData({
      title: '',
      description: '',
      ownerId: null,
      dueDate: '',
      progressPercentage: 0,
      progressNotes: '',
      projectReference: '',
      requiresVerification: false,
    })
    setSelectedFindingId(null)
  }

  const resetReportForm = () => {
    setReportFormData({
      name: '',
      reportType: 'DETAILED',
      fileFormat: 'PDF',
    })
  }

  const getStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'COMPLETED' || s === 'CLOSED' || s === 'PUBLISHED') return 'bg-green-100 text-green-800'
    if (s === 'IN_PROGRESS' || s === 'OPEN') return 'bg-yellow-100 text-yellow-800'
    if (s === 'PLANNED' || s === 'DRAFT') return 'bg-blue-100 text-blue-800'
    if (s === 'FAILED' || s === 'OVERDUE') return 'bg-red-100 text-red-800'
    return 'bg-gray-100 text-gray-800'
  }

  const getSeverityColor = (severity) => {
    const s = severity?.toUpperCase()
    if (s === 'CRITICAL') return 'bg-red-100 text-red-800'
    if (s === 'HIGH') return 'bg-orange-100 text-orange-800'
    if (s === 'MEDIUM') return 'bg-yellow-100 text-yellow-800'
    if (s === 'LOW') return 'bg-blue-100 text-blue-800'
    return 'bg-gray-100 text-gray-800'
  }

  const filteredAudits = audits.filter(audit =>
    audit.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    audit.code?.toLowerCase().includes(searchTerm.toLowerCase())
  )

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Audit Management</h1>
        <div className="flex gap-2">
          {activeTab === 'audits' && (
            <button
              onClick={() => {
                resetAuditForm()
                setShowAuditModal(true)
              }}
              className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
            >
              <Plus size={20} />
              New Audit
            </button>
          )}
          {activeTab === 'engagements' && (
            <button
              onClick={() => {
                resetEngagementForm()
                setShowEngagementModal(true)
              }}
              className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
            >
              <Plus size={20} />
              New Engagement
            </button>
          )}
        </div>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg">
          {error}
        </div>
      )}

      {/* Tabs */}
      <div className="border-b border-gray-200">
        <nav className="-mb-px flex space-x-8">
          {['audits', 'engagements', 'reports'].map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`py-4 px-1 border-b-2 font-medium text-sm ${
                activeTab === tab
                  ? 'border-primary-500 text-primary-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}
            >
              {tab.charAt(0).toUpperCase() + tab.slice(1)}
            </button>
          ))}
        </nav>
      </div>

      {/* Audits Tab */}
      {activeTab === 'audits' && (
        <div className="space-y-4">
          <div className="bg-white rounded-lg shadow-sm border border-gray-200">
            <div className="p-4 border-b border-gray-200">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
                <input
                  type="text"
                  placeholder="Search audits..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Code</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Title</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Type</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Locked</th>
                    <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase">Actions</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {filteredAudits.length === 0 ? (
                    <tr>
                      <td colSpan="6" className="px-6 py-8 text-center text-gray-500">
                        No audits found.
                      </td>
                    </tr>
                  ) : (
                    filteredAudits.map((audit) => (
                      <tr key={audit.id} className="hover:bg-gray-50">
                        <td className="px-6 py-4 text-sm font-medium text-gray-900">{audit.code}</td>
                        <td className="px-6 py-4 text-sm text-gray-900">{audit.title}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">{audit.type || '-'}</td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(audit.status)}`}>
                            {audit.status}
                          </span>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          {audit.isLocked ? (
                            <span className="text-red-600 flex items-center gap-1">
                              <Lock size={16} />
                              Locked
                            </span>
                          ) : (
                            <span className="text-green-600">Unlocked</span>
                          )}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                          <div className="flex justify-end gap-2">
                            <button
                              onClick={() => {
                                setSelectedAudit(audit)
                                setShowDetailsModal(true)
                              }}
                              className="text-primary-600 hover:text-primary-900"
                              title="View Details"
                            >
                              <Eye size={18} />
                            </button>
                            {!audit.isLocked && (
                              <>
                                <button
                                  onClick={() => handleLockAudit(audit.id)}
                                  className="text-orange-600 hover:text-orange-900"
                                  title="Lock Audit"
                                >
                                  <Lock size={18} />
                                </button>
                              </>
                            )}
                            {audit.isLocked && (
                              <button
                                onClick={() => handleUnlockAudit(audit.id)}
                                className="text-green-600 hover:text-green-900"
                                title="Unlock Audit"
                              >
                                <Unlock size={18} />
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* Engagements Tab */}
      {activeTab === 'engagements' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Name</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Program</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Start Date</th>
                  <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {engagements.length === 0 ? (
                  <tr>
                    <td colSpan="5" className="px-6 py-8 text-center text-gray-500">
                      No engagements found.
                    </td>
                  </tr>
                ) : (
                  engagements.map((engagement) => (
                    <tr key={engagement.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 text-sm font-medium text-gray-900">{engagement.name}</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{engagement.programName || '-'}</td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(engagement.status)}`}>
                          {engagement.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-500">
                        {engagement.plannedStartDate ? new Date(engagement.plannedStartDate).toLocaleDateString() : '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                        <button
                          onClick={() => {
                            setSelectedEngagement(engagement)
                            if (engagement.auditId) {
                              auditAPI.getById(engagement.auditId).then(res => {
                                setSelectedAudit(res.data)
                                setShowDetailsModal(true)
                              })
                            }
                          }}
                          className="text-primary-600 hover:text-primary-900"
                        >
                          <Eye size={18} />
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Reports Tab */}
      {activeTab === 'reports' && (
        <div className="space-y-4">
          {!selectedAudit ? (
            <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6 text-center">
              <p className="text-gray-500">Select an audit from the Audits tab to view and generate reports.</p>
            </div>
          ) : (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-lg font-semibold">Audit Reports</h3>
            <div className="flex gap-2">
              <button
                onClick={() => {
                  resetTemplateForm()
                  setShowTemplateModal(true)
                }}
                className="flex items-center gap-2 bg-gray-600 text-white px-4 py-2 rounded-lg hover:bg-gray-700"
              >
                <Settings size={20} />
                Manage Templates
              </button>
              <button
                onClick={() => {
                  resetReportForm()
                  setShowReportModal(true)
                }}
                className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
              >
                <Plus size={20} />
                Generate Report
              </button>
            </div>
          </div>
          {reports.length === 0 ? (
            <p className="text-gray-500 text-center py-8">No reports generated yet.</p>
          ) : (
            <div className="space-y-3">
              {reports.map((report) => (
                <div key={report.id} className="border border-gray-200 rounded-lg p-4 flex justify-between items-center">
                  <div>
                    <h4 className="font-medium">{report.name}</h4>
                    <p className="text-sm text-gray-500">
                      Type: {report.reportType} | Status: {report.status}
                    </p>
                  </div>
                  <div className="flex gap-2">
                    {report.status === 'PUBLISHED' && report.artifactId && (
                      <button
                        onClick={() => handleDownloadReport(report.id)}
                        className="flex items-center gap-2 text-primary-600 hover:text-primary-900"
                      >
                        <Download size={18} />
                        Download
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
          )}
        </div>
      )}

      {/* Audit Details Modal */}
      {showDetailsModal && selectedAudit && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-6xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Audit Details: {selectedAudit.title}</h2>
              <button
                onClick={() => {
                  setShowDetailsModal(false)
                  setSelectedAudit(null)
                }}
                className="text-gray-400 hover:text-gray-600"
              >
                <X size={24} />
              </button>
            </div>
            <div className="p-6">
              {/* Tabs for different sections */}
              <div className="border-b border-gray-200 mb-4">
                <nav className="-mb-px flex space-x-8">
                  {['overview', 'controls', 'tests', 'findings', 'actions', 'scope-changes', 'alerts'].map((tab) => (
                    <button
                      key={tab}
                      onClick={() => {
                        setDetailTab(tab)
                        if (tab === 'scope-changes' && selectedAudit) {
                          loadScopeChanges(selectedAudit.id)
                        }
                        if (tab === 'alerts' && selectedAudit) {
                          loadActionItemAlerts()
                        }
                      }}
                      className={`py-2 px-1 border-b-2 font-medium text-sm ${
                        detailTab === tab
                          ? 'border-primary-500 text-primary-600'
                          : 'border-transparent text-gray-500 hover:text-gray-700'
                      }`}
                    >
                      {tab.split('-').map(w => w.charAt(0).toUpperCase() + w.slice(1)).join(' ')}
                    </button>
                  ))}
                </nav>
              </div>

              {/* Overview Tab */}
              {detailTab === 'overview' && (
                <div className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="text-sm font-medium text-gray-700">Code</label>
                      <p className="text-sm text-gray-900">{selectedAudit.code}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Status</label>
                      <p className="text-sm">
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(selectedAudit.status)}`}>
                          {selectedAudit.status}
                        </span>
                      </p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Type</label>
                      <p className="text-sm text-gray-900">{selectedAudit.type}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Locked</label>
                      <p className="text-sm text-gray-900">{selectedAudit.isLocked ? 'Yes' : 'No'}</p>
                    </div>
                    {selectedAudit.isReopened && (
                      <div>
                        <label className="text-sm font-medium text-gray-700">Reopened</label>
                        <p className="text-sm text-gray-900">Yes - {selectedAudit.reopenReason}</p>
                      </div>
                    )}
                  </div>
                  <div>
                    <label className="text-sm font-medium text-gray-700">Description</label>
                    <p className="text-sm text-gray-900">{selectedAudit.description}</p>
                  </div>
                  <div>
                    <label className="text-sm font-medium text-gray-700">Scope</label>
                    <p className="text-sm text-gray-900">{selectedAudit.scope || 'Not specified'}</p>
                  </div>
                  
                  {/* Action Buttons */}
                  <div className="flex gap-3 pt-4 border-t border-gray-200">
                    {!selectedAudit.isLocked && (
                      <button
                        onClick={() => {
                          setScopeChangeFormData({ 
                            proposedScope: selectedAudit.scope || '', 
                            justification: '', 
                            approverId: null 
                          })
                          setShowScopeChangeModal(true)
                        }}
                        className="flex items-center gap-2 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700"
                      >
                        <Edit size={18} />
                        Request Scope Change
                      </button>
                    )}
                    {selectedAudit.isLocked && (
                      <button
                        onClick={() => {
                          setReopenFormData({ reason: '' })
                          setShowReopenModal(true)
                        }}
                        className="flex items-center gap-2 bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700"
                      >
                        <Unlock size={18} />
                        Reopen Audit
                      </button>
                    )}
                    <button
                      onClick={handleGenerateAlerts}
                      className="flex items-center gap-2 bg-orange-600 text-white px-4 py-2 rounded-lg hover:bg-orange-700"
                    >
                      <AlertCircle size={18} />
                      Generate Alerts
                    </button>
                  </div>
                </div>
              )}

              {/* Controls Tab */}
              {detailTab === 'controls' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Audit Controls</h3>
                    {!selectedAudit.isLocked && (
                      <button
                        onClick={() => {
                          setShowControlModal(true)
                        }}
                        className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                      >
                        <Plus size={20} />
                        Add Control
                      </button>
                    )}
                  </div>
                  {auditControls.length === 0 ? (
                    <p className="text-gray-500">No controls added yet.</p>
                  ) : (
                    <div className="space-y-2">
                      {auditControls.map((ac) => (
                        <div key={ac.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <h4 className="font-medium">{ac.controlCode} - {ac.controlName}</h4>
                              <p className="text-sm text-gray-600">{ac.testObjective}</p>
                            </div>
                            {!selectedAudit.isLocked && (
                              <button
                                onClick={async () => {
                                  if (window.confirm('Remove this control from audit?')) {
                                    await auditAPI.removeControlFromAudit(selectedAudit.id, ac.controlId)
                                    loadAuditDetails(selectedAudit.id)
                                  }
                                }}
                                className="text-red-600 hover:text-red-900"
                              >
                                <Trash2 size={18} />
                              </button>
                            )}
                          </div>
                          <button
                            onClick={() => {
                              setSelectedControlId(ac.id)
                              resetTestForm()
                              setShowTestModal(true)
                            }}
                            className="mt-2 text-sm text-primary-600 hover:text-primary-900 flex items-center gap-1"
                          >
                            <TestTube size={16} />
                            Add Test
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Tests Tab */}
              {detailTab === 'tests' && (
                <div className="space-y-4">
                  <h3 className="text-lg font-semibold">Audit Tests</h3>
                  {auditTests.length === 0 ? (
                    <p className="text-gray-500">No tests created yet.</p>
                  ) : (
                    <div className="space-y-2">
                      {auditTests.map((test) => (
                        <div key={test.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <h4 className="font-medium">{test.testName}</h4>
                              <p className="text-sm text-gray-600">{test.testProcedure}</p>
                              <p className="text-sm text-gray-500 mt-1">
                                Result: <span className={test.testResult === 'PASS' ? 'text-green-600' : 'text-red-600'}>{test.testResult}</span>
                              </p>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Findings Tab */}
              {detailTab === 'findings' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Findings</h3>
                    {!selectedAudit.isLocked && (
                      <button
                        onClick={() => {
                          resetFindingForm()
                          setShowFindingModal(true)
                        }}
                        className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                      >
                        <Plus size={20} />
                        Add Finding
                      </button>
                    )}
                  </div>
                  {findings.length === 0 ? (
                    <p className="text-gray-500">No findings recorded yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {findings.map((finding) => (
                        <div key={finding.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start mb-2">
                            <div>
                              <h4 className="font-medium">{finding.referenceCode}</h4>
                              <p className="text-sm text-gray-600">{finding.statement}</p>
                            </div>
                            <div className="flex gap-2">
                              <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getSeverityColor(finding.severity)}`}>
                                {finding.severity}
                              </span>
                              <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(finding.status)}`}>
                                {finding.status}
                              </span>
                            </div>
                          </div>
                          {finding.recommendation && (
                            <p className="text-sm text-gray-700 mt-2">
                              <strong>Recommendation:</strong> {finding.recommendation}
                            </p>
                          )}
                          <button
                            onClick={() => {
                              setSelectedFindingId(finding.id)
                              resetActionForm()
                              setShowActionModal(true)
                            }}
                            className="mt-2 text-sm text-primary-600 hover:text-primary-900 flex items-center gap-1"
                          >
                            <CheckCircle size={16} />
                            Create Action Item
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Actions Tab */}
              {detailTab === 'actions' && (
                <div className="space-y-4">
                  <h3 className="text-lg font-semibold">Action Items</h3>
                  {actionItems.length === 0 ? (
                    <p className="text-gray-500">No action items created yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {actionItems.map((action) => (
                        <div key={action.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div className="flex-1">
                              <h4 className="font-medium">{action.title}</h4>
                              <p className="text-sm text-gray-600">{action.description}</p>
                              <div className="mt-2 flex items-center gap-4 text-sm">
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(action.status)}`}>
                                  {action.status}
                                </span>
                                <span>Progress: {action.progressPercentage}%</span>
                                {action.dueDate && (
                                  <span>Due: {new Date(action.dueDate).toLocaleDateString()}</span>
                                )}
                              </div>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Scope Changes Tab */}
              {detailTab === 'scope-changes' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Scope Changes</h3>
                    {!selectedAudit.isLocked && (
                      <button
                        onClick={() => {
                          setScopeChangeFormData({ 
                            proposedScope: selectedAudit.scope || '', 
                            justification: '', 
                            approverId: null 
                          })
                          setShowScopeChangeModal(true)
                        }}
                        className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                      >
                        <Plus size={20} />
                        Request Scope Change
                      </button>
                    )}
                  </div>
                  {scopeChanges.length === 0 ? (
                    <p className="text-gray-500">No scope changes requested yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {scopeChanges.map((sc) => (
                        <div key={sc.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div className="flex-1">
                              <div className="flex items-center gap-2 mb-2">
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                                  sc.status === 'APPROVED' ? 'bg-green-100 text-green-800' :
                                  sc.status === 'REJECTED' ? 'bg-red-100 text-red-800' :
                                  sc.status === 'PENDING' ? 'bg-yellow-100 text-yellow-800' :
                                  'bg-gray-100 text-gray-800'
                                }`}>
                                  {sc.status}
                                </span>
                                {sc.decision && (
                                  <span className="text-sm text-gray-600">Decision: {sc.decision}</span>
                                )}
                              </div>
                              <div className="space-y-2 text-sm">
                                <div>
                                  <strong>Original Scope:</strong>
                                  <p className="text-gray-600">{sc.originalScope}</p>
                                </div>
                                <div>
                                  <strong>Proposed Scope:</strong>
                                  <p className="text-gray-600">{sc.proposedScope}</p>
                                </div>
                                <div>
                                  <strong>Justification:</strong>
                                  <p className="text-gray-600">{sc.justification}</p>
                                </div>
                                {sc.decisionComments && (
                                  <div>
                                    <strong>Decision Comments:</strong>
                                    <p className="text-gray-600">{sc.decisionComments}</p>
                                  </div>
                                )}
                              </div>
                              <div className="mt-2 text-xs text-gray-500">
                                Requested by: {sc.requestedByUsername} | 
                                Approver: {sc.approverUsername} |
                                {sc.requestedAt && ` Requested: ${new Date(sc.requestedAt).toLocaleString()}`}
                              </div>
                            </div>
                            {sc.status === 'PENDING' && sc.approverId === 1 && ( // TODO: Get current user ID
                              <div className="flex gap-2">
                                <button
                                  onClick={() => {
                                    const comments = window.prompt('Enter approval comments:')
                                    if (comments !== null) {
                                      handleApproveScopeChange(sc.id, 'APPROVE', comments)
                                    }
                                  }}
                                  className="px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700 text-sm"
                                >
                                  Approve
                                </button>
                                <button
                                  onClick={() => {
                                    const comments = window.prompt('Enter rejection comments:')
                                    if (comments !== null) {
                                      handleApproveScopeChange(sc.id, 'REJECT', comments)
                                    }
                                  }}
                                  className="px-3 py-1 bg-red-600 text-white rounded hover:bg-red-700 text-sm"
                                >
                                  Reject
                                </button>
                              </div>
                            )}
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Alerts Tab */}
              {detailTab === 'alerts' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Action Item Alerts</h3>
                    <button
                      onClick={handleGenerateAlerts}
                      className="flex items-center gap-2 bg-orange-600 text-white px-4 py-2 rounded-lg hover:bg-orange-700"
                    >
                      <AlertCircle size={20} />
                      Generate Alerts
                    </button>
                  </div>
                  {actionItemAlerts.length === 0 ? (
                    <p className="text-gray-500">No alerts generated yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {actionItemAlerts.map((alert) => (
                        <div key={alert.id} className={`border rounded-lg p-4 ${
                          alert.status === 'ACTIVE' ? 'border-orange-300 bg-orange-50' :
                          alert.status === 'ACKNOWLEDGED' ? 'border-blue-300 bg-blue-50' :
                          'border-gray-300 bg-gray-50'
                        }`}>
                          <div className="flex justify-between items-start">
                            <div className="flex-1">
                              <div className="flex items-center gap-2 mb-2">
                                <AlertCircle size={18} className={
                                  alert.alertType === 'OVERDUE' ? 'text-red-600' :
                                  alert.alertType === 'APPROACHING_DUE_DATE' ? 'text-orange-600' :
                                  'text-yellow-600'
                                } />
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                                  alert.alertType === 'OVERDUE' ? 'bg-red-100 text-red-800' :
                                  alert.alertType === 'APPROACHING_DUE_DATE' ? 'bg-orange-100 text-orange-800' :
                                  'bg-yellow-100 text-yellow-800'
                                }`}>
                                  {alert.alertType.replace('_', ' ')}
                                </span>
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                                  alert.status === 'ACTIVE' ? 'bg-orange-100 text-orange-800' :
                                  alert.status === 'ACKNOWLEDGED' ? 'bg-blue-100 text-blue-800' :
                                  'bg-green-100 text-green-800'
                                }`}>
                                  {alert.status}
                                </span>
                              </div>
                              <p className="text-sm font-medium mb-1">{alert.actionItemTitle}</p>
                              <p className="text-sm text-gray-600">{alert.message}</p>
                              {alert.resolutionNotes && (
                                <p className="text-sm text-gray-500 mt-2">Resolution: {alert.resolutionNotes}</p>
                              )}
                              <div className="mt-2 text-xs text-gray-500">
                                Recipient: {alert.recipientUsername} |
                                {alert.triggeredAt && ` Triggered: ${new Date(alert.triggeredAt).toLocaleString()}`}
                              </div>
                            </div>
                            {alert.status === 'ACTIVE' && (
                              <div className="flex gap-2">
                                <button
                                  onClick={() => handleAcknowledgeAlert(alert.id)}
                                  className="px-3 py-1 bg-blue-600 text-white rounded hover:bg-blue-700 text-sm"
                                >
                                  Acknowledge
                                </button>
                                <button
                                  onClick={() => {
                                    const notes = window.prompt('Enter resolution notes:')
                                    if (notes !== null) {
                                      handleResolveAlert(alert.id, notes)
                                    }
                                  }}
                                  className="px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700 text-sm"
                                >
                                  Resolve
                                </button>
                              </div>
                            )}
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Create Audit Modal */}
      {showAuditModal && (
        <Modal
          title={editingAudit ? 'Edit Audit' : 'Create New Audit'}
          onClose={() => {
            setShowAuditModal(false)
            resetAuditForm()
          }}
        >
          <form onSubmit={handleCreateAudit} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Code *</label>
              <input
                type="text"
                value={formData.code}
                onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Title *</label>
              <input
                type="text"
                value={formData.title}
                onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
              <textarea
                value={formData.description}
                onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                rows="3"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Type</label>
                <select
                  value={formData.type}
                  onChange={(e) => setFormData({ ...formData, type: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="INTERNAL">Internal</option>
                  <option value="EXTERNAL">External</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                <select
                  value={formData.status}
                  onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="PLANNED">Planned</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="COMPLETED">Completed</option>
                </select>
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Start Date</label>
                <input
                  type="date"
                  value={formData.plannedStartDate}
                  onChange={(e) => setFormData({ ...formData, plannedStartDate: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">End Date</label>
                <input
                  type="date"
                  value={formData.plannedEndDate}
                  onChange={(e) => setFormData({ ...formData, plannedEndDate: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowAuditModal(false)
                  resetAuditForm()
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                {editingAudit ? 'Update' : 'Create'}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Create Engagement Modal */}
      {showEngagementModal && (
        <Modal
          title={editingEngagement ? 'Edit Engagement' : 'Create New Engagement'}
          onClose={() => {
            setShowEngagementModal(false)
            resetEngagementForm()
          }}
        >
          <form onSubmit={handleCreateEngagement} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
              <input
                type="text"
                value={engagementFormData.name}
                onChange={(e) => setEngagementFormData({ ...engagementFormData, name: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
              <textarea
                value={engagementFormData.description}
                onChange={(e) => setEngagementFormData({ ...engagementFormData, description: e.target.value })}
                rows="3"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Program</label>
                <select
                  value={engagementFormData.programId || ''}
                  onChange={(e) => setEngagementFormData({ ...engagementFormData, programId: e.target.value ? Number(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Select Program</option>
                  {programs.map((p) => (
                    <option key={p.id} value={p.id}>{p.name}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Standard</label>
                <select
                  value={engagementFormData.standardId || ''}
                  onChange={(e) => setEngagementFormData({ ...engagementFormData, standardId: e.target.value ? Number(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Select Standard</option>
                  {standards.map((s) => (
                    <option key={s.id} value={s.id}>{s.name}</option>
                  ))}
                </select>
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Owner *</label>
              <select
                value={engagementFormData.ownerId || ''}
                onChange={(e) => setEngagementFormData({ ...engagementFormData, ownerId: e.target.value ? Number(e.target.value) : null })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              >
                <option value="">Select Owner</option>
                {users.map((u) => (
                  <option key={u.id} value={u.id}>{u.username}</option>
                ))}
              </select>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Start Date</label>
                <input
                  type="date"
                  value={engagementFormData.plannedStartDate}
                  onChange={(e) => setEngagementFormData({ ...engagementFormData, plannedStartDate: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">End Date</label>
                <input
                  type="date"
                  value={engagementFormData.plannedEndDate}
                  onChange={(e) => setEngagementFormData({ ...engagementFormData, plannedEndDate: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowEngagementModal(false)
                  resetEngagementForm()
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Create
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Add Control Modal */}
      {showControlModal && selectedAudit && (
        <Modal
          title="Add Control to Audit"
          onClose={() => setShowControlModal(false)}
        >
          <form onSubmit={(e) => {
            e.preventDefault()
            const controlId = e.target.controlId.value
            const testObjective = e.target.testObjective.value
            handleAddControl(selectedAudit.id, controlId, testObjective)
          }} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Control *</label>
              <select
                name="controlId"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              >
                <option value="">Select Control</option>
                {controls.map((c) => (
                  <option key={c.id} value={c.id}>{c.code} - {c.name}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Test Objective</label>
              <textarea
                name="testObjective"
                rows="3"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                placeholder="Describe the objective of testing this control..."
              />
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => setShowControlModal(false)}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Add Control
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Create Test Modal */}
      {showTestModal && (
        <Modal
          title="Create Audit Test"
          onClose={() => {
            setShowTestModal(false)
            resetTestForm()
          }}
        >
          <form onSubmit={handleCreateTest} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Test Name *</label>
              <input
                type="text"
                value={testFormData.testName}
                onChange={(e) => setTestFormData({ ...testFormData, testName: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Test Procedure *</label>
              <textarea
                value={testFormData.testProcedure}
                onChange={(e) => setTestFormData({ ...testFormData, testProcedure: e.target.value })}
                rows="4"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Sample Size</label>
                <input
                  type="number"
                  value={testFormData.sampleSize}
                  onChange={(e) => setTestFormData({ ...testFormData, sampleSize: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Test Result *</label>
                <select
                  value={testFormData.testResult}
                  onChange={(e) => setTestFormData({ ...testFormData, testResult: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="PASS">Pass</option>
                  <option value="FAIL">Fail</option>
                  <option value="PARTIAL">Partial</option>
                </select>
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Test Result Details</label>
              <textarea
                value={testFormData.testResultDetails}
                onChange={(e) => setTestFormData({ ...testFormData, testResultDetails: e.target.value })}
                rows="3"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowTestModal(false)
                  resetTestForm()
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Create Test
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Create Finding Modal */}
      {showFindingModal && selectedAudit && (
        <Modal
          title="Create Finding"
          onClose={() => {
            setShowFindingModal(false)
            resetFindingForm()
          }}
        >
          <form onSubmit={handleCreateFinding} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Reference Code *</label>
              <input
                type="text"
                value={findingFormData.referenceCode}
                onChange={(e) => setFindingFormData({ ...findingFormData, referenceCode: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Type *</label>
                <select
                  value={findingFormData.type}
                  onChange={(e) => setFindingFormData({ ...findingFormData, type: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="MINOR">Minor</option>
                  <option value="MAJOR">Major</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Severity *</label>
                <select
                  value={findingFormData.severity}
                  onChange={(e) => setFindingFormData({ ...findingFormData, severity: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="LOW">Low</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HIGH">High</option>
                  <option value="CRITICAL">Critical</option>
                </select>
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Statement *</label>
              <textarea
                value={findingFormData.statement}
                onChange={(e) => setFindingFormData({ ...findingFormData, statement: e.target.value })}
                rows="3"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Recommendation</label>
              <textarea
                value={findingFormData.recommendation}
                onChange={(e) => setFindingFormData({ ...findingFormData, recommendation: e.target.value })}
                rows="2"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowFindingModal(false)
                  resetFindingForm()
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Create Finding
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Create Action Modal */}
      {showActionModal && (
        <Modal
          title="Create Action Item"
          onClose={() => {
            setShowActionModal(false)
            resetActionForm()
          }}
        >
          <form onSubmit={handleCreateAction} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Title *</label>
              <input
                type="text"
                value={actionFormData.title}
                onChange={(e) => setActionFormData({ ...actionFormData, title: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
              <textarea
                value={actionFormData.description}
                onChange={(e) => setActionFormData({ ...actionFormData, description: e.target.value })}
                rows="3"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Owner *</label>
              <select
                value={actionFormData.ownerId || ''}
                onChange={(e) => setActionFormData({ ...actionFormData, ownerId: e.target.value ? Number(e.target.value) : null })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              >
                <option value="">Select Owner</option>
                {users.map((u) => (
                  <option key={u.id} value={u.id}>{u.username}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Due Date</label>
              <input
                type="date"
                value={actionFormData.dueDate}
                onChange={(e) => setActionFormData({ ...actionFormData, dueDate: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowActionModal(false)
                  resetActionForm()
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Create Action
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Generate Report Modal */}
      {showReportModal && selectedAudit && (
        <Modal
          title="Generate Audit Report"
          onClose={() => {
            setShowReportModal(false)
            resetReportForm()
          }}
        >
          <form onSubmit={handleGenerateReport} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Report Name *</label>
              <input
                type="text"
                value={reportFormData.name}
                onChange={(e) => setReportFormData({ ...reportFormData, name: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Report Type</label>
                <select
                  value={reportFormData.reportType}
                  onChange={(e) => setReportFormData({ ...reportFormData, reportType: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="SUMMARY">Summary</option>
                  <option value="DETAILED">Detailed</option>
                  <option value="EXECUTIVE">Executive</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">File Format</label>
                <select
                  value={reportFormData.fileFormat}
                  onChange={(e) => setReportFormData({ ...reportFormData, fileFormat: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="PDF">PDF</option>
                  <option value="EXCEL">Excel</option>
                </select>
              </div>
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowReportModal(false)
                  resetReportForm()
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Generate Report
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Scope Change Request Modal */}
      {showScopeChangeModal && selectedAudit && (
        <Modal
          title="Request Scope Change"
          onClose={() => {
            setShowScopeChangeModal(false)
            setScopeChangeFormData({ proposedScope: '', justification: '', approverId: null })
          }}
        >
          <form onSubmit={handleRequestScopeChange} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Current Scope</label>
              <p className="text-sm text-gray-600 bg-gray-50 p-3 rounded border">{selectedAudit.scope || 'Not specified'}</p>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Proposed Scope *</label>
              <textarea
                value={scopeChangeFormData.proposedScope}
                onChange={(e) => setScopeChangeFormData({ ...scopeChangeFormData, proposedScope: e.target.value })}
                rows="4"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
                placeholder="Enter the proposed new scope..."
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Justification *</label>
              <textarea
                value={scopeChangeFormData.justification}
                onChange={(e) => setScopeChangeFormData({ ...scopeChangeFormData, justification: e.target.value })}
                rows="3"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
                placeholder="Explain why the scope change is needed..."
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Approver *</label>
              <select
                value={scopeChangeFormData.approverId || ''}
                onChange={(e) => setScopeChangeFormData({ ...scopeChangeFormData, approverId: e.target.value ? Number(e.target.value) : null })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              >
                <option value="">Select Approver</option>
                {users.map((u) => (
                  <option key={u.id} value={u.id}>{u.username}</option>
                ))}
              </select>
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowScopeChangeModal(false)
                  setScopeChangeFormData({ proposedScope: '', justification: '', approverId: null })
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Submit Request
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Reopen Audit Modal */}
      {showReopenModal && selectedAudit && (
        <Modal
          title="Reopen Audit"
          onClose={() => {
            setShowReopenModal(false)
            setReopenFormData({ reason: '' })
          }}
        >
          <form onSubmit={handleReopenAudit} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Reason for Reopening *</label>
              <textarea
                value={reopenFormData.reason}
                onChange={(e) => setReopenFormData({ ...reopenFormData, reason: e.target.value })}
                rows="4"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
                placeholder="Explain why you need to reopen this audit..."
              />
            </div>
            <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-3">
              <p className="text-sm text-yellow-800">
                <strong>Warning:</strong> Reopening this audit will unlock it and allow modifications. 
                This action will be recorded in the audit history.
              </p>
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowReopenModal(false)
                  setReopenFormData({ reason: '' })
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700"
              >
                Reopen Audit
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Report Template Modal */}
      {showTemplateModal && (
        <Modal
          title="Create Report Template"
          onClose={() => {
            setShowTemplateModal(false)
            resetTemplateForm()
          }}
        >
          <form onSubmit={handleCreateTemplate} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Template Name *</label>
              <input
                type="text"
                value={templateFormData.name}
                onChange={(e) => setTemplateFormData({ ...templateFormData, name: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
              <textarea
                value={templateFormData.description}
                onChange={(e) => setTemplateFormData({ ...templateFormData, description: e.target.value })}
                rows="2"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Report Type *</label>
                <select
                  value={templateFormData.reportType}
                  onChange={(e) => setTemplateFormData({ ...templateFormData, reportType: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="SUMMARY">Summary</option>
                  <option value="DETAILED">Detailed</option>
                  <option value="EXECUTIVE">Executive</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">File Format</label>
                <select
                  value={templateFormData.fileFormat}
                  onChange={(e) => setTemplateFormData({ ...templateFormData, fileFormat: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="PDF">PDF</option>
                  <option value="EXCEL">Excel</option>
                  <option value="DOCX">Word</option>
                </select>
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Template Content</label>
              <textarea
                value={templateFormData.templateContent}
                onChange={(e) => setTemplateFormData({ ...templateFormData, templateContent: e.target.value })}
                rows="6"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 font-mono text-sm"
                placeholder="Enter template content (HTML, Markdown, or JSON)..."
              />
            </div>
            <div className="flex items-center gap-2">
              <input
                type="checkbox"
                checked={templateFormData.isDefault}
                onChange={(e) => setTemplateFormData({ ...templateFormData, isDefault: e.target.checked })}
                className="rounded border-gray-300"
              />
              <label className="text-sm text-gray-700">Set as default template for this report type</label>
            </div>
            <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
              <button
                type="button"
                onClick={() => {
                  setShowTemplateModal(false)
                  resetTemplateForm()
                }}
                className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Create Template
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  )
}

// Simple Modal Component
const Modal = ({ title, children, onClose }) => {
  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
        <div className="p-6 border-b border-gray-200 flex justify-between items-center">
          <h2 className="text-xl font-bold text-gray-900">{title}</h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600"
          >
            <X size={24} />
          </button>
        </div>
        <div className="p-6">
          {children}
        </div>
      </div>
    </div>
  )
}

export default AuditManagement
