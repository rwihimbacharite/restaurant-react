import React, { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext'

export default function Navbar() {
  const { user, signOut } = useAuth()
  const { pathname } = useLocation()
  const [logoutError, setLogoutError] = useState('')
  const active = (path) => pathname === path ? 'nav-link active' : 'nav-link'

  async function handleSignOut() {
    setLogoutError('')
    try { await signOut() } catch (error) { setLogoutError(error.message) }
  }

  return (
    <nav className="navbar">
      <Link to="/" className="brand">🍽 The Reserve</Link>
      <div className="nav-links">
        <Link to="/" className={active('/')}>Home</Link>
        <Link to="/about" className={active('/about')}>About</Link>
        <Link to="/menu" className={active('/menu')}>Menu</Link>
        <Link to="/reserve" className={active('/reserve')}>Reserve</Link>
        <Link to="/datetime" className={active('/datetime')}>🕐 Time</Link>
        {user ? (
          <>
            <span className="nav-link" style={{ color: '#f0a500' }}>Hi, {user.name}</span>
            {user.role === 'admin' && <Link to="/admin" className={active('/admin')}>Admin</Link>}
            {['host', 'manager'].includes(user.role) && <Link to="/staff" className={active('/staff')}>Staff Dashboard</Link>}
            {user.role === 'user' && <Link to="/account" className={active('/account')}>My Account</Link>}
            <button className="btn btn-sm" onClick={handleSignOut}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login" className={active('/login')}>Login</Link>
            <Link to="/register" className={active('/register')}>Register</Link>
          </>
        )}
      </div>
      {logoutError && <span role="alert" className="message error">{logoutError}</span>}
    </nav>
  )
}
