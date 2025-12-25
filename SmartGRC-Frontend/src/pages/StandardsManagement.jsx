import { useState, useEffect } from 'react'
import { Plus, Edit, Trash2, Search, FileText, Eye, CheckCircle, XCircle, Settings, Upload, AlertCircle } from 'lucide-react'
import { standardAPI } from '../services/api'

const StandardsManagement = () => {
  const [standards, setStandards] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [showRequirementModal, setShowRequirementModal] = useState(false)
  const [showImportModal, setShowImportModal] = useState(false)
  const [editingStandard, setEditingStandard] = useState(null)
  const [editingRequirement, setEditingRequirement] = useState(null)
  const [selectedStandard, setSelectedStandard] = useState(null)
  const [searchTerm, setSearchTerm] = useState('')
  const [showActiveOnly, setShowActiveOnly] = useState(true)
  const [formData, setFormData] = useState({
    code: '',
    name: '',
    type: 'FRAMEWORK',
    version: '',
    source: '',
    description: '',
    active: true,
  })
  const [requirementFormData, setRequirementFormData] = useState({
    code: '',
    title: '',
    description: '',
    category: '',
  })
  // Import state (UC-P3)
  const [importFile, setImportFile] = useState(null)
  const [importFieldMapping, setImportFieldMapping] = useState({
    standardName: '',
    standardCode: '',
    standardType: '',
    standardVersion: '',
    standardSource: '',
    standardDescription: '',
    requirementCode: '',
    requirementTitle: '',
    requirementDescription: '',
    requirementCategory: '',
  })
  const [importOptions, setImportOptions] = useState({
    skipDuplicates: true,
    createStandardIfNotExists: true,
    createControls: false,
  })
  const [importValidation, setImportValidation] = useState(null)
  const [importResult, setImportResult] = useState(null)
  const [importLoading, setImportLoading] = useState(false)
  const [importStep, setImportStep] = useState('upload') // upload, mapping, validate, execute

  useEffect(() => {
    loadStandards()
  }, [showActiveOnly])

  const loadStandards = async () => {
    try {
      setLoading(true)
      setError(null)
      const response = await standardAPI.getAll(showActiveOnly)
      setStandards(response.data || [])
    } catch (err) {
      console.error('Failed to load standards:', err)
      setError('Failed to load standards. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingStandard) {
        await standardAPI.update(editingStandard.id, formData)
      } else {
        await standardAPI.create(formData)
      }
      setShowModal(false)
      setEditingStandard(null)
      resetForm()
      loadStandards()
    } catch (err) {
      console.error('Failed to save standard:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to save standard. Please try again.'
      alert(errorMsg)
    }
  }

  const handleEdit = (standard) => {
    setEditingStandard(standard)
    setFormData({
      code: standard.code || '',
      name: standard.name || '',
      type: standard.type || 'FRAMEWORK',
      version: standard.version || '',
      source: standard.source || '',
      description: standard.description || '',
      active: standard.active !== undefined ? standard.active : true,
    })
    setShowModal(true)
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to deactivate this standard? It will be preserved for historical records.')) return
    try {
      await standardAPI.deactivate(id)
      loadStandards()
    } catch (err) {
      console.error('Failed to deactivate standard:', err)
      alert('Failed to deactivate standard. Please try again.')
    }
  }

  const handleActivate = async (id) => {
    try {
      await standardAPI.activate(id)
      loadStandards()
    } catch (err) {
      console.error('Failed to activate standard:', err)
      alert('Failed to activate standard. Please try again.')
    }
  }

  const handleViewDetails = async (standard) => {
    try {
      const response = await standardAPI.getById(standard.id)
      setSelectedStandard(response.data)
    } catch (err) {
      console.error('Failed to load standard details:', err)
      alert('Failed to load standard details.')
    }
  }

  const handleManageRequirements = (standard) => {
    setSelectedStandard(standard)
    setShowRequirementModal(true)
    setEditingRequirement(null)
    setRequirementFormData({ code: '', title: '', description: '', category: '' })
  }

  const handleAddRequirement = async () => {
    if (!selectedStandard) return
    try {
      await standardAPI.addRequirement(selectedStandard.id, requirementFormData)
      setRequirementFormData({ code: '', title: '', description: '', category: '' })
      // Reload standard to get updated requirements
      const response = await standardAPI.getById(selectedStandard.id)
      setSelectedStandard(response.data)
      loadStandards()
    } catch (err) {
      console.error('Failed to add requirement:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to add requirement.'
      alert(errorMsg)
    }
  }

  const handleEditRequirement = (requirement) => {
    setEditingRequirement(requirement)
    setRequirementFormData({
      code: requirement.code || '',
      title: requirement.title || '',
      description: requirement.description || '',
      category: requirement.category || '',
    })
  }

  const handleUpdateRequirement = async () => {
    if (!selectedStandard || !editingRequirement) return
    try {
      await standardAPI.updateRequirement(selectedStandard.id, editingRequirement.id, requirementFormData)
      setEditingRequirement(null)
      setRequirementFormData({ code: '', title: '', description: '', category: '' })
      // Reload standard
      const response = await standardAPI.getById(selectedStandard.id)
      setSelectedStandard(response.data)
      loadStandards()
    } catch (err) {
      console.error('Failed to update requirement:', err)
      const errorMsg = err.response?.data?.message || err.message || 'Failed to update requirement.'
      alert(errorMsg)
    }
  }

  const handleDeleteRequirement = async (requirementId) => {
    if (!window.confirm('Are you sure you want to delete this requirement?')) return
    if (!selectedStandard) return
    try {
      await standardAPI.deleteRequirement(selectedStandard.id, requirementId)
      // Reload standard
      const response = await standardAPI.getById(selectedStandard.id)
      setSelectedStandard(response.data)
      loadStandards()
    } catch (err) {
      console.error('Failed to delete requirement:', err)
      alert('Failed to delete requirement.')
    }
  }

  const resetForm = () => {
    setFormData({
      code: '',
      name: '',
      type: 'FRAMEWORK',
      version: '',
      source: '',
      description: '',
      active: true,
    })
  }

  const openCreateModal = () => {
    setEditingStandard(null)
    resetForm()
    setShowModal(true)
  }

  // Import handlers (UC-P3)
  const handleFileSelect = (e) => {
    const file = e.target.files[0]
    if (file) {
      setImportFile(file)
      setImportStep('mapping')
      // Auto-detect columns if CSV
      if (file.name.endsWith('.csv')) {
        // Read first line to detect columns
        const reader = new FileReader()
        reader.onload = (event) => {
          const text = event.target.result
          const lines = text.split('\n')
          if (lines.length > 0) {
            const headers = lines[0].split(',').map(h => h.trim().replace(/"/g, ''))
            autoMapFields(headers)
          }
        }
        reader.readAsText(file)
      }
    }
  }

  const autoMapFields = (headers) => {
    const mapping = { ...importFieldMapping }
    headers.forEach(header => {
      const lower = header.toLowerCase()
      if (lower.includes('standard') && lower.includes('name')) mapping.standardName = header
      else if (lower.includes('standard') && lower.includes('code')) mapping.standardCode = header
      else if (lower.includes('requirement') && lower.includes('code')) mapping.requirementCode = header
      else if (lower.includes('requirement') && (lower.includes('title') || lower.includes('name'))) mapping.requirementTitle = header
      else if (lower.includes('requirement') && lower.includes('description')) mapping.requirementDescription = header
      else if (lower.includes('category')) mapping.requirementCategory = header
    })
    setImportFieldMapping(mapping)
  }

  const handleValidateImport = async () => {
    if (!importFile) {
      alert('Please select a file first')
      return
    }
    try {
      setImportLoading(true)
      const response = await standardAPI.validateImport(importFile, importFieldMapping)
      setImportValidation(response.data)
      setImportStep('validate')
      
      // Update field mapping with suggestions if available
      if (response.data.suggestedMapping) {
        setImportFieldMapping({ ...importFieldMapping, ...response.data.suggestedMapping })
      }
    } catch (err) {
      console.error('Failed to validate import:', err)
      alert('Failed to validate import. Please check the file format.')
    } finally {
      setImportLoading(false)
    }
  }

  const handleExecuteImport = async (dryRun = false) => {
    if (!importFile) {
      alert('Please select a file first')
      return
    }
    try {
      setImportLoading(true)
      const response = await standardAPI.executeImport(importFile, {
        dryRun,
        description: `Import from ${importFile.name}`,
        fieldMapping: importFieldMapping,
        importOptions: importOptions,
      })
      setImportResult(response.data)
      setImportStep('execute')
      
      if (!dryRun) {
        // Reload standards after successful import
        setTimeout(() => {
          loadStandards()
        }, 1000)
      }
    } catch (err) {
      console.error('Failed to execute import:', err)
      alert('Failed to execute import. Please try again.')
    } finally {
      setImportLoading(false)
    }
  }

  const resetImport = () => {
    setImportFile(null)
    setImportFieldMapping({
      standardName: '',
      standardCode: '',
      standardType: '',
      standardVersion: '',
      standardSource: '',
      standardDescription: '',
      requirementCode: '',
      requirementTitle: '',
      requirementDescription: '',
      requirementCategory: '',
    })
    setImportValidation(null)
    setImportResult(null)
    setImportStep('upload')
  }

  const openImportModal = () => {
    resetImport()
    setShowImportModal(true)
  }

  const closeModal = () => {
    setShowModal(false)
    setEditingStandard(null)
    resetForm()
  }

  const getTypeColor = (type) => {
    const t = type?.toUpperCase()
    if (t === 'FRAMEWORK') return 'bg-blue-100 text-blue-800'
    if (t === 'REGULATION') return 'bg-purple-100 text-purple-800'
    if (t === 'POLICY') return 'bg-green-100 text-green-800'
    if (t === 'LAW') return 'bg-red-100 text-red-800'
    return 'bg-gray-100 text-gray-800'
  }

  const filteredStandards = standards.filter(standard =>
    standard.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    standard.code?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    standard.source?.toLowerCase().includes(searchTerm.toLowerCase())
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
        <h1 className="text-2xl font-bold text-gray-900">Standards & Frameworks Management</h1>
        <div className="flex gap-2">
          <button
            onClick={openImportModal}
            className="flex items-center gap-2 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700"
          >
            <Upload size={20} />
            Import
          </button>
          <button
            onClick={openCreateModal}
            className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
          >
            <Plus size={20} />
            New Standard
          </button>
        </div>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg">
          {error}
        </div>
      )}

      {/* Filters */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4">
        <div className="flex gap-4 items-center">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
            <input
              type="text"
              placeholder="Search standards..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            />
          </div>
          <div className="flex items-center gap-2">
            <label className="flex items-center gap-2 text-sm text-gray-700">
              <input
                type="checkbox"
                checked={showActiveOnly}
                onChange={(e) => setShowActiveOnly(e.target.checked)}
                className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
              />
              Active Only
            </label>
          </div>
        </div>
      </div>

      <div className="bg-white rounded-lg shadow-sm border border-gray-200">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Code</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Type</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Version</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Source</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Requirements</th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredStandards.length === 0 ? (
                <tr>
                  <td colSpan="8" className="px-6 py-8 text-center text-gray-500">
                    {standards.length === 0 ? 'No standards found. Create your first standard.' : 'No standards match your search.'}
                  </td>
                </tr>
              ) : (
                filteredStandards.map((standard) => (
                  <tr key={standard.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{standard.code || '-'}</td>
                    <td className="px-6 py-4 text-sm text-gray-900">{standard.name}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {standard.type && (
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getTypeColor(standard.type)}`}>
                          {standard.type}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{standard.version || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{standard.source || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {standard.active ? (
                        <span className="px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                          Active
                        </span>
                      ) : (
                        <span className="px-2 py-1 text-xs font-semibold rounded-full bg-gray-100 text-gray-800">
                          Inactive
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {standard.requirements?.length || 0} requirement(s)
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <div className="flex justify-end gap-2">
                        <button
                          onClick={() => handleViewDetails(standard)}
                          className="text-primary-600 hover:text-primary-900"
                          title="View Details"
                        >
                          <Eye size={18} />
                        </button>
                        <button
                          onClick={() => handleManageRequirements(standard)}
                          className="text-blue-600 hover:text-blue-900"
                          title="Manage Requirements"
                        >
                          <FileText size={18} />
                        </button>
                        <button
                          onClick={() => handleEdit(standard)}
                          className="text-primary-600 hover:text-primary-900"
                          title="Edit"
                        >
                          <Edit size={18} />
                        </button>
                        {standard.active ? (
                          <button
                            onClick={() => handleDelete(standard.id)}
                            className="text-orange-600 hover:text-orange-900"
                            title="Deactivate"
                          >
                            <XCircle size={18} />
                          </button>
                        ) : (
                          <button
                            onClick={() => handleActivate(standard.id)}
                            className="text-green-600 hover:text-green-900"
                            title="Activate"
                          >
                            <CheckCircle size={18} />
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

      {/* Create/Edit Standard Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">
                {editingStandard ? 'Edit Standard' : 'Create New Standard'}
              </h2>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Code * (e.g., ISO27001-2013)</label>
                  <input
                    type="text"
                    value={formData.code}
                    onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                    placeholder="ISO27001-2013"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
                  <input
                    type="text"
                    value={formData.name}
                    onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                    placeholder="ISO/IEC 27001"
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Type *</label>
                  <select
                    value={formData.type}
                    onChange={(e) => setFormData({ ...formData, type: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  >
                    <option value="FRAMEWORK">Framework</option>
                    <option value="REGULATION">Regulation</option>
                    <option value="POLICY">Policy</option>
                    <option value="LAW">Law</option>
                    <option value="GUIDELINE">Guideline</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Version</label>
                  <input
                    type="text"
                    value={formData.version}
                    onChange={(e) => setFormData({ ...formData, version: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    placeholder="2013, 2022, v1.0"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Source</label>
                <input
                  type="text"
                  value={formData.source}
                  onChange={(e) => setFormData({ ...formData, source: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="ISO, NIST, Internal, etc."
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
              {editingStandard && (
                <div>
                  <label className="flex items-center gap-2 text-sm text-gray-700">
                    <input
                      type="checkbox"
                      checked={formData.active}
                      onChange={(e) => setFormData({ ...formData, active: e.target.checked })}
                      className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
                    />
                    Active (Published)
                  </label>
                </div>
              )}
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
                  {editingStandard ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Standard Details & Requirements Management Modal */}
      {(selectedStandard && showRequirementModal) && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <div>
                <h2 className="text-xl font-bold text-gray-900">Manage Requirements</h2>
                <p className="text-sm text-gray-600 mt-1">{selectedStandard.name} {selectedStandard.version && `v${selectedStandard.version}`}</p>
              </div>
              <button
                onClick={() => {
                  setShowRequirementModal(false)
                  setSelectedStandard(null)
                  setEditingRequirement(null)
                  setRequirementFormData({ code: '', title: '', description: '', category: '' })
                }}
                className="text-gray-400 hover:text-gray-600 text-2xl"
              >
                ×
              </button>
            </div>
            <div className="p-6 space-y-6">
              {/* Add/Edit Requirement Form */}
              <div className="border border-gray-200 rounded-lg p-4 bg-gray-50">
                <h3 className="font-semibold text-gray-900 mb-3">
                  {editingRequirement ? 'Edit Requirement' : 'Add New Requirement'}
                </h3>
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
                        required
                        disabled={!!editingRequirement}
                      />
                      {editingRequirement && (
                        <p className="text-xs text-gray-500 mt-1">Code cannot be changed</p>
                      )}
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
                  <div className="flex gap-2">
                    {editingRequirement ? (
                      <>
                        <button
                          onClick={handleUpdateRequirement}
                          disabled={!requirementFormData.code || !requirementFormData.title}
                          className="flex-1 px-3 py-2 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                        >
                          Update Requirement
                        </button>
                        <button
                          onClick={() => {
                            setEditingRequirement(null)
                            setRequirementFormData({ code: '', title: '', description: '', category: '' })
                          }}
                          className="px-3 py-2 bg-gray-200 text-gray-700 text-sm rounded-lg hover:bg-gray-300"
                        >
                          Cancel
                        </button>
                      </>
                    ) : (
                      <button
                        onClick={handleAddRequirement}
                        disabled={!requirementFormData.code || !requirementFormData.title}
                        className="w-full px-3 py-2 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                      >
                        Add Requirement
                      </button>
                    )}
                  </div>
                </div>
              </div>

              {/* Existing Requirements List */}
              <div>
                <h3 className="font-semibold text-gray-900 mb-3">
                  Requirements ({selectedStandard.requirements?.length || 0})
                </h3>
                {selectedStandard.requirements && selectedStandard.requirements.length > 0 ? (
                  <div className="space-y-2 max-h-96 overflow-y-auto">
                    {selectedStandard.requirements.map((req) => (
                      <div key={req.id} className="border border-gray-200 rounded-lg p-3 hover:bg-gray-50">
                        <div className="flex justify-between items-start">
                          <div className="flex-1">
                            <div className="flex items-center gap-2 mb-1">
                              <span className="font-medium text-sm text-gray-900">{req.code}</span>
                              {req.category && (
                                <span className="px-2 py-0.5 text-xs bg-blue-100 text-blue-700 rounded">
                                  {req.category}
                                </span>
                              )}
                            </div>
                            <p className="font-medium text-sm text-gray-900 mb-1">{req.title}</p>
                            {req.description && (
                              <p className="text-xs text-gray-600">{req.description}</p>
                            )}
                          </div>
                          <div className="flex gap-2 ml-4">
                            <button
                              onClick={() => handleEditRequirement(req)}
                              className="text-primary-600 hover:text-primary-900"
                              title="Edit"
                            >
                              <Edit size={16} />
                            </button>
                            <button
                              onClick={() => handleDeleteRequirement(req.id)}
                              className="text-red-600 hover:text-red-900"
                              title="Delete"
                            >
                              <Trash2 size={16} />
                            </button>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-center text-gray-500 py-8 border border-gray-200 rounded-lg">
                    No requirements yet. Add your first requirement above.
                  </p>
                )}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Standard Details View Modal */}
      {selectedStandard && !showRequirementModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Standard Details</h2>
              <button
                onClick={() => setSelectedStandard(null)}
                className="text-gray-400 hover:text-gray-600"
              >
                ×
              </button>
            </div>
            <div className="p-6 space-y-4">
              <div>
                <h3 className="font-semibold text-gray-900 mb-2">{selectedStandard.name}</h3>
                <p className="text-sm text-gray-600 mb-4">{selectedStandard.description}</p>
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <span className="text-gray-500">Code:</span> {selectedStandard.code || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Type:</span> {selectedStandard.type || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Version:</span> {selectedStandard.version || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Source:</span> {selectedStandard.source || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Status:</span> {selectedStandard.active ? 'Active' : 'Inactive'}
                  </div>
                </div>
              </div>
              {selectedStandard.requirements && selectedStandard.requirements.length > 0 && (
                <div>
                  <h4 className="font-semibold text-gray-900 mb-2">Requirements ({selectedStandard.requirements.length})</h4>
                  <div className="space-y-2 max-h-64 overflow-y-auto">
                    {selectedStandard.requirements.map((req, idx) => (
                      <div key={idx} className="border border-gray-200 rounded-lg p-3">
                        <div className="flex items-center gap-2 mb-1">
                          <span className="font-medium text-sm">{req.code}</span>
                          {req.category && (
                            <span className="px-2 py-0.5 text-xs bg-blue-100 text-blue-700 rounded">
                              {req.category}
                            </span>
                          )}
                        </div>
                        <p className="text-sm text-gray-900">{req.title}</p>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Import Modal (UC-P3) */}
      {showImportModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Import Standards & Requirements</h2>
              <button
                onClick={() => {
                  setShowImportModal(false)
                  resetImport()
                }}
                className="text-gray-400 hover:text-gray-600 text-2xl"
              >
                ×
              </button>
            </div>

            <div className="p-6 space-y-6">
              {/* Step 1: Upload */}
              {importStep === 'upload' && (
                <div className="space-y-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">Select CSV File</label>
                    <input
                      type="file"
                      accept=".csv"
                      onChange={handleFileSelect}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    />
                    <p className="text-xs text-gray-500 mt-1">
                      Upload a CSV file with standards and requirements. Expected columns: Standard Name, Standard Code, Requirement Code, Requirement Title, etc.
                    </p>
                  </div>
                </div>
              )}

              {/* Step 2: Field Mapping */}
              {importStep === 'mapping' && importFile && (
                <div className="space-y-4">
                  <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                    <p className="text-sm text-blue-800">
                      <strong>File:</strong> {importFile.name}
                    </p>
                  </div>
                  
                  <div>
                    <h3 className="font-semibold text-gray-900 mb-3">Field Mapping</h3>
                    <p className="text-sm text-gray-600 mb-4">Map CSV columns to standard fields:</p>
                    
                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <label className="block text-xs font-medium text-gray-700 mb-1">Standard Name</label>
                        <input
                          type="text"
                          value={importFieldMapping.standardName}
                          onChange={(e) => setImportFieldMapping({ ...importFieldMapping, standardName: e.target.value })}
                          className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                          placeholder="Column name"
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-medium text-gray-700 mb-1">Standard Code</label>
                        <input
                          type="text"
                          value={importFieldMapping.standardCode}
                          onChange={(e) => setImportFieldMapping({ ...importFieldMapping, standardCode: e.target.value })}
                          className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                          placeholder="Column name"
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-medium text-gray-700 mb-1">Requirement Code *</label>
                        <input
                          type="text"
                          value={importFieldMapping.requirementCode}
                          onChange={(e) => setImportFieldMapping({ ...importFieldMapping, requirementCode: e.target.value })}
                          className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                          placeholder="Column name"
                          required
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-medium text-gray-700 mb-1">Requirement Title *</label>
                        <input
                          type="text"
                          value={importFieldMapping.requirementTitle}
                          onChange={(e) => setImportFieldMapping({ ...importFieldMapping, requirementTitle: e.target.value })}
                          className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                          placeholder="Column name"
                          required
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-medium text-gray-700 mb-1">Requirement Description</label>
                        <input
                          type="text"
                          value={importFieldMapping.requirementDescription}
                          onChange={(e) => setImportFieldMapping({ ...importFieldMapping, requirementDescription: e.target.value })}
                          className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                          placeholder="Column name"
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-medium text-gray-700 mb-1">Requirement Category</label>
                        <input
                          type="text"
                          value={importFieldMapping.requirementCategory}
                          onChange={(e) => setImportFieldMapping({ ...importFieldMapping, requirementCategory: e.target.value })}
                          className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-primary-500"
                          placeholder="Column name"
                        />
                      </div>
                    </div>

                    <div className="mt-4 p-3 bg-gray-50 rounded-lg">
                      <label className="flex items-center gap-2 text-sm text-gray-700">
                        <input
                          type="checkbox"
                          checked={importOptions.skipDuplicates}
                          onChange={(e) => setImportOptions({ ...importOptions, skipDuplicates: e.target.checked })}
                          className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
                        />
                        Skip duplicate requirement codes
                      </label>
                      <label className="flex items-center gap-2 text-sm text-gray-700 mt-2">
                        <input
                          type="checkbox"
                          checked={importOptions.createStandardIfNotExists}
                          onChange={(e) => setImportOptions({ ...importOptions, createStandardIfNotExists: e.target.checked })}
                          className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
                        />
                        Create standard if it doesn't exist
                      </label>
                    </div>

                    <div className="flex gap-2 mt-4">
                      <button
                        onClick={handleValidateImport}
                        disabled={!importFieldMapping.requirementCode || !importFieldMapping.requirementTitle || importLoading}
                        className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                      >
                        {importLoading ? 'Validating...' : 'Validate Import'}
                      </button>
                      <button
                        onClick={() => setImportStep('upload')}
                        className="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300"
                      >
                        Back
                      </button>
                    </div>
                  </div>
                </div>
              )}

              {/* Step 3: Validation Results */}
              {importStep === 'validate' && importValidation && (
                <div className="space-y-4">
                  <div className={`p-4 rounded-lg ${importValidation.isValid ? 'bg-green-50 border border-green-200' : 'bg-yellow-50 border border-yellow-200'}`}>
                    <div className="flex items-center gap-2 mb-2">
                      {importValidation.isValid ? (
                        <CheckCircle className="text-green-600" size={20} />
                      ) : (
                        <AlertCircle className="text-yellow-600" size={20} />
                      )}
                      <h3 className="font-semibold text-gray-900">
                        {importValidation.isValid ? 'Validation Passed' : 'Validation Issues Found'}
                      </h3>
                    </div>
                    <p className="text-sm text-gray-700">
                      Total Rows: {importValidation.totalRows} | 
                      Valid: {importValidation.validRows} | 
                      Invalid: {importValidation.invalidRows}
                    </p>
                  </div>

                  {importValidation.errors && importValidation.errors.length > 0 && (
                    <div className="max-h-64 overflow-y-auto border border-gray-200 rounded-lg">
                      <div className="p-3 bg-gray-50 border-b border-gray-200">
                        <h4 className="font-medium text-sm text-gray-900">Validation Errors</h4>
                      </div>
                      <div className="divide-y divide-gray-200">
                        {importValidation.errors.map((error, idx) => (
                          <div key={idx} className="p-3 text-sm">
                            <span className="font-medium text-red-600">Row {error.rowNumber}:</span>
                            <span className="text-gray-700 ml-2">{error.message}</span>
                            {error.column && (
                              <span className="text-gray-500 ml-2">(Column: {error.column})</span>
                            )}
                          </div>
                        ))}
                      </div>
                    </div>
                  )}

                  <div className="flex gap-2">
                    <button
                      onClick={() => handleExecuteImport(true)}
                      disabled={importLoading}
                      className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:bg-gray-300"
                    >
                      {importLoading ? 'Running...' : 'Dry Run Import'}
                    </button>
                    <button
                      onClick={() => handleExecuteImport(false)}
                      disabled={!importValidation.isValid || importLoading}
                      className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                    >
                      {importLoading ? 'Importing...' : 'Execute Import'}
                    </button>
                    <button
                      onClick={() => setImportStep('mapping')}
                      className="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300"
                    >
                      Back to Mapping
                    </button>
                  </div>
                </div>
              )}

              {/* Step 4: Import Results */}
              {importStep === 'execute' && importResult && (
                <div className="space-y-4">
                  <div className={`p-4 rounded-lg ${
                    importResult.status === 'COMPLETED' ? 'bg-green-50 border border-green-200' : 
                    importResult.status === 'FAILED' ? 'bg-red-50 border border-red-200' : 
                    'bg-blue-50 border border-blue-200'
                  }`}>
                    <div className="flex items-center gap-2 mb-2">
                      {importResult.status === 'COMPLETED' && <CheckCircle className="text-green-600" size={20} />}
                      {importResult.status === 'FAILED' && <AlertCircle className="text-red-600" size={20} />}
                      <h3 className="font-semibold text-gray-900">Import {importResult.dryRun ? '(Dry Run)' : ''} - {importResult.status}</h3>
                    </div>
                    <p className="text-sm text-gray-700">
                      Total: {importResult.totalRows} | 
                      Successful: {importResult.successfulRows} | 
                      Failed: {importResult.failedRows}
                    </p>
                  </div>

                  {importResult.rows && importResult.rows.length > 0 && (
                    <div className="max-h-64 overflow-y-auto border border-gray-200 rounded-lg">
                      <div className="p-3 bg-gray-50 border-b border-gray-200">
                        <h4 className="font-medium text-sm text-gray-900">Import Details</h4>
                      </div>
                      <div className="divide-y divide-gray-200">
                        {importResult.rows.filter(r => r.status === 'FAILED' || r.status === 'INVALID').map((row, idx) => (
                          <div key={idx} className="p-3 text-sm">
                            <span className="font-medium text-red-600">Row {row.rowNumber}:</span>
                            <span className="text-gray-700 ml-2">{row.errorMessage}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}

                  <div className="flex gap-2">
                    <button
                      onClick={() => {
                        setShowImportModal(false)
                        resetImport()
                        loadStandards()
                      }}
                      className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                    >
                      Close
                    </button>
                    {importResult.dryRun && (
                      <button
                        onClick={() => handleExecuteImport(false)}
                        disabled={importLoading}
                        className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:bg-gray-300"
                      >
                        {importLoading ? 'Importing...' : 'Execute Real Import'}
                      </button>
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default StandardsManagement

