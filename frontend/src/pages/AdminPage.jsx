import React, { useState, useEffect } from 'react'
import { getAdminData, getAdminStaff, getAdminReport, createStaff, assignStaffRestaurant, updateStatus, addTable, editTable, deleteUser } from '../api'
import { RESTAURANT_INFO } from './MenuPage'

const STATUS_CLASS = { pending: 'badge-warning', approved: 'badge-success', arrived: 'badge-info', seated: 'badge-info', cancelled: 'badge-danger', rejected: 'badge-danger', no_show: 'badge-danger', completed: 'badge-secondary' }

export default function AdminPage() {
  const [appData, setAppData] = useState(null)
  const [staff, setStaff] = useState([])
  const [report, setReport] = useState(null)
  const [reportStart, setReportStart] = useState(new Date(new Date().getFullYear(), new Date().getMonth(), 1).toISOString().slice(0, 10))
  const [reportEnd, setReportEnd] = useState(new Date().toISOString().slice(0, 10))
  const [tab, setTab] = useState('reservations')
  const [dateFilter, setDateFilter] = useState(new Date().toISOString().split('T')[0])
  const [statusFilter, setStatusFilter] = useState('')
  const [newTable, setNewTable] = useState({ name: '', capacity: '', location: 'indoor', type: 'standard', restaurantId: 'the-reserve' })
  const [tableRestaurantFilter, setTableRestaurantFilter] = useState('the-reserve')
  const [newStaff, setNewStaff] = useState({ name: '', email: '', phone: '', password: '', role: 'host', restaurantId: 'the-reserve' })
  const [staffAssignments, setStaffAssignments] = useState({})
  const [tableEdits, setTableEdits] = useState({})
  const [error, setError] = useState('')

  async function reload() {
    try {
      const [data, staffData] = await Promise.all([getAdminData(), getAdminStaff()])
      setAppData(data)
      setStaff(staffData)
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
    try { await updateStatus(reservation.id, status); await reload() }
    catch (err) { setError(err.message) }
  }

  async function handleAddTable(e) {
    e.preventDefault()
    setError('')
    try { await addTable(newTable); setNewTable({ name: '', capacity: '', location: 'indoor', type: 'standard', restaurantId: tableRestaurantFilter }); await reload() }
    catch (err) { setError(err.message) }
  }

  async function handleEditTable(id) {
    setError('')
    const edit = tableEdits[id]
    if (!edit) return
    try { await editTable(id, edit); await reload() }
    catch (err) { setError(err.message) }
  }

  async function handleDeleteUser(id) {
    if (!confirm('Delete this user? This cannot be undone.')) return
    setError('')
    try { await deleteUser(id); await reload() }
    catch (err) { setError(err.message) }
  }

  async function handleCreateStaff(e) {
    e.preventDefault()
    setError('')
    try {
      await createStaff({ ...newStaff, restaurantId: newStaff.role === 'manager' ? newStaff.restaurantId : null })
      setNewStaff({ name: '', email: '', phone: '', password: '', role: 'host', restaurantId: 'the-reserve' })
      await reload()
    } catch (err) { setError(err.message) }
  }

  async function handleAssignRestaurant(member) {
    setError('')
    try {
      await assignStaffRestaurant(member.id, staffAssignments[member.id] || member.restaurantId || 'the-reserve')
      await reload()
    } catch (err) { setError(err.message) }
  }

  async function loadReport() {
    setError('')
    try { setReport(await getAdminReport(reportStart, reportEnd)) }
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
        {['reservations', 'tables', 'users', 'staff', 'reports'].map(t => (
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
                {['pending','approved','arrived','seated','completed','cancelled','rejected','no_show'].map(s => <option key={s} value={s}>{s}</option>)}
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
                            <button className="btn btn-sm btn-info" onClick={() => handleStatus(r, 'arrived')}>Check in</button>
                            <button className="btn btn-sm btn-danger" onClick={() => handleStatus(r, 'no_show')}>No-show</button>
                            <button className="btn btn-sm btn-danger" onClick={() => handleStatus(r, 'cancelled')}>Cancel</button>
                          </>}
                          {r.status === 'arrived' && <>
                            <button className="btn btn-sm btn-info" onClick={() => handleStatus(r, 'seated')}>Seat</button>
                            <button className="btn btn-sm btn-danger" onClick={() => handleStatus(r, 'no_show')}>No-show</button>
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
          <div className="form-row">
            <h2>Tables</h2>
            <div className="form-group">
              <label htmlFor="table-restaurant-filter">Restaurant inventory</label>
              <select id="table-restaurant-filter" value={tableRestaurantFilter} onChange={e => setTableRestaurantFilter(e.target.value)}>
                {Object.entries(RESTAURANT_INFO).map(([id, restaurant]) => <option key={id} value={id}>{restaurant.name}</option>)}
              </select>
            </div>
          </div>
          <table className="table">
            <thead><tr><th>Name</th><th>Capacity</th><th>Location</th><th>Type</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
              {appData.tables.filter(table => table.restaurantId === tableRestaurantFilter).map(t => {
                const edit = tableEdits[t.id] || { name: t.name, capacity: t.capacity, location: t.location || 'indoor', type: t.type || 'standard' }
                return (
                  <tr key={t.id}>
                    <td><input value={edit.name} style={{ width: 100 }} onChange={e => setTableEdits(te => ({ ...te, [t.id]: { ...edit, name: e.target.value } }))} /></td>
                    <td><input type="number" value={edit.capacity} min={1} max={20} style={{ width: 60 }} onChange={e => setTableEdits(te => ({ ...te, [t.id]: { ...edit, capacity: e.target.value } }))} /></td>
                    <td><select value={edit.location} onChange={e => setTableEdits(te => ({ ...te, [t.id]: { ...edit, location: e.target.value } }))}><option>indoor</option><option>outdoor</option><option>bar</option></select></td>
                    <td><select value={edit.type} onChange={e => setTableEdits(te => ({ ...te, [t.id]: { ...edit, type: e.target.value } }))}><option>standard</option><option>booth</option><option>accessible</option><option>private</option></select></td>
                    <td><span className={`badge ${t.occupied ? 'badge-danger' : 'badge-success'}`}>{t.operationalStatus || (t.occupied ? 'Occupied' : 'Available')}</span></td>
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
              <div className="form-group"><label htmlFor="new-table-name">Name</label><input id="new-table-name" value={newTable.name} onChange={e => setNewTable(n => ({ ...n, name: e.target.value }))} placeholder="e.g. Table 7" required /></div>
              <div className="form-group"><label htmlFor="new-table-capacity">Capacity</label><input id="new-table-capacity" type="number" value={newTable.capacity} min={1} max={20} onChange={e => setNewTable(n => ({ ...n, capacity: e.target.value }))} required /></div>
              <div className="form-group"><label htmlFor="new-table-restaurant">Restaurant</label><select id="new-table-restaurant" value={newTable.restaurantId} onChange={e => setNewTable(n => ({ ...n, restaurantId: e.target.value }))}>{Object.entries(RESTAURANT_INFO).map(([id, restaurant]) => <option key={id} value={id}>{restaurant.name}</option>)}</select></div>
              <div className="form-group"><label htmlFor="new-table-location">Location</label><select id="new-table-location" value={newTable.location} onChange={e => setNewTable(n => ({ ...n, location: e.target.value }))}><option>indoor</option><option>outdoor</option><option>bar</option></select></div>
              <div className="form-group"><label htmlFor="new-table-type">Type</label><select id="new-table-type" value={newTable.type} onChange={e => setNewTable(n => ({ ...n, type: e.target.value }))}><option>standard</option><option>booth</option><option>accessible</option><option>private</option></select></div>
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
      {tab === 'staff' && (
        <div className="card">
          <h2>Staff Accounts</h2>
          <form onSubmit={handleCreateStaff}>
            <div className="form-row">
              <div className="form-group"><label htmlFor="staff-name">Name</label><input id="staff-name" value={newStaff.name} onChange={e => setNewStaff(s => ({ ...s, name: e.target.value }))} required /></div>
              <div className="form-group"><label htmlFor="staff-email">Email</label><input id="staff-email" type="email" value={newStaff.email} onChange={e => setNewStaff(s => ({ ...s, email: e.target.value }))} required /></div>
              <div className="form-group"><label htmlFor="staff-phone">Phone</label><input id="staff-phone" value={newStaff.phone} onChange={e => setNewStaff(s => ({ ...s, phone: e.target.value }))} /></div>
              <div className="form-group"><label htmlFor="staff-password">Temporary password</label><input id="staff-password" type="password" minLength={8} value={newStaff.password} onChange={e => setNewStaff(s => ({ ...s, password: e.target.value }))} required /></div>
              <div className="form-group"><label htmlFor="staff-role">Role</label><select id="staff-role" value={newStaff.role} onChange={e => setNewStaff(s => ({ ...s, role: e.target.value }))}><option value="host">Host / Receptionist</option><option value="manager">Manager</option></select></div>
              {newStaff.role === 'manager' && <div className="form-group"><label htmlFor="staff-restaurant">Assigned restaurant</label><select id="staff-restaurant" value={newStaff.restaurantId} onChange={e => setNewStaff(s => ({ ...s, restaurantId: e.target.value }))} required>{Object.entries(RESTAURANT_INFO).map(([id, restaurant]) => <option key={id} value={id}>{restaurant.name}</option>)}</select></div>}
              <button className="btn" type="submit">Create staff account</button>
            </div>
          </form>
          <table className="table">
            <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Restaurant</th><th>Joined</th><th>Actions</th></tr></thead>
            <tbody>{staff.map(member => <tr key={member.id}>
              <td>{member.name}</td><td>{member.email}</td><td>{member.phone || '—'}</td>
              <td>{member.role}</td>
              <td>{member.role === 'manager'
                ? <div className="staff-assignment">
                    <select aria-label={`Restaurant assignment for ${member.name}`}
                      value={staffAssignments[member.id] ?? member.restaurantId ?? 'the-reserve'}
                      onChange={e => setStaffAssignments(current => ({ ...current, [member.id]: e.target.value }))}>
                      {Object.entries(RESTAURANT_INFO).map(([id, restaurant]) => <option key={id} value={id}>{restaurant.name}</option>)}
                    </select>
                    <button className="btn btn-sm" onClick={() => handleAssignRestaurant(member)}>Save</button>
                  </div>
                : 'All restaurants'}
              </td>
              <td>{new Date(member.createdAt).toLocaleDateString()}</td>
              <td><button className="btn btn-sm btn-danger" onClick={() => handleDeleteUser(member.id)}>Delete</button></td>
            </tr>)}</tbody>
          </table>
        </div>
      )}
      {tab === 'reports' && (
        <div className="card">
          <h2>Reservation Analytics</h2>
          <div className="form-row">
            <div className="form-group"><label htmlFor="report-start">From</label><input id="report-start" type="date" value={reportStart} onChange={e => setReportStart(e.target.value)} /></div>
            <div className="form-group"><label htmlFor="report-end">To</label><input id="report-end" type="date" value={reportEnd} onChange={e => setReportEnd(e.target.value)} /></div>
            <button className="btn" onClick={loadReport}>Run report</button>
            <a className="btn btn-secondary" href={`/api/admin/reports/reservations.csv?start=${encodeURIComponent(reportStart)}&end=${encodeURIComponent(reportEnd)}`}>Export CSV</a>
          </div>
          {report && (
            <section aria-live="polite">
              <p>{report.startDate} through {report.endDate} · {report.totalReservations} reservations</p>
              <p>Table utilization: {report.tableUtilizationPercent}% · Cancellations: {report.cancellationPercent}% · No-shows: {report.noShowPercent}%</p>
              <h3>Status totals</h3>
              <ul>{Object.entries(report.statusCounts).map(([status, count]) => <li key={status}>{status}: {count}</li>)}</ul>
            </section>
          )}
        </div>
      )}
    </main>
  )
}
