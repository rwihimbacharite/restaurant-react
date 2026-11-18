import React, { useState, useEffect } from 'react'
import { useAuth } from '../AuthContext'
import { getData, updateStatus, addTable, editTable, deleteUser } from '../api'

const STATUS_CLASS = { pending: 'badge-warning', approved: 'badge-success', seated: 'badge-info', cancelled: 'badge-danger', rejected: 'badge-danger', completed: 'badge-secondary' }

export default function AdminPage() {
  const { adminPassword } = useAuth()
  const password = adminPassword

  const [appData, setAppData] = useState(null)
  const [tab, setTab] = useState('reservations')
  const [dateFilter, setDateFilter] = useState(new Date().toISOString().split('T')[0])
  const [statusFilter, setStatusFilter] = useState('')
  const [newTable, setNewTable] = useState({ name: '', capacity: '' })
  const [tableEdits, setTableEdits] = useState({})
  const [error, setError] = useState('')

  async function reload() {
    try {
      const data = await getData()
      setAppData(data)
    } catch { setError('Failed to load data.') }
  }

  useEffect(() => { reload() }, [])

  async function handleStatus(reservation, status) {
    setError('')
    if (status === 'approved') {
      const preorder = reservation.preorder?.length
        ? reservation.preorder.map(item => `${item.quantity} × ${item.name}`).join('\n')
        : 'No preorder'
      const specialRequests = reservation.specialRequests?.trim()
        ? `\n\nSpecial requests:\n${reservation.specialRequests.trim()}`
        : ''
      const message = `Approve ${reservation.name}'s reservation at ${reservation.restaurantName || 'The Reserve'}?\n\nPreorder:\n${preorder}${specialRequests}`
      if (!confirm(message)) return
    }
    try { await updateStatus(reservation.id, status, password); await reload() }
    catch (err) { setError(err.message) }
  }

  async function handleAddTable(e) {
    e.preventDefault()
    setError('')
    try { await addTable({ ...newTable, password }); setNewTable({ name: '', capacity: '' }); await reload() }
    catch (err) { setError(err.message) }
  }

  async function handleEditTable(id) {
    setError('')
    const edit = tableEdits[id]
    if (!edit) return
    try { await editTable(id, { ...edit, password }); await reload() }
    catch (err) { setError(err.message) }
  }

  async function handleDeleteUser(id) {
    if (!confirm('Delete this user? This cannot be undone.')) return
    setError('')
    try { await deleteUser(id, password); await reload() }
    catch (err) { setError(err.message) }
  }

  if (!appData) return <main className="container"><p>Loading...</p></main>

  const reservations = appData.reservations
    .filter(r => (!dateFilter || r.date === dateFilter) && (!statusFilter || r.status === statusFilter))
    .sort((a, b) => a.date.localeCompare(b.date) || a.time.localeCompare(b.time))

  const users = Array.isArray(appData.users) ? appData.users : []

  return (
    <main className="container">
      <h1>Admin Dashboard</h1>

      <div className="tabs">
        {['reservations', 'tables', 'users'].map(t => (
          <button key={t} className={`tab ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase() + t.slice(1)}
            {t === 'users' && <span style={{ marginLeft: '0.4rem', background: '#e8d5c4', color: '#922b21', borderRadius: '10px', padding: '0 6px', fontSize: '0.75rem' }}>{users.length}</span>}
          </button>
        ))}
      </div>

      {error && <p className="message error" style={{ display: 'block' }}>{error}</p>}

      {tab === 'reservations' && (
        <div className="card">
          <div className="form-row" style={{ alignItems: 'flex-end' }}>
            <div className="form-group">
              <label>Filter by Date</label>
              <input type="date" value={dateFilter} onChange={e => setDateFilter(e.target.value)} />
            </div>
            <div className="form-group">
              <label>Filter by Status</label>
              <select value={statusFilter} onChange={e => setStatusFilter(e.target.value)}>
                <option value="">All</option>
                {['pending','approved','seated','completed','cancelled','rejected'].map(s => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
            <button className="btn btn-secondary" onClick={reload}>↻ Refresh</button>
          </div>
          {reservations.length === 0 ? <p>No reservations found.</p> : (
            <div style={{ overflowX: 'auto' }}>
              <table className="table">
                <thead><tr><th>Date</th><th>Time</th><th>Preorder</th><th>Restaurant</th><th>Name</th><th>Party</th><th>Table</th><th>Contact</th><th>Status</th><th>Actions</th></tr></thead>
                <tbody>
                  {reservations.map(r => (
                    <React.Fragment key={r.id}>
                      <tr>
                        <td>{r.date}</td>
                        <td>{r.time}</td>
                        <td>{r.preorder?.length
                          ? r.preorder.map(item => <div key={item.name}>{item.quantity} × {item.name}</div>)
                          : '—'}</td>
                        <td>{r.restaurantName || 'The Reserve'}</td>
                        <td>{r.name}</td>
                        <td>{r.partySize}</td>
                        <td>{r.tableName}</td>
                        <td>{r.contact}</td>
                        <td><span className={`badge ${STATUS_CLASS[r.status]}`}>{r.status}</span></td>
                        <td className="actions">
                          {r.status === 'pending' && <>
                            <button className="btn btn-sm btn-success" onClick={() => handleStatus(r, 'approved')}>Approve</button>
                            <button className="btn btn-sm btn-danger" onClick={() => handleStatus(r, 'rejected')}>Reject</button>
                          </>}
                          {r.status === 'approved' && <>
                            <button className="btn btn-sm btn-info" onClick={() => handleStatus(r, 'seated')}>Seat</button>
                            <button className="btn btn-sm btn-danger" onClick={() => handleStatus(r, 'cancelled')}>Cancel</button>
                          </>}
                          {r.status === 'seated' && <button className="btn btn-sm" onClick={() => handleStatus(r, 'completed')}>Complete</button>}
                        </td>
                      </tr>
                      <tr className="reservation-details-row">
                        <td colSpan={10}>
                          <div className="reservation-details">
                            <div>
                              <strong>Special requests</strong>
                              <p>{r.specialRequests || 'None'}</p>
                            </div>
                          </div>
                        </td>
                      </tr>
                    </React.Fragment>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {tab === 'tables' && (
        <div className="card">
          <h2>Tables</h2>
          <table className="table">
            <thead><tr><th>Name</th><th>Capacity</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
              {appData.tables.map(t => {
                const edit = tableEdits[t.id] || { name: t.name, capacity: t.capacity }
                return (
                  <tr key={t.id}>
                    <td><input value={edit.name} style={{ width: 100 }} onChange={e => setTableEdits(te => ({ ...te, [t.id]: { ...edit, name: e.target.value } }))} /></td>
                    <td><input type="number" value={edit.capacity} min={1} max={20} style={{ width: 60 }} onChange={e => setTableEdits(te => ({ ...te, [t.id]: { ...edit, capacity: e.target.value } }))} /></td>
                    <td><span className={`badge ${t.occupied ? 'badge-danger' : 'badge-success'}`}>{t.occupied ? 'Occupied' : 'Available'}</span></td>
                    <td><button className="btn btn-sm" onClick={() => handleEditTable(t.id)}>Save</button></td>
                  </tr>
                )
              })}
            </tbody>
          </table>
          <hr />
          <h3>Add Table</h3>
          <form onSubmit={handleAddTable}>
            <div className="form-row">
              <div className="form-group"><label>Name</label><input value={newTable.name} onChange={e => setNewTable(n => ({ ...n, name: e.target.value }))} placeholder="e.g. Table 7" required /></div>
              <div className="form-group"><label>Capacity</label><input type="number" value={newTable.capacity} min={1} max={20} onChange={e => setNewTable(n => ({ ...n, capacity: e.target.value }))} required /></div>
              <button type="submit" className="btn">Add</button>
            </div>
          </form>
        </div>
      )}

      {tab === 'users' && (
        <div className="card">
          <h2>Registered Users</h2>
          {users.length === 0 ? <p>No users registered yet.</p> : (
            <table className="table">
              <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Joined</th><th>Actions</th></tr></thead>
              <tbody>
                {users.map(u => (
                  <tr key={u.id}>
                    <td>{u.name}</td>
                    <td>{u.email}</td>
                    <td>{u.phone || '—'}</td>
                    <td>{new Date(u.createdAt).toLocaleDateString()}</td>
                    <td><button className="btn btn-sm btn-danger" onClick={() => handleDeleteUser(u.id)}>Delete</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </main>
  )
}
