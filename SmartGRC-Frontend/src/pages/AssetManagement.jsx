import { useState, useEffect } from 'react'
import { Plus, Edit, Trash2, Search, Server, Database, Network, FileText, Link2, Eye, X, AlertCircle, CheckCircle } from 'lucide-react'
import { assetAPI, userAPI } from '../services/api'

const AssetManagement = () => {
  const [activeTab, setActiveTab] = useState('assets') // 'assets', 'data-flows', 'links'
  const [assets, setAssets] = useState([])
  const [classifications, setClassifications] = useState([])
  const [users, setUsers] = useState([])
  const [dataFlows, setDataFlows] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [searchTerm, setSearchTerm] = useState('')
  
  // Modals
  const [showAssetModal, setShowAssetModal] = useState(false)
  const [showClassificationModal, setShowClassificationModal] = useState(false)
  const [showDataFlowModal, setShowDataFlowModal] = useState(false)
  const [showLinkModal, setShowLinkModal] = useState(false)
  const [showDetailsModal, setShowDetailsModal] = useState(false)
  
  const [editingAsset, setEditingAsset] = useState(null)
  const [editingClassification, setEditingClassification] = useState(null)
  const [editingDataFlow, setEditingDataFlow] = useState(null)
  const [selectedAsset, setSelectedAsset] = useState(null)
  const [detailTab, setDetailTab] = useState('overview')
  
  // Data for details view
  const [assetLinks, setAssetLinks] = useState([])
  const [dataFlowNodes, setDataFlowNodes] = useState([])
  const [processors, setProcessors] = useState([])
  
  const [assetFormData, setAssetFormData] = useState({
    code: '',
    name: '',
    description: '',
    type: 'APPLICATION',
    status: 'ACTIVE',
    classificationId: null,
    ownerId: null,
    businessUnit: '',
    location: '',
    vendor: '',
    version: '',
    ipAddress: '',
    hostname: '',
    operatingSystem: '',
    criticality: '',
    confidentialityLevel: '',
    integrityLevel: '',
    availabilityLevel: '',
    notes: '',
  })
  
  const [classificationFormData, setClassificationFormData] = useState({
    name: '',
    description: '',
    level: 1,
    requiresEncryption: false,
    requiresAccessControl: true,
    isActive: true,
  })
  
  const [dataFlowFormData, setDataFlowFormData] = useState({
    code: '',
    name: '',
    description: '',
    purpose: '',
    legalBasis: '',
    dataCategories: '',
    retentionPeriodDays: 365,
    requiresReview: false,
    status: 'ACTIVE',
    processOwnerId: null,
  })
  
  const [linkFormData, setLinkFormData] = useState({
    assetId: null,
    linkType: 'RISK',
    linkedEntityId: null,
    linkedEntityCode: '',
    linkedEntityTitle: '',
    notes: '',
    relationshipType: 'AFFECTS',
  })

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    if (selectedAsset && showDetailsModal) {
      loadAssetDetails(selectedAsset.id)
    }
  }, [selectedAsset, showDetailsModal, detailTab])

  const loadData = async () => {
    try {
      setLoading(true)
      await Promise.all([
        loadAssets(),
        loadClassifications(),
        loadUsers(),
        loadDataFlows(),
      ])
    } catch (err) {
      console.error('Failed to load data:', err)
      setError('Failed to load data. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const loadAssets = async () => {
    try {
      const response = await assetAPI.getAll()
      setAssets(response.data || [])
    } catch (err) {
      console.error('Failed to load assets:', err)
    }
  }

  const loadClassifications = async () => {
    try {
      const response = await assetAPI.getAllClassifications()
      setClassifications(response.data || [])
    } catch (err) {
      console.error('Failed to load classifications:', err)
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

  const loadDataFlows = async () => {
    try {
      const response = await assetAPI.getAllDataFlows()
      setDataFlows(response.data || [])
    } catch (err) {
      console.error('Failed to load data flows:', err)
    }
  }

  const loadAssetDetails = async (assetId) => {
    try {
      const [linksRes, nodesRes, processorsRes] = await Promise.all([
        assetAPI.getLinksByAsset(assetId).catch(() => ({ data: [] })),
        assetAPI.getNodesByFlow(assetId).catch(() => ({ data: [] })),
        assetAPI.getProcessorsByFlow(assetId).catch(() => ({ data: [] })),
      ])
      setAssetLinks(linksRes.data || [])
      setDataFlowNodes(nodesRes.data || [])
      setProcessors(processorsRes.data || [])
    } catch (err) {
      console.error('Failed to load asset details:', err)
    }
  }

  const handleAssetSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingAsset) {
        await assetAPI.update(editingAsset.id, assetFormData)
      } else {
        await assetAPI.create(assetFormData)
      }
      setShowAssetModal(false)
      setEditingAsset(null)
      resetAssetForm()
      loadAssets()
      alert('Asset saved successfully.')
    } catch (err) {
      console.error('Failed to save asset:', err)
      alert(err.response?.data?.message || 'Failed to save asset. Please try again.')
    }
  }

  const handleClassificationSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingClassification) {
        await assetAPI.updateClassification(editingClassification.id, classificationFormData)
      } else {
        await assetAPI.createClassification(classificationFormData)
      }
      setShowClassificationModal(false)
      setEditingClassification(null)
      resetClassificationForm()
      loadClassifications()
      alert('Classification saved successfully.')
    } catch (err) {
      console.error('Failed to save classification:', err)
      alert(err.response?.data?.message || 'Failed to save classification. Please try again.')
    }
  }

  const handleDataFlowSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingDataFlow) {
        await assetAPI.updateDataFlow(editingDataFlow.id, dataFlowFormData)
      } else {
        await assetAPI.createDataFlow(dataFlowFormData)
      }
      setShowDataFlowModal(false)
      setEditingDataFlow(null)
      resetDataFlowForm()
      loadDataFlows()
      alert('Data flow saved successfully.')
    } catch (err) {
      console.error('Failed to save data flow:', err)
      alert(err.response?.data?.message || 'Failed to save data flow. Please try again.')
    }
  }

  const handleLinkSubmit = async (e) => {
    e.preventDefault()
    try {
      await assetAPI.createAssetLink(linkFormData)
      setShowLinkModal(false)
      resetLinkForm()
      if (selectedAsset) {
        loadAssetDetails(selectedAsset.id)
      }
      loadAssets()
      alert('Asset link created successfully.')
    } catch (err) {
      console.error('Failed to create asset link:', err)
      alert(err.response?.data?.message || 'Failed to create asset link. Please try again.')
    }
  }

  const handleViewDetails = async (asset) => {
    const response = await assetAPI.getById(asset.id)
    setSelectedAsset(response.data)
    setShowDetailsModal(true)
    setDetailTab('overview')
  }

  const handleEdit = (asset) => {
    setEditingAsset(asset)
    setAssetFormData({
      code: asset.code || '',
      name: asset.name || '',
      description: asset.description || '',
      type: asset.type || 'APPLICATION',
      status: asset.status || 'ACTIVE',
      classificationId: asset.classification?.id || null,
      ownerId: asset.ownerId || null,
      businessUnit: asset.businessUnit || '',
      location: asset.location || '',
      vendor: asset.vendor || '',
      version: asset.version || '',
      ipAddress: asset.ipAddress || '',
      hostname: asset.hostname || '',
      operatingSystem: asset.operatingSystem || '',
      criticality: asset.criticality || '',
      confidentialityLevel: asset.confidentialityLevel || '',
      integrityLevel: asset.integrityLevel || '',
      availabilityLevel: asset.availabilityLevel || '',
      notes: asset.notes || '',
    })
    setShowAssetModal(true)
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this asset?')) return
    try {
      await assetAPI.delete(id)
      loadAssets()
    } catch (err) {
      console.error('Failed to delete asset:', err)
      alert('Failed to delete asset. Please try again.')
    }
  }

  const resetAssetForm = () => {
    setAssetFormData({
      code: '',
      name: '',
      description: '',
      type: 'APPLICATION',
      status: 'ACTIVE',
      classificationId: null,
      ownerId: null,
      businessUnit: '',
      location: '',
      vendor: '',
      version: '',
      ipAddress: '',
      hostname: '',
      operatingSystem: '',
      criticality: '',
      confidentialityLevel: '',
      integrityLevel: '',
      availabilityLevel: '',
      notes: '',
    })
  }

  const resetClassificationForm = () => {
    setClassificationFormData({
      name: '',
      description: '',
      level: 1,
      requiresEncryption: false,
      requiresAccessControl: true,
      isActive: true,
    })
  }

  const resetDataFlowForm = () => {
    setDataFlowFormData({
      code: '',
      name: '',
      description: '',
      purpose: '',
      legalBasis: '',
      dataCategories: '',
      retentionPeriodDays: 365,
      requiresReview: false,
      status: 'ACTIVE',
      processOwnerId: null,
    })
  }

  const resetLinkForm = () => {
    setLinkFormData({
      assetId: null,
      linkType: 'RISK',
      linkedEntityId: null,
      linkedEntityCode: '',
      linkedEntityTitle: '',
      notes: '',
      relationshipType: 'AFFECTS',
    })
  }

  const getStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'ACTIVE') return 'bg-green-100 text-green-800'
    if (s === 'RETIRED') return 'bg-red-100 text-red-800'
    if (s === 'INACTIVE') return 'bg-gray-100 text-gray-800'
    return 'bg-yellow-100 text-yellow-800'
  }

  const getTypeIcon = (type) => {
    switch (type) {
      case 'APPLICATION': return <FileText size={20} />
      case 'DATABASE': return <Database size={20} />
      case 'SERVER': return <Server size={20} />
      case 'NETWORK_DEVICE': return <Network size={20} />
      default: return <Server size={20} />
    }
  }

  const filteredAssets = assets.filter(asset =>
    asset.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    asset.code?.toLowerCase().includes(searchTerm.toLowerCase())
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
        <h1 className="text-2xl font-bold text-gray-900">Asset Management</h1>
        <div className="flex gap-2">
          {activeTab === 'assets' && (
            <>
              <button
                onClick={() => setShowClassificationModal(true)}
                className="flex items-center gap-2 bg-gray-600 text-white px-4 py-2 rounded-lg hover:bg-gray-700"
              >
                <Plus size={20} />
                Classification
              </button>
              <button
                onClick={() => { setEditingAsset(null); resetAssetForm(); setShowAssetModal(true); }}
                className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
              >
                <Plus size={20} />
                Add Asset
              </button>
            </>
          )}
          {activeTab === 'data-flows' && (
            <button
              onClick={() => { setEditingDataFlow(null); resetDataFlowForm(); setShowDataFlowModal(true); }}
              className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
            >
              <Plus size={20} />
              Add Data Flow
            </button>
          )}
        </div>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg flex items-center gap-2">
          <AlertCircle size={20} />
          {error}
        </div>
      )}

      {/* Tabs */}
      <div className="border-b border-gray-200">
        <nav className="-mb-px flex space-x-8">
          {[
            { id: 'assets', label: 'Assets', icon: Server },
            { id: 'data-flows', label: 'Data Flows', icon: Network },
            { id: 'links', label: 'Asset Links', icon: Link2 },
          ].map((tab) => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`py-2 px-1 border-b-2 font-medium text-sm flex items-center gap-2 ${
                activeTab === tab.id
                  ? 'border-primary-500 text-primary-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700'
              }`}
            >
              <tab.icon size={18} />
              {tab.label}
            </button>
          ))}
        </nav>
      </div>

      {/* Assets Tab */}
      {activeTab === 'assets' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200">
          <div className="p-4 border-b border-gray-200">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
              <input
                type="text"
                placeholder="Search assets..."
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
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Classification</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Owner</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filteredAssets.length === 0 ? (
                  <tr>
                    <td colSpan="7" className="px-6 py-8 text-center text-gray-500">
                      {assets.length === 0 ? 'No assets found. Create your first asset.' : 'No assets match your search.'}
                    </td>
                  </tr>
                ) : (
                  filteredAssets.map((asset) => (
                    <tr key={asset.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{asset.code || '-'}</td>
                      <td className="px-6 py-4 text-sm text-gray-900 flex items-center gap-2">
                        {getTypeIcon(asset.type)}
                        {asset.name}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{asset.type}</td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {asset.classification?.name || '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {asset.ownerUsername || '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        {asset.status && (
                          <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(asset.status)}`}>
                            {asset.status}
                          </span>
                        )}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                        <div className="flex justify-end gap-2">
                          <button
                            onClick={() => handleViewDetails(asset)}
                            className="text-primary-600 hover:text-primary-900"
                            title="View Details"
                          >
                            <Eye size={18} />
                          </button>
                          <button
                            onClick={() => handleEdit(asset)}
                            className="text-blue-600 hover:text-blue-900"
                            title="Edit"
                          >
                            <Edit size={18} />
                          </button>
                          <button
                            onClick={() => handleDelete(asset.id)}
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
      )}

      {/* Data Flows Tab */}
      {activeTab === 'data-flows' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200">
          <div className="p-6">
            <h3 className="text-lg font-semibold mb-4">Data Flows</h3>
            {dataFlows.length === 0 ? (
              <p className="text-gray-500">No data flows found. Create your first data flow.</p>
            ) : (
              <div className="space-y-3">
                {dataFlows.map((flow) => (
                  <div key={flow.id} className="border border-gray-200 rounded-lg p-4">
                    <div className="flex justify-between items-start">
                      <div>
                        <h4 className="font-medium">{flow.name}</h4>
                        <p className="text-sm text-gray-600">{flow.code}</p>
                        <p className="text-sm text-gray-500 mt-1">{flow.description}</p>
                        <div className="mt-2 flex items-center gap-4 text-sm">
                          <span>Purpose: {flow.purpose || 'N/A'}</span>
                          <span>Legal Basis: {flow.legalBasis || 'N/A'}</span>
                          {flow.requiresReview && (
                            <span className="px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                              Review Required
                            </span>
                          )}
                        </div>
                      </div>
                      <div className="flex gap-2">
                        <button
                          onClick={() => {
                            setEditingDataFlow(flow)
                            setDataFlowFormData({
                              code: flow.code || '',
                              name: flow.name || '',
                              description: flow.description || '',
                              purpose: flow.purpose || '',
                              legalBasis: flow.legalBasis || '',
                              dataCategories: flow.dataCategories || '',
                              retentionPeriodDays: flow.retentionPeriodDays || 365,
                              requiresReview: flow.requiresReview || false,
                              status: flow.status || 'ACTIVE',
                              processOwnerId: flow.processOwnerId || null,
                            })
                            setShowDataFlowModal(true)
                          }}
                          className="px-3 py-1 bg-blue-600 text-white rounded hover:bg-blue-700 text-sm"
                        >
                          Edit
                        </button>
                        <button
                          onClick={async () => {
                            if (window.confirm('Delete this data flow?')) {
                              try {
                                await assetAPI.deleteDataFlow(flow.id)
                                loadDataFlows()
                              } catch (err) {
                                alert('Failed to delete data flow.')
                              }
                            }
                          }}
                          className="px-3 py-1 bg-red-600 text-white rounded hover:bg-red-700 text-sm"
                        >
                          Delete
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Asset Links Tab */}
      {activeTab === 'links' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <p className="text-gray-500">View asset links from the Asset Details modal. Select an asset and click "View Details" to see its links.</p>
        </div>
      )}

      {/* Asset Details Modal */}
      {showDetailsModal && selectedAsset && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-6xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Asset Details: {selectedAsset.name}</h2>
              <button
                onClick={() => {
                  setShowDetailsModal(false)
                  setSelectedAsset(null)
                }}
                className="text-gray-400 hover:text-gray-600"
              >
                <X size={24} />
              </button>
            </div>
            <div className="p-6">
              {/* Detail Tabs */}
              <div className="border-b border-gray-200 mb-4">
                <nav className="-mb-px flex space-x-8">
                  {['overview', 'links'].map((tab) => (
                    <button
                      key={tab}
                      onClick={() => setDetailTab(tab)}
                      className={`py-2 px-1 border-b-2 font-medium text-sm ${
                        detailTab === tab
                          ? 'border-primary-500 text-primary-600'
                          : 'border-transparent text-gray-500 hover:text-gray-700'
                      }`}
                    >
                      {tab.charAt(0).toUpperCase() + tab.slice(1)}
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
                      <p className="text-sm text-gray-900">{selectedAsset.code}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Type</label>
                      <p className="text-sm text-gray-900">{selectedAsset.type}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Status</label>
                      <p className="text-sm">
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(selectedAsset.status)}`}>
                          {selectedAsset.status}
                        </span>
                      </p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Classification</label>
                      <p className="text-sm text-gray-900">{selectedAsset.classification?.name || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Owner</label>
                      <p className="text-sm text-gray-900">{selectedAsset.ownerUsername || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Business Unit</label>
                      <p className="text-sm text-gray-900">{selectedAsset.businessUnit || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Location</label>
                      <p className="text-sm text-gray-900">{selectedAsset.location || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Criticality</label>
                      <p className="text-sm text-gray-900">{selectedAsset.criticality || '-'}</p>
                    </div>
                  </div>
                  <div>
                    <label className="text-sm font-medium text-gray-700">Description</label>
                    <p className="text-sm text-gray-900">{selectedAsset.description}</p>
                  </div>
                </div>
              )}

              {/* Links Tab */}
              {detailTab === 'links' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Asset Links</h3>
                    <button
                      onClick={() => {
                        setLinkFormData({ ...linkFormData, assetId: selectedAsset.id })
                        setShowLinkModal(true)
                      }}
                      className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                    >
                      <Plus size={20} />
                      Add Link
                    </button>
                  </div>
                  {assetLinks.length === 0 ? (
                    <p className="text-gray-500">No links found. Add links to connect this asset to risks, controls, or policies.</p>
                  ) : (
                    <div className="space-y-3">
                      {assetLinks.map((link) => (
                        <div key={link.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <p className="font-medium">{link.linkType}: {link.linkedEntityTitle}</p>
                              <p className="text-sm text-gray-600">Code: {link.linkedEntityCode}</p>
                              <p className="text-sm text-gray-500 mt-1">{link.notes}</p>
                              <p className="text-xs text-gray-400 mt-1">Relationship: {link.relationshipType}</p>
                            </div>
                            <button
                              onClick={async () => {
                                if (window.confirm('Delete this link?')) {
                                  try {
                                    await assetAPI.deleteAssetLink(link.id)
                                    loadAssetDetails(selectedAsset.id)
                                    alert('Link deleted successfully.')
                                  } catch (err) {
                                    alert('Failed to delete link.')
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

      {/* Create/Edit Asset Modal */}
      {showAssetModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">
                {editingAsset ? 'Edit Asset' : 'Create New Asset'}
              </h2>
              <button onClick={() => { setShowAssetModal(false); setEditingAsset(null); resetAssetForm(); }} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleAssetSubmit} className="p-6 space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Code *</label>
                  <input
                    type="text"
                    value={assetFormData.code}
                    onChange={(e) => setAssetFormData({ ...assetFormData, code: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
                  <input
                    type="text"
                    value={assetFormData.name}
                    onChange={(e) => setAssetFormData({ ...assetFormData, name: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea
                  value={assetFormData.description}
                  onChange={(e) => setAssetFormData({ ...assetFormData, description: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Type *</label>
                  <select
                    value={assetFormData.type}
                    onChange={(e) => setAssetFormData({ ...assetFormData, type: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  >
                    <option value="APPLICATION">Application</option>
                    <option value="DATABASE">Database</option>
                    <option value="SERVER">Server</option>
                    <option value="NETWORK_DEVICE">Network Device</option>
                    <option value="PROCESS">Process</option>
                    <option value="DATA_STORE">Data Store</option>
                    <option value="CLOUD_SERVICE">Cloud Service</option>
                    <option value="OTHER">Other</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Status *</label>
                  <select
                    value={assetFormData.status}
                    onChange={(e) => setAssetFormData({ ...assetFormData, status: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  >
                    <option value="ACTIVE">Active</option>
                    <option value="INACTIVE">Inactive</option>
                    <option value="RETIRED">Retired</option>
                    <option value="UNDER_MAINTENANCE">Under Maintenance</option>
                  </select>
                </div>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Classification *</label>
                  <select
                    value={assetFormData.classificationId || ''}
                    onChange={(e) => setAssetFormData({ ...assetFormData, classificationId: e.target.value ? parseInt(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  >
                    <option value="">Select Classification</option>
                    {classifications.map(c => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Owner *</label>
                  <select
                    value={assetFormData.ownerId || ''}
                    onChange={(e) => setAssetFormData({ ...assetFormData, ownerId: e.target.value ? parseInt(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  >
                    <option value="">Select Owner</option>
                    {users.map(u => (
                      <option key={u.id} value={u.id}>{u.username}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Business Unit</label>
                  <input
                    type="text"
                    value={assetFormData.businessUnit}
                    onChange={(e) => setAssetFormData({ ...assetFormData, businessUnit: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Location</label>
                  <input
                    type="text"
                    value={assetFormData.location}
                    onChange={(e) => setAssetFormData({ ...assetFormData, location: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Vendor</label>
                  <input
                    type="text"
                    value={assetFormData.vendor}
                    onChange={(e) => setAssetFormData({ ...assetFormData, vendor: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Version</label>
                  <input
                    type="text"
                    value={assetFormData.version}
                    onChange={(e) => setAssetFormData({ ...assetFormData, version: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">IP Address</label>
                  <input
                    type="text"
                    value={assetFormData.ipAddress}
                    onChange={(e) => setAssetFormData({ ...assetFormData, ipAddress: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Hostname</label>
                  <input
                    type="text"
                    value={assetFormData.hostname}
                    onChange={(e) => setAssetFormData({ ...assetFormData, hostname: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Criticality</label>
                <select
                  value={assetFormData.criticality}
                  onChange={(e) => setAssetFormData({ ...assetFormData, criticality: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Select Criticality</option>
                  <option value="Low">Low</option>
                  <option value="Medium">Medium</option>
                  <option value="High">High</option>
                  <option value="Critical">Critical</option>
                </select>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => { setShowAssetModal(false); setEditingAsset(null); resetAssetForm(); }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  {editingAsset ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Classification Modal */}
      {showClassificationModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">
                {editingClassification ? 'Edit Classification' : 'Create Classification'}
              </h2>
              <button onClick={() => { setShowClassificationModal(false); setEditingClassification(null); resetClassificationForm(); }} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleClassificationSubmit} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
                <input
                  type="text"
                  value={classificationFormData.name}
                  onChange={(e) => setClassificationFormData({ ...classificationFormData, name: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea
                  value={classificationFormData.description}
                  onChange={(e) => setClassificationFormData({ ...classificationFormData, description: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Level (1-5) *</label>
                <input
                  type="number"
                  min="1"
                  max="5"
                  value={classificationFormData.level}
                  onChange={(e) => setClassificationFormData({ ...classificationFormData, level: parseInt(e.target.value) || 1 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div className="flex items-center gap-4">
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={classificationFormData.requiresEncryption}
                    onChange={(e) => setClassificationFormData({ ...classificationFormData, requiresEncryption: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Requires Encryption</span>
                </label>
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={classificationFormData.requiresAccessControl}
                    onChange={(e) => setClassificationFormData({ ...classificationFormData, requiresAccessControl: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Requires Access Control</span>
                </label>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => { setShowClassificationModal(false); setEditingClassification(null); resetClassificationForm(); }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  {editingClassification ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Data Flow Modal */}
      {showDataFlowModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">
                {editingDataFlow ? 'Edit Data Flow' : 'Create Data Flow'}
              </h2>
              <button onClick={() => { setShowDataFlowModal(false); setEditingDataFlow(null); resetDataFlowForm(); }} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleDataFlowSubmit} className="p-6 space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Code *</label>
                  <input
                    type="text"
                    value={dataFlowFormData.code}
                    onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, code: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
                  <input
                    type="text"
                    value={dataFlowFormData.name}
                    onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, name: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                    required
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea
                  value={dataFlowFormData.description}
                  onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, description: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Purpose</label>
                <textarea
                  value={dataFlowFormData.purpose}
                  onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, purpose: e.target.value })}
                  rows="2"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Purpose of data processing..."
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Legal Basis</label>
                <input
                  type="text"
                  value={dataFlowFormData.legalBasis}
                  onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, legalBasis: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., Consent, Contract, Legal Obligation"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Data Categories</label>
                <input
                  type="text"
                  value={dataFlowFormData.dataCategories}
                  onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, dataCategories: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., Personal data, Financial data"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Retention Period (Days)</label>
                  <input
                    type="number"
                    value={dataFlowFormData.retentionPeriodDays}
                    onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, retentionPeriodDays: parseInt(e.target.value) || 365 })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Process Owner</label>
                  <select
                    value={dataFlowFormData.processOwnerId || ''}
                    onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, processOwnerId: e.target.value ? parseInt(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Select Process Owner</option>
                    {users.map(u => (
                      <option key={u.id} value={u.id}>{u.username}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="flex items-center">
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={dataFlowFormData.requiresReview}
                    onChange={(e) => setDataFlowFormData({ ...dataFlowFormData, requiresReview: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Requires Review</span>
                </label>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => { setShowDataFlowModal(false); setEditingDataFlow(null); resetDataFlowForm(); }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  {editingDataFlow ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Asset Link Modal */}
      {showLinkModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Link Asset to Entity</h2>
              <button onClick={() => { setShowLinkModal(false); resetLinkForm(); }} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleLinkSubmit} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Link Type *</label>
                <select
                  value={linkFormData.linkType}
                  onChange={(e) => setLinkFormData({ ...linkFormData, linkType: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="RISK">Risk</option>
                  <option value="CONTROL">Control</option>
                  <option value="POLICY">Policy</option>
                  <option value="STANDARD">Standard</option>
                  <option value="COMPLIANCE_REQUIREMENT">Compliance Requirement</option>
                  <option value="INCIDENT">Incident</option>
                  <option value="ASSESSMENT">Assessment</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Linked Entity ID *</label>
                <input
                  type="number"
                  value={linkFormData.linkedEntityId || ''}
                  onChange={(e) => setLinkFormData({ ...linkFormData, linkedEntityId: e.target.value ? parseInt(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Entity Code</label>
                  <input
                    type="text"
                    value={linkFormData.linkedEntityCode}
                    onChange={(e) => setLinkFormData({ ...linkFormData, linkedEntityCode: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Entity Title</label>
                  <input
                    type="text"
                    value={linkFormData.linkedEntityTitle}
                    onChange={(e) => setLinkFormData({ ...linkFormData, linkedEntityTitle: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Relationship Type</label>
                <select
                  value={linkFormData.relationshipType}
                  onChange={(e) => setLinkFormData({ ...linkFormData, relationshipType: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="AFFECTS">Affects</option>
                  <option value="MITIGATES">Mitigates</option>
                  <option value="REQUIRES">Requires</option>
                  <option value="CONTAINS">Contains</option>
                  <option value="PROTECTS">Protects</option>
                  <option value="RELATED_TO">Related To</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Notes</label>
                <textarea
                  value={linkFormData.notes}
                  onChange={(e) => setLinkFormData({ ...linkFormData, notes: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="How this asset relates to the linked entity..."
                />
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => { setShowLinkModal(false); resetLinkForm(); }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Create Link
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default AssetManagement
