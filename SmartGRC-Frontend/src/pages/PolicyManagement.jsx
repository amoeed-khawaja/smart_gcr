import { useState, useEffect } from 'react'
import { Plus, Edit, Trash2, Search, FileText, Eye, CheckCircle, Clock, Users, History, GitBranch, X, ArrowRight, Send, Archive, AlertCircle } from 'lucide-react'
import { policyAPI, userAPI } from '../services/api'

const PolicyManagement = () => {
  const [policies, setPolicies] = useState([])
  const [categories, setCategories] = useState([])
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [activeTab, setActiveTab] = useState('policies') // 'policies', 'versions', 'reviews', 'approvals', 'acknowledgements'
  
  // Modals
  const [showModal, setShowModal] = useState(false)
  const [showDetailsModal, setShowDetailsModal] = useState(false)
  const [showVersionModal, setShowVersionModal] = useState(false)
  const [showApprovalModal, setShowApprovalModal] = useState(false)
  const [showReviewModal, setShowReviewModal] = useState(false)
  const [showAudienceModal, setShowAudienceModal] = useState(false)
  const [showPublishModal, setShowPublishModal] = useState(false)
  
  const [editingPolicy, setEditingPolicy] = useState(null)
  const [selectedPolicy, setSelectedPolicy] = useState(null)
  const [selectedVersion, setSelectedVersion] = useState(null)
  const [detailTab, setDetailTab] = useState('overview')
  const [searchTerm, setSearchTerm] = useState('')
  
  // Data for details view
  const [versions, setVersions] = useState([])
  const [reviewSchedule, setReviewSchedule] = useState(null)
  const [approvalHistory, setApprovalHistory] = useState([])
  const [acknowledgements, setAcknowledgements] = useState([])
  const [audienceRules, setAudienceRules] = useState([])
  const [pendingApprovals, setPendingApprovals] = useState([])
  const [policiesDueForReview, setPoliciesDueForReview] = useState([])
  
  const [formData, setFormData] = useState({
    code: '',
    title: '',
    description: '',
    categoryId: null,
    status: 'DRAFT',
    workflowState: 'DRAFT',
  })
  
  const [versionFormData, setVersionFormData] = useState({
    code: '',
    title: '',
    description: '',
    content: '',
    attachmentPaths: '',
    requiresAcknowledgement: false,
    acknowledgementDeadlineDays: 30,
    minorChange: false,
  })
  
  const [approvalFormData, setApprovalFormData] = useState({
    decision: 'APPROVE',
    comments: '',
    approvalType: 'POLICY_PUBLICATION',
  })
  
  const [reviewFormData, setReviewFormData] = useState({
    reviewFrequencyMonths: 12,
    nextReviewDate: '',
    reviewerId: null,
  })
  
  const [audienceFormData, setAudienceFormData] = useState({
    ruleType: 'ALL_USERS',
    roleIds: [],
    businessUnitIds: [],
    userIds: [],
  })
  
  const [publishFormData, setPublishFormData] = useState({
    policyVersionId: null,
    audienceRules: [],
    notifyUsers: true,
  })

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    if (selectedPolicy && showDetailsModal) {
      loadPolicyDetails(selectedPolicy.id)
    }
  }, [selectedPolicy, showDetailsModal, detailTab])

  useEffect(() => {
    if (activeTab === 'approvals') {
      loadPendingApprovals()
    } else if (activeTab === 'reviews') {
      loadPoliciesDueForReview()
    }
  }, [activeTab])

  const loadData = async () => {
    try {
      setLoading(true)
      await Promise.all([
        loadPolicies(),
        loadCategories(),
        loadUsers(),
      ])
    } catch (err) {
      console.error('Failed to load data:', err)
      setError('Failed to load data. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const loadPolicies = async () => {
    try {
      const response = await policyAPI.getAll()
      setPolicies(response.data || [])
    } catch (err) {
      console.error('Failed to load policies:', err)
    }
  }

  const loadCategories = async () => {
    try {
      const response = await policyAPI.getCategories()
      setCategories(response.data || [])
    } catch (err) {
      console.error('Failed to load categories:', err)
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

  const loadPolicyDetails = async (policyId) => {
    try {
      const [versionsRes, reviewRes, acknowledgementsRes, audienceRes] = await Promise.all([
        policyAPI.getVersionHistory(policyId).catch(() => ({ data: [] })),
        policyAPI.getReviewSchedule(policyId).catch(() => ({ data: null })),
        policyAPI.getPolicyAcknowledgements(selectedVersion?.id || 0).catch(() => ({ data: [] })),
        selectedVersion ? policyAPI.getAudienceRules(selectedVersion.id).catch(() => ({ data: [] })) : Promise.resolve({ data: [] }),
      ])
      setVersions(versionsRes.data || [])
      setReviewSchedule(reviewRes.data)
      setAcknowledgements(acknowledgementsRes.data || [])
      setAudienceRules(audienceRes.data || [])
      
      if (selectedVersion) {
        const approvalRes = await policyAPI.getApprovalHistory(selectedVersion.id).catch(() => ({ data: [] }))
        setApprovalHistory(approvalRes.data || [])
      }
    } catch (err) {
      console.error('Failed to load policy details:', err)
    }
  }

  const loadPendingApprovals = async () => {
    try {
      const currentUserId = 1 // TODO: Get from auth context
      const response = await policyAPI.getPendingApprovals(currentUserId)
      setPendingApprovals(response.data || [])
    } catch (err) {
      console.error('Failed to load pending approvals:', err)
    }
  }

  const loadPoliciesDueForReview = async () => {
    try {
      const response = await policyAPI.getPoliciesDueForReview()
      setPoliciesDueForReview(response.data || [])
    } catch (err) {
      console.error('Failed to load policies due for review:', err)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      if (editingPolicy) {
        await policyAPI.update(editingPolicy.id, formData)
      } else {
        await policyAPI.create(formData)
      }
      setShowModal(false)
      setEditingPolicy(null)
      resetForm()
      loadPolicies()
      alert('Policy saved successfully.')
    } catch (err) {
      console.error('Failed to save policy:', err)
      alert(err.response?.data?.message || 'Failed to save policy. Please try again.')
    }
  }

  const handleSubmitForApproval = async (versionId) => {
    try {
      await policyAPI.submitForApproval(versionId)
      loadPolicies()
      if (selectedPolicy) {
        loadPolicyDetails(selectedPolicy.id)
      }
      alert('Policy submitted for approval successfully.')
    } catch (err) {
      console.error('Failed to submit for approval:', err)
      alert(err.response?.data?.message || 'Failed to submit for approval. Please try again.')
    }
  }

  const handlePublish = async (e) => {
    e.preventDefault()
    try {
      await policyAPI.publishPolicy(publishFormData)
      setShowPublishModal(false)
      setPublishFormData({ policyVersionId: null, audienceRules: [], notifyUsers: true })
      loadPolicies()
      if (selectedPolicy) {
        loadPolicyDetails(selectedPolicy.id)
      }
      alert('Policy published successfully.')
    } catch (err) {
      console.error('Failed to publish policy:', err)
      alert(err.response?.data?.message || 'Failed to publish policy. Please try again.')
    }
  }

  const handleCreateVersion = async (e) => {
    e.preventDefault()
    try {
      await policyAPI.createNewVersion(selectedPolicy.id, versionFormData)
      setShowVersionModal(false)
      setVersionFormData({ code: '', title: '', description: '', content: '', attachmentPaths: '', requiresAcknowledgement: false, acknowledgementDeadlineDays: 30, minorChange: false })
      loadPolicyDetails(selectedPolicy.id)
      alert('New version created successfully.')
    } catch (err) {
      console.error('Failed to create version:', err)
      alert(err.response?.data?.message || 'Failed to create version. Please try again.')
    }
  }

  const handleApprovalDecision = async (e) => {
    e.preventDefault()
    try {
      await policyAPI.makeApprovalDecision(selectedVersion.id, approvalFormData)
      setShowApprovalModal(false)
      setApprovalFormData({ decision: 'APPROVE', comments: '', approvalType: 'POLICY_PUBLICATION' })
      loadPendingApprovals()
      if (selectedPolicy) {
        loadPolicyDetails(selectedPolicy.id)
      }
      alert('Approval decision recorded successfully.')
    } catch (err) {
      console.error('Failed to make approval decision:', err)
      alert(err.response?.data?.message || 'Failed to make approval decision. Please try again.')
    }
  }

  const handleCreateReviewSchedule = async (e) => {
    e.preventDefault()
    try {
      await policyAPI.createOrUpdateReviewSchedule(selectedPolicy.id, reviewFormData)
      setShowReviewModal(false)
      setReviewFormData({ reviewFrequencyMonths: 12, nextReviewDate: '', reviewerId: null })
      loadPolicyDetails(selectedPolicy.id)
      alert('Review schedule created/updated successfully.')
    } catch (err) {
      console.error('Failed to save review schedule:', err)
      alert(err.response?.data?.message || 'Failed to save review schedule. Please try again.')
    }
  }

  const handleCreateAudienceRule = async (e) => {
    e.preventDefault()
    try {
      await policyAPI.createAudienceRule(selectedVersion.id, audienceFormData)
      setShowAudienceModal(false)
      setAudienceFormData({ ruleType: 'ALL_USERS', roleIds: [], businessUnitIds: [], userIds: [] })
      loadPolicyDetails(selectedPolicy.id)
      alert('Audience rule created successfully.')
    } catch (err) {
      console.error('Failed to create audience rule:', err)
      alert(err.response?.data?.message || 'Failed to create audience rule. Please try again.')
    }
  }

  const handleAcknowledge = async (versionId) => {
    try {
      await policyAPI.acknowledgePolicy(versionId, { notes: '' })
      loadPolicyDetails(selectedPolicy.id)
      alert('Policy acknowledged successfully.')
    } catch (err) {
      console.error('Failed to acknowledge policy:', err)
      alert(err.response?.data?.message || 'Failed to acknowledge policy. Please try again.')
    }
  }

  const handleViewDetails = async (policy) => {
    const response = await policyAPI.getById(policy.id)
    setSelectedPolicy(response.data)
    setSelectedVersion(null)
    setShowDetailsModal(true)
    setDetailTab('overview')
  }

  const handleEdit = (policy) => {
    setEditingPolicy(policy)
    setFormData({
      code: policy.code || '',
      title: policy.title || '',
      description: policy.description || '',
      categoryId: policy.category?.id || null,
      status: policy.status || 'DRAFT',
      workflowState: policy.workflowState || 'DRAFT',
    })
    setShowModal(true)
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this policy?')) return
    try {
      await policyAPI.delete(id)
      loadPolicies()
    } catch (err) {
      console.error('Failed to delete policy:', err)
      alert('Failed to delete policy. Please try again.')
    }
  }

  const resetForm = () => {
    setFormData({
      code: '',
      title: '',
      description: '',
      categoryId: null,
      status: 'DRAFT',
      workflowState: 'DRAFT',
    })
  }

  const getStatusColor = (status) => {
    const s = status?.toUpperCase()
    if (s === 'PUBLISHED' || s === 'APPROVED') return 'bg-green-100 text-green-800'
    if (s === 'DRAFT') return 'bg-gray-100 text-gray-800'
    if (s === 'PENDING_APPROVAL') return 'bg-yellow-100 text-yellow-800'
    if (s === 'RETIRED') return 'bg-red-100 text-red-800'
    return 'bg-blue-100 text-blue-800'
  }

  const filteredPolicies = policies.filter(policy =>
    policy.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    policy.code?.toLowerCase().includes(searchTerm.toLowerCase())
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
        <h1 className="text-2xl font-bold text-gray-900">Policy Management</h1>
        <button
          onClick={() => setShowModal(true)}
          className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
        >
          <Plus size={20} />
          Add Policy
        </button>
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
            { id: 'policies', label: 'Policies', icon: FileText },
            { id: 'versions', label: 'Versions', icon: GitBranch },
            { id: 'reviews', label: 'Reviews Due', icon: Clock },
            { id: 'approvals', label: 'Pending Approvals', icon: CheckCircle },
            { id: 'acknowledgements', label: 'Acknowledgements', icon: Users },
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

      {/* Policies Tab */}
      {activeTab === 'policies' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200">
          <div className="p-4 border-b border-gray-200">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
              <input
                type="text"
                placeholder="Search policies..."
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
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Category</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Version</th>
                  <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filteredPolicies.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="px-6 py-8 text-center text-gray-500">
                      {policies.length === 0 ? 'No policies found. Create your first policy.' : 'No policies match your search.'}
                    </td>
                  </tr>
                ) : (
                  filteredPolicies.map((policy) => (
                    <tr key={policy.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{policy.code || '-'}</td>
                      <td className="px-6 py-4 text-sm text-gray-900">{policy.title}</td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {policy.category?.name || '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        {policy.status && (
                          <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(policy.status)}`}>
                            {policy.status}
                          </span>
                        )}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        v{policy.currentVersionNumber || 1}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                        <div className="flex justify-end gap-2">
                          <button
                            onClick={() => handleViewDetails(policy)}
                            className="text-primary-600 hover:text-primary-900"
                            title="View Details"
                          >
                            <Eye size={18} />
                          </button>
                          <button
                            onClick={() => handleEdit(policy)}
                            className="text-blue-600 hover:text-blue-900"
                            title="Edit"
                          >
                            <Edit size={18} />
                          </button>
                          <button
                            onClick={() => handleDelete(policy.id)}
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

      {/* Versions Tab */}
      {activeTab === 'versions' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <p className="text-gray-500">Select a policy to view its versions, or use the Policies tab to manage policies.</p>
        </div>
      )}

      {/* Reviews Due Tab */}
      {activeTab === 'reviews' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200">
          <div className="p-6">
            <h3 className="text-lg font-semibold mb-4">Policies Due for Review</h3>
            {policiesDueForReview.length === 0 ? (
              <p className="text-gray-500">No policies due for review.</p>
            ) : (
              <div className="space-y-3">
                {policiesDueForReview.map((review) => (
                  <div key={review.id} className="border border-gray-200 rounded-lg p-4">
                    <div className="flex justify-between items-start">
                      <div>
                        <h4 className="font-medium">{review.policyTitle}</h4>
                        <p className="text-sm text-gray-600">Next Review: {new Date(review.nextReviewDate).toLocaleDateString()}</p>
                        <p className="text-sm text-gray-600">Frequency: Every {review.reviewFrequencyMonths} months</p>
                        {review.isOverdue && (
                          <span className="px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800 mt-2 inline-block">
                            OVERDUE
                          </span>
                        )}
                      </div>
                      <button
                        onClick={() => {
                          // Load policy and show review modal
                          alert('Review functionality - to be implemented')
                        }}
                        className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                      >
                        Submit Review
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Pending Approvals Tab */}
      {activeTab === 'approvals' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200">
          <div className="p-6">
            <h3 className="text-lg font-semibold mb-4">Pending Approvals</h3>
            {pendingApprovals.length === 0 ? (
              <p className="text-gray-500">No pending approvals.</p>
            ) : (
              <div className="space-y-3">
                {pendingApprovals.map((approval) => (
                  <div key={approval.id} className="border border-gray-200 rounded-lg p-4">
                    <div className="flex justify-between items-start">
                      <div>
                        <h4 className="font-medium">{approval.policyTitle}</h4>
                        <p className="text-sm text-gray-600">Version {approval.policyVersionNumber}</p>
                        <p className="text-sm text-gray-500">Type: {approval.approvalType}</p>
                      </div>
                      <button
                        onClick={() => {
                          // Set selected version and show approval modal
                          setSelectedVersion({ id: approval.policyVersionId })
                          setShowApprovalModal(true)
                        }}
                        className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                      >
                        Review & Approve
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Acknowledgements Tab */}
      {activeTab === 'acknowledgements' && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <p className="text-gray-500">Acknowledgement tracking - to be implemented in user portal view.</p>
        </div>
      )}

      {/* Policy Details Modal */}
      {showDetailsModal && selectedPolicy && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-6xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Policy Details: {selectedPolicy.title}</h2>
              <button
                onClick={() => {
                  setShowDetailsModal(false)
                  setSelectedPolicy(null)
                  setSelectedVersion(null)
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
                  {['overview', 'versions', 'review', 'approvals', 'audience', 'acknowledgements'].map((tab) => (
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
                      <p className="text-sm text-gray-900">{selectedPolicy.code}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Status</label>
                      <p className="text-sm">
                        <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(selectedPolicy.status)}`}>
                          {selectedPolicy.status}
                        </span>
                      </p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Category</label>
                      <p className="text-sm text-gray-900">{selectedPolicy.category?.name || '-'}</p>
                    </div>
                    <div>
                      <label className="text-sm font-medium text-gray-700">Current Version</label>
                      <p className="text-sm text-gray-900">v{selectedPolicy.currentVersionNumber || 1}</p>
                    </div>
                  </div>
                  <div>
                    <label className="text-sm font-medium text-gray-700">Description</label>
                    <p className="text-sm text-gray-900">{selectedPolicy.description}</p>
                  </div>
                </div>
              )}

              {/* Versions Tab */}
              {detailTab === 'versions' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Version History</h3>
                    <button
                      onClick={() => setShowVersionModal(true)}
                      className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                    >
                      <Plus size={20} />
                      Create New Version
                    </button>
                  </div>
                  {versions.length === 0 ? (
                    <p className="text-gray-500">No versions created yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {versions.map((version) => (
                        <div key={version.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <h4 className="font-medium">Version {version.versionNumber}</h4>
                              <p className="text-sm text-gray-600">{version.title}</p>
                              <div className="mt-2 flex items-center gap-4 text-sm">
                                <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(version.status)}`}>
                                  {version.status}
                                </span>
                                {version.isPublished && (
                                  <span className="text-green-600">Published</span>
                                )}
                                {version.isArchived && (
                                  <span className="text-gray-500">Archived</span>
                                )}
                              </div>
                            </div>
                            <div className="flex gap-2">
                              {version.status === 'DRAFT' && (
                                <button
                                  onClick={() => {
                                    setSelectedVersion(version)
                                    handleSubmitForApproval(version.id)
                                  }}
                                  className="px-3 py-1 bg-yellow-600 text-white rounded hover:bg-yellow-700 text-sm"
                                >
                                  Submit for Approval
                                </button>
                              )}
                              {version.status === 'APPROVED' && !version.isPublished && (
                                <button
                                  onClick={() => {
                                    setSelectedVersion(version)
                                    setPublishFormData({ ...publishFormData, policyVersionId: version.id })
                                    setShowPublishModal(true)
                                  }}
                                  className="px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700 text-sm"
                                >
                                  Publish
                                </button>
                              )}
                              <button
                                onClick={() => {
                                  setSelectedVersion(version)
                                  setDetailTab('overview')
                                }}
                                className="px-3 py-1 bg-blue-600 text-white rounded hover:bg-blue-700 text-sm"
                              >
                                View
                              </button>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Review Tab */}
              {detailTab === 'review' && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Review Schedule</h3>
                    <button
                      onClick={() => setShowReviewModal(true)}
                      className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                    >
                      <Plus size={20} />
                      {reviewSchedule ? 'Update Schedule' : 'Create Schedule'}
                    </button>
                  </div>
                  {reviewSchedule ? (
                    <div className="border border-gray-200 rounded-lg p-4">
                      <div className="grid grid-cols-2 gap-4">
                        <div>
                          <label className="text-sm font-medium text-gray-700">Review Frequency</label>
                          <p className="text-sm text-gray-900">Every {reviewSchedule.reviewFrequencyMonths} months</p>
                        </div>
                        <div>
                          <label className="text-sm font-medium text-gray-700">Next Review Date</label>
                          <p className="text-sm text-gray-900">
                            {new Date(reviewSchedule.nextReviewDate).toLocaleDateString()}
                          </p>
                        </div>
                        <div>
                          <label className="text-sm font-medium text-gray-700">Last Review Date</label>
                          <p className="text-sm text-gray-900">
                            {reviewSchedule.lastReviewDate ? new Date(reviewSchedule.lastReviewDate).toLocaleDateString() : 'Never'}
                          </p>
                        </div>
                        <div>
                          <label className="text-sm font-medium text-gray-700">Status</label>
                          <p className="text-sm">
                            <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                              reviewSchedule.isOverdue ? 'bg-red-100 text-red-800' : 'bg-green-100 text-green-800'
                            }`}>
                              {reviewSchedule.reviewStatus}
                            </span>
                          </p>
                        </div>
                      </div>
                    </div>
                  ) : (
                    <p className="text-gray-500">No review schedule configured.</p>
                  )}
                </div>
              )}

              {/* Approvals Tab */}
              {detailTab === 'approvals' && selectedVersion && (
                <div className="space-y-4">
                  <h3 className="text-lg font-semibold">Approval History</h3>
                  {approvalHistory.length === 0 ? (
                    <p className="text-gray-500">No approval history available.</p>
                  ) : (
                    <div className="space-y-3">
                      {approvalHistory.map((approval) => (
                        <div key={approval.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <p className="font-medium">{approval.decision}</p>
                              <p className="text-sm text-gray-600">{approval.comments}</p>
                              <p className="text-xs text-gray-500 mt-2">
                                By: {approval.approverUsername} | {new Date(approval.decisionDate).toLocaleString()}
                              </p>
                            </div>
                            <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                              approval.decision === 'APPROVE' ? 'bg-green-100 text-green-800' :
                              approval.decision === 'REJECT' ? 'bg-red-100 text-red-800' :
                              'bg-yellow-100 text-yellow-800'
                            }`}>
                              {approval.decision}
                            </span>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Audience Tab */}
              {detailTab === 'audience' && selectedVersion && (
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <h3 className="text-lg font-semibold">Audience Rules</h3>
                    <button
                      onClick={() => setShowAudienceModal(true)}
                      className="flex items-center gap-2 bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700"
                    >
                      <Plus size={20} />
                      Add Audience Rule
                    </button>
                  </div>
                  {audienceRules.length === 0 ? (
                    <p className="text-gray-500">No audience rules configured.</p>
                  ) : (
                    <div className="space-y-3">
                      {audienceRules.map((rule) => (
                        <div key={rule.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <p className="font-medium">Type: {rule.ruleType}</p>
                              {rule.allowedRoleNames && rule.allowedRoleNames.length > 0 && (
                                <p className="text-sm text-gray-600">Roles: {rule.allowedRoleNames.join(', ')}</p>
                              )}
                              <span className={`px-2 py-1 text-xs font-semibold rounded-full mt-2 inline-block ${
                                rule.isActive ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
                              }`}>
                                {rule.isActive ? 'Active' : 'Inactive'}
                              </span>
                            </div>
                            <button
                              onClick={async () => {
                                if (window.confirm('Delete this audience rule?')) {
                                  try {
                                    await policyAPI.deleteAudienceRule(rule.id)
                                    loadPolicyDetails(selectedPolicy.id)
                                    alert('Audience rule deleted successfully.')
                                  } catch (err) {
                                    alert('Failed to delete audience rule.')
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

              {/* Acknowledgements Tab */}
              {detailTab === 'acknowledgements' && selectedVersion && (
                <div className="space-y-4">
                  <h3 className="text-lg font-semibold">Acknowledgements</h3>
                  {acknowledgements.length === 0 ? (
                    <p className="text-gray-500">No acknowledgements recorded yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {acknowledgements.map((ack) => (
                        <div key={ack.id} className="border border-gray-200 rounded-lg p-4">
                          <div className="flex justify-between items-start">
                            <div>
                              <p className="font-medium">{ack.userUsername}</p>
                              <p className="text-sm text-gray-600">
                                Acknowledged: {new Date(ack.acknowledgedAt).toLocaleString()}
                              </p>
                              {ack.acknowledgementDeadline && (
                                <p className="text-sm text-gray-600">
                                  Deadline: {new Date(ack.acknowledgementDeadline).toLocaleDateString()}
                                </p>
                              )}
                              {ack.isOverdue && (
                                <span className="px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800 mt-2 inline-block">
                                  OVERDUE
                                </span>
                              )}
                            </div>
                            <span className={`px-2 py-1 text-xs font-semibold rounded-full ${
                              ack.acknowledgedAt ? 'bg-green-100 text-green-800' : 'bg-yellow-100 text-yellow-800'
                            }`}>
                              {ack.acknowledgedAt ? 'Acknowledged' : 'Pending'}
                            </span>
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

      {/* Create/Edit Policy Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">
                {editingPolicy ? 'Edit Policy' : 'Create New Policy'}
              </h2>
              <button onClick={() => { setShowModal(false); setEditingPolicy(null); resetForm(); }} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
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
                  <label className="block text-sm font-medium text-gray-700 mb-1">Category</label>
                  <select
                    value={formData.categoryId || ''}
                    onChange={(e) => setFormData({ ...formData, categoryId: e.target.value ? parseInt(e.target.value) : null })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Select Category</option>
                    {categories.map(cat => (
                      <option key={cat.id} value={cat.id}>{cat.name}</option>
                    ))}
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
                    <option value="PENDING_APPROVAL">Pending Approval</option>
                    <option value="APPROVED">Approved</option>
                    <option value="PUBLISHED">Published</option>
                    <option value="RETIRED">Retired</option>
                  </select>
                </div>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => { setShowModal(false); setEditingPolicy(null); resetForm(); }}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  {editingPolicy ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Create Version Modal */}
      {showVersionModal && selectedPolicy && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Create New Version</h2>
              <button onClick={() => setShowVersionModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleCreateVersion} className="p-6 space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Code</label>
                  <input
                    type="text"
                    value={versionFormData.code}
                    onChange={(e) => setVersionFormData({ ...versionFormData, code: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Title</label>
                  <input
                    type="text"
                    value={versionFormData.title}
                    onChange={(e) => setVersionFormData({ ...versionFormData, title: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea
                  value={versionFormData.description}
                  onChange={(e) => setVersionFormData({ ...versionFormData, description: e.target.value })}
                  rows="3"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Content</label>
                <textarea
                  value={versionFormData.content}
                  onChange={(e) => setVersionFormData({ ...versionFormData, content: e.target.value })}
                  rows="8"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Policy content..."
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Acknowledgement Deadline (Days)</label>
                  <input
                    type="number"
                    value={versionFormData.acknowledgementDeadlineDays}
                    onChange={(e) => setVersionFormData({ ...versionFormData, acknowledgementDeadlineDays: parseInt(e.target.value) || 30 })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div className="flex items-center pt-6">
                  <label className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      checked={versionFormData.requiresAcknowledgement}
                      onChange={(e) => setVersionFormData({ ...versionFormData, requiresAcknowledgement: e.target.checked })}
                      className="rounded border-gray-300"
                    />
                    <span className="text-sm text-gray-700">Requires Acknowledgement</span>
                  </label>
                </div>
              </div>
              <div className="flex items-center">
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={versionFormData.minorChange}
                    onChange={(e) => setVersionFormData({ ...versionFormData, minorChange: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Minor Change (may skip re-acknowledgement)</span>
                </label>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowVersionModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Create Version
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Approval Decision Modal */}
      {showApprovalModal && selectedVersion && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Make Approval Decision</h2>
              <button onClick={() => setShowApprovalModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleApprovalDecision} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Decision *</label>
                <select
                  value={approvalFormData.decision}
                  onChange={(e) => setApprovalFormData({ ...approvalFormData, decision: e.target.value })}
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
                  value={approvalFormData.comments}
                  onChange={(e) => setApprovalFormData({ ...approvalFormData, comments: e.target.value })}
                  rows="4"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  placeholder="Enter approval comments or change requests..."
                />
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowApprovalModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Submit Decision
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Review Schedule Modal */}
      {showReviewModal && selectedPolicy && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Review Schedule</h2>
              <button onClick={() => setShowReviewModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleCreateReviewSchedule} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Review Frequency (Months) *</label>
                <input
                  type="number"
                  value={reviewFormData.reviewFrequencyMonths}
                  onChange={(e) => setReviewFormData({ ...reviewFormData, reviewFrequencyMonths: parseInt(e.target.value) || 12 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Next Review Date *</label>
                <input
                  type="date"
                  value={reviewFormData.nextReviewDate}
                  onChange={(e) => setReviewFormData({ ...reviewFormData, nextReviewDate: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Reviewer</label>
                <select
                  value={reviewFormData.reviewerId || ''}
                  onChange={(e) => setReviewFormData({ ...reviewFormData, reviewerId: e.target.value ? parseInt(e.target.value) : null })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Select Reviewer</option>
                  {users.map(u => (
                    <option key={u.id} value={u.id}>{u.username}</option>
                  ))}
                </select>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowReviewModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Save Schedule
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Audience Rule Modal */}
      {showAudienceModal && selectedVersion && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Create Audience Rule</h2>
              <button onClick={() => setShowAudienceModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handleCreateAudienceRule} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Rule Type *</label>
                <select
                  value={audienceFormData.ruleType}
                  onChange={(e) => setAudienceFormData({ ...audienceFormData, ruleType: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  required
                >
                  <option value="ALL_USERS">All Users</option>
                  <option value="ROLE_BASED">Role Based</option>
                  <option value="BUSINESS_UNIT">Business Unit</option>
                  <option value="CUSTOM">Custom</option>
                </select>
              </div>
              {audienceFormData.ruleType === 'ROLE_BASED' && (
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Select Roles</label>
                  <p className="text-xs text-gray-500 mb-2">Role selection - to be implemented with role API</p>
                </div>
              )}
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowAudienceModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Create Rule
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Publish Policy Modal */}
      {showPublishModal && selectedVersion && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4">
            <div className="p-6 border-b border-gray-200 flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900">Publish Policy</h2>
              <button onClick={() => setShowPublishModal(false)} className="text-gray-400 hover:text-gray-600">
                <X size={24} />
              </button>
            </div>
            <form onSubmit={handlePublish} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Policy Version</label>
                <p className="text-sm text-gray-600">Version {selectedVersion.versionNumber} - {selectedVersion.title}</p>
              </div>
              <div className="flex items-center">
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={publishFormData.notifyUsers}
                    onChange={(e) => setPublishFormData({ ...publishFormData, notifyUsers: e.target.checked })}
                    className="rounded border-gray-300"
                  />
                  <span className="text-sm text-gray-700">Notify users about publication</span>
                </label>
              </div>
              <div className="text-sm text-gray-600">
                <p>Note: You can configure audience rules after publishing, or add them now using the Audience tab.</p>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
                <button
                  type="button"
                  onClick={() => setShowPublishModal(false)}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                >
                  Publish Policy
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default PolicyManagement
