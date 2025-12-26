import { NavLink } from 'react-router-dom'
import {
  LayoutDashboard,
  FolderKanban,
  Building2,
  Server,
  Shield,
  AlertTriangle,
  FileCheck,
  FileText,
  ClipboardList,
  AlertCircle,
  Settings,
  BookOpen,
  ClipboardCheck,
  Bug,
  Upload,
  Link as LinkIcon,
} from 'lucide-react'

const menuItems = [
  { path: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { path: '/programs', label: 'Program', icon: FolderKanban },
  { path: '/standards', label: 'Standards', icon: BookOpen },
  { path: '/organization', label: 'Organization', icon: Building2 },
  { path: '/asset-management', label: 'Asset Management', icon: Server },
  { path: '/control-catalog', label: 'Control Catalog', icon: Shield },
  { path: '/risk-management', label: 'Risk Management', icon: AlertTriangle },
  { path: '/compliance-management', label: 'Compliance Management', icon: FileCheck },
  { path: '/audit-management', label: 'Audit Management', icon: ClipboardCheck },
  { path: '/policy-management', label: 'Security Operations', icon: FileText },
  { path: '/incident-management', label: 'Incident Management', icon: Bug },
  { path: '/project-management', label: 'Project Management', icon: FolderKanban },
  { path: '/import-export', label: 'Import/Export', icon: Upload },
  { path: '/integrations', label: 'Integrations', icon: LinkIcon },
  { path: '/system-settings', label: 'System Settings', icon: Settings },
]

const Sidebar = () => {
  return (
    <aside className="w-64 bg-primary-600 text-white flex flex-col">
      <div className="p-6 border-b border-primary-700">
        <h1 className="text-xl font-bold">SmartGRC</h1>
      </div>
      
      <nav className="flex-1 py-4">
        {menuItems.map((item) => {
          const Icon = item.icon
          return (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                `sidebar-item ${isActive ? 'active' : ''}`
              }
            >
              <Icon size={20} />
              <span>{item.label}</span>
            </NavLink>
          )
        })}
      </nav>
      
      <div className="p-4 border-t border-primary-700">
        <div className="bg-primary-700 rounded-lg p-4 mb-4">
          <p className="text-xs text-primary-200">
            You are running SmartGRC Community. Upgrade to Enterprise and reach the stars.
          </p>
        </div>
        <div className="text-xs text-primary-300">
          <a href="#" className="hover:text-white">Help and Resources</a>
        </div>
        <div className="text-xs text-primary-400 mt-2">
          SmartGRC Community v. 1.0.0
        </div>
      </div>
    </aside>
  )
}

export default Sidebar

