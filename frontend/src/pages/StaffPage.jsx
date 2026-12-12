import React, { useEffect, useState } from 'react'
import { useAuth } from '../AuthContext'
import {
  createStaffReservation,
  getStaffData,
  getStaffReport,
  getRestaurantDate,
  updateStaffReservationStatus,
  updateStaffTableStatus,
} from '../api'
import { RESTAURANT_INFO } from './MenuPage'

const STATUS_CLASS = {
  pending: 'badge-warning',
  approved: 'badge-success',
  arrived: 'badge-info',
  seated: 'badge-info',
  cancelled: 'badge-danger',
  rejected: 'badge-danger',
  no_show: 'badge-danger',
  completed: 'badge-secondary',
}
const TABLE_STATUSES = ['available', 'reserved', 'occupied', 'cleaning']

export default function StaffPage() {
  const { user } = useAuth()
  const isManager = user.role === 'manager'
  const [dashboard, setDashboard] = useState(null)
  const [tab, setTab] = useState('reservations')
  const [dateFilter, setDateFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [tableStatuses, setTableStatuses] = useState({})
  const [report, setReport] = useState(null)
  const today = getRestaurantDate()
  const [reportStart, setReportStart] = useState(`${today.slice(0, 7)}-01`)
  const [reportEnd, setReportEnd] = useState(today)
  const [booking, setBooking] = useState({
    name: '',
    contact: '',
    partySize: 2,
    date: getRestaurantDate(1),
    time: '18:00',
    restaurantId: user.restaurantId || 'the-reserve',
    seatingPreference: 'any',
    specialRequests: '',
  })
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function reload() {
    try {
      setDashboard(await getStaffData())
      setError('')
    } catch (loadError) {
      setError(loadError.message)
    }
  }

  useEffect(() => { reload() }, [])

  useEffect(() => {
    if (isManager && dashboard?.restaurantId) {
      setBooking(current => ({ ...current, restaurantId: dashboard.restaurantId }))
    }
  }, [dashboard?.restaurantId, isManager])

  async function changeReservationStatus(reservation, status) {
    setError('')
    setMessage('')
    try {
      await updateStaffReservationStatus(reservation.id, status)
      await reload()
      setMessage(`Reservation ${status.replace('_', ' ')}.`)
    } catch (updateError) {
      setError(updateError.message)
    }
  }

  async function createBooking(event) {
    event.preventDefault()
    setError('')
    setMessage('')
    try {
      await createStaffReservation({
        ...booking,
        restaurantId: isManager ? dashboard?.restaurantId || user.restaurantId : booking.restaurantId,
      })
      setBooking(current => ({ ...current, name: '', contact: '', specialRequests: '' }))
      await reload()
      setMessage(isManager ? 'Walk-in booking recorded.' : 'Phone booking recorded.')
    } catch (bookingError) {
      setError(bookingError.message)
    }
  }

  async function saveTableStatus(table) {
    setError('')
    setMessage('')
    try {
      await updateStaffTableStatus(table.id, tableStatuses[table.id] || table.operationalStatus || 'available')
      await reload()
      setMessage(`${table.name} status updated.`)
    } catch (updateError) {
      setError(updateError.message)
    }
  }

  async function loadReport() {
    setError('')
    setMessage('')
    try {
      setReport(await getStaffReport(reportStart, reportEnd))
    } catch (reportError) {
      setError(reportError.message)
    }
  }

  if (!dashboard && !error) return <main className="container"><p>Loading staff dashboard...</p></main>

  const reservations = (dashboard?.reservations || [])
    .filter(reservation => (!dateFilter || reservation.date === dateFilter)
      && (!statusFilter || reservation.status === statusFilter))
    .sort((a, b) => a.date.localeCompare(b.date) || a.time.localeCompare(b.time))

  return (
    <main className="container">
      <h1>{isManager
        ? `Manager Dashboard · ${RESTAURANT_INFO[dashboard?.restaurantId || user.restaurantId]?.name || 'Restaurant'}`
        : 'Host Dashboard'}</h1>
      <p className="staff-dashboard-intro">
        {isManager
          ? 'Oversee reservations, table operations, and service performance for your assigned restaurant.'
          : 'Manage today’s guest list, check-ins, seating, and phone bookings.'}
      </p>
      {error && <p className="message error" role="alert">{error}</p>}
      {message && <p className="message success" role="status">{message}</p>}

      <div className="tabs" role="tablist" aria-label="Staff dashboard sections">
        <button className={`tab ${tab === 'reservations' ? 'active' : ''}`} onClick={() => setTab('reservations')}>
          Reservations
        </button>
        {isManager && (
          <>
            <button className={`tab ${tab === 'tables' ? 'active' : ''}`} onClick={() => setTab('tables')}>Table operations</button>
            <button className={`tab ${tab === 'reports' ? 'active' : ''}`} onClick={() => setTab('reports')}>Reports</button>
          </>
        )}
      </div>

      {tab === 'reservations' && (
        <>
          <section className="card">
            <h2>{isManager ? 'Record a walk-in booking' : 'Record a phone booking'}</h2>
            <form onSubmit={createBooking}>
              <div className="form-row">
                <div className="form-group">
                  <label htmlFor="staff-booking-name">Guest name</label>
                  <input id="staff-booking-name" maxLength={120} required value={booking.name}
                    onChange={event => setBooking({ ...booking, name: event.target.value })} />
                </div>
                <div className="form-group">
                  <label htmlFor="staff-booking-contact">Guest contact</label>
                  <input id="staff-booking-contact" maxLength={120} required value={booking.contact}
                    onChange={event => setBooking({ ...booking, contact: event.target.value })} />
                </div>
                {isManager
                  ? <div className="form-group"><label>Assigned restaurant</label><input readOnly value={RESTAURANT_INFO[dashboard?.restaurantId || user.restaurantId]?.name || 'Unassigned'} /></div>
                  : <div className="form-group">
                      <label htmlFor="staff-booking-restaurant">Restaurant</label>
                      <select id="staff-booking-restaurant" value={booking.restaurantId}
                        onChange={event => setBooking({ ...booking, restaurantId: event.target.value })}>
                        {Object.entries(RESTAURANT_INFO).map(([id, restaurant]) =>
                          <option key={id} value={id}>{restaurant.name}</option>)}
                      </select>
                    </div>}
                <div className="form-group">
                  <label htmlFor="staff-booking-party">Party size</label>
                  <input id="staff-booking-party" type="number" min="1" max="20" required value={booking.partySize}
                    onChange={event => setBooking({ ...booking, partySize: Number(event.target.value) })} />
                </div>
                <div className="form-group">
                  <label htmlFor="staff-booking-date">Date</label>
                  <input id="staff-booking-date" type="date" min={today} required value={booking.date}
                    onChange={event => setBooking({ ...booking, date: event.target.value })} />
                </div>
                <div className="form-group">
                  <label htmlFor="staff-booking-time">Time</label>
                  <input id="staff-booking-time" type="time" required value={booking.time}
                    onChange={event => setBooking({ ...booking, time: event.target.value })} />
                </div>
                <div className="form-group">
                  <label htmlFor="staff-booking-seating">Seating</label>
                  <select id="staff-booking-seating" value={booking.seatingPreference}
                    onChange={event => setBooking({ ...booking, seatingPreference: event.target.value })}>
                    <option value="any">No preference</option>
                    <option value="indoor">Indoor</option>
                    <option value="outdoor">Outdoor</option>
                    <option value="bar">Bar</option>
                  </select>
                </div>
              </div>
              <div className="form-group">
                <label htmlFor="staff-booking-requests">Guest requests</label>
                <textarea id="staff-booking-requests" maxLength={1000} rows={2} value={booking.specialRequests}
                  onChange={event => setBooking({ ...booking, specialRequests: event.target.value })} />
              </div>
              <button className="btn" type="submit">Save booking</button>
            </form>
          </section>

          <section className="card">
            <div className="staff-filter-row">
              <div className="form-group">
                <label htmlFor="staff-filter-date">Filter by date</label>
                <input id="staff-filter-date" type="date" value={dateFilter}
                  onChange={event => setDateFilter(event.target.value)} />
              </div>
              <div className="form-group">
                <label htmlFor="staff-filter-status">Filter by status</label>
                <select id="staff-filter-status" value={statusFilter} onChange={event => setStatusFilter(event.target.value)}>
                  <option value="">All statuses</option>
                  {['pending', 'approved', 'arrived', 'seated', 'completed', 'cancelled', 'rejected', 'no_show']
                    .map(status => <option key={status} value={status}>{status.replace('_', ' ')}</option>)}
                </select>
              </div>
              <button type="button" className="btn btn-secondary" onClick={reload}>Refresh reservations</button>
            </div>
            {!dashboard ? <p>Reservation data is unavailable.</p> : reservations.length === 0 ? <p>No reservations match these filters.</p> : (
              <div style={{ overflowX: 'auto' }}>
                <table className="table">
                  <thead><tr><th>Date / time</th><th>Guest</th><th>Party</th><th>Restaurant</th><th>Table</th><th>Contact</th><th>Status</th><th>Actions</th></tr></thead>
                  <tbody>{reservations.map(reservation => (
                    <tr key={reservation.id}>
                      <td>{reservation.date}<br />{reservation.time}</td>
                      <td>{reservation.name}<br /><small>{reservation.specialRequests || 'No special requests'}</small></td>
                      <td>{reservation.partySize}</td>
                      <td>{reservation.restaurantName}</td>
                      <td>{reservation.tableName}</td>
                      <td>{reservation.contact}</td>
                      <td><span className={`badge ${STATUS_CLASS[reservation.status] || 'badge-secondary'}`}>{reservation.status.replace('_', ' ')}</span></td>
                      <td className="actions">
                        {reservation.status === 'pending' && <>
                          <button className="btn btn-sm btn-success" onClick={() => changeReservationStatus(reservation, 'approved')}>Approve</button>
                          <button className="btn btn-sm btn-danger" onClick={() => changeReservationStatus(reservation, 'rejected')}>Reject</button>
                        </>}
                        {reservation.status === 'approved' && <>
                          <button className="btn btn-sm btn-info" onClick={() => changeReservationStatus(reservation, 'arrived')}>Check in</button>
                          <button className="btn btn-sm btn-danger" onClick={() => changeReservationStatus(reservation, 'no_show')}>No-show</button>
                          <button className="btn btn-sm btn-danger" onClick={() => changeReservationStatus(reservation, 'cancelled')}>Cancel</button>
                        </>}
                        {reservation.status === 'arrived' && <>
                          <button className="btn btn-sm btn-info" onClick={() => changeReservationStatus(reservation, 'seated')}>Seat</button>
                          <button className="btn btn-sm btn-danger" onClick={() => changeReservationStatus(reservation, 'no_show')}>No-show</button>
                          <button className="btn btn-sm btn-danger" onClick={() => changeReservationStatus(reservation, 'cancelled')}>Cancel</button>
                        </>}
                        {reservation.status === 'seated' && (
                          <button className="btn btn-sm" onClick={() => changeReservationStatus(reservation, 'completed')}>Complete</button>
                        )}
                      </td>
                    </tr>
                  ))}</tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}

      {isManager && tab === 'tables' && (
        <section className="card">
          <h2>Live table operations</h2>
          {!dashboard ? <p>Table data is unavailable.</p> : (
            <div style={{ overflowX: 'auto' }}>
              <table className="table">
                <thead><tr><th>Table</th><th>Seats</th><th>Location</th><th>Type</th><th>Operational status</th><th>Action</th></tr></thead>
                <tbody>{dashboard.tables.map(table => (
                  <tr key={table.id}>
                    <td>{table.name}</td><td>{table.capacity}</td><td>{table.location}</td><td>{table.type}</td>
                    <td>
                      <select aria-label={`${table.name} status`}
                        value={tableStatuses[table.id] || table.operationalStatus || 'available'}
                        onChange={event => setTableStatuses({ ...tableStatuses, [table.id]: event.target.value })}>
                        {TABLE_STATUSES.map(status => <option key={status} value={status}>{status}</option>)}
                      </select>
                    </td>
                    <td><button className="btn btn-sm" onClick={() => saveTableStatus(table)}>Update status</button></td>
                  </tr>
                ))}</tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {isManager && tab === 'reports' && (
        <section className="card">
          <h2>Reservation performance</h2>
          <div className="staff-filter-row">
            <div className="form-group">
              <label htmlFor="staff-report-start">From</label>
              <input id="staff-report-start" type="date" value={reportStart}
                onChange={event => setReportStart(event.target.value)} />
            </div>
            <div className="form-group">
              <label htmlFor="staff-report-end">To</label>
              <input id="staff-report-end" type="date" value={reportEnd}
                onChange={event => setReportEnd(event.target.value)} />
            </div>
            <button className="btn" onClick={loadReport}>Run report</button>
          </div>
          {report && (
            <div aria-live="polite">
              <p>{report.startDate} through {report.endDate} · {report.totalReservations} reservations</p>
              <p>Table utilization: {report.tableUtilizationPercent}% · Cancellations: {report.cancellationPercent}% · No-shows: {report.noShowPercent}%</p>
              <h3>Status totals</h3>
              <ul>{Object.entries(report.statusCounts).map(([status, count]) => <li key={status}>{status.replace('_', ' ')}: {count}</li>)}</ul>
            </div>
          )}
        </section>
      )}
    </main>
  )
}
