import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './contexts/AuthContext'
import PrivateRoute from './components/PrivateRoute'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Layout from './components/Layout'
import Programs from './pages/Programs'
import StandardsManagement from './pages/StandardsManagement'
import Organization from './pages/Organization'
import RiskManagement from './pages/RiskManagement'
import ComplianceManagement from './pages/ComplianceManagement'
import PolicyManagement from './pages/PolicyManagement'
import AuditManagement from './pages/AuditManagement'
import IncidentManagement from './pages/IncidentManagement'
import ControlCatalog from './pages/ControlCatalog'
import AssetManagement from './pages/AssetManagement'
import ProjectManagement from './pages/ProjectManagement'
import ImportExport from './pages/ImportExport'
import Integrations from './pages/Integrations'
import SystemSettings from './pages/SystemSettings'

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={<PrivateRoute><Layout /></PrivateRoute>}>
            <Route index element={<Navigate to="/dashboard" replace />} />
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="programs" element={<Programs />} />
            <Route path="standards" element={<StandardsManagement />} />
            <Route path="organization" element={<Organization />} />
            <Route path="risk-management" element={<RiskManagement />} />
            <Route path="compliance-management" element={<ComplianceManagement />} />
            <Route path="policy-management" element={<PolicyManagement />} />
            <Route path="audit-management" element={<AuditManagement />} />
            <Route path="incident-management" element={<IncidentManagement />} />
            <Route path="control-catalog" element={<ControlCatalog />} />
            <Route path="asset-management" element={<AssetManagement />} />
            <Route path="project-management" element={<ProjectManagement />} />
            <Route path="import-export" element={<ImportExport />} />
            <Route path="integrations" element={<Integrations />} />
            <Route path="system-settings" element={<SystemSettings />} />
          </Route>
        </Routes>
      </Router>
    </AuthProvider>
  )
}

export default App

