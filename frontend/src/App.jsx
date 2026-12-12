import React from 'react'
import { Routes, Route, Link, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './AuthContext'
import Navbar from './Navbar'
import HomePage from './pages/HomePage'
import AboutPage from './pages/AboutPage'
import MenuPage from './pages/MenuPage'
import CustomerPage from './pages/CustomerPage'
import ConfirmationPage from './pages/ConfirmationPage'
import AdminPage from './pages/AdminPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import DateTimePage from './pages/DateTimePage'
import AccountPage from './pages/AccountPage'
import StaffPage from './pages/StaffPage'

function AdminRoute({ children }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (user.role !== 'admin') return <Navigate to="/" replace />
  return children
}

function UserRoute({ children }) {
  const { user } = useAuth()
  if (!user || user.role !== 'user') return <Navigate to="/login" replace />
  return children
}

function StaffRoute({ children }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (!['host', 'manager'].includes(user.role)) return <Navigate to="/" replace />
  return children
}

export default function App() {
  return (
    <AuthProvider>
      <Navbar />
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/about" element={<AboutPage />} />
        <Route path="/menu" element={<MenuPage />} />
        <Route path="/menu/:restaurantId" element={<MenuPage />} />
        <Route path="/reserve" element={<CustomerPage />} />
        <Route path="/reserve/:restaurantId" element={<CustomerPage />} />
        <Route path="/confirmation/:id" element={<ConfirmationPage />} />
        <Route path="/admin" element={<AdminRoute><AdminPage /></AdminRoute>} />
        <Route path="/staff" element={<StaffRoute><StaffPage /></StaffRoute>} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/account" element={<UserRoute><AccountPage /></UserRoute>} />
        <Route path="/datetime" element={<DateTimePage />} />
      </Routes>
      <footer className="footer">
        <p>© 2025 The Reserve · <Link to="/about">About</Link> · <Link to="/menu">Menu</Link> · <Link to="/reserve">Reserve</Link></p>
      </footer>
    </AuthProvider>
  )
}
