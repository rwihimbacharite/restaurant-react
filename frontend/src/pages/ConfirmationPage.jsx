import React, { useEffect, useState } from 'react'
import { useLocation, useParams } from 'react-router-dom'
import { getReservation, cancelReservation, modifyReservation } from '../api'

const STATUS_CLASS = { pending: 'badge-warning', approved: 'badge-success', seated: 'badge-info', cancelled: 'badge-danger', rejected: 'badge-danger', completed: 'badge-secondary' }

export default function ConfirmationPage() {
  const { id } = useParams()
  const { state } = useLocation()
  const confirmationCode = state?.confirmationCode
  const [res, setRes] = useState(null)
  const [error, setError] = useState('')
  const [modifying, setModifying] = useState(false)
  const [form, setForm] = useState({})

  async function load() {
    try { setRes(await getReservation(id, confirmationCode)) }
    catch (err) { setError(err.message) }
  }

  useEffect(() => { load() }, [id])

  async function cancel() {
    if (!confirm('Cancel this reservation?')) return
    try { await cancelReservation(id, confirmationCode); load() }
    catch (err) { setError(err.message) }
  }

  function startModify() {
    setForm({ name: res.name, contact: res.contact, partySize: res.partySize, date: res.date, time: res.time, specialRequests: res.specialRequests || '' })
    setModifying(true)
  }

  async function submitModify(e) {
    e.preventDefault()
    try { await modifyReservation(id, form, confirmationCode); setModifying(false); load() }
    catch (err) { setError(err.message) }
  }

  if (error) return <main className="container"><div className="card"><h1>Error: {error}</h1></div></main>
  if (!res) return <main className="container"><p>Loading...</p></main>

  const canEdit = !['seated','cancelled','completed','rejected'].includes(res.status)

  return (
    <main className="container">
      <div className="card">
        <h1>Reservation <span className={`badge ${STATUS_CLASS[res.status]}`}>{res.status}</span></h1>
        <p className="booking-id">Booking ID: <strong>{res.id}</strong></p>
        <div className="detail-grid">
          {[['Restaurant', res.restaurantName || 'The Reserve'], ['Name', res.name], ['Contact', res.contact], ['Date', res.date], ['Time', res.time], ['Party Size', res.partySize], ['Table', res.tableName]].map(([l, v]) => (
            <div key={l}><label>{l}</label><p>{v}</p></div>
          ))}
        </div>
        {res.preorder?.length > 0 && (
          <section className="reservation-preorder">
            <h2>Preorder</h2>
            <ul>
              {res.preorder.map(item => <li key={item.name}>{item.quantity} × {item.name}</li>)}
            </ul>
          </section>
        )}
        {res.specialRequests && (
          <section className="reservation-preorder">
            <h2>Special Requests</h2>
            <p>{res.specialRequests}</p>
          </section>
        )}
        {canEdit && !modifying && (
          <div className="form-actions">
            <button className="btn btn-secondary" onClick={startModify}>Modify</button>
            <button className="btn btn-danger" onClick={cancel}>Cancel Reservation</button>
          </div>
        )}
        {error && <p className="message error" style={{display:'block'}}>{error}</p>}
      </div>

      {modifying && (
        <div className="card">
          <h2>Modify Reservation</h2>
          <form onSubmit={submitModify}>
            <div className="form-row">
              <div className="form-group"><label>Date</label><input type="date" value={form.date} onChange={e => setForm(f => ({...f, date: e.target.value}))} required /></div>
              <div className="form-group"><label>Time</label><input type="time" value={form.time} onChange={e => setForm(f => ({...f, time: e.target.value}))} required /></div>
              <div className="form-group"><label>Party Size</label><input type="number" value={form.partySize} min={1} max={20} onChange={e => setForm(f => ({...f, partySize: Number(e.target.value)}))} required /></div>
            </div>
            <div className="form-row">
              <div className="form-group"><label>Name</label><input value={form.name} onChange={e => setForm(f => ({...f, name: e.target.value}))} required /></div>
              <div className="form-group"><label>Contact</label><input value={form.contact} onChange={e => setForm(f => ({...f, contact: e.target.value}))} required /></div>
            </div>
            <div className="form-group">
              <label htmlFor="modify-special-requests">Special Requests</label>
              <textarea id="modify-special-requests" value={form.specialRequests} maxLength={1000} rows={3} onChange={e => setForm(f => ({ ...f, specialRequests: e.target.value }))} />
            </div>
            <div className="form-actions">
              <button type="button" className="btn btn-secondary" onClick={() => setModifying(false)}>Cancel</button>
              <button type="submit" className="btn">Save Changes</button>
            </div>
          </form>
        </div>
      )}
    </main>
  )
}
