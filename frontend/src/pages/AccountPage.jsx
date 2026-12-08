import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'
import {
  changePassword,
  deleteMyAccount,
  getMyReservations,
  getProfile,
  updateFavorites,
  updateProfile,
} from '../api'

const RESTAURANTS = [
  ['the-reserve', 'The Reserve'],
  ['ember-oak', 'Ember & Oak'],
  ['saffron-garden', 'Saffron Garden'],
  ['la-maison', 'La Maison'],
  ['sakura-table', 'Sakura Table'],
  ['coastal-catch', 'Coastal Catch'],
]

export default function AccountPage() {
  const navigate = useNavigate()
  const { signIn } = useAuth()
  const [profile, setProfile] = useState(null)
  const [reservations, setReservations] = useState([])
  const [form, setForm] = useState({ name: '', phone: '', dietaryPreferences: '', allergies: '' })
  const [favorites, setFavorites] = useState([])
  const [passwordForm, setPasswordForm] = useState({ currentPassword: '', newPassword: '' })
  const [deletePassword, setDeletePassword] = useState('')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([getProfile(), getMyReservations()])
      .then(([account, history]) => {
        setProfile(account)
        setReservations(history)
        setForm({
          name: account.user.name,
          phone: account.user.phone || '',
          dietaryPreferences: account.dietaryPreferences || '',
          allergies: account.allergies || '',
        })
        setFavorites(account.favoriteRestaurantIds || [])
      })
      .catch(err => setError(err.message))
  }, [])

  function showError(err) {
    setMessage('')
    setError(err.message)
  }

  async function saveProfile(event) {
    event.preventDefault()
    setError('')
    try {
      const updated = await updateProfile(form)
      setProfile(updated)
      signIn(updated.user)
      setMessage('Profile saved.')
    } catch (err) { showError(err) }
  }

  async function saveFavorites(event) {
    event.preventDefault()
    setError('')
    try {
      const updated = await updateFavorites(favorites)
      setProfile(updated)
      setMessage('Favorite restaurants saved.')
    } catch (err) { showError(err) }
  }

  async function savePassword(event) {
    event.preventDefault()
    setError('')
    try {
      await changePassword(passwordForm.currentPassword, passwordForm.newPassword)
      setPasswordForm({ currentPassword: '', newPassword: '' })
      setMessage('Password changed.')
    } catch (err) { showError(err) }
  }

  async function deleteAccount(event) {
    event.preventDefault()
    setError('')
    if (!window.confirm('Delete your account and personal profile data?')) return
    try {
      await deleteMyAccount(deletePassword)
      signIn(null)
      navigate('/', { replace: true })
    } catch (err) { showError(err) }
  }

  if (!profile && !error) return <main className="container"><p>Loading account...</p></main>

  return (
    <main className="container">
      <h1>My Account</h1>
      {message && <p className="message success" role="status">{message}</p>}
      {error && <p className="message error" role="alert">{error}</p>}

      <section className="card">
        <h2>Profile and preferences</h2>
        <form onSubmit={saveProfile}>
          <div className="form-group">
            <label htmlFor="account-name">Name</label>
            <input id="account-name" required maxLength={100} value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} />
          </div>
          <div className="form-group">
            <label htmlFor="account-phone">Phone</label>
            <input id="account-phone" maxLength={100} value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })} />
          </div>
          <div className="form-group">
            <label htmlFor="dietary-preferences">Dietary preferences</label>
            <textarea id="dietary-preferences" maxLength={1000} value={form.dietaryPreferences} onChange={e => setForm({ ...form, dietaryPreferences: e.target.value })} />
          </div>
          <div className="form-group">
            <label htmlFor="allergies">Allergies</label>
            <textarea id="allergies" maxLength={1000} value={form.allergies} onChange={e => setForm({ ...form, allergies: e.target.value })} />
          </div>
          <button className="btn" type="submit">Save Profile</button>
        </form>
      </section>

      <section className="card">
        <h2>Favorite restaurants</h2>
        <form onSubmit={saveFavorites}>
          {RESTAURANTS.map(([id, name]) => (
            <label key={id} style={{ display: 'block', margin: '0.5rem 0' }}>
              <input
                type="checkbox"
                checked={favorites.includes(id)}
                onChange={event => setFavorites(current => event.target.checked
                  ? [...current, id]
                  : current.filter(favorite => favorite !== id))}
              />{' '}{name}
            </label>
          ))}
          <button className="btn" type="submit">Save Favorites</button>
        </form>
      </section>

      <section className="card">
        <h2>Reservation history</h2>
        {reservations.length === 0 ? <p>No account reservations yet.</p> : (
          <div style={{ overflowX: 'auto' }}>
            <table className="table">
              <thead><tr><th>Date</th><th>Time</th><th>Restaurant</th><th>Party</th><th>Status</th></tr></thead>
              <tbody>{reservations.map(reservation => (
                <tr key={reservation.id}>
                  <td>{reservation.date}</td>
                  <td>{reservation.time}</td>
                  <td>{reservation.restaurantName}</td>
                  <td>{reservation.partySize}</td>
                  <td>{reservation.status}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        )}
      </section>

      <section className="card">
        <h2>Change password</h2>
        <form onSubmit={savePassword}>
          <div className="form-group">
            <label htmlFor="current-password">Current password</label>
            <input id="current-password" type="password" autoComplete="current-password" required value={passwordForm.currentPassword} onChange={e => setPasswordForm({ ...passwordForm, currentPassword: e.target.value })} />
          </div>
          <div className="form-group">
            <label htmlFor="new-password">New password</label>
            <input id="new-password" type="password" autoComplete="new-password" minLength={6} maxLength={72} required value={passwordForm.newPassword} onChange={e => setPasswordForm({ ...passwordForm, newPassword: e.target.value })} />
          </div>
          <button className="btn" type="submit">Change Password</button>
        </form>
      </section>

      <section className="card">
        <h2>Delete account</h2>
        <p>Your profile is deleted and associated reservations are anonymized.</p>
        <form onSubmit={deleteAccount}>
          <div className="form-group">
            <label htmlFor="delete-password">Confirm with your password</label>
            <input id="delete-password" type="password" required value={deletePassword} onChange={e => setDeletePassword(e.target.value)} />
          </div>
          <button className="btn btn-danger" type="submit">Delete My Account</button>
        </form>
      </section>
    </main>
  )
}
