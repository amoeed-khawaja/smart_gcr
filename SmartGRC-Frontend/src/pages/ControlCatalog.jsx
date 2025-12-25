import { useState, useEffect } from 'react'
import { Plus, Edit, Trash2, Search, Shield, Eye } from 'lucide-react'
import { controlAPI } from '../services/api'

const ControlCatalog = () => {
  const [controls, setControls] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [editingControl, setEditingControl] = useState(null)
  const [selectedControl, setSelectedControl] = useState(null)
  const [searchTerm, setSearchTerm] = useState('')
  const [formData, setFormData] = useState({
    code: '',
    title: '',
    description: '',
    type: 'PREVENTIVE',
    category: '',
    ownerId: null,
  })

  useEffect(() => {
    loadControls()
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

  const loadControlDetails = async (id) => {
    try {
      const response = await controlAPI.getById(id)
      setSelectedControl(response.data)
    } catch (err) {
      console.error('Failed to load control details:', err)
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
      alert('Failed to save control. Please try again.')
    }
  }

  const handleEdit = (control) => {
    setEditingControl(control)
    setFormData({
      code: control.code || '',
      title: control.title || '',
      description: control.description || '',
      type: control.type || 'PREVENTIVE',
      category: control.category || '',
      ownerId: control.owner?.id || null,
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

  const resetForm = () => {
    setFormData({
      code: '',
      title: '',
      description: '',
      type: 'PREVENTIVE',
      category: '',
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

  const filteredControls = controls.filter(control =>
    control.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    control.code?.toLowerCase().includes(searchTerm.toLowerCase())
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
        <h1 className="text-2xl font-bold text-gray-900">Control Catalog</h1>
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
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Title</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Type</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Category</th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredControls.length === 0 ? (
                <tr>
                  <td colSpan="5" className="px-6 py-8 text-center text-gray-500">
                    {controls.length === 0 ? 'No controls found. Create your first control.' : 'No controls match your search.'}
                  </td>
                </tr>
              ) : (
                filteredControls.map((control) => (
                  <tr key={control.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{control.code || '-'}</td>
                    <td className="px-6 py-4 text-sm text-gray-900">{control.title}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{control.type || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{control.category || '-'}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <div className="flex justify-end gap-2">
                        <button
                          onClick={() => handleViewDetails(control)}
                          className="text-primary-600 hover:text-primary-900"
                        >
                          <Eye size={18} />
                        </button>
                        <button
                          onClick={() => handleEdit(control)}
                          className="text-primary-600 hover:text-primary-900"
                        >
                          <Edit size={18} />
                        </button>
                        <button
                          onClick={() => handleDelete(control.id)}
                          className="text-red-600 hover:text-red-900"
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
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">
                {editingControl ? 'Edit Control' : 'Create New Control'}
              </h2>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Code</label>
                <input
                  type="text"
                  value={formData.code}
                  onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Title</label>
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
                    <option value="PREVENTIVE">Preventive</option>
                    <option value="DETECTIVE">Detective</option>
                    <option value="CORRECTIVE">Corrective</option>
                    <option value="COMPENSATING">Compensating</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Category</label>
                  <input
                    type="text"
                    value={formData.category}
                    onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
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

      {/* Details Modal */}
      {selectedControl && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Control Details</h2>
              <button
                onClick={() => setSelectedControl(null)}
                className="text-gray-400 hover:text-gray-600"
              >
                ×
              </button>
            </div>
            <div className="p-6 space-y-4">
              <div>
                <h3 className="font-semibold text-gray-900 mb-2">{selectedControl.title}</h3>
                <p className="text-sm text-gray-600 mb-4">{selectedControl.description}</p>
                <div className="grid grid-cols-2 gap-4 text-sm">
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
                    <span className="text-gray-500">Owner:</span> {selectedControl.owner?.username || '-'}
                  </div>
                </div>
              </div>
              {selectedControl.implementations && selectedControl.implementations.length > 0 && (
                <div>
                  <h4 className="font-semibold text-gray-900 mb-2">Implementations</h4>
                  <div className="space-y-2">
                    {selectedControl.implementations.map((impl, idx) => (
                      <div key={idx} className="border border-gray-200 rounded-lg p-3">
                        <p className="font-medium text-sm">{impl.name || `Implementation ${idx + 1}`}</p>
                        <p className="text-sm text-gray-600">{impl.description}</p>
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

export default ControlCatalog
