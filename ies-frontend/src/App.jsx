import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import PrivateRoute from './components/PrivateRoute';
import Sidebar from './components/Sidebar';
import Navbar from './components/Navbar';
import './App.css';

// Placeholder pages - will be replaced as we build each module
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import PublicPayment from './pages/public/PublicPayment';
import RegeneratePaymentLink from './pages/public/RegeneratePaymentLink';
import ForgotPassword from './pages/auth/ForgotPassword';
import ResetPassword from './pages/auth/ResetPassword';
import AdminDashboard from './pages/admin/AdminDashboard';
import ManageCaseWorkers from './pages/admin/ManageCaseWorkers';
import ViewCitizens from './pages/admin/ViewCitizens';
import ManagePlans from './pages/admin/ManagePlans';
import AllApplicationsAdmin from './pages/admin/AllApplications';
import DisburseBenefit from './pages/admin/DisburseBenefit';
import ReportGeneration from './pages/admin/ReportGeneration';
import CaseWorkerDashboard from './pages/caseworker/CaseWorkerDashboard';
import RegisterCitizen from './pages/caseworker/RegisterCitizen';
import AllApplicationsCaseWorker from './pages/caseworker/AllApplications';
import ManualApplication from './pages/caseworker/ManualApplication';
import ApplicationWizardCaseWorker from './pages/caseworker/ApplicationWizard';
import EligibilityCheck from './pages/caseworker/EligibilityCheck';
import CitizenDashboard from './pages/citizen/CitizenDashboard';
import CitizenProfile from './pages/citizen/CitizenProfile';
import BrowsePlans from './pages/citizen/BrowsePlans';
import ApplicationWizard from './pages/citizen/ApplicationWizard';
import MyApplications from './pages/citizen/MyApplications';
import CompletePayment from './pages/citizen/CompletePayment';
import MyTransactions from './pages/citizen/MyTransactions';

function AppLayout({ children }) {
  return (
    <div className="app-layout">
      <Sidebar />
      <div className="app-main">
        <Navbar />
        <div className="app-content">{children}</div>
      </div>
    </div>
  );
}

function RoleRedirect() {
  const { role } = useAuth();
  if (role === 'ADMIN') return <Navigate to="/admin/dashboard" replace />;
  if (role === 'CASE_WORKER') return <Navigate to="/caseworker/dashboard" replace />;
  if (role === 'CITIZEN') return <Navigate to="/citizen/dashboard" replace />;
  return <Navigate to="/login" replace />;
}

function Unauthorized() {
  return (
    <div style={{ padding: '3rem', textAlign: 'center' }}>
      <h2>403 - Unauthorized</h2>
      <p>You don't have permission to access this page.</p>
    </div>
  );
}

function ComingSoon({ label }) {
  return (
    <div style={{ padding: '2rem' }}>
      <h2>{label}</h2>
      <p style={{ color: 'var(--text-secondary)' }}>This page will be built next.</p>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      {/* Public routes */}
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/pay/:paymentToken" element={<PublicPayment />} />
      <Route path="/regenerate/:applicationNumber" element={<RegeneratePaymentLink />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route path="/reset-password" element={<ResetPassword />} />

      {/* Root redirect based on role */}
      <Route path="/" element={<RoleRedirect />} />

      {/* Unauthorized */}
      <Route path="/unauthorized" element={<Unauthorized />} />

      {/* ADMIN routes */}
      <Route
        path="/admin/dashboard"
        element={
          <PrivateRoute allowedRoles={['ADMIN']}>
            <AppLayout><AdminDashboard /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/admin/case-workers"
        element={
          <PrivateRoute allowedRoles={['ADMIN']}>
            <AppLayout><ManageCaseWorkers /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/admin/citizens"
        element={
          <PrivateRoute allowedRoles={['ADMIN']}>
            <AppLayout><ViewCitizens /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/admin/plans"
        element={
          <PrivateRoute allowedRoles={['ADMIN']}>
            <AppLayout><ManagePlans /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/admin/applications"
        element={
          <PrivateRoute allowedRoles={['ADMIN']}>
            <AppLayout><AllApplicationsAdmin /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/admin/benefits"
        element={
          <PrivateRoute allowedRoles={['ADMIN']}>
            <AppLayout><DisburseBenefit /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/admin/reports"
        element={
          <PrivateRoute allowedRoles={['ADMIN']}>
            <AppLayout><ReportGeneration /></AppLayout>
          </PrivateRoute>
        }
      />

      {/* CASE WORKER routes */}
      <Route
        path="/caseworker/dashboard"
        element={
          <PrivateRoute allowedRoles={['CASE_WORKER']}>
            <AppLayout><CaseWorkerDashboard /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/caseworker/register-citizen"
        element={
          <PrivateRoute allowedRoles={['CASE_WORKER']}>
            <AppLayout><RegisterCitizen /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/caseworker/applications"
        element={
          <PrivateRoute allowedRoles={['CASE_WORKER']}>
            <AppLayout><AllApplicationsCaseWorker /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/caseworker/manual-application"
        element={
          <PrivateRoute allowedRoles={['CASE_WORKER']}>
            <AppLayout><ManualApplication /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/caseworker/applications/:applicationNumber"
        element={
          <PrivateRoute allowedRoles={['CASE_WORKER']}>
            <AppLayout><ApplicationWizardCaseWorker /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/caseworker/eligibility"
        element={
          <PrivateRoute allowedRoles={['CASE_WORKER']}>
            <AppLayout><EligibilityCheck /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/caseworker/citizens"
        element={
          <PrivateRoute allowedRoles={['CASE_WORKER']}>
            <AppLayout><ViewCitizens /></AppLayout>
          </PrivateRoute>
        }
      />

      {/* CITIZEN routes */}
      <Route
        path="/citizen/dashboard"
        element={
          <PrivateRoute allowedRoles={['CITIZEN']}>
            <AppLayout><CitizenDashboard /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/citizen/profile"
        element={
          <PrivateRoute allowedRoles={['CITIZEN']}>
            <AppLayout><CitizenProfile /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/citizen/apply"
        element={
          <PrivateRoute allowedRoles={['CITIZEN']}>
            <AppLayout><BrowsePlans /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/citizen/applications"
        element={
          <PrivateRoute allowedRoles={['CITIZEN']}>
            <AppLayout><MyApplications /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/citizen/payments/:paymentToken"
        element={
          <PrivateRoute allowedRoles={['CITIZEN']}>
            <AppLayout><CompletePayment /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/citizen/transactions"
        element={
          <PrivateRoute allowedRoles={['CITIZEN']}>
            <AppLayout><MyTransactions /></AppLayout>
          </PrivateRoute>
        }
      />
      <Route
        path="/citizen/applications/:applicationNumber"
        element={
          <PrivateRoute allowedRoles={['CITIZEN']}>
            <AppLayout><ApplicationWizard /></AppLayout>
          </PrivateRoute>
        }
      />

      {/* 404 - must always stay at the bottom */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}