const BASE = '/api'

function dateTimeInZone(instant, timeZone) {
  const parts = new Intl.DateTimeFormat('en-GB', {
    timeZone,
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hourCycle: 'h23',
  }).formatToParts(instant)
  const part = type => parts.find(item => item.type === type)?.value || ''
  return `${part('year')}-${part('month')}-${part('day')}T${part('hour')}:${part('minute')}`
}

export const getRestaurantDate = (days = 0) =>
  dateTimeInZone(new Date(Date.now() + days * 24 * 60 * 60 * 1000), 'Africa/Kigali').slice(0, 10)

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
    const csrf = await tokenResponse.json()
    headers.set('X-XSRF-TOKEN', csrf.token)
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
export const getAvailabilitySlots = (restaurantId, date, partySize, seatingPreference = 'any') =>
  safeFetch(`${BASE}/availability/slots?restaurantId=${encodeURIComponent(restaurantId)}&date=${encodeURIComponent(date)}&partySize=${encodeURIComponent(partySize)}&seatingPreference=${encodeURIComponent(seatingPreference)}`)

export const getAdminData = () => safeFetch(`${BASE}/admin/data`)
export const getAdminStaff = () => safeFetch(`${BASE}/admin/staff`)
export const getAdminReport = (start, end) =>
  safeFetch(`${BASE}/admin/reports/reservations?start=${encodeURIComponent(start)}&end=${encodeURIComponent(end)}`)

export const getStaffData = () => safeFetch(`${BASE}/staff/data`)
export const getStaffReport = (start, end) =>
  safeFetch(`${BASE}/staff/reports/reservations?start=${encodeURIComponent(start)}&end=${encodeURIComponent(end)}`)
export const createStaffReservation = body =>
  safeFetch(`${BASE}/staff/reservations`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
export const updateStaffReservationStatus = (id, status) =>
  safeFetch(`${BASE}/staff/reservations/${id}/status`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ status }) })
export const updateStaffTableStatus = (id, status) =>
  safeFetch(`${BASE}/staff/tables/${id}/status`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ status }) })
export const assignStaffRestaurant = (id, restaurantId) =>
  safeFetch(`${BASE}/admin/staff/${id}/restaurant`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ restaurantId }) })

export const createStaff = body =>
  safeFetch(`${BASE}/admin/staff`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const createReservation = (body) =>
  safeFetch(`${BASE}/reservations`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const createReservationHold = (body) =>
  safeFetch(`${BASE}/reservations/hold`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const releaseReservationHold = token =>
  safeFetch(`${BASE}/reservations/hold/${encodeURIComponent(token)}`, { method: 'DELETE' })

export const createReview = body =>
  safeFetch(`${BASE}/account/reviews`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const getRestaurantReviews = restaurantId =>
  safeFetch(`${BASE}/restaurants/${encodeURIComponent(restaurantId)}/reviews`)

function reservationCode(id, code) {
  if (code) return code
  try { return sessionStorage.getItem(`reservation-code-${id}`) || '' } catch { return '' }
}

export const getReservation = (id, code) =>
  safeFetch(`${BASE}/reservations/${id}`, { headers: { 'X-Confirmation-Code': reservationCode(id, code) } })

export const cancelReservation = (id, code) =>
  safeFetch(`${BASE}/reservations/${id}/cancel`, { method: 'PUT', headers: { 'X-Confirmation-Code': reservationCode(id, code) } })

export const modifyReservation = (id, body, code) =>
  safeFetch(`${BASE}/reservations/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json', 'X-Confirmation-Code': reservationCode(id, code) }, body: JSON.stringify(body) })

export const updateStatus = (id, status) =>
  safeFetch(`${BASE}/admin/reservations/${id}/status`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ status }) })

export const addTable = (body) =>
  safeFetch(`${BASE}/admin/tables`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const editTable = (id, body) =>
  safeFetch(`${BASE}/admin/tables/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })

export const deleteUser = (id) =>
  safeFetch(`${BASE}/admin/users/${id}`, { method: 'DELETE' })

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
