import { useState, useEffect } from 'react'
import { Plus, Edit, Trash2, Search, FolderKanban, Eye, X, Link2, FileText, PlusCircle, GitBranch, AlertCircle } from 'lucide-react'
import { programAPI, standardAPI, userAPI } from '../services/api'
import { useAuth } from '../contexts/AuthContext'

const Programs = () => {
  const { user } = useAuth()
  const [programs, setPrograms] = useState([])
  const [standards, setStandards] = useState([])
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [showStandardModal, setShowStandardModal] = useState(false)
  const [showRequirementModal, setShowRequirementModal] = useState(false)
  const [showCrossMappingModal, setShowCrossMappingModal] = useState(false)
  const [showOverlapsModal, setShowOverlapsModal] = useState(false)
  const [editingProgram, setEditingProgram] = useState(null)
  const [selectedProgram, setSelectedProgram] = useState(null)
  const [selectedStandard, setSelectedStandard] = useState(null)
  const [crossMappings, setCrossMappings] = useState([])
  const [overlappingRequirements, setOverlappingRequirements] = useState([])
  const [activeTab, setActiveTab] = useState('standards') // 'standards' or 'crossMappings'
  const [searchTerm, setSearchTerm] = useState('')
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    status: 'DRAFT',
    startDate: '',
    targetMaturity: '',
    ownerId: null,
  })
  const [requirementFormData, setRequirementFormData] = useState({
    code: '',
    title: '',
    description: '',
    category: '',
  })

  useEffect(() => {
    loadPrograms()
    loadStandards()
    loadUsers()
  }, [])

  const loadPrograms = async () => {
    try {
      setLoading(true)
      setError(null)
      const response = await programAPI.getAll()
      setPrograms(response.data || [])
    } catch (err) {
      console.error('Failed to load programs:', err)
      setError('Failed to load programs. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const loadStandards = async () => {
    try {
      const response = await standardAPI.getAll(false) // Get all standards including inactive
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

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingProgram) {
        await programAPI.update(editingProgram.id, formData)
      } else {
        // Set current user as owner if not specified
        if (!formData.ownerId && user) {
          // Try to find current user in users list
          const currentUser = users.find(u => u.username === user.username)
          if (currentUser) {
            formData.ownerId = currentUser.id
          }
        }
        await programAPI.create(formData)
      }
      setShowModal(false)
      setEditingProgram(null)
      resetForm()
      loadPrograms()
    } catch (err) {
      console.error('Failed to save program:', err)
      alert('Failed to save program. Please try again.')
    }
  }

  const handleEdit = (program) => {
    setEditingProgram(program)
    setFormData({
      name: program.name || '',
      description: program.description || '',
      status: program.status || 'DRAFT',
      startDate: program.startDate ? program.startDate.split('T')[0] : '',
      targetMaturity: program.targetMaturity || '',
      ownerId: program.ownerId || null,
    })
    setShowModal(true)
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this program?')) return
    try {
      await programAPI.delete(id)
      loadPrograms()
    } catch (err) {
      console.error('Failed to delete program:', err)
      alert('Failed to delete program. Please try again.')
    }
  }

  const handleViewDetails = async (program) => {
    try {
      const response = await programAPI.getById(program.id)
      setSelectedProgram(response.data)
      setActiveTab('standards')
      // Load cross-mappings for this program
      try {
        const crossMappingResponse = await programAPI.getCrossMappings(program.id)
        setCrossMappings(crossMappingResponse.data || [])
      } catch (err) {
        console.error('Failed to load cross-mappings:', err)
      }
    } catch (err) {
      console.error('Failed to load program details:', err)
      alert('Failed to load program details.')
    }
  }

  const handleFindOverlaps = async () => {
    if (!selectedProgram) return
    try {
      const response = await programAPI.findOverlappingRequirements(selectedProgram.id)
      setOverlappingRequirements(response.data || [])
      setShowOverlapsModal(true)
    } catch (err) {
      console.error('Failed to find overlapping requirements:', err)
      alert('Failed to find overlapping requirements. Please try again.')
    }
  }

  const handleCreateCrossMapping = async (sourceReqId, targetReqId, mappingType = 'EQUIVALENT', notes = '') => {
    if (!selectedProgram) return
    try {
      await programAPI.createCrossMapping(selectedProgram.id, {
        sourceRequirementId: sourceReqId,
        targetRequirementId: targetReqId,
        mappingType,
        notes,
      })
      // Reload cross-mappings
      const response = await programAPI.getCrossMappings(selectedProgram.id)
      setCrossMappings(response.data || [])
      alert('Cross-mapping created successfully!')
    } catch (err) {
      console.error('Failed to create cross-mapping:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to create cross-mapping.'
      alert(errorMsg)
    }
  }

  const handleDeleteCrossMapping = async (mappingId) => {
    if (!selectedProgram) return
    if (!window.confirm('Are you sure you want to remove this cross-mapping?')) return
    try {
      await programAPI.deleteCrossMapping(selectedProgram.id, mappingId)
      // Reload cross-mappings
      const response = await programAPI.getCrossMappings(selectedProgram.id)
      setCrossMappings(response.data || [])
    } catch (err) {
      console.error('Failed to delete cross-mapping:', err)
      alert('Failed to delete cross-mapping. Please try again.')
    }
  }

  const handleAddStandard = async (programId, standardId) => {
    try {
      await programAPI.addStandard(programId, standardId)
      loadPrograms()
      if (selectedProgram && selectedProgram.id === programId) {
        handleViewDetails({ id: programId })
      }
      setShowStandardModal(false)
    } catch (err) {
      console.error('Failed to add standard:', err)
      alert('Failed to add standard to program.')
    }
  }

  const handleRemoveStandard = async (programId, standardId) => {
    if (!window.confirm('Are you sure you want to remove this standard from the program?')) return
    try {
      await programAPI.removeStandard(programId, standardId)
      loadPrograms()
      if (selectedProgram && selectedProgram.id === programId) {
        handleViewDetails({ id: programId })
      }
    } catch (err) {
      console.error('Failed to remove standard:', err)
      alert('Failed to remove standard from program.')
    }
  }

  const handleAddRequirement = async () => {
    if (!selectedStandard) return
    try {
      await standardAPI.addRequirement(selectedStandard.id, requirementFormData)
      setShowRequirementModal(false)
      setRequirementFormData({ code: '', title: '', description: '', category: '' })
      // Reload standards to get updated requirements
      loadStandards()
      if (selectedProgram) {
        handleViewDetails(selectedProgram)
      }
    } catch (err) {
      console.error('Failed to add requirement:', err)
      alert('Failed to add requirement.')
    }
  }

  const handleManageRequirements = (standard) => {
    setSelectedStandard(standard)
    setShowRequirementModal(true)
  }

  const resetForm = () => {
    setFormData({
      name: '',
      description: '',
      status: 'DRAFT',
      startDate: '',
      targetMaturity: '',
      ownerId: null,
    })
  }

  const openCreateModal = () => {
    setEditingProgram(null)
    resetForm()
    setShowModal(true)
  }

  const closeModal = () => {
    setShowModal(false)
    setEditingProgram(null)
    resetForm()
  }

  const getStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'ACTIVE') return 'bg-green-100 text-green-800'
    if (s === 'INACTIVE') return 'bg-gray-100 text-gray-800'
    return 'bg-yellow-100 text-yellow-800'
  }

  const filteredPrograms = programs.filter(program =>
    program.name?.toLowerCase().includes(searchTerm.toLowerCase())
  )

  // Get standards not yet linked to selected program
  const getAvailableStandards = () => {
    if (!selectedProgram) return standards
    const linkedStandardIds = (selectedProgram.standards || []).map(s => s.id)
    return standards.filter(s => !linkedStandardIds.includes(s.id))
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
        <h1 className="text-2xl font-bold text-gray-900">Programs & Standards</h1>
        <button
          onClick={openCreateModal}
          className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
        >
          <Plus size={20} />
          New Program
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
              placeholder="Search programs..."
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
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Description</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Start Date</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Standards</th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredPrograms.length === 0 ? (
                <tr>
                  <td colSpan="6" className="px-6 py-8 text-center text-gray-500">
                    {programs.length === 0 ? 'No programs found. Create your first program.' : 'No programs match your search.'}
                  </td>
                </tr>
              ) : (
                filteredPrograms.map((program) => (
                  <tr key={program.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 text-sm font-medium text-gray-900">{program.name}</td>
                    <td className="px-6 py-4 text-sm text-gray-500 max-w-md truncate">{program.description || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {program.status && (
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(program.status)}`}>
                          {program.status}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {program.startDate ? new Date(program.startDate).toLocaleDateString() : '-'}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-500">
                      {program.standards && program.standards.length > 0 
                        ? `${program.standards.length} standard(s)`
                        : 'No standards'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <div className="flex justify-end gap-2">
                        <button
                          onClick={() => handleViewDetails(program)}
                          className="text-primary-600 hover:text-primary-900"
                          title="View Details"
                        >
                          <Eye size={18} />
                        </button>
                        <button
                          onClick={() => handleEdit(program)}
                          className="text-primary-600 hover:text-primary-900"
                          title="Edit"
                        >
                          <Edit size={18} />
                        </button>
                        <button
                          onClick={() => handleDelete(program.id)}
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

      {/* Create/Edit Program Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">
                {editingProgram ? 'Edit Program' : 'Create New Program'}
              </h2>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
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
                  <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                  <select
                    value={formData.status}
                    onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="DRAFT">Draft</option>
                    <option value="ACTIVE">Active</option>
                    <option value="INACTIVE">Inactive</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Start Date</label>
                  <input
                    type="date"
                    value={formData.startDate}
                    onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Owner</label>
                <select
                  value={formData.ownerId || ''}
                  onChange={(e) => setFormData({ ...formData, ownerId: e.target.value ? parseInt(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Select Owner</option>
                  {users.map(u => (
                    <option key={u.id} value={u.id}>{u.username} {u.fullName ? `(${u.fullName})` : ''}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Target Maturity</label>
                <input
                  type="text"
                  value={formData.targetMaturity}
                  onChange={(e) => setFormData({ ...formData, targetMaturity: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., Level 3, Mature, etc."
                />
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
                  {editingProgram ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Program Details Modal with Standards Management */}
      {selectedProgram && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-5xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Program Details: {selectedProgram.name}</h2>
              <button
                onClick={() => setSelectedProgram(null)}
                className="text-gray-400 hover:text-gray-600 text-2xl"
              >
                ×
              </button>
            </div>
            <div className="p-6 space-y-6">
              {/* Program Info */}
              <div>
                <h3 className="font-semibold text-gray-900 mb-2">{selectedProgram.name}</h3>
                <p className="text-sm text-gray-600 mb-4">{selectedProgram.description}</p>
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <span className="text-gray-500">Status:</span> {selectedProgram.status || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Start Date:</span> {selectedProgram.startDate ? new Date(selectedProgram.startDate).toLocaleDateString() : '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Target Maturity:</span> {selectedProgram.targetMaturity || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Owner:</span> {selectedProgram.ownerName || '-'}
                  </div>
                </div>
              </div>

              {/* Tabs */}
              <div className="border-b border-gray-200">
                <div className="flex gap-4">
                  <button
                    onClick={() => setActiveTab('standards')}
                    className={`px-4 py-2 text-sm font-medium border-b-2 ${
                      activeTab === 'standards'
                        ? 'border-primary-600 text-primary-600'
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                    }`}
                  >
                    Standards
                  </button>
                  <button
                    onClick={() => setActiveTab('crossMappings')}
                    className={`px-4 py-2 text-sm font-medium border-b-2 ${
                      activeTab === 'crossMappings'
                        ? 'border-primary-600 text-primary-600'
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                    }`}
                  >
                    Cross-Mappings
                  </button>
                </div>
              </div>

              {/* Standards Section */}
              {activeTab === 'standards' && (
              <div>
                <div className="flex justify-between items-center mb-4 mt-4">
                  <h4 className="font-semibold text-gray-900">Standards</h4>
                  <button
                    onClick={() => setShowStandardModal(true)}
                    className="flex items-center gap-2 text-sm bg-primary-600 text-white px-3 py-1.5 rounded-lg hover:bg-primary-700"
                  >
                    <Link2 size={16} />
                    Add Standard
                  </button>
                </div>
                {selectedProgram.standards && selectedProgram.standards.length > 0 ? (
                  <div className="space-y-3">
                    {selectedProgram.standards.map((standard) => {
                      const fullStandard = standards.find(s => s.id === standard.id)
                      return (
                        <div key={standard.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div className="flex-1">
                              <div className="flex items-center gap-2 mb-2">
                                <p className="font-medium text-sm">{standard.name}</p>
                                {standard.version && (
                                  <span className="text-xs text-gray-500">v{standard.version}</span>
                                )}
                                {!standard.active && (
                                  <span className="px-2 py-0.5 text-xs bg-gray-100 text-gray-600 rounded">Inactive</span>
                                )}
                              </div>
                              {fullStandard?.description && (
                                <p className="text-sm text-gray-600 mb-2">{fullStandard.description}</p>
                              )}
                              {fullStandard?.requirements && fullStandard.requirements.length > 0 && (
                                <div className="mt-2">
                                  <p className="text-xs text-gray-500 mb-1">
                                    {fullStandard.requirements.length} requirement(s)
                                  </p>
                                  <div className="flex flex-wrap gap-1">
                                    {fullStandard.requirements.slice(0, 5).map((req, idx) => (
                                      <span key={idx} className="px-2 py-0.5 text-xs bg-gray-100 text-gray-700 rounded">
                                        {req.code}
                                      </span>
                                    ))}
                                    {fullStandard.requirements.length > 5 && (
                                      <span className="px-2 py-0.5 text-xs text-gray-500">
                                        +{fullStandard.requirements.length - 5} more
                                      </span>
                                    )}
                                  </div>
                                </div>
                              )}
                            </div>
                            <div className="flex gap-2 ml-4">
                              <button
                                onClick={() => handleManageRequirements(fullStandard || standard)}
                                className="text-primary-600 hover:text-primary-900"
                                title="Manage Requirements"
                              >
                                <FileText size={18} />
                              </button>
                              <button
                                onClick={() => handleRemoveStandard(selectedProgram.id, standard.id)}
                                className="text-red-600 hover:text-red-900"
                                title="Remove Standard"
                              >
                                <X size={18} />
                              </button>
                            </div>
                          </div>
                        </div>
                      )
                    })}
                  </div>
                ) : (
                  <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                    <p>No standards linked to this program.</p>
                    <button
                      onClick={() => setShowStandardModal(true)}
                      className="mt-2 text-primary-600 hover:text-primary-700 text-sm"
                    >
                      Add your first standard
                    </button>
                  </div>
                )}
              </div>
              )}

              {/* Cross-Mappings Section */}
              {activeTab === 'crossMappings' && (
              <div className="mt-4">
                <div className="flex justify-between items-center mb-4">
                  <h4 className="font-semibold text-gray-900">Cross-Mappings</h4>
                  <div className="flex gap-2">
                    <button
                      onClick={handleFindOverlaps}
                      className="flex items-center gap-2 text-sm bg-blue-600 text-white px-3 py-1.5 rounded-lg hover:bg-blue-700"
                    >
                      <AlertCircle size={16} />
                      Find Overlaps
                    </button>
                    <button
                      onClick={() => setShowCrossMappingModal(true)}
                      className="flex items-center gap-2 text-sm bg-primary-600 text-white px-3 py-1.5 rounded-lg hover:bg-primary-700"
                    >
                      <GitBranch size={16} />
                      Create Mapping
                    </button>
                  </div>
                </div>
                {crossMappings.length > 0 ? (
                  <div className="space-y-3 max-h-96 overflow-y-auto">
                    {crossMappings.map((mapping) => (
                      <div key={mapping.id} className="border border-gray-200 rounded-lg p-4">
                        <div className="flex justify-between items-start">
                          <div className="flex-1">
                            <div className="flex items-center gap-3 mb-2">
                              <div className="flex-1">
                                <div className="flex items-center gap-2">
                                  <span className="font-medium text-sm">
                                    {mapping.sourceRequirement?.code || 'N/A'}
                                  </span>
                                  <span className="text-gray-400">→</span>
                                  <span className="font-medium text-sm">
                                    {mapping.targetRequirement?.code || 'N/A'}
                                  </span>
                                </div>
                                <p className="text-xs text-gray-500 mt-1">
                                  {mapping.sourceRequirement?.standardName} → {mapping.targetRequirement?.standardName}
                                </p>
                              </div>
                              {mapping.mappingType && (
                                <span className={`px-2 py-1 text-xs rounded ${
                                  mapping.mappingType === 'EQUIVALENT' ? 'bg-green-100 text-green-700' :
                                  mapping.mappingType === 'SIMILAR' ? 'bg-blue-100 text-blue-700' :
                                  'bg-gray-100 text-gray-700'
                                }`}>
                                  {mapping.mappingType}
                                </span>
                              )}
                            </div>
                            <div className="text-sm text-gray-700">
                              <p className="font-medium">{mapping.sourceRequirement?.title}</p>
                              <p className="text-xs text-gray-500 mt-1">→ {mapping.targetRequirement?.title}</p>
                            </div>
                            {mapping.notes && (
                              <p className="text-xs text-gray-600 mt-2 italic">{mapping.notes}</p>
                            )}
                          </div>
                          <button
                            onClick={() => handleDeleteCrossMapping(mapping.id)}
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
                    <p>No cross-mappings yet.</p>
                    <p className="text-sm mt-1">Click "Find Overlaps" to discover similar requirements, or create a mapping manually.</p>
                  </div>
                )}
              </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Add Standard Modal */}
      {showStandardModal && selectedProgram && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[80vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Add Standard to Program</h2>
              <button
                onClick={() => setShowStandardModal(false)}
                className="text-gray-400 hover:text-gray-600"
              >
                ×
              </button>
            </div>
            <div className="p-6">
              <p className="text-sm text-gray-600 mb-4">
                Select a standard to add to <strong>{selectedProgram.name}</strong>
              </p>
              <div className="space-y-2 max-h-96 overflow-y-auto">
                {getAvailableStandards().length === 0 ? (
                  <p className="text-center text-gray-500 py-4">All available standards are already linked.</p>
                ) : (
                  getAvailableStandards().map((standard) => (
                    <div
                      key={standard.id}
                      className="border border-gray-200 rounded-lg p-3 hover:bg-gray-50 cursor-pointer"
                      onClick={() => handleAddStandard(selectedProgram.id, standard.id)}
                    >
                      <div className="flex justify-between items-start">
                        <div>
                          <p className="font-medium text-sm">{standard.name}</p>
                          {standard.code && (
                            <p className="text-xs text-gray-500">Code: {standard.code}</p>
                          )}
                          {standard.description && (
                            <p className="text-sm text-gray-600 mt-1">{standard.description}</p>
                          )}
                        </div>
                        <button className="text-primary-600 hover:text-primary-700">
                          <PlusCircle size={20} />
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Manage Requirements Modal */}
      {showRequirementModal && selectedStandard && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">
                Manage Requirements: {selectedStandard.name}
              </h2>
              <button
                onClick={() => {
                  setShowRequirementModal(false)
                  setSelectedStandard(null)
                  setRequirementFormData({ code: '', title: '', description: '', category: '' })
                }}
                className="text-gray-400 hover:text-gray-600"
              >
                ×
              </button>
            </div>
            <div className="p-6 space-y-6">
              {/* Add New Requirement Form */}
              <div className="border border-gray-200 rounded-lg p-4 bg-gray-50">
                <h3 className="font-semibold text-gray-900 mb-3">Add New Requirement</h3>
                <div className="space-y-3">
                  <div className="grid grid-cols-2 gap-3">
                    <div>
                      <label className="block text-xs font-medium text-gray-700 mb-1">Code * (e.g., A.5.1)</label>
                      <input
                        type="text"
                        value={requirementFormData.code}
                        onChange={(e) => setRequirementFormData({ ...requirementFormData, code: e.target.value })}
                        className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                        placeholder="A.5.1"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-medium text-gray-700 mb-1">Category</label>
                      <input
                        type="text"
                        value={requirementFormData.category}
                        onChange={(e) => setRequirementFormData({ ...requirementFormData, category: e.target.value })}
                        className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                        placeholder="Access Control"
                      />
                    </div>
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-gray-700 mb-1">Title *</label>
                    <input
                      type="text"
                      value={requirementFormData.title}
                      onChange={(e) => setRequirementFormData({ ...requirementFormData, title: e.target.value })}
                      className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                      required
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-gray-700 mb-1">Description</label>
                    <textarea
                      value={requirementFormData.description}
                      onChange={(e) => setRequirementFormData({ ...requirementFormData, description: e.target.value })}
                      rows="2"
                      className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                    />
                  </div>
                  <button
                    onClick={handleAddRequirement}
                    disabled={!requirementFormData.code || !requirementFormData.title}
                    className="w-full px-3 py-2 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                  >
                    Add Requirement
                  </button>
                </div>
              </div>

              {/* Existing Requirements List */}
              <div>
                <h3 className="font-semibold text-gray-900 mb-3">
                  Existing Requirements ({selectedStandard.requirements?.length || 0})
                </h3>
                {selectedStandard.requirements && selectedStandard.requirements.length > 0 ? (
                  <div className="space-y-2 max-h-64 overflow-y-auto">
                    {selectedStandard.requirements.map((req, idx) => (
                      <div key={idx} className="border border-gray-200 rounded-lg p-3">
                        <div className="flex justify-between items-start">
                          <div>
                            <div className="flex items-center gap-2 mb-1">
                              <span className="font-medium text-sm">{req.code}</span>
                              {req.category && (
                                <span className="px-2 py-0.5 text-xs bg-blue-100 text-blue-700 rounded">
                                  {req.category}
                                </span>
                              )}
                            </div>
                            <p className="font-medium text-sm text-gray-900">{req.title}</p>
                            {req.description && (
                              <p className="text-xs text-gray-600 mt-1">{req.description}</p>
                            )}
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-center text-gray-500 py-4 border border-gray-200 rounded-lg">
                    No requirements yet. Add your first requirement above.
                  </p>
                )}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Overlapping Requirements Modal */}
      {showOverlapsModal && selectedProgram && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Overlapping Requirements</h2>
              <button
                onClick={() => setShowOverlapsModal(false)}
                className="text-gray-400 hover:text-gray-600 text-2xl"
              >
                ×
              </button>
            </div>
            <div className="p-6">
              <p className="text-sm text-gray-600 mb-4">
                The following requirements from different standards appear to be similar. You can create cross-mappings to link them.
              </p>
              {overlappingRequirements.length > 0 ? (
                <div className="space-y-3">
                  {overlappingRequirements.map((suggestion, idx) => (
                    <div key={idx} className="border border-gray-200 rounded-lg p-4">
                      <div className="flex justify-between items-start">
                        <div className="flex-1">
                          <div className="flex items-center gap-3 mb-2">
                            <div>
                              <span className="font-medium text-sm">
                                {suggestion.sourceRequirement?.code} ({suggestion.sourceRequirement?.standardName})
                              </span>
                              <span className="text-gray-400 mx-2">→</span>
                              <span className="font-medium text-sm">
                                {suggestion.targetRequirement?.code} ({suggestion.targetRequirement?.standardName})
                              </span>
                            </div>
                            {suggestion.mappingType && (
                              <span className="px-2 py-1 text-xs bg-blue-100 text-blue-700 rounded">
                                {suggestion.mappingType}
                              </span>
                            )}
                          </div>
                          <p className="text-sm text-gray-700 mb-1">
                            <strong>{suggestion.sourceRequirement?.title}</strong>
                          </p>
                          <p className="text-sm text-gray-600">
                            → <strong>{suggestion.targetRequirement?.title}</strong>
                          </p>
                          {suggestion.notes && (
                            <p className="text-xs text-gray-500 mt-1">{suggestion.notes}</p>
                          )}
                        </div>
                        <button
                          onClick={() => {
                            handleCreateCrossMapping(
                              suggestion.sourceRequirement?.id,
                              suggestion.targetRequirement?.id,
                              suggestion.mappingType,
                              suggestion.notes
                            )
                            setShowOverlapsModal(false)
                          }}
                          className="ml-4 px-3 py-1.5 text-sm bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                        >
                          Create Mapping
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                  <p>No overlapping requirements found.</p>
                  <p className="text-sm mt-1">This may mean requirements are already mapped or standards don't have similar requirements.</p>
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Create Cross-Mapping Modal */}
      {showCrossMappingModal && selectedProgram && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Create Cross-Mapping</h2>
              <button
                onClick={() => setShowCrossMappingModal(false)}
                className="text-gray-400 hover:text-gray-600 text-2xl"
              >
                ×
              </button>
            </div>
            <div className="p-6">
              <p className="text-sm text-gray-600 mb-4">
                Select two requirements from different standards to create a cross-mapping.
              </p>
              {selectedProgram.standards && selectedProgram.standards.length >= 2 ? (
                <CreateCrossMappingForm
                  program={selectedProgram}
                  standards={standards}
                  onCreate={(sourceReqId, targetReqId, mappingType, notes) => {
                    handleCreateCrossMapping(sourceReqId, targetReqId, mappingType, notes)
                    setShowCrossMappingModal(false)
                  }}
                />
              ) : (
                <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                  <p>You need at least 2 standards in this program to create cross-mappings.</p>
                  <p className="text-sm mt-1">Please add more standards first.</p>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

// Helper component for creating cross-mappings
const CreateCrossMappingForm = ({ program, standards, onCreate }) => {
  const [sourceStandardId, setSourceStandardId] = useState('')
  const [targetStandardId, setTargetStandardId] = useState('')
  const [sourceRequirementId, setSourceRequirementId] = useState('')
  const [targetRequirementId, setTargetRequirementId] = useState('')
  const [mappingType, setMappingType] = useState('EQUIVALENT')
  const [notes, setNotes] = useState('')
  const [sourceRequirements, setSourceRequirements] = useState([])
  const [targetRequirements, setTargetRequirements] = useState([])

  useEffect(() => {
    if (sourceStandardId) {
      const standard = standards.find(s => s.id === parseInt(sourceStandardId))
      if (standard && standard.requirements) {
        setSourceRequirements(standard.requirements)
      } else {
        // Load standard details
        standardAPI.getById(sourceStandardId).then(response => {
          setSourceRequirements(response.data.requirements || [])
        }).catch(err => {
          console.error('Failed to load standard:', err)
          setSourceRequirements([])
        })
      }
    } else {
      setSourceRequirements([])
    }
  }, [sourceStandardId, standards])

  useEffect(() => {
    if (targetStandardId) {
      const standard = standards.find(s => s.id === parseInt(targetStandardId))
      if (standard && standard.requirements) {
        setTargetRequirements(standard.requirements)
      } else {
        // Load standard details
        standardAPI.getById(targetStandardId).then(response => {
          setTargetRequirements(response.data.requirements || [])
        }).catch(err => {
          console.error('Failed to load standard:', err)
          setTargetRequirements([])
        })
      }
    } else {
      setTargetRequirements([])
    }
  }, [targetStandardId, standards])

  const handleSubmit = (e) => {
    e.preventDefault()
    if (sourceRequirementId && targetRequirementId && sourceRequirementId !== targetRequirementId) {
      onCreate(sourceRequirementId, targetRequirementId, mappingType, notes)
    } else {
      alert('Please select two different requirements.')
    }
  }

  const programStandards = program.standards || []

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">Source Standard</label>
          <select
            value={sourceStandardId}
            onChange={(e) => {
              setSourceStandardId(e.target.value)
              setSourceRequirementId('')
            }}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
            required
          >
            <option value="">Select standard...</option>
            {programStandards.map(standard => (
              <option key={standard.id} value={standard.id}>{standard.name}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">Target Standard</label>
          <select
            value={targetStandardId}
            onChange={(e) => {
              setTargetStandardId(e.target.value)
              setTargetRequirementId('')
            }}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
            required
          >
            <option value="">Select standard...</option>
            {programStandards.filter(s => s.id !== parseInt(sourceStandardId)).map(standard => (
              <option key={standard.id} value={standard.id}>{standard.name}</option>
            ))}
          </select>
        </div>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">Source Requirement</label>
          <select
            value={sourceRequirementId}
            onChange={(e) => setSourceRequirementId(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
            required
            disabled={!sourceStandardId}
          >
            <option value="">Select requirement...</option>
            {sourceRequirements.map(req => (
              <option key={req.id} value={req.id}>{req.code} - {req.title}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">Target Requirement</label>
          <select
            value={targetRequirementId}
            onChange={(e) => setTargetRequirementId(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
            required
            disabled={!targetStandardId}
          >
            <option value="">Select requirement...</option>
            {targetRequirements.map(req => (
              <option key={req.id} value={req.id}>{req.code} - {req.title}</option>
            ))}
          </select>
        </div>
      </div>
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-2">Mapping Type</label>
        <select
          value={mappingType}
          onChange={(e) => setMappingType(e.target.value)}
          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
        >
          <option value="EQUIVALENT">Equivalent</option>
          <option value="SIMILAR">Similar</option>
          <option value="RELATED">Related</option>
          <option value="SUBSET">Subset</option>
          <option value="SUPERSET">Superset</option>
        </select>
      </div>
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-2">Notes (Optional)</label>
        <textarea
          value={notes}
          onChange={(e) => setNotes(e.target.value)}
          rows="3"
          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
          placeholder="Add any notes about this mapping..."
        />
      </div>
      <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
        <button
          type="button"
          onClick={() => {/* Close handled by parent */}}
          className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
        >
          Cancel
        </button>
        <button
          type="submit"
          disabled={!sourceRequirementId || !targetRequirementId || sourceRequirementId === targetRequirementId}
          className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
        >
          Create Mapping
        </button>
      </div>
    </form>
  )
}

export default Programs
