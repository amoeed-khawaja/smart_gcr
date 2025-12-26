import { useState, useEffect } from 'react'
import { systemSettingsAPI } from '../services/api'

const SystemSettings = () => {
  const [settings, setSettings] = useState([])
  const [filteredSettings, setFilteredSettings] = useState([])
  const [categories, setCategories] = useState([])
  const [selectedCategory, setSelectedCategory] = useState('all')
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [editingSetting, setEditingSetting] = useState(null)
  const [formData, setFormData] = useState({
    key: '',
    value: '',
    description: '',
    category: '',
    dataType: 'STRING',
    defaultValue: '',
    isEncrypted: false,
    requiresRestart: false,
    requiresSuperAdmin: false,
    validationRule: '',
    isActive: true,
  })

  useEffect(() => {
    loadSettings()
  }, [])

  useEffect(() => {
    if (selectedCategory === 'all') {
      setFilteredSettings(settings)
    } else {
      setFilteredSettings(settings.filter(s => s.category === selectedCategory))
    }
  }, [selectedCategory, settings])

  const loadSettings = async () => {
    try {
      const response = await systemSettingsAPI.getAll()
      const data = response.data || []
      setSettings(data)
      setFilteredSettings(data)
      
      const uniqueCategories = [...new Set(data.map(s => s.category).filter(Boolean))]
      setCategories(uniqueCategories)
    } catch (error) {
      console.error('Failed to load settings:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setEditingSetting(null)
    setFormData({
      key: '',
      value: '',
      description: '',
      category: '',
      dataType: 'STRING',
      defaultValue: '',
      isEncrypted: false,
      requiresRestart: false,
      requiresSuperAdmin: false,
      validationRule: '',
      isActive: true,
    })
    setShowModal(true)
  }

  const handleEdit = (setting) => {
    setEditingSetting(setting)
    setFormData({
      key: setting.key,
      value: setting.value,
      description: setting.description || '',
      category: setting.category || '',
      dataType: setting.dataType || 'STRING',
      defaultValue: setting.defaultValue || '',
      isEncrypted: setting.isEncrypted || false,
      requiresRestart: setting.requiresRestart || false,
      requiresSuperAdmin: setting.requiresSuperAdmin || false,
      validationRule: setting.validationRule || '',
      isActive: setting.isActive !== false,
    })
    setShowModal(true)
  }

  const handleSave = async () => {
    try {
      if (editingSetting) {
        await systemSettingsAPI.update(editingSetting.key, formData)
      } else {
        await systemSettingsAPI.create(formData)
      }
      setShowModal(false)
      loadSettings()
    } catch (error) {
      console.error('Failed to save setting:', error)
      alert('Failed to save setting: ' + (error.response?.data?.message || error.message))
    }
  }

  const handleDelete = async (key) => {
    if (!confirm(`Are you sure you want to delete setting "${key}"?`)) return
    
    try {
      await systemSettingsAPI.delete(key)
      loadSettings()
    } catch (error) {
      console.error('Failed to delete setting:', error)
      alert('Failed to delete setting: ' + (error.response?.data?.message || error.message))
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold">System Settings</h1>
        <button
          onClick={handleCreate}
          className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
        >
          + New Setting
        </button>
      </div>

      <div className="flex gap-4 mb-4">
        <select
          value={selectedCategory}
          onChange={(e) => setSelectedCategory(e.target.value)}
          className="px-4 py-2 border rounded-lg"
        >
          <option value="all">All Categories</option>
          {categories.map(cat => (
            <option key={cat} value={cat}>{cat}</option>
          ))}
        </select>
      </div>

      <div className="bg-white rounded-lg shadow overflow-hidden">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Key</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Value</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Category</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Type</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Actions</th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {filteredSettings.map((setting) => (
              <tr key={setting.key}>
                <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">{setting.key}</td>
                <td className="px-6 py-4 text-sm text-gray-500">
                  {setting.isEncrypted ? '••••••••' : (setting.value || '-')}
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{setting.category || '-'}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{setting.dataType}</td>
                <td className="px-6 py-4 whitespace-nowrap">
                  <span className={`px-2 py-1 text-xs rounded-full ${
                    setting.isActive ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
                  }`}>
                    {setting.isActive ? 'Active' : 'Inactive'}
                  </span>
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <button
                    onClick={() => handleEdit(setting)}
                    className="text-primary-600 hover:text-primary-900 mr-4"
                  >
                    Edit
                  </button>
                  <button
                    onClick={() => handleDelete(setting.key)}
                    className="text-red-600 hover:text-red-900"
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <h2 className="text-xl font-bold mb-4">
              {editingSetting ? 'Edit Setting' : 'New Setting'}
            </h2>
            
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium mb-1">Key</label>
                <input
                  type="text"
                  value={formData.key}
                  onChange={(e) => setFormData({ ...formData, key: e.target.value })}
                  disabled={!!editingSetting}
                  className="w-full px-3 py-2 border rounded-lg"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium mb-1">Value</label>
                <textarea
                  value={formData.value}
                  onChange={(e) => setFormData({ ...formData, value: e.target.value })}
                  className="w-full px-3 py-2 border rounded-lg"
                  rows={3}
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium mb-1">Description</label>
                <input
                  type="text"
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  className="w-full px-3 py-2 border rounded-lg"
                />
              </div>
              
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium mb-1">Category</label>
                  <input
                    type="text"
                    value={formData.category}
                    onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                    className="w-full px-3 py-2 border rounded-lg"
                  />
                </div>
                
                <div>
                  <label className="block text-sm font-medium mb-1">Data Type</label>
                  <select
                    value={formData.dataType}
                    onChange={(e) => setFormData({ ...formData, dataType: e.target.value })}
                    className="w-full px-3 py-2 border rounded-lg"
                  >
                    <option value="STRING">STRING</option>
                    <option value="NUMBER">NUMBER</option>
                    <option value="BOOLEAN">BOOLEAN</option>
                    <option value="JSON">JSON</option>
                    <option value="DATE">DATE</option>
                  </select>
                </div>
              </div>
              
              <div className="flex gap-4">
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={formData.isEncrypted}
                    onChange={(e) => setFormData({ ...formData, isEncrypted: e.target.checked })}
                    className="mr-2"
                  />
                  Encrypted
                </label>
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={formData.requiresRestart}
                    onChange={(e) => setFormData({ ...formData, requiresRestart: e.target.checked })}
                    className="mr-2"
                  />
                  Requires Restart
                </label>
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={formData.requiresSuperAdmin}
                    onChange={(e) => setFormData({ ...formData, requiresSuperAdmin: e.target.checked })}
                    className="mr-2"
                  />
                  Requires Super Admin
                </label>
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={formData.isActive}
                    onChange={(e) => setFormData({ ...formData, isActive: e.target.checked })}
                    className="mr-2"
                  />
                  Active
                </label>
              </div>
            </div>
            
            <div className="flex justify-end gap-4 mt-6">
              <button
                onClick={() => setShowModal(false)}
                className="px-4 py-2 border rounded-lg hover:bg-gray-50"
              >
                Cancel
              </button>
              <button
                onClick={handleSave}
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
              >
                Save
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default SystemSettings
