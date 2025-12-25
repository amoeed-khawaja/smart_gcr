import { useState, useEffect } from 'react'
import { Plus, Search, FileCheck, Eye } from 'lucide-react'
import { assessmentAPI, programAPI, standardAPI } from '../services/api'

const ComplianceManagement = () => {
  const [assessments, setAssessments] = useState([])
  const [programs, setPrograms] = useState([])
  const [standards, setStandards] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [selectedAssessment, setSelectedAssessment] = useState(null)
  const [searchTerm, setSearchTerm] = useState('')
  const [formData, setFormData] = useState({
    programId: null,
    standardId: null,
    name: '',
    dueDate: '',
  })

  useEffect(() => {
    loadAssessments()
    loadPrograms()
    loadStandards()
  }, [])

  const loadAssessments = async () => {
    try {
      setLoading(true)
      setError(null)
      const response = await assessmentAPI.getAll()
      setAssessments(response.data || [])
    } catch (err) {
      console.error('Failed to load assessments:', err)
      setError('Failed to load assessments. Please try again.')
    } finally {
      setLoading(false)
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

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      await assessmentAPI.create(formData)
      setShowModal(false)
      resetForm()
      loadAssessments()
    } catch (err) {
      console.error('Failed to create assessment:', err)
      alert('Failed to create assessment. Please try again.')
    }
  }

  const resetForm = () => {
    setFormData({
      programId: null,
      standardId: null,
      name: '',
      dueDate: '',
    })
  }

  const openCreateModal = () => {
    resetForm()
    setShowModal(true)
  }

  const closeModal = () => {
    setShowModal(false)
    resetForm()
  }

  const handleViewDetails = async (assessment) => {
    try {
      const response = await assessmentAPI.getById(assessment.id)
      setSelectedAssessment(response.data)
    } catch (err) {
      console.error('Failed to load assessment details:', err)
      alert('Failed to load assessment details.')
    }
  }

  const getStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'COMPLETED') return 'bg-green-100 text-green-800'
    if (s === 'IN_PROGRESS') return 'bg-yellow-100 text-yellow-800'
    return 'bg-gray-100 text-gray-800'
  }

  const filteredAssessments = assessments.filter(assessment =>
    assessment.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    assessment.program?.name?.toLowerCase().includes(searchTerm.toLowerCase())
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
        <h1 className="text-2xl font-bold text-gray-900">Compliance Management</h1>
        <button
          onClick={openCreateModal}
          className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
        >
          <Plus size={20} />
          New Assessment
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
              placeholder="Search assessments..."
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
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Program</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Standard</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Due Date</th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredAssessments.length === 0 ? (
                <tr>
                  <td colSpan="6" className="px-6 py-8 text-center text-gray-500">
                    {assessments.length === 0 ? 'No assessments found. Create your first assessment.' : 'No assessments match your search.'}
                  </td>
                </tr>
              ) : (
                filteredAssessments.map((assessment) => (
                  <tr key={assessment.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 text-sm font-medium text-gray-900">{assessment.name}</td>
                    <td className="px-6 py-4 text-sm text-gray-500">{assessment.program?.name || '-'}</td>
                    <td className="px-6 py-4 text-sm text-gray-500">{assessment.standard?.name || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {assessment.status && (
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(assessment.status)}`}>
                          {assessment.status}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {assessment.dueDate ? new Date(assessment.dueDate).toLocaleDateString() : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <button
                        onClick={() => handleViewDetails(assessment)}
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

      {/* Create Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">Create New Assessment</h2>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Name</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Program</label>
                <select
                  value={formData.programId || ''}
                  onChange={(e) => setFormData({ ...formData, programId: e.target.value ? parseInt(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="">Select Program</option>
                  {programs.map(program => (
                    <option key={program.id} value={program.id}>{program.name}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Standard</label>
                <select
                  value={formData.standardId || ''}
                  onChange={(e) => setFormData({ ...formData, standardId: e.target.value ? parseInt(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="">Select Standard</option>
                  {standards.map(standard => (
                    <option key={standard.id} value={standard.id}>{standard.name}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Due Date</label>
                <input
                  type="date"
                  value={formData.dueDate}
                  onChange={(e) => setFormData({ ...formData, dueDate: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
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
                  Create
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Details Modal */}
      {selectedAssessment && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Assessment Details</h2>
              <button
                onClick={() => setSelectedAssessment(null)}
                className="text-gray-400 hover:text-gray-600"
              >
                ×
              </button>
            </div>
            <div className="p-6 space-y-4">
              <div>
                <h3 className="font-semibold text-gray-900 mb-2">{selectedAssessment.name}</h3>
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <span className="text-gray-500">Program:</span> {selectedAssessment.program?.name || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Standard:</span> {selectedAssessment.standard?.name || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Status:</span> {selectedAssessment.status || '-'}
                  </div>
                  <div>
                    <span className="text-gray-500">Due Date:</span> {selectedAssessment.dueDate ? new Date(selectedAssessment.dueDate).toLocaleDateString() : '-'}
                  </div>
                </div>
              </div>
              {selectedAssessment.items && selectedAssessment.items.length > 0 && (
                <div>
                  <h4 className="font-semibold text-gray-900 mb-2">Assessment Items</h4>
                  <div className="space-y-2">
                    {selectedAssessment.items.map((item, idx) => (
                      <div key={idx} className="border border-gray-200 rounded-lg p-3">
                        <div className="flex justify-between items-start">
                          <div>
                            <p className="font-medium text-sm">{item.requirement?.code || `Item ${idx + 1}`}</p>
                            <p className="text-sm text-gray-600">{item.requirement?.title || item.description}</p>
                          </div>
                          <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(item.complianceLevel)}`}>
                            {item.complianceLevel || 'NOT_ASSESSED'}
                          </span>
                        </div>
                      </div>
                    ))}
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

export default ComplianceManagement
