const BASE = '/api'

async function safeFetch(url, options) {
  const method = (options?.method || 'GET').toUpperCase()
  const headers = new Headers(options?.headers || {})
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    let tokenResponse
    try {
      tokenResponse = await fetch(`${BASE}/auth/csrf`, { credentials: 'same-origin' })
    } catch {
      throw new Error('Cannot connect to server. Make sure the server is running.')
    }
    if (!tokenResponse.ok) throw new Error(`Could not prepare secure request (${tokenResponse.status})`)
    headers.set('X-XSRF-TOKEN', await tokenResponse.json())
  }

  let res
  try {
    res = await fetch(url, { ...options, method, headers, credentials: 'same-origin' })
  } catch {
    throw new Error('Cannot connect to server. Make sure the server is running.')
  }
  const text = await res.text()
  if (!text && res.ok) return null
  if (!text) throw new Error(`Server returned empty response (${res.status})`)
  let data
  try {
    data = JSON.parse(text)
  } catch {
    throw new Error(`Server error (${res.status}): unexpected response format`)
  }
  if (!res.ok) throw new Error(data.error || `Request failed (${res.status})`)
  return data
}

export const getData = () => safeFetch(`${BASE}/data`)

export const getAdminData = () => safeFetch(`${BASE}/admin/data`)

export const createReservation = (body) =>
  safeFetch(`${BASE}/reservations`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const getReservation = (id) => safeFetch(`${BASE}/reservations/${id}`)

export const cancelReservation = (id) =>
  safeFetch(`${BASE}/reservations/${id}/cancel`, { method: 'PUT' })

export const modifyReservation = (id, body) =>
  safeFetch(`${BASE}/reservations/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const updateStatus = (id, status) =>
  safeFetch(`${BASE}/admin/reservations/${id}/status`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ status }) })

export const addTable = (body) =>
  safeFetch(`${BASE}/admin/tables`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const editTable = (id, body) =>
  safeFetch(`${BASE}/admin/tables/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const deleteUser = (id) =>
  safeFetch(`${BASE}/admin/users/${id}`, { method: 'DELETE' })

export function generateSlots(data, date, party, restaurantId = 'the-reserve') {
  const { openTime, closeTime, slotInterval } = data.restaurant
  const toMins = t => { const [h, m] = t.split(':').map(Number); return h * 60 + m }
  const openMins = toMins(openTime), closeMins = toMins(closeTime)
  const slots = []
  for (let m = openMins; m < closeMins - slotInterval; m += slotInterval) {
    const time = `${String(Math.floor(m / 60)).padStart(2,'0')}:${String(m % 60).padStart(2,'0')}`
    const slotEnd = m + slotInterval
    const available = data.tables.some(t => {
      if (t.capacity < party) return false
      return !data.reservations.some(r => {
        if (r.tableId !== t.id || r.date !== date || (r.restaurantId || 'the-reserve') !== restaurantId) return false
        if (r.status === 'rejected' || r.status === 'cancelled') return false
        const rStart = toMins(r.time)
        return m < rStart + slotInterval && slotEnd > rStart
      })
    })
    slots.push({ time, available })
  }
  return slots
}

export const getDateTime = () => safeFetch(`${BASE}/datetime`)

export const register = (body) =>
  safeFetch(`${BASE}/auth/register`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const login = (body) =>
  safeFetch(`${BASE}/auth/login`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const logout = () => safeFetch(`${BASE}/auth/logout`, { method: 'POST' })

export const getProfile = () => safeFetch(`${BASE}/account/profile`)

export const updateProfile = (body) =>
  safeFetch(`${BASE}/account/profile`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const updateFavorites = (restaurantIds) =>
  safeFetch(`${BASE}/account/favorites`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ restaurantIds }) })

export const getMyReservations = () => safeFetch(`${BASE}/account/reservations`)

export const changePassword = (currentPassword, newPassword) =>
  safeFetch(`${BASE}/account/password`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ currentPassword, newPassword }) })

export const deleteMyAccount = (currentPassword) =>
  safeFetch(`${BASE}/account`, { method: 'DELETE', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ currentPassword }) })
