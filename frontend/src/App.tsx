
import { Navigate, Route, Routes } from 'react-router'

import LoginPage from './pages/LoginPage'
import CustomerDashboardPage from './pages/CustomerDashboardPage'
import AdminDashboardPage from './pages/AdminDashboardPage'
import NotFoundPage from './pages/NotFoundPage'

function App() {
  return (
  <Routes>
  <Route path="/" element={<Navigate to="/login" replace />} />

<Route path="/login" element={<LoginPage />} />

<Route
path="/customer/dashboard"
element={<CustomerDashboardPage />}
/>

<Route
path="/admin/dashboard"
element={<AdminDashboardPage />}
/>

<Route path="*" element={<NotFoundPage />} />
</Routes>
)
}

export default App
