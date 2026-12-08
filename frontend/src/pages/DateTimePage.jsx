import React, { useState, useEffect, useRef } from 'react'
import { getDateTime } from '../api'

function pad(n) { return String(n).padStart(2, '0') }

export default function DateTimePage() {
  const [now, setNow] = useState(new Date())
  const [serverOffset, setServerOffset] = useState(0)
  const [synced, setSynced] = useState(false)
  const [error, setError] = useState('')

  async function syncServer() {
    try {
      const before = Date.now()
      const dt = await getDateTime()
      const after = Date.now()
      const latency = (after - before) / 2
      const serverTime = new Date(dt.iso).getTime()
      setServerOffset(serverTime + latency - after)
      setSynced(true)
      setError('')
    } catch { setError('Could not reach server.') }
  }

  useEffect(() => {
    syncServer()
    const syncId = setInterval(syncServer, 30000)
    return () => clearInterval(syncId)
  }, [])

  useEffect(() => {
    const tickId = setInterval(() => {
      setNow(new Date(Date.now() + serverOffset))
    }, 1000)
    return () => clearInterval(tickId)
  }, [serverOffset])

  const h = pad(now.getHours())
  const m = pad(now.getMinutes())
  const s = pad(now.getSeconds())
  const dateStr = now.toLocaleDateString(undefined, { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })
  const tz = Intl.DateTimeFormat().resolvedOptions().timeZone

  return (
    <main className="container">
      <div className="datetime-page">
        <div className="clock-card">
          <div className="clock-icon">🕐</div>
          <h1>Live Date & Time</h1>
          <p className="clock-subtitle">{synced ? `Synced with server · ${tz}` : 'Syncing with server...'}</p>

          <div className="clock-display">
            <div className="clock-time">{h}<span className="clock-colon">:</span>{m}<span className="clock-colon">:</span>{s}</div>
            <div className="clock-date">{dateStr}</div>
          </div>

          {error && <p className="message error" style={{ display: 'block' }}>{error}</p>}

          <div className="clock-details">
            <div className="clock-detail"><label>Timezone</label><code>{tz}</code></div>
            <div className="clock-detail"><label>ISO 8601</label><code>{now.toISOString()}</code></div>
            <div className="clock-detail"><label>Unix Timestamp</label><code>{Math.floor(now.getTime() / 1000)}</code></div>
            <div className="clock-detail"><label>UTC Offset</label><code>UTC{now.getTimezoneOffset() <= 0 ? '+' : '-'}{pad(Math.abs(Math.floor(now.getTimezoneOffset() / 60)))}:{pad(Math.abs(now.getTimezoneOffset() % 60))}</code></div>
          </div>

          <button className="btn" onClick={syncServer} style={{ marginTop: '1.5rem' }}>↻ Re-sync Server</button>
          <p className="clock-note text-sm">Ticks every second · re-syncs with server every 30s</p>
        </div>
      </div>
    </main>
  )
}
