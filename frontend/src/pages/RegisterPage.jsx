import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register } from '../api'
import { useAuth } from '../AuthContext'

export default function RegisterPage() {
  const navigate = useNavigate()
  const { signIn } = useAuth()
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '', confirm: '' })
  const [error, setError] = useState('')

  async function submit(e) {
    e.preventDefault()
    setError('')

    const name = form.name.trim()
    const email = form.email.trim().toLowerCase()
    const phone = form.phone.trim()
    const password = form.password.trim()
    const confirm = form.confirm.trim()

    if (!name || !email || !password) return setError('Name, email and password are required.')
    if (password.length < 6) return setError('Password must be at least 6 characters.')
    if (password !== confirm) return setError('Passwords do not match.')

    try {
      const user = await register({ name, email, phone, password })
      signIn(user)
      navigate('/reserve')
    } catch (err) { setError(err.message) }
  }

  const f = (field) => ({ value: form[field], onChange: e => setForm(p => ({ ...p, [field]: e.target.value })) })

  return (
    <main className="container">
      <div className="auth-card">
        <div className="auth-header">
          <span className="auth-icon">✨</span>
          <h1>Create Account</h1>
          <p>Join us and start booking your table</p>
        </div>
        <form onSubmit={submit}>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="register-name">Full Name</label>
              <input id="register-name" type="text" {...f('name')} placeholder="Jane Smith" required />
            </div>
            <div className="form-group">
              <label htmlFor="register-phone">Phone (optional)</label>
              <input id="register-phone" type="tel" {...f('phone')} placeholder="+1 555 000 0000" />
            </div>
          </div>
          <div className="form-group">
            <label htmlFor="register-email">Email Address</label>
            <input id="register-email" type="email" {...f('email')} placeholder="you@example.com" required />
          </div>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="register-password">Password</label>
              <input id="register-password" type="password" {...f('password')} placeholder="Min. 6 characters" minLength={6} required />
            </div>
            <div className="form-group">
              <label htmlFor="register-confirm">Confirm Password</label>
              <input id="register-confirm" type="password" {...f('confirm')} placeholder="Repeat password" required />
            </div>
          </div>
          {error && <p className="message error" role="alert">{error}</p>}
          <button type="submit" className="btn btn-full">Create Account</button>
        </form>
        <p className="auth-switch">Already have an account? <Link to="/login">Sign in</Link></p>
      </div>
    </main>
  )
}
