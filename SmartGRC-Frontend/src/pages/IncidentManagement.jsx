import { useState, useEffect } from 'react'
import { Plus, Edit, Trash2, Search, AlertCircle, CheckCircle, Eye, Clock, FileText, Link as LinkIcon, History, X, ArrowRight } from 'lucide-react'
import { incidentAPI, userAPI } from '../services/api'

const IncidentManagement = () => {
  const [incidents, setIncidents] = useState([])
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [showDetailsModal, setShowDetailsModal] = useState(false)
  const [showStatusModal, setShowStatusModal] = useState(false)
  const [showRootCauseModal, setShowRootCauseModal] = useState(false)
  const [showLessonModal, setShowLessonModal] = useState(false)
  const [showExceptionModal, setShowExceptionModal] = useState(false)
  const [editingIncident, setEditingIncident] = useState(null)
  const [selectedIncident, setSelectedIncident] = useState(null)
  const [detailTab, setDetailTab] = useState('overview') // 'overview', 'tasks', 'status-history', 'root-cause', 'lessons', 'exceptions'
  const [searchTerm, setSearchTerm] = useState('')
  
  // Data for details view
  const [tasks, setTasks] = useState([])
  const [statusHistory, setStatusHistory] = useState([])
  const [rootCauseRecord, setRootCauseRecord] = useState(null)
  const [lessonsLearned, setLessonsLearned] = useState([])
  const [incidentExceptions, setIncidentExceptions] = useState([])
  
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    type: 'SECURITY',
    severity: 'LOW',
    status: 'NEW',
    occurrenceDateTime: '',
    impact: '',
    affectedAssets: '',
    containmentActions: '',
    requiresRegulatoryNotification: false,
    regulatoryNotificationDeadline: '',
    requiresSignOff: false,
    isFalsePositive: false,
    isMajorIncident: false,
    priority: 'P3',
    reporterId: null,
    incidentManagerId: null,
    assigneeId: null,
  })
  
  const [statusFormData, setStatusFormData] = useState({
    newStatus: 'IN_PROGRESS',
    comments: '',
    reason: '',
  })
  
  const [rootCauseFormData, setRootCauseFormData] = useState({
    rootCauseAnalysis: '',
    status: 'PENDING',
    vendorNotes: '',
    followUpDate: '',
  })
  
  const [lessonFormData, setLessonFormData] = useState({
    lesson: '',
    improvementAction: '',
    actionOwnerId: null,
    actionDueDate: '',
    actionStatus: 'PENDING',
  })
  
  const [exceptionFormData, setExceptionFormData] = useState({
    exceptionId: null,
    linkageReason: '',
  })

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    if (selectedIncident) {
      loadIncidentDetails(selectedIncident.id)
    }
  }, [selectedIncident, detailTab])

  const loadData = async () => {
    try {
      setLoading(true)
      await Promise.all([
        loadIncidents(),
        loadUsers(),
      ])
    } catch (err) {
      console.error('Failed to load data:', err)
      setError('Failed to load data. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const loadIncidents = async () => {
    try {
      const response = await incidentAPI.getAll()
      setIncidents(response.data || [])
    } catch (err) {
      console.error('Failed to load incidents:', err)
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

  const loadIncidentDetails = async (incidentId) => {
    try {
      const [tasksRes, statusHistoryRes, rootCauseRes, lessonsRes, exceptionsRes] = await Promise.all([
        incidentAPI.getTasks(incidentId),
        incidentAPI.getStatusHistory(incidentId),
        incidentAPI.getRootCauseRecord(incidentId).catch(() => ({ data: null })),
        incidentAPI.getLessonsLearned(incidentId),
        incidentAPI.getIncidentExceptions(incidentId),
      ])
      setTasks(tasksRes.data || [])
      setStatusHistory(statusHistoryRes.data || [])
      setRootCauseRecord(rootCauseRes.data)
      setLessonsLearned(lessonsRes.data || [])
      setIncidentExceptions(exceptionsRes.data || [])
    } catch (err) {
      console.error('Failed to load incident details:', err)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingIncident) {
        await incidentAPI.update(editingIncident.id, formData)
      } else {
        await incidentAPI.create(formData)
      }
      setShowModal(false)
      setEditingIncident(null)
      resetForm()
      loadIncidents()
    } catch (err) {
      console.error('Failed to save incident:', err)
      alert(err.response?.data?.message || 'Failed to save incident. Please try again.')
    }
  }

  const handleUpdateStatus = async (e) => {
    e.preventDefault()
    try {
      await incidentAPI.updateStatus(selectedIncident.id, statusFormData)
      setShowStatusModal(false)
      setStatusFormData({ newStatus: 'IN_PROGRESS', comments: '', reason: '' })
      loadIncidents()
      if (selectedIncident) {
        const response = await incidentAPI.getById(selectedIncident.id)
        setSelectedIncident(response.data)
        loadIncidentDetails(selectedIncident.id)
      }
      alert('Status updated successfully.')
    } catch (err) {
      console.error('Failed to update status:', err)
      alert(err.response?.data?.message || 'Failed to update status. Please try again.')
    }
  }

  const handleReopenIncident = async () => {
    const reason = window.prompt('Enter reason for reopening:')
    if (reason) {
      try {
        await incidentAPI.reopenIncident(selectedIncident.id, reason)
        loadIncidents()
        if (selectedIncident) {
          const response = await incidentAPI.getById(selectedIncident.id)
          setSelectedIncident(response.data)
          loadIncidentDetails(selectedIncident.id)
        }
        alert('Incident reopened successfully.')
      } catch (err) {
        console.error('Failed to reopen incident:', err)
        alert(err.response?.data?.message || 'Failed to reopen incident. Please try again.')
      }
    }
  }

  const handleCreateRootCause = async (e) => {
    e.preventDefault()
    try {
      await incidentAPI.createRootCauseRecord(selectedIncident.id, rootCauseFormData)
      setShowRootCauseModal(false)
      setRootCauseFormData({ rootCauseAnalysis: '', status: 'PENDING', vendorNotes: '', followUpDate: '' })
      loadIncidentDetails(selectedIncident.id)
      alert('Root cause record created successfully.')
    } catch (err) {
      console.error('Failed to create root cause record:', err)
      alert(err.response?.data?.message || 'Failed to create root cause record. Please try again.')
    }
  }

  const handleCreateLesson = async (e) => {
    e.preventDefault()
    try {
      await incidentAPI.createLessonLearned(selectedIncident.id, lessonFormData)
      setShowLessonModal(false)
      setLessonFormData({ lesson: '', improvementAction: '', actionOwnerId: null, actionDueDate: '', actionStatus: 'PENDING' })
      loadIncidentDetails(selectedIncident.id)
      alert('Lesson learned created successfully.')
    } catch (err) {
      console.error('Failed to create lesson learned:', err)
      alert(err.response?.data?.message || 'Failed to create lesson learned. Please try again.')
    }
  }

  const handleLinkException = async (e) => {
    e.preventDefault()
    try {
      await incidentAPI.linkExceptionToIncident(selectedIncident.id, exceptionFormData)
      setShowExceptionModal(false)
      setExceptionFormData({ exceptionId: null, linkageReason: '' })
      loadIncidentDetails(selectedIncident.id)
      alert('Exception linked successfully.')
    } catch (err) {
      console.error('Failed to link exception:', err)
      alert(err.response?.data?.message || 'Failed to link exception. Please try again.')
    }
  }

  const handleEdit = (incident) => {
    setEditingIncident(incident)
    
    let occurrenceDateTime = ''
    if (incident.occurrenceDateTime) {
      const parts = incident.occurrenceDateTime.split('T')
      if (parts.length === 2 && parts[1]) {
        occurrenceDateTime = parts[0] + 'T' + parts[1].substring(0, 5)
      } else if (parts.length === 1) {
        occurrenceDateTime = parts[0] + 'T00:00'
      } else {
        occurrenceDateTime = incident.occurrenceDateTime
      }
    }
    
    let regulatoryDeadline = ''
    if (incident.regulatoryNotificationDeadline) {
      const parts = incident.regulatoryNotificationDeadline.split('T')
      if (parts.length === 2 && parts[1]) {
        regulatoryDeadline = parts[0] + 'T' + parts[1].substring(0, 5)
      } else if (parts.length === 1) {
        regulatoryDeadline = parts[0] + 'T00:00'
      }
    }
    
    setFormData({
      title: incident.title || '',
      description: incident.description || '',
      type: incident.type || 'SECURITY',
      severity: incident.severity || 'LOW',
      status: incident.status || 'NEW',
      occurrenceDateTime: occurrenceDateTime,
      impact: incident.impact || '',
      affectedAssets: incident.affectedAssets || '',
      containmentActions: incident.containmentActions || '',
      requiresRegulatoryNotification: incident.requiresRegulatoryNotification || false,
      regulatoryNotificationDeadline: regulatoryDeadline,
      requiresSignOff: incident.requiresSignOff || false,
      isFalsePositive: incident.isFalsePositive || false,
      isMajorIncident: incident.isMajorIncident || false,
      priority: incident.priority || 'P3',
      reporterId: incident.reporterId || null,
      incidentManagerId: incident.incidentManagerId || null,
      assigneeId: incident.assigneeId || null,
    })
    setShowModal(true)
  }

  const handleViewDetails = async (incident) => {
    const response = await incidentAPI.getById(incident.id)
    setSelectedIncident(response.data)
    setShowDetailsModal(true)
    setDetailTab('overview')
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this incident?')) return
    try {
      await incidentAPI.delete(id)
      loadIncidents()
    } catch (err) {
      console.error('Failed to delete incident:', err)
      alert('Failed to delete incident. Please try again.')
    }
  }

  const resetForm = () => {
    setFormData({
      title: '',
      description: '',
      type: 'SECURITY',
      severity: 'LOW',
      status: 'NEW',
      occurrenceDateTime: '',
      impact: '',
      affectedAssets: '',
      containmentActions: '',
      requiresRegulatoryNotification: false,
      regulatoryNotificationDeadline: '',
      requiresSignOff: false,
      isFalsePositive: false,
      isMajorIncident: false,
      priority: 'P3',
      reporterId: null,
      incidentManagerId: null,
      assigneeId: null,
    })
  }

  const openCreateModal = () => {
    setEditingIncident(null)
    resetForm()
    setShowModal(true)
  }

  const closeModal = () => {
    setShowModal(false)
    setEditingIncident(null)
    resetForm()
  }

  const getSeverityColor = (severity) => {
    const s = severity?.toUpperCase()
    if (s === 'CRITICAL') return 'bg-red-100 text-red-800'
    if (s === 'HIGH') return 'bg-orange-100 text-orange-800'
    if (s === 'MEDIUM') return 'bg-yellow-100 text-yellow-800'
    return 'bg-green-100 text-green-800'
  }

  const getStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'CLOSED' || s === 'RESOLVED') return 'bg-green-100 text-green-800'
    if (s === 'IN_PROGRESS' || s === 'CONTAINED') return 'bg-yellow-100 text-yellow-800'
    return 'bg-blue-100 text-blue-800'
  }

  const filteredIncidents = incidents.filter(incident =>
    incident.title?.toLowerCase().includes(searchTerm.toLowerCase())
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
        <h1 className="text-2xl font-bold text-gray-900">Incident Management</h1>
        <button
          onClick={openCreateModal}
          className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
        >
          <Plus size={20} />
          Report Incident
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg flex items-center gap-2">
          <AlertCircle size={20} />
          {error}
        </div>
      )}

      <div className="bg-white rounded-lg shadow-sm border border-gray-200">
        <div className="p-4 border-b border-gray-200">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
            <input
              type="text"
              placeholder="Search incidents..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            />
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Title</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Type</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Severity</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Priority</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Occurrence</th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredIncidents.length === 0 ? (
                <tr>
                  <td colSpan="7" className="px-6 py-8 text-center text-gray-500">
                    {incidents.length === 0 ? 'No incidents found. Report your first incident.' : 'No incidents match your search.'}
                  </td>
                </tr>
              ) : (
                filteredIncidents.map((incident) => (
                  <tr key={incident.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 text-sm font-medium text-gray-900">{incident.title}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{incident.type || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {incident.severity && (
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getSeverityColor(incident.severity)}`}>
                          {incident.severity}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {incident.status && (
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(incident.status)}`}>
                          {incident.status}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {incident.priority || '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {incident.occurrenceDateTime ? new Date(incident.occurrenceDateTime).toLocaleDateString() : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <div className="flex justify-end gap-2">
                        <button
                          onClick={() => handleViewDetails(incident)}
                          className="text-primary-600 hover:text-primary-900"
                          title="View Details"
                        >
                          <Eye size={18} />
                        </button>
                        <button
                          onClick={() => handleEdit(incident)}
                          className="text-blue-600 hover:text-blue-900"
                          title="Edit"
                        >
                          <Edit size={18} />
                        </button>
                        <button
                          onClick={() => handleDelete(incident.id)}
                          className="text-red-600 hover:text-red-900"
                          title="Delete"
                        >
                          <Trash2 size={18} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Create/Edit Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">
                {editingIncident ? 'Edit Incident' : 'Report New Incident'}
              </h2>
              <button onClick={closeModal} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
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
                <label className="block text-sm font-medium text-gray-700 mb-1">Description *</label>
                <textarea
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div className="grid grid-cols-3 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Type *</label>
                  <select
                    value={formData.type}
                    onChange={(e) => setFormData({ ...formData, type: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  >
                    <option value="SECURITY">Security</option>
                    <option value="DATA_BREACH">Data Breach</option>
                    <option value="SYSTEM_FAILURE">System Failure</option>
                    <option value="OPERATIONAL">Operational</option>
                    <option value="COMPLIANCE">Compliance</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Severity *</label>
                  <select
                    value={formData.severity}
                    onChange={(e) => setFormData({ ...formData, severity: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  >
                    <option value="LOW">Low</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="HIGH">High</option>
                    <option value="CRITICAL">Critical</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Priority</label>
                  <select
                    value={formData.priority}
                    onChange={(e) => setFormData({ ...formData, priority: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="P1">P1 - Critical</option>
                    <option value="P2">P2 - High</option>
                    <option value="P3">P3 - Medium</option>
                    <option value="P4">P4 - Low</option>
                  </select>
                </div>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                  <select
                    value={formData.status}
                    onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="NEW">New</option>
                    <option value="IN_PROGRESS">In Progress</option>
                    <option value="CONTAINED">Contained</option>
                    <option value="RESOLVED">Resolved</option>
                    <option value="CLOSED">Closed</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Occurrence Date/Time</label>
                  <input
                    type="datetime-local"
                    value={formData.occurrenceDateTime}
                    onChange={(e) => setFormData({ ...formData, occurrenceDateTime: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Impact</label>
                <input
                  type="text"
                  value={formData.impact}
                  onChange={(e) => setFormData({ ...formData, impact: e.target.value })}
                  placeholder="e.g., Confidentiality, Integrity, Availability"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Affected Assets</label>
                <textarea
                  value={formData.affectedAssets}
                  onChange={(e) => setFormData({ ...formData, affectedAssets: e.target.value })}
                  rows="2"
                  placeholder="List affected assets, systems, or services"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Containment Actions</label>
                <textarea
                  value={formData.containmentActions}
                  onChange={(e) => setFormData({ ...formData, containmentActions: e.target.value })}
                  rows="2"
                  placeholder="Actions taken to contain the incident"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Reporter</label>
                  <select
                    value={formData.reporterId || ''}
                    onChange={(e) => setFormData({ ...formData, reporterId: e.target.value ? Number(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Select Reporter</option>
                    {users.map((u) => (
                      <option key={u.id} value={u.id}>{u.username}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Incident Manager</label>
                  <select
                    value={formData.incidentManagerId || ''}
                    onChange={(e) => setFormData({ ...formData, incidentManagerId: e.target.value ? Number(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Select Manager</option>
                    {users.map((u) => (
                      <option key={u.id} value={u.id}>{u.username}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Assignee</label>
                <select
                  value={formData.assigneeId || ''}
                  onChange={(e) => setFormData({ ...formData, assigneeId: e.target.value ? Number(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Select Assignee</option>
                  {users.map((u) => (
                    <option key={u.id} value={u.id}>{u.username}</option>
                  ))}
                </select>
              </div>
              <div className="space-y-2">
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={formData.requiresRegulatoryNotification}
                    onChange={(e) => setFormData({ ...formData, requiresRegulatoryNotification: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Requires Regulatory Notification</span>
                </label>
                {formData.requiresRegulatoryNotification && (
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Regulatory Notification Deadline</label>
                    <input
                      type="datetime-local"
                      value={formData.regulatoryNotificationDeadline}
                      onChange={(e) => setFormData({ ...formData, regulatoryNotificationDeadline: e.target.value })}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    />
                  </div>
                )}
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={formData.requiresSignOff}
                    onChange={(e) => setFormData({ ...formData, requiresSignOff: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Requires Sign-Off for Closure</span>
                </label>
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={formData.isFalsePositive}
                    onChange={(e) => setFormData({ ...formData, isFalsePositive: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">False Positive</span>
                </label>
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={formData.isMajorIncident}
                    onChange={(e) => setFormData({ ...formData, isMajorIncident: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Major Incident (Requires Escalation)</span>
                </label>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={closeModal}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  {editingIncident ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Details Modal */}
      {showDetailsModal && selectedIncident && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-6xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Incident Details: {selectedIncident.title}</h2>
              <button
                onClick={() => {
                  setShowDetailsModal(false)
                  setSelectedIncident(null)
                }}
                className="text-gray-400 hover:text-gray-600"
              >
                <X size={24} />
              </button>
            </div>
            <div className="p-6">
              {/* Tabs */}
              <div className="border-b border-gray-200 mb-4">
                <nav className="-mb-px flex space-x-8">
                  {['overview', 'tasks', 'status-history', 'root-cause', 'lessons', 'exceptions'].map((tab) => (
                    <button
                      key={tab}
                      onClick={() => setDetailTab(tab)}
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
                      <label className="text-sm font-medium text-gray-700">Type</label>
                      <p className="text-sm text-gray-900">{selectedIncident.type}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Severity</label>
                      <p className="text-sm">
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getSeverityColor(selectedIncident.severity)}`}>
                          {selectedIncident.severity}
                        </span>
                      </p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Status</label>
                      <p className="text-sm">
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(selectedIncident.status)}`}>
                          {selectedIncident.status}
                        </span>
                      </p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Priority</label>
                      <p className="text-sm text-gray-900">{selectedIncident.priority || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Reporter</label>
                      <p className="text-sm text-gray-900">{selectedIncident.reporterUsername || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Incident Manager</label>
                      <p className="text-sm text-gray-900">{selectedIncident.incidentManagerUsername || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Assignee</label>
                      <p className="text-sm text-gray-900">{selectedIncident.assigneeUsername || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Occurrence Date/Time</label>
                      <p className="text-sm text-gray-900">
                        {selectedIncident.occurrenceDateTime ? new Date(selectedIncident.occurrenceDateTime).toLocaleString() : '-'}
                      </p>
                    </div>
                  </div>
                  <div>
                    <label className="text-sm font-medium text-gray-700">Description</label>
                    <p className="text-sm text-gray-900">{selectedIncident.description}</p>
                  </div>
                  {selectedIncident.affectedAssets && (
                    <div>
                      <label className="text-sm font-medium text-gray-700">Affected Assets</label>
                      <p className="text-sm text-gray-900">{selectedIncident.affectedAssets}</p>
                    </div>
                  )}
                  {selectedIncident.containmentActions && (
                    <div>
                      <label className="text-sm font-medium text-gray-700">Containment Actions</label>
                      <p className="text-sm text-gray-900">{selectedIncident.containmentActions}</p>
                    </div>
                  )}
                  {selectedIncident.resolutionSummary && (
                    <div>
                      <label className="text-sm font-medium text-gray-700">Resolution Summary</label>
                      <p className="text-sm text-gray-900">{selectedIncident.resolutionSummary}</p>
                    </div>
                  )}
                  {selectedIncident.rootCause && (
                    <div>
                      <label className="text-sm font-medium text-gray-700">Root Cause</label>
                      <p className="text-sm text-gray-900">{selectedIncident.rootCause}</p>
                    </div>
                  )}
                  {selectedIncident.postMortemSummary && (
                    <div>
                      <label className="text-sm font-medium text-gray-700">Post-Mortem Summary</label>
                      <p className="text-sm text-gray-900">{selectedIncident.postMortemSummary}</p>
                    </div>
                  )}
                  
                  {/* Action Buttons */}
                  <div className="flex gap-3 pt-4 border-t border-gray-200">
                    {selectedIncident.status !== 'CLOSED' && (
                      <button
                        onClick={() => setShowStatusModal(true)}
                        className="flex items-center gap-2 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700"
                      >
                        <ArrowRight size={18} />
                        Update Status
                      </button>
                    )}
                    {selectedIncident.status === 'CLOSED' && (
                      <button
                        onClick={handleReopenIncident}
                        className="flex items-center gap-2 bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700"
                      >
                        <Clock size={18} />
                        Reopen Incident
                      </button>
                    )}
                  </div>
                </div>
              )}

              {/* Tasks Tab */}
              {detailTab === 'tasks' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Incident Tasks</h3>
                    <button
                      onClick={() => {
                        // TODO: Implement task creation
                        alert('Task creation will be implemented')
                      }}
                      className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                    >
                      <Plus size={20} />
                      Add Task
                    </button>
                  </div>
                  {tasks.length === 0 ? (
                    <p className="text-gray-500">No tasks created yet.</p>
                  ) : (
                    <div className="space-y-2">
                      {tasks.map((task) => (
                        <div key={task.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <h4 className="font-medium">{task.title}</h4>
                              <p className="text-sm text-gray-600">{task.description}</p>
                              <div className="mt-2 flex items-center gap-4 text-sm">
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(task.status)}`}>
                                  {task.status}
                                </span>
                                {task.dueDate && (
                                  <span>Due: {new Date(task.dueDate).toLocaleDateString()}</span>
                                )}
                                {task.assigneeUsername && (
                                  <span>Assignee: {task.assigneeUsername}</span>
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

              {/* Status History Tab */}
              {detailTab === 'status-history' && (
                <div className="space-y-4">
                  <h3 className="text-lg font-semibold">Status History</h3>
                  {statusHistory.length === 0 ? (
                    <p className="text-gray-500">No status changes recorded yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {statusHistory.map((history) => (
                        <div key={history.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex items-center gap-3">
                            {history.previousStatus && (
                              <>
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(history.previousStatus)}`}>
                                  {history.previousStatus}
                                </span>
                                <ArrowRight size={16} className="text-gray-400" />
                              </>
                            )}
                            <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(history.newStatus)}`}>
                              {history.newStatus}
                            </span>
                            <span className="text-sm text-gray-500 ml-auto">
                              {history.changedAt ? new Date(history.changedAt).toLocaleString() : ''}
                            </span>
                          </div>
                          {history.comments && (
                            <p className="text-sm text-gray-600 mt-2">{history.comments}</p>
                          )}
                          {history.reason && (
                            <p className="text-sm text-gray-500 mt-1">Reason: {history.reason}</p>
                          )}
                          {history.changedByUsername && (
                            <p className="text-xs text-gray-400 mt-1">Changed by: {history.changedByUsername}</p>
                          )}
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Root Cause Tab */}
              {detailTab === 'root-cause' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Root Cause Analysis</h3>
                    {!rootCauseRecord && (
                      <button
                        onClick={() => setShowRootCauseModal(true)}
                        className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                      >
                        <Plus size={20} />
                        Create Root Cause Record
                      </button>
                    )}
                  </div>
                  {rootCauseRecord ? (
                    <div className="border border-gray-200 rounded-lg p-4">
                      <div className="flex items-center gap-2 mb-2">
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                          rootCauseRecord.status === 'COMPLETED' ? 'bg-green-100 text-green-800' :
                          rootCauseRecord.status === 'PENDING_VENDOR' ? 'bg-yellow-100 text-yellow-800' :
                          'bg-blue-100 text-blue-800'
                        }`}>
                          {rootCauseRecord.status}
                        </span>
                      </div>
                      <div>
                        <label className="text-sm font-medium text-gray-700">Root Cause Analysis</label>
                        <p className="text-sm text-gray-900 mt-1">{rootCauseRecord.rootCauseAnalysis}</p>
                      </div>
                      {rootCauseRecord.vendorNotes && (
                        <div className="mt-3">
                          <label className="text-sm font-medium text-gray-700">Vendor Notes</label>
                          <p className="text-sm text-gray-900 mt-1">{rootCauseRecord.vendorNotes}</p>
                        </div>
                      )}
                      {rootCauseRecord.followUpDate && (
                        <div className="mt-3">
                          <label className="text-sm font-medium text-gray-700">Follow-Up Date</label>
                          <p className="text-sm text-gray-900 mt-1">
                            {new Date(rootCauseRecord.followUpDate).toLocaleString()}
                          </p>
                        </div>
                      )}
                      <div className="mt-3 text-xs text-gray-500">
                        Created by: {rootCauseRecord.createdByUsername} | 
                        {rootCauseRecord.createdAt && ` Created: ${new Date(rootCauseRecord.createdAt).toLocaleString()}`}
                        {rootCauseRecord.completedAt && ` | Completed: ${new Date(rootCauseRecord.completedAt).toLocaleString()}`}
                      </div>
                    </div>
                  ) : (
                    <p className="text-gray-500">No root cause analysis recorded yet.</p>
                  )}
                </div>
              )}

              {/* Lessons Learned Tab */}
              {detailTab === 'lessons' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Lessons Learned</h3>
                    <button
                      onClick={() => setShowLessonModal(true)}
                      className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                    >
                      <Plus size={20} />
                      Add Lesson Learned
                    </button>
                  </div>
                  {lessonsLearned.length === 0 ? (
                    <p className="text-gray-500">No lessons learned recorded yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {lessonsLearned.map((lesson) => (
                        <div key={lesson.id} className="border border-gray-200 rounded-lg p-4">
                          <div>
                            <label className="text-sm font-medium text-gray-700">Lesson</label>
                            <p className="text-sm text-gray-900 mt-1">{lesson.lesson}</p>
                          </div>
                          {lesson.improvementAction && (
                            <div className="mt-3">
                              <label className="text-sm font-medium text-gray-700">Improvement Action</label>
                              <p className="text-sm text-gray-900 mt-1">{lesson.improvementAction}</p>
                            </div>
                          )}
                          <div className="mt-3 flex items-center gap-4 text-sm">
                            {lesson.actionOwnerUsername && (
                              <span>Owner: {lesson.actionOwnerUsername}</span>
                            )}
                            {lesson.actionDueDate && (
                              <span>Due: {new Date(lesson.actionDueDate).toLocaleDateString()}</span>
                            )}
                            <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                              lesson.actionStatus === 'COMPLETED' ? 'bg-green-100 text-green-800' :
                              lesson.actionStatus === 'IN_PROGRESS' ? 'bg-yellow-100 text-yellow-800' :
                              'bg-blue-100 text-blue-800'
                            }`}>
                              {lesson.actionStatus}
                            </span>
                          </div>
                          <div className="mt-2 text-xs text-gray-500">
                            Created by: {lesson.createdByUsername} | 
                            {lesson.createdAt && ` Created: ${new Date(lesson.createdAt).toLocaleString()}`}
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Exceptions Tab */}
              {detailTab === 'exceptions' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Linked Exceptions</h3>
                    <button
                      onClick={() => {
                        // TODO: Load exceptions for selection
                        setShowExceptionModal(true)
                      }}
                      className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                    >
                      <LinkIcon size={20} />
                      Link Exception
                    </button>
                  </div>
                  {incidentExceptions.length === 0 ? (
                    <p className="text-gray-500">No exceptions linked to this incident.</p>
                  ) : (
                    <div className="space-y-3">
                      {incidentExceptions.map((link) => (
                        <div key={link.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <h4 className="font-medium">Exception #{link.exceptionId}</h4>
                              <p className="text-sm text-gray-600 mt-1">{link.exceptionDescription || 'No description'}</p>
                              {link.linkageReason && (
                                <p className="text-sm text-gray-500 mt-2">Linkage Reason: {link.linkageReason}</p>
                              )}
                              {link.autoReviewTriggered && (
                                <div className="mt-2">
                                  <span className="px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                    Auto Review Triggered
                                  </span>
                                  {link.autoReviewDate && (
                                    <span className="text-xs text-gray-500 ml-2">
                                      {new Date(link.autoReviewDate).toLocaleString()}
                                    </span>
                                  )}
                                </div>
                              )}
                            </div>
                            <button
                              onClick={async () => {
                                if (window.confirm('Unlink this exception from the incident?')) {
                                  try {
                                    await incidentAPI.unlinkExceptionFromIncident(link.id)
                                    loadIncidentDetails(selectedIncident.id)
                                    alert('Exception unlinked successfully.')
                                  } catch (err) {
                                    console.error('Failed to unlink exception:', err)
                                    alert('Failed to unlink exception. Please try again.')
                                  }
                                }
                              }}
                              className="text-red-600 hover:text-red-900"
                            >
                              <Trash2 size={18} />
                            </button>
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

      {/* Update Status Modal */}
      {showStatusModal && selectedIncident && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Update Incident Status</h2>
              <button onClick={() => setShowStatusModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleUpdateStatus} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Current Status</label>
                <p className="text-sm text-gray-600 bg-gray-50 p-3 rounded border">
                  {selectedIncident.status}
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">New Status *</label>
                <select
                  value={statusFormData.newStatus}
                  onChange={(e) => setStatusFormData({ ...statusFormData, newStatus: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="NEW">New</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="CONTAINED">Contained</option>
                  <option value="RESOLVED">Resolved</option>
                  <option value="CLOSED">Closed</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Comments</label>
                <textarea
                  value={statusFormData.comments}
                  onChange={(e) => setStatusFormData({ ...statusFormData, comments: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Comments on the status change..."
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Reason</label>
                <input
                  type="text"
                  value={statusFormData.reason}
                  onChange={(e) => setStatusFormData({ ...statusFormData, reason: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Reason for status change..."
                />
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowStatusModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Update Status
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Root Cause Modal */}
      {showRootCauseModal && selectedIncident && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Create Root Cause Record</h2>
              <button onClick={() => setShowRootCauseModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleCreateRootCause} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Root Cause Analysis *</label>
                <textarea
                  value={rootCauseFormData.rootCauseAnalysis}
                  onChange={(e) => setRootCauseFormData({ ...rootCauseFormData, rootCauseAnalysis: e.target.value })}
                  rows="6"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                  placeholder="Detailed root cause analysis..."
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                <select
                  value={rootCauseFormData.status}
                  onChange={(e) => setRootCauseFormData({ ...rootCauseFormData, status: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="PENDING">Pending</option>
                  <option value="COMPLETED">Completed</option>
                  <option value="PENDING_VENDOR">Pending Vendor</option>
                </select>
              </div>
              {rootCauseFormData.status === 'PENDING_VENDOR' && (
                <>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Vendor Notes</label>
                    <textarea
                      value={rootCauseFormData.vendorNotes}
                      onChange={(e) => setRootCauseFormData({ ...rootCauseFormData, vendorNotes: e.target.value })}
                      rows="3"
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                      placeholder="Notes about pending vendor response..."
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Follow-Up Date</label>
                    <input
                      type="datetime-local"
                      value={rootCauseFormData.followUpDate}
                      onChange={(e) => setRootCauseFormData({ ...rootCauseFormData, followUpDate: e.target.value })}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    />
                  </div>
                </>
              )}
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowRootCauseModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Create Record
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Lesson Learned Modal */}
      {showLessonModal && selectedIncident && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Add Lesson Learned</h2>
              <button onClick={() => setShowLessonModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleCreateLesson} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Lesson Learned *</label>
                <textarea
                  value={lessonFormData.lesson}
                  onChange={(e) => setLessonFormData({ ...lessonFormData, lesson: e.target.value })}
                  rows="4"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                  placeholder="What did we learn from this incident?"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Improvement Action</label>
                <textarea
                  value={lessonFormData.improvementAction}
                  onChange={(e) => setLessonFormData({ ...lessonFormData, improvementAction: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Proposed improvement action..."
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Action Owner</label>
                  <select
                    value={lessonFormData.actionOwnerId || ''}
                    onChange={(e) => setLessonFormData({ ...lessonFormData, actionOwnerId: e.target.value ? Number(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Select Owner</option>
                    {users.map((u) => (
                      <option key={u.id} value={u.id}>{u.username}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Action Due Date</label>
                  <input
                    type="datetime-local"
                    value={lessonFormData.actionDueDate}
                    onChange={(e) => setLessonFormData({ ...lessonFormData, actionDueDate: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Action Status</label>
                <select
                  value={lessonFormData.actionStatus}
                  onChange={(e) => setLessonFormData({ ...lessonFormData, actionStatus: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="PENDING">Pending</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="COMPLETED">Completed</option>
                </select>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowLessonModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Create Lesson
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Link Exception Modal */}
      {showExceptionModal && selectedIncident && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Link Exception to Incident</h2>
              <button onClick={() => setShowExceptionModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleLinkException} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Exception ID *</label>
                <input
                  type="number"
                  value={exceptionFormData.exceptionId || ''}
                  onChange={(e) => setExceptionFormData({ ...exceptionFormData, exceptionId: e.target.value ? Number(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                  placeholder="Enter exception ID"
                />
                <p className="text-xs text-gray-500 mt-1">Enter the ID of the exception to link</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Linkage Reason</label>
                <textarea
                  value={exceptionFormData.linkageReason}
                  onChange={(e) => setExceptionFormData({ ...exceptionFormData, linkageReason: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Why is this exception linked to the incident?"
                />
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowExceptionModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Link Exception
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default IncidentManagement
