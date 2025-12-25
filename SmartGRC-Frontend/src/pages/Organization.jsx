import { useState } from 'react'
import { Building2, Users, MapPin, Phone, Mail } from 'lucide-react'

const Organization = () => {
  // Placeholder state - can be expanded with API integration later
  const [organization] = useState({
    name: 'SmartGRC Organization',
    description: 'Your organization structure and details',
    address: '',
    phone: '',
    email: '',
    departments: [],
  })

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Organization Management</h1>
      </div>

      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
        <div className="flex items-start gap-4 mb-6">
          <div className="p-3 bg-primary-100 rounded-lg">
            <Building2 className="text-primary-600" size={32} />
          </div>
          <div className="flex-1">
            <h2 className="text-xl font-semibold text-gray-900">{organization.name}</h2>
            <p className="text-gray-600 mt-1">{organization.description}</p>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mt-6">
          <div className="space-y-4">
            <div className="flex items-start gap-3">
              <MapPin className="text-gray-400 mt-1" size={20} />
              <div>
                <h3 className="font-medium text-gray-700">Address</h3>
                <p className="text-gray-600 text-sm mt-1">
                  {organization.address || 'Not set'}
                </p>
              </div>
            </div>
            <div className="flex items-start gap-3">
              <Phone className="text-gray-400 mt-1" size={20} />
              <div>
                <h3 className="font-medium text-gray-700">Phone</h3>
                <p className="text-gray-600 text-sm mt-1">
                  {organization.phone || 'Not set'}
                </p>
              </div>
            </div>
            <div className="flex items-start gap-3">
              <Mail className="text-gray-400 mt-1" size={20} />
              <div>
                <h3 className="font-medium text-gray-700">Email</h3>
                <p className="text-gray-600 text-sm mt-1">
                  {organization.email || 'Not set'}
                </p>
              </div>
            </div>
          </div>

          <div className="space-y-4">
            <div className="flex items-start gap-3">
              <Users className="text-gray-400 mt-1" size={20} />
              <div>
                <h3 className="font-medium text-gray-700">Departments</h3>
                <p className="text-gray-600 text-sm mt-1">
                  {organization.departments.length > 0 
                    ? `${organization.departments.length} department(s)`
                    : 'No departments configured'}
                </p>
              </div>
            </div>
          </div>
        </div>

        <div className="mt-8 p-4 bg-blue-50 border border-blue-200 rounded-lg">
          <p className="text-sm text-blue-800">
            <strong>Note:</strong> Organization management features are coming soon. 
            This page will allow you to manage organizational structure, departments, and contact information.
          </p>
        </div>
      </div>
    </div>
  )
}

export default Organization

