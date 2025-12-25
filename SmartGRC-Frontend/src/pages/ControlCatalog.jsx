import { useState, useEffect } from 'react'
import { Plus, Edit, Trash2, Search, Shield, Eye, Link2, X, GitBranch, CheckCircle, XCircle, AlertCircle, Clock } from 'lucide-react'
import { controlAPI, standardAPI, programAPI, userAPI } from '../services/api'
import { useAuth } from '../contexts/AuthContext'

const ControlCatalog = () => {
  const { user } = useAuth()
  const [controls, setControls] = useState([])
  const [standards, setStandards] = useState([])
  const [programs, setPrograms] = useState([])
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [editingControl, setEditingControl] = useState(null)
  const [selectedControl, setSelectedControl] = useState(null)
  const [searchTerm, setSearchTerm] = useState('')
  const [activeTab, setActiveTab] = useState('details') // 'details', 'mappings', 'implementations', or 'approvals'
  const [approvalHistory, setApprovalHistory] = useState([])
  const [currentApproval, setCurrentApproval] = useState(null)
  const [showApprovalModal, setShowApprovalModal] = useState(false)
  const [showDecisionModal, setShowDecisionModal] = useState(false)
  const [selectedApproval, setSelectedApproval] = useState(null)
  const [approvalFormData, setApprovalFormData] = useState({
    approverId: null,
    comments: '',
  })
  const [decisionFormData, setDecisionFormData] = useState({
    decision: 'APPROVE',
    comments: '',
    changeRequestDetails: '',
  })
  const [implementations, setImplementations] = useState([])
  const [showImplModal, setShowImplModal] = useState(false)
  const [editingImpl, setEditingImpl] = useState(null)
  const [implFormData, setImplFormData] = useState({
    name: '',
    description: '',
    relatedAssets: '',
    ownerId: null,
    status: 'PLANNED',
    evidenceLinks: '',
  })
  const [formData, setFormData] = useState({
    code: '',
    name: '',
    description: '',
    type: 'ADMINISTRATIVE',
    category: 'PREVENTIVE',
    enforcement: 'MANDATORY',
    frequency: 'CONTINUOUS',
    status: 'DRAFT',
    ownerId: null,
  })
  const [mappingFormData, setMappingFormData] = useState({
    programId: '',
    standardRequirementIds: [],
  })

  useEffect(() => {
    loadControls()
    loadStandards()
    loadPrograms()
    loadUsers()
  }, [])

  const loadControls = async () => {
    try {
      setLoading(true)
      setError(null)
      const response = await controlAPI.getAll()
      setControls(response.data || [])
    } catch (err) {
      console.error('Failed to load controls:', err)
      setError('Failed to load controls. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const loadStandards = async () => {
    try {
      const response = await standardAPI.getAll(false)
      setStandards(response.data || [])
    } catch (err) {
      console.error('Failed to load standards:', err)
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

  const loadUsers = async () => {
    try {
      const response = await userAPI.getAll()
      setUsers(response.data || [])
    } catch (err) {
      console.error('Failed to load users:', err)
    }
  }

  const loadControlDetails = async (id) => {
    try {
      const response = await controlAPI.getById(id)
      setSelectedControl(response.data)
      setActiveTab('details')
      await loadImplementations(id)
    } catch (err) {
      console.error('Failed to load control details:', err)
    }
  }

  const loadImplementations = async (controlId) => {
    try {
      const response = await controlAPI.getImplementations(controlId)
      setImplementations(response.data || [])
    } catch (err) {
      console.error('Failed to load implementations:', err)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingControl) {
        await controlAPI.update(editingControl.id, formData)
      } else {
        await controlAPI.create(formData)
      }
      setShowModal(false)
      setEditingControl(null)
      resetForm()
      loadControls()
    } catch (err) {
      console.error('Failed to save control:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to save control. Please try again.'
      alert(errorMsg)
    }
  }

  const handleEdit = (control) => {
    setEditingControl(control)
    setFormData({
      code: control.code || '',
      name: control.name || '',
      description: control.description || '',
      type: control.type || 'ADMINISTRATIVE',
      category: control.category || 'PREVENTIVE',
      enforcement: control.enforcement || 'MANDATORY',
      frequency: control.frequency || 'CONTINUOUS',
      status: control.status || 'DRAFT',
      ownerId: control.ownerId || null,
    })
    setShowModal(true)
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this control?')) return
    try {
      await controlAPI.delete(id)
      loadControls()
    } catch (err) {
      console.error('Failed to delete control:', err)
      alert('Failed to delete control. Please try again.')
    }
  }

  const handleViewDetails = async (control) => {
    await loadControlDetails(control.id)
  }

  const handleUpdateStatus = async (controlId, newStatus) => {
    if (!window.confirm(`Change control status to ${newStatus}?`)) return
    try {
      await controlAPI.updateStatus(controlId, newStatus)
      loadControls()
      if (selectedControl && selectedControl.id === controlId) {
        await loadControlDetails(controlId)
      }
    } catch (err) {
      console.error('Failed to update status:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to update status.'
      alert(errorMsg)
    }
  }

  const handleAddMapping = async () => {
    if (!selectedControl || !mappingFormData.programId || mappingFormData.standardRequirementIds.length === 0) {
      alert('Please select a program and at least one requirement.')
      return
    }
    try {
      await controlAPI.addMapping(selectedControl.id, {
        programId: parseInt(mappingFormData.programId),
        standardRequirementIds: mappingFormData.standardRequirementIds,
      })
      await loadControlDetails(selectedControl.id)
      setMappingFormData({ programId: '', standardRequirementIds: [] })
      alert('Mapping created successfully!')
    } catch (err) {
      console.error('Failed to create mapping:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to create mapping.'
      alert(errorMsg)
    }
  }

  const handleRemoveMapping = async (mappingId) => {
    if (!window.confirm('Are you sure you want to remove this mapping?')) return
    if (!selectedControl) return
    try {
      await controlAPI.deleteMapping(selectedControl.id, mappingId)
      await loadControlDetails(selectedControl.id)
    } catch (err) {
      console.error('Failed to remove mapping:', err)
      alert('Failed to remove mapping.')
    }
  }

  // Implementation handlers (UC-C2)
  const handleCreateImplementation = async () => {
    if (!selectedControl) return
    try {
      await controlAPI.createImplementation(selectedControl.id, implFormData)
      await loadImplementations(selectedControl.id)
      setShowImplModal(false)
      resetImplForm()
      alert('Implementation created successfully!')
    } catch (err) {
      console.error('Failed to create implementation:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to create implementation.'
      alert(errorMsg)
    }
  }

  const handleUpdateImplementation = async () => {
    if (!selectedControl || !editingImpl) return
    try {
      await controlAPI.updateImplementation(selectedControl.id, editingImpl.id, implFormData)
      await loadImplementations(selectedControl.id)
      setShowImplModal(false)
      setEditingImpl(null)
      resetImplForm()
      alert('Implementation updated successfully!')
    } catch (err) {
      console.error('Failed to update implementation:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to update implementation.'
      alert(errorMsg)
    }
  }

  const handleEditImplementation = (impl) => {
    setEditingImpl(impl)
    setImplFormData({
      name: impl.name || '',
      description: impl.description || '',
      relatedAssets: impl.relatedAssets || '',
      ownerId: impl.ownerId || null,
      status: impl.status || 'PLANNED',
      evidenceLinks: impl.evidenceLinks || '',
    })
    setShowImplModal(true)
  }

  const handleDeleteImplementation = async (implId) => {
    if (!window.confirm('Are you sure you want to delete this implementation?')) return
    if (!selectedControl) return
    try {
      await controlAPI.deleteImplementation(selectedControl.id, implId)
      await loadImplementations(selectedControl.id)
      alert('Implementation deleted successfully!')
    } catch (err) {
      console.error('Failed to delete implementation:', err)
      alert('Failed to delete implementation.')
    }
  }

  // UC-C3: Retire implementation (preserve historical linkage)
  const handleRetireImplementation = async (impl) => {
    const reason = window.prompt(
      'Retire this implementation? (Historical linkage will be preserved for audits)\n\nEnter reason for retirement (optional):'
    )
    if (reason === null) return // User cancelled
    
    if (!selectedControl) return
    try {
      await controlAPI.retireImplementation(selectedControl.id, impl.id, reason || '')
      await loadImplementations(selectedControl.id)
      alert('Implementation retired successfully. Historical linkage preserved for audits.')
    } catch (err) {
      console.error('Failed to retire implementation:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to retire implementation.'
      alert(errorMsg)
    }
  }

  const resetImplForm = () => {
    setImplFormData({
      name: '',
      description: '',
      relatedAssets: '',
      ownerId: null,
      status: 'PLANNED',
      evidenceLinks: '',
    })
  }

  const getImplStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'IN_PLACE') return 'bg-green-100 text-green-800'
    if (s === 'IN_PROGRESS') return 'bg-blue-100 text-blue-800'
    if (s === 'RETIRED') return 'bg-gray-100 text-gray-800'
    return 'bg-yellow-100 text-yellow-800' // PLANNED
  }

  // UC-C4: Approval workflow handlers
  const handleSubmitForApproval = async () => {
    if (!selectedControl || !user) return
    try {
      await controlAPI.submitControlForApproval(selectedControl.id, {
        approverId: approvalFormData.approverId,
        comments: approvalFormData.comments,
        approvalType: 'CONTROL',
        itemId: selectedControl.id,
      }, user.id)
      setShowApprovalModal(false)
      setApprovalFormData({ approverId: null, comments: '' })
      await loadControlDetails(selectedControl.id)
      alert('Control submitted for approval successfully!')
    } catch (err) {
      console.error('Failed to submit for approval:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to submit for approval.'
      alert(errorMsg)
    }
  }

  const handleMakeDecision = async () => {
    if (!selectedApproval || !user) return
    try {
      await controlAPI.makeApprovalDecision(selectedApproval.id, {
        decision: decisionFormData.decision,
        comments: decisionFormData.comments,
        changeRequestDetails: decisionFormData.changeRequestDetails,
      }, user.id)
      setShowDecisionModal(false)
      setSelectedApproval(null)
      setDecisionFormData({ decision: 'APPROVE', comments: '', changeRequestDetails: '' })
      if (selectedControl) {
        await loadControlDetails(selectedControl.id)
      }
      alert('Approval decision recorded successfully!')
    } catch (err) {
      console.error('Failed to make decision:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to make decision.'
      alert(errorMsg)
    }
  }

  const getWorkflowStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'APPROVED' || s === 'ACTIVE') return 'bg-green-100 text-green-800'
    if (s === 'PENDING_APPROVAL') return 'bg-yellow-100 text-yellow-800'
    if (s === 'REJECTED') return 'bg-red-100 text-red-800'
    if (s === 'CHANGES_REQUESTED') return 'bg-orange-100 text-orange-800'
    return 'bg-gray-100 text-gray-800' // DRAFT
  }

  const getApprovalStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'APPROVED') return 'bg-green-100 text-green-800'
    if (s === 'PENDING') return 'bg-yellow-100 text-yellow-800'
    if (s === 'REJECTED') return 'bg-red-100 text-red-800'
    if (s === 'CHANGES_REQUESTED') return 'bg-orange-100 text-orange-800'
    return 'bg-gray-100 text-gray-800'
  }

  const resetForm = () => {
    setFormData({
      code: '',
      name: '',
      description: '',
      type: 'ADMINISTRATIVE',
      category: 'PREVENTIVE',
      enforcement: 'MANDATORY',
      frequency: 'CONTINUOUS',
      status: 'DRAFT',
      ownerId: null,
    })
  }

  const openCreateModal = () => {
    setEditingControl(null)
    resetForm()
    setShowModal(true)
  }

  const closeModal = () => {
    setShowModal(false)
    setEditingControl(null)
    resetForm()
  }

  const getStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'ACTIVE') return 'bg-green-100 text-green-800'
    if (s === 'DEPRECATED') return 'bg-gray-100 text-gray-800'
    return 'bg-yellow-100 text-yellow-800'
  }

  const filteredControls = controls.filter(control =>
    control.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    control.code?.toLowerCase().includes(searchTerm.toLowerCase())
  )

  // Get requirements for selected program
  const getProgramRequirements = () => {
    if (!mappingFormData.programId) return []
    const program = programs.find(p => p.id === parseInt(mappingFormData.programId))
    if (!program || !program.standards) return []
    
    const allRequirements = []
    program.standards.forEach(standard => {
      const fullStandard = standards.find(s => s.id === standard.id)
      if (fullStandard && fullStandard.requirements) {
        fullStandard.requirements.forEach(req => {
          allRequirements.push({
            ...req,
            standardName: standard.name,
            standardId: standard.id,
          })
        })
      }
    })
    return allRequirements
  }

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
        <h1 className="text-2xl font-bold text-gray-900">Control Library</h1>
        <button
          onClick={openCreateModal}
          className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
        >
          <Plus size={20} />
          Add Control
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg">
          {error}
        </div>
      )}

      <div className="bg-white rounded-lg shadow-sm border border-gray-200">
        <div className="p-4 border-b border-gray-200">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
            <input
              type="text"
              placeholder="Search controls..."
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
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Code</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Type</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Category</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredControls.length === 0 ? (
                <tr>
                  <td colSpan="6" className="px-6 py-8 text-center text-gray-500">
                    {controls.length === 0 ? 'No controls found. Create your first control.' : 'No controls match your search.'}
                  </td>
                </tr>
              ) : (
                filteredControls.map((control) => (
                  <tr key={control.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{control.code || '-'}</td>
                    <td className="px-6 py-4 text-sm text-gray-900">{control.name}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{control.type || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{control.category || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {control.status && (
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(control.status)}`}>
                          {control.status}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <div className="flex justify-end gap-2">
                        <button
                          onClick={() => handleViewDetails(control)}
                          className="text-primary-600 hover:text-primary-900"
                          title="View Details"
                        >
                          <Eye size={18} />
                        </button>
                        <button
                          onClick={() => handleEdit(control)}
                          className="text-primary-600 hover:text-primary-900"
                          title="Edit"
                        >
                          <Edit size={18} />
                        </button>
                        <button
                          onClick={() => handleDelete(control.id)}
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
          <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">
                {editingControl ? 'Edit Control' : 'Create New Control'}
              </h2>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div className="grid grid-cols-2 gap-4">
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
                  <label className="block text-sm font-medium text-gray-700 mb-1">Name/Title *</label>
                  <input
                    type="text"
                    value={formData.name}
                    onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  />
                </div>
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
              <div className="grid grid-cols-3 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Type</label>
                  <select
                    value={formData.type}
                    onChange={(e) => setFormData({ ...formData, type: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="ADMINISTRATIVE">Administrative</option>
                    <option value="TECHNICAL">Technical</option>
                    <option value="PHYSICAL">Physical</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Category</label>
                  <select
                    value={formData.category}
                    onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="PREVENTIVE">Preventive</option>
                    <option value="DETECTIVE">Detective</option>
                    <option value="CORRECTIVE">Corrective</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Enforcement</label>
                  <select
                    value={formData.enforcement}
                    onChange={(e) => setFormData({ ...formData, enforcement: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="MANDATORY">Mandatory</option>
                    <option value="ADDRESSABLE">Addressable</option>
                  </select>
                </div>
              </div>
              <div className="grid grid-cols-3 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Frequency</label>
                  <select
                    value={formData.frequency}
                    onChange={(e) => setFormData({ ...formData, frequency: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="CONTINUOUS">Continuous</option>
                    <option value="DAILY">Daily</option>
                    <option value="WEEKLY">Weekly</option>
                    <option value="MONTHLY">Monthly</option>
                    <option value="QUARTERLY">Quarterly</option>
                    <option value="ANNUAL">Annual</option>
                    <option value="ON_DEMAND">On Demand</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                  <select
                    value={formData.status}
                    onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="DRAFT">Draft</option>
                    <option value="ACTIVE">Active</option>
                    <option value="DEPRECATED">Deprecated</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Owner</label>
                  <select
                    value={formData.ownerId || ''}
                    onChange={(e) => setFormData({ ...formData, ownerId: e.target.value ? parseInt(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Select owner...</option>
                    {users.map(user => (
                      <option key={user.id} value={user.id}>{user.username}</option>
                    ))}
                  </select>
                </div>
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
                  {editingControl ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Details Modal with Tabs */}
      {selectedControl && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-5xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Control Details: {selectedControl.name}</h2>
              <button
                onClick={() => setSelectedControl(null)}
                className="text-gray-400 hover:text-gray-600 text-2xl"
              >
                ×
              </button>
            </div>

            {/* Tabs */}
            <div className="border-b border-gray-200">
              <div className="flex gap-4 px-6">
                <button
                  onClick={() => setActiveTab('details')}
                  className={`px-4 py-2 text-sm font-medium border-b-2 ${
                    activeTab === 'details'
                      ? 'border-primary-600 text-primary-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700'
                  }`}
                >
                  Details
                </button>
                <button
                  onClick={() => setActiveTab('mappings')}
                  className={`px-4 py-2 text-sm font-medium border-b-2 ${
                    activeTab === 'mappings'
                      ? 'border-primary-600 text-primary-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700'
                  }`}
                >
                  Mappings ({selectedControl.mappings?.length || 0})
                </button>
                <button
                  onClick={() => setActiveTab('implementations')}
                  className={`px-4 py-2 text-sm font-medium border-b-2 ${
                    activeTab === 'implementations'
                      ? 'border-primary-600 text-primary-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700'
                  }`}
                >
                  Implementations ({implementations.length})
                </button>
                <button
                  onClick={() => setActiveTab('approvals')}
                  className={`px-4 py-2 text-sm font-medium border-b-2 ${
                    activeTab === 'approvals'
                      ? 'border-primary-600 text-primary-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700'
                  }`}
                >
                  Approvals ({approvalHistory.length})
                </button>
              </div>
            </div>

            <div className="p-6">
              {/* Details Tab */}
              {activeTab === 'details' && (
                <div className="space-y-6">
                  <div>
                    <h3 className="font-semibold text-gray-900 mb-2">{selectedControl.name}</h3>
                    <p className="text-sm text-gray-600 mb-4">{selectedControl.description}</p>
                    <div className="grid grid-cols-3 gap-4 text-sm">
                      <div>
                        <span className="text-gray-500">Code:</span> {selectedControl.code || '-'}
                      </div>
                      <div>
                        <span className="text-gray-500">Type:</span> {selectedControl.type || '-'}
                      </div>
                      <div>
                        <span className="text-gray-500">Category:</span> {selectedControl.category || '-'}
                      </div>
                      <div>
                        <span className="text-gray-500">Enforcement:</span> {selectedControl.enforcement || '-'}
                      </div>
                      <div>
                        <span className="text-gray-500">Frequency:</span> {selectedControl.frequency || '-'}
                      </div>
                      <div>
                        <span className="text-gray-500">Owner:</span> {selectedControl.ownerName || '-'}
                      </div>
                    </div>
                  </div>

                  {/* Lifecycle Management */}
                  <div className="border-t border-gray-200 pt-4">
                    <h4 className="font-semibold text-gray-900 mb-3">Lifecycle Management</h4>
                    <div className="flex items-center gap-4">
                      <div>
                        <span className="text-sm text-gray-600">Current Status:</span>
                        <span className={`ml-2 px-3 py-1 text-sm font-semibold rounded-full ${getStatusColor(selectedControl.status)}`}>
                          {selectedControl.status}
                        </span>
                      </div>
                      <div className="flex gap-2">
                        {selectedControl.status !== 'DRAFT' && (
                          <button
                            onClick={() => handleUpdateStatus(selectedControl.id, 'DRAFT')}
                            className="px-3 py-1.5 text-sm bg-yellow-100 text-yellow-700 rounded-lg hover:bg-yellow-200"
                          >
                            Set to Draft
                          </button>
                        )}
                        {selectedControl.status !== 'ACTIVE' && selectedControl.status !== 'DEPRECATED' && (
                          <button
                            onClick={() => handleUpdateStatus(selectedControl.id, 'ACTIVE')}
                            className="px-3 py-1.5 text-sm bg-green-100 text-green-700 rounded-lg hover:bg-green-200"
                          >
                            Activate
                          </button>
                        )}
                        {selectedControl.status !== 'DEPRECATED' && (
                          <button
                            onClick={() => handleUpdateStatus(selectedControl.id, 'DEPRECATED')}
                            className="px-3 py-1.5 text-sm bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200"
                          >
                            Deprecate
                          </button>
                        )}
                      </div>
                    </div>
                    {selectedControl.status === 'DEPRECATED' && (
                      <p className="text-xs text-gray-500 mt-2">
                        Deprecated controls preserve existing mappings but cannot accept new ones.
                      </p>
                    )}
                  </div>
                </div>
              )}

              {/* Mappings Tab */}
              {activeTab === 'mappings' && (
                <div className="space-y-6">
                  {/* Add Mapping Form */}
                  <div className="border border-gray-200 rounded-lg p-4 bg-gray-50">
                    <h4 className="font-semibold text-gray-900 mb-3">Add New Mapping</h4>
                    <div className="space-y-3">
                      <div>
                        <label className="block text-sm font-medium text-gray-700 mb-1">Program</label>
                        <select
                          value={mappingFormData.programId}
                          onChange={(e) => setMappingFormData({ ...mappingFormData, programId: e.target.value, standardRequirementIds: [] })}
                          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                        >
                          <option value="">Select program...</option>
                          {programs.map(program => (
                            <option key={program.id} value={program.id}>{program.name}</option>
                          ))}
                        </select>
                      </div>
                      {mappingFormData.programId && (
                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1">Standard Requirements</label>
                          <div className="max-h-48 overflow-y-auto border border-gray-300 rounded-lg p-2 bg-white">
                            {getProgramRequirements().length > 0 ? (
                              getProgramRequirements().map(req => (
                                <label key={req.id} className="flex items-center gap-2 p-2 hover:bg-gray-50 rounded">
                                  <input
                                    type="checkbox"
                                    checked={mappingFormData.standardRequirementIds.includes(req.id)}
                                    onChange={(e) => {
                                      if (e.target.checked) {
                                        setMappingFormData({
                                          ...mappingFormData,
                                          standardRequirementIds: [...mappingFormData.standardRequirementIds, req.id]
                                        })
                                      } else {
                                        setMappingFormData({
                                          ...mappingFormData,
                                          standardRequirementIds: mappingFormData.standardRequirementIds.filter(id => id !== req.id)
                                        })
                                      }
                                    }}
                                    className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
                                  />
                                  <span className="text-sm">
                                    <span className="font-medium">{req.code}</span> - {req.title}
                                    <span className="text-gray-500 ml-2">({req.standardName})</span>
                                  </span>
                                </label>
                              ))
                            ) : (
                              <p className="text-sm text-gray-500 p-2">No requirements available. Please select a program with standards.</p>
                            )}
                          </div>
                        </div>
                      )}
                      <button
                        onClick={handleAddMapping}
                        disabled={!mappingFormData.programId || mappingFormData.standardRequirementIds.length === 0 || selectedControl.status === 'DEPRECATED'}
                        className="w-full px-3 py-2 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                      >
                        {selectedControl.status === 'DEPRECATED' ? 'Cannot map deprecated controls' : 'Create Mapping'}
                      </button>
                    </div>
                  </div>

                  {/* Existing Mappings */}
                  <div>
                    <h4 className="font-semibold text-gray-900 mb-3">Existing Mappings</h4>
                    {selectedControl.mappings && selectedControl.mappings.length > 0 ? (
                      <div className="space-y-2">
                        {selectedControl.mappings.map((mapping) => (
                          <div key={mapping.id} className="border border-gray-200 rounded-lg p-4">
                            <div className="flex justify-between items-start">
                              <div className="flex-1">
                                <div className="flex items-center gap-2 mb-1">
                                  <span className="font-medium text-sm">{mapping.standardRequirementCode}</span>
                                  <span className="text-gray-400">→</span>
                                  <span className="text-sm text-gray-600">{mapping.standardRequirementTitle}</span>
                                </div>
                                <p className="text-xs text-gray-500">
                                  Standard: {mapping.standardName} | Program: {mapping.programName || 'N/A'}
                                </p>
                              </div>
                              <button
                                onClick={() => handleRemoveMapping(mapping.id)}
                                className="text-red-600 hover:text-red-900 ml-4"
                                title="Remove Mapping"
                              >
                                <X size={18} />
                              </button>
                            </div>
                          </div>
                        ))}
                      </div>
                    ) : (
                      <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                        <GitBranch className="mx-auto mb-2 text-gray-400" size={32} />
                        <p>No mappings yet.</p>
                        <p className="text-sm mt-1">Map this control to standard requirements above.</p>
                      </div>
                    )}
                  </div>
                </div>
              )}

              {/* Implementations Tab (UC-C2) */}
              {activeTab === 'implementations' && (
                <div className="space-y-6">
                  <div className="flex justify-between items-center">
                    <h4 className="font-semibold text-gray-900">Control Implementations</h4>
                    <button
                      onClick={() => {
                        setEditingImpl(null)
                        resetImplForm()
                        setShowImplModal(true)
                      }}
                      className="flex items-center gap-2 px-3 py-1.5 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700"
                    >
                      <Plus size={16} />
                      Add Implementation
                    </button>
                  </div>

                  {implementations.length > 0 ? (
                    <div className="space-y-3">
                      {implementations.map((impl) => (
                        <div key={impl.id} className="border border-gray-200 rounded-lg p-4 hover:bg-gray-50">
                          <div className="flex justify-between items-start">
                            <div className="flex-1">
                              <div className="flex items-center gap-3 mb-2">
                                <h5 className="font-medium text-gray-900">{impl.name}</h5>
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getImplStatusColor(impl.status)}`}>
                                  {impl.status}
                                </span>
                              </div>
                              {impl.description && (
                                <p className="text-sm text-gray-600 mb-2">{impl.description}</p>
                              )}
                              <div className="grid grid-cols-2 gap-4 text-xs text-gray-500">
                                {impl.relatedAssets && (
                                  <div>
                                    <span className="font-medium">Related Assets:</span> {impl.relatedAssets}
                                  </div>
                                )}
                                {impl.ownerName && (
                                  <div>
                                    <span className="font-medium">Owner:</span> {impl.ownerName}
                                  </div>
                                )}
                                {impl.evidenceLinks && (
                                  <div className="col-span-2">
                                    <span className="font-medium">Evidence Links:</span> {impl.evidenceLinks}
                                  </div>
                                )}
                                {impl.status === 'RETIRED' && (
                                  <div className="col-span-2 text-xs text-gray-500 italic">
                                    Retired implementation - historical linkage preserved for audits
                                  </div>
                                )}
                              </div>
                            </div>
                            <div className="flex gap-2 ml-4">
                              <button
                                onClick={() => handleEditImplementation(impl)}
                                disabled={impl.status === 'RETIRED'}
                                className="text-primary-600 hover:text-primary-900 disabled:text-gray-400 disabled:cursor-not-allowed"
                                title={impl.status === 'RETIRED' ? 'Cannot edit retired implementations' : 'Edit'}
                              >
                                <Edit size={18} />
                              </button>
                              {impl.status !== 'RETIRED' && (
                                <button
                                  onClick={() => handleRetireImplementation(impl)}
                                  className="text-orange-600 hover:text-orange-900"
                                  title="Retire (preserve historical linkage)"
                                >
                                  <X size={18} />
                                </button>
                              )}
                              <button
                                onClick={() => handleDeleteImplementation(impl.id)}
                                className="text-red-600 hover:text-red-900"
                                title="Delete"
                              >
                                <Trash2 size={18} />
                              </button>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                      <Link2 className="mx-auto mb-2 text-gray-400" size={32} />
                      <p>No implementations yet.</p>
                      <p className="text-sm mt-1">Add an implementation to document how this control is actually implemented.</p>
                    </div>
                  )}
                </div>
              )}

              {/* Approvals Tab (UC-C4) */}
              {activeTab === 'approvals' && (
                <div className="space-y-6">
                  <div className="flex justify-between items-center">
                    <h4 className="font-semibold text-gray-900">Approval Workflow</h4>
                    {selectedControl && selectedControl.workflowStatus === 'DRAFT' && !currentApproval && (
                      <button
                        onClick={() => {
                          setApprovalFormData({ approverId: null, comments: '' })
                          setShowApprovalModal(true)
                        }}
                        className="flex items-center gap-2 px-3 py-1.5 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700"
                      >
                        <Clock size={16} />
                        Submit for Approval
                      </button>
                    )}
                  </div>

                  {/* Current Approval Status */}
                  {currentApproval && (
                    <div className="border border-yellow-200 bg-yellow-50 rounded-lg p-4">
                      <div className="flex items-center gap-2 mb-2">
                        <Clock className="text-yellow-600" size={20} />
                        <h5 className="font-semibold text-gray-900">Pending Approval</h5>
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getApprovalStatusColor(currentApproval.status)}`}>
                          {currentApproval.status}
                        </span>
                      </div>
                      <div className="text-sm text-gray-600 space-y-1">
                        <p><span className="font-medium">Approver:</span> {currentApproval.approverName || 'Not assigned'}</p>
                        <p><span className="font-medium">Requested by:</span> {currentApproval.requestedByName}</p>
                        {currentApproval.comments && <p><span className="font-medium">Comments:</span> {currentApproval.comments}</p>}
                        {currentApproval.requestedAt && (
                          <p><span className="font-medium">Requested:</span> {new Date(currentApproval.requestedAt).toLocaleString()}</p>
                        )}
                      </div>
                      {currentApproval.approverId === user?.id && (
                        <button
                          onClick={() => {
                            setSelectedApproval(currentApproval)
                            setDecisionFormData({ decision: 'APPROVE', comments: '', changeRequestDetails: '' })
                            setShowDecisionModal(true)
                          }}
                          className="mt-3 px-4 py-2 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700"
                        >
                          Review & Decide
                        </button>
                      )}
                    </div>
                  )}

                  {/* Workflow Status */}
                  {selectedControl && (
                    <div className="border border-gray-200 rounded-lg p-4">
                      <div className="flex items-center gap-3">
                        <span className="text-sm font-medium text-gray-700">Workflow Status:</span>
                        <span className={`px-3 py-1 text-sm font-semibold rounded-full ${getWorkflowStatusColor(selectedControl.workflowStatus)}`}>
                          {selectedControl.workflowStatus || 'DRAFT'}
                        </span>
                      </div>
                      {selectedControl.workflowStatus === 'CHANGES_REQUESTED' && currentApproval?.changeRequestDetails && (
                        <div className="mt-3 p-3 bg-orange-50 border border-orange-200 rounded">
                          <p className="text-sm font-medium text-orange-900 mb-1">Change Request Details:</p>
                          <p className="text-sm text-orange-800">{currentApproval.changeRequestDetails}</p>
                        </div>
                      )}
                    </div>
                  )}

                  {/* Approval History */}
                  <div>
                    <h4 className="font-semibold text-gray-900 mb-3">Approval History</h4>
                    {approvalHistory.length > 0 ? (
                      <div className="space-y-3">
                        {approvalHistory.map((approval) => (
                          <div key={approval.id} className="border border-gray-200 rounded-lg p-4">
                            <div className="flex items-center justify-between mb-2">
                              <div className="flex items-center gap-3">
                                {approval.decision === 'APPROVE' && <CheckCircle className="text-green-600" size={20} />}
                                {approval.decision === 'REJECT' && <XCircle className="text-red-600" size={20} />}
                                {approval.decision === 'REQUEST_CHANGES' && <AlertCircle className="text-orange-600" size={20} />}
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getApprovalStatusColor(approval.status)}`}>
                                  {approval.status}
                                </span>
                                {approval.decision && (
                                  <span className="text-sm text-gray-600">Decision: {approval.decision}</span>
                                )}
                              </div>
                              {approval.decisionDate && (
                                <span className="text-xs text-gray-500">
                                  {new Date(approval.decisionDate).toLocaleString()}
                                </span>
                              )}
                            </div>
                            <div className="text-sm text-gray-600 space-y-1">
                              <p><span className="font-medium">Approver:</span> {approval.approverName || 'N/A'}</p>
                              <p><span className="font-medium">Requested by:</span> {approval.requestedByName || 'N/A'}</p>
                              {approval.comments && <p><span className="font-medium">Comments:</span> {approval.comments}</p>}
                              {approval.changeRequestDetails && (
                                <p><span className="font-medium">Change Request:</span> {approval.changeRequestDetails}</p>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>
                    ) : (
                      <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                        <Clock className="mx-auto mb-2 text-gray-400" size={32} />
                        <p>No approval history yet.</p>
                      </div>
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Submit for Approval Modal (UC-C4) */}
      {showApprovalModal && selectedControl && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-md w-full mx-4">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">Submit for Approval</h2>
            </div>
            <form
              onSubmit={(e) => {
                e.preventDefault()
                handleSubmitForApproval()
              }}
              className="p-6 space-y-4"
            >
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Approver (Optional)</label>
                <select
                  value={approvalFormData.approverId || ''}
                  onChange={(e) => setApprovalFormData({ ...approvalFormData, approverId: e.target.value ? parseInt(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Auto-assign (default approver)</option>
                  {users.filter(u => u.id !== user?.id).map(u => (
                    <option key={u.id} value={u.id}>{u.username}</option>
                  ))}
                </select>
                <p className="text-xs text-gray-500 mt-1">Leave empty to auto-assign to default approver</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Comments</label>
                <textarea
                  value={approvalFormData.comments}
                  onChange={(e) => setApprovalFormData({ ...approvalFormData, comments: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Add any comments for the approver..."
                />
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => {
                    setShowApprovalModal(false)
                    setApprovalFormData({ approverId: null, comments: '' })
                  }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Submit
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Approval Decision Modal (UC-C4) */}
      {showDecisionModal && selectedApproval && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-md w-full mx-4">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">Make Approval Decision</h2>
            </div>
            <form
              onSubmit={(e) => {
                e.preventDefault()
                handleMakeDecision()
              }}
              className="p-6 space-y-4"
            >
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Decision *</label>
                <select
                  value={decisionFormData.decision}
                  onChange={(e) => setDecisionFormData({ ...decisionFormData, decision: e.target.value, changeRequestDetails: '' })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="APPROVE">Approve</option>
                  <option value="REJECT">Reject</option>
                  <option value="REQUEST_CHANGES">Request Changes</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Comments</label>
                <textarea
                  value={decisionFormData.comments}
                  onChange={(e) => setDecisionFormData({ ...decisionFormData, comments: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Add decision comments..."
                />
              </div>
              {decisionFormData.decision === 'REQUEST_CHANGES' && (
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Change Request Details *</label>
                  <textarea
                    value={decisionFormData.changeRequestDetails}
                    onChange={(e) => setDecisionFormData({ ...decisionFormData, changeRequestDetails: e.target.value })}
                    rows="3"
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    placeholder="Describe what changes are needed..."
                    required
                  />
                </div>
              )}
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => {
                    setShowDecisionModal(false)
                    setSelectedApproval(null)
                    setDecisionFormData({ decision: 'APPROVE', comments: '', changeRequestDetails: '' })
                  }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className={`px-4 py-2 text-white rounded-lg ${
                    decisionFormData.decision === 'APPROVE' ? 'bg-green-600 hover:bg-green-700' :
                    decisionFormData.decision === 'REJECT' ? 'bg-red-600 hover:bg-red-700' :
                    'bg-orange-600 hover:bg-orange-700'
                  }`}
                >
                  {decisionFormData.decision === 'APPROVE' ? 'Approve' :
                   decisionFormData.decision === 'REJECT' ? 'Reject' :
                   'Request Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Implementation Create/Edit Modal (UC-C2) */}
      {showImplModal && selectedControl && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">
                {editingImpl ? 'Edit Implementation' : 'Create New Implementation'}
              </h2>
            </div>
            <form
              onSubmit={(e) => {
                e.preventDefault()
                if (editingImpl) {
                  handleUpdateImplementation()
                } else {
                  handleCreateImplementation()
                }
              }}
              className="p-6 space-y-4"
            >
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
                <input
                  type="text"
                  value={implFormData.name}
                  onChange={(e) => setImplFormData({ ...implFormData, name: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea
                  value={implFormData.description}
                  onChange={(e) => setImplFormData({ ...implFormData, description: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Describe how this control is implemented..."
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Related Assets/Systems</label>
                <input
                  type="text"
                  value={implFormData.relatedAssets}
                  onChange={(e) => setImplFormData({ ...implFormData, relatedAssets: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., Active Directory, Firewall, SharePoint"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                  <select
                    value={implFormData.status}
                    onChange={(e) => setImplFormData({ ...implFormData, status: e.target.value })}
                    disabled={editingImpl && editingImpl.status === 'RETIRED'}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 disabled:bg-gray-100 disabled:cursor-not-allowed"
                  >
                    <option value="PLANNED">Planned</option>
                    <option value="IN_PROGRESS">In Progress</option>
                    <option value="IN_PLACE">In Place</option>
                    <option value="RETIRED" disabled={editingImpl && editingImpl.status !== 'RETIRED'}>
                      Retired {editingImpl && editingImpl.status !== 'RETIRED' ? '(use Retire button)' : ''}
                    </option>
                  </select>
                  {editingImpl && editingImpl.status === 'RETIRED' && (
                    <p className="text-xs text-gray-500 mt-1">
                      Retired implementations cannot be reactivated. Historical linkage is preserved for audits.
                    </p>
                  )}
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Owner</label>
                  <select
                    value={implFormData.ownerId || ''}
                    onChange={(e) => setImplFormData({ ...implFormData, ownerId: e.target.value ? parseInt(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Select owner...</option>
                    {users.map(user => (
                      <option key={user.id} value={user.id}>{user.username}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Evidence Links</label>
                <input
                  type="text"
                  value={implFormData.evidenceLinks}
                  onChange={(e) => setImplFormData({ ...implFormData, evidenceLinks: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., SharePoint:/ISMS/Evidence, Jira:IMP-123"
                />
                <p className="text-xs text-gray-500 mt-1">Comma-separated URLs or references to evidence</p>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => {
                    setShowImplModal(false)
                    setEditingImpl(null)
                    resetImplForm()
                  }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  {editingImpl ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default ControlCatalog
