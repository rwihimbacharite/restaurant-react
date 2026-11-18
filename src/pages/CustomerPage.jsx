import React, { useEffect, useState } from 'react'
import { useNavigate, useParams, Link } from 'react-router-dom'
import { getData, createReservation, generateSlots } from '../api'
import { MENUS, RESTAURANT_INFO } from './MenuPage'

export default function CustomerPage() {
  const navigate = useNavigate()
  const { restaurantId } = useParams()
  const [selectedRestaurant, setSelectedRestaurant] = useState(restaurantId || '')
  const [date, setDate] = useState(() => new Date().toISOString().split('T')[0])
  const [party, setParty] = useState(2)
  const [slots, setSlots] = useState(null)
  const [selected, setSelected] = useState(null)
  const [preorder, setPreorder] = useState({})
  const [form, setForm] = useState({ name: '', contact: '', specialRequests: '' })
  const [error, setError] = useState('')

  useEffect(() => {
    if (restaurantId) setSelectedRestaurant(restaurantId)
  }, [restaurantId])

  const restaurant = RESTAURANT_INFO[selectedRestaurant]
  const menu = MENUS[selectedRestaurant]

  async function search() {
    setError('')
    if (!restaurant) {
      setError('Choose a restaurant before searching for a table.')
      return
    }
    try {
      const data = await getData()
      setSlots(generateSlots(data, date, party, selectedRestaurant))
    } catch { setError('Failed to load slots.') }
  }

  async function submit(e) {
    e.preventDefault()
    setError('')
    try {
      const selectedItems = Object.entries(preorder)
        .filter(([, quantity]) => quantity > 0)
        .map(([name, quantity]) => ({ name, quantity: Number(quantity) }))
      const res = await createReservation({
        ...form,
        partySize: party,
        date,
        time: selected,
        restaurantId: selectedRestaurant,
        preorder: selectedItems,
        specialRequests: form.specialRequests,
      })
      navigate(`/confirmation/${res.id}`)
    } catch (err) { setError(err.message) }
  }

  function changeRestaurant(id) {
    setSelectedRestaurant(id)
    setSlots(null)
    setSelected(null)
    setPreorder({})
    setError('')
  }

  return (
    <main className="container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem' }}>
        <h1>Book a Table {restaurant && <span style={{ color: '#e67e22' }}>@ {restaurant.name}</span>}</h1>
        {restaurant && <Link to={`/menu/${selectedRestaurant}`} style={{ color: '#922b21', fontSize: '0.9rem', textDecoration: 'none' }}>View Menu →</Link>}
      </div>

      {!selected ? (
        <section className="card">
          <h2>Find Available Slots</h2>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="restaurant">Restaurant</label>
              <select id="restaurant" value={selectedRestaurant} onChange={e => changeRestaurant(e.target.value)} required>
                <option value="">Choose a restaurant</option>
                {Object.entries(RESTAURANT_INFO).map(([id, info]) => (
                  <option key={id} value={id}>{info.name} · {info.cuisine}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label htmlFor="reservation-date">Date</label>
              <input id="reservation-date" type="date" value={date} onChange={e => setDate(e.target.value)} />
            </div>
            <div className="form-group">
              <label htmlFor="party-size">Party Size</label>
              <input id="party-size" type="number" value={party} min={1} max={20} onChange={e => setParty(Number(e.target.value))} />
            </div>
            <button className="btn" onClick={search}>Search</button>
          </div>

          {slots && (
            <div className="slots-grid">
              {slots.map(s => (
                <button
                  key={s.time}
                  className={`slot ${s.available ? 'slot-available' : 'slot-taken'}`}
                  disabled={!s.available}
                  onClick={() => setSelected(s.time)}
                >
                  {s.time}<br /><small>{s.available ? 'Available' : 'Full'}</small>
                </button>
              ))}
            </div>
          )}
          {error && <p className="message error" style={{display:'block'}}>{error}</p>}
        </section>
      ) : (
        <section className="card">
          <h2>Complete Your Booking</h2>
          <form onSubmit={submit}>
            <div className="form-row">
              <div className="form-group"><label>Date</label><input readOnly value={date} /></div>
              <div className="form-group"><label>Time</label><input readOnly value={selected} /></div>
              <div className="form-group">
                <label>Party Size</label>
                <input type="number" value={party} min={1} max={20} onChange={e => setParty(Number(e.target.value))} />
              </div>
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>Name</label>
                <input value={form.name} onChange={e => setForm(f => ({...f, name: e.target.value}))} placeholder="Full name" required />
              </div>
              <div className="form-group">
                <label>Contact</label>
                <input value={form.contact} onChange={e => setForm(f => ({...f, contact: e.target.value}))} placeholder="email or phone" required />
              </div>
            </div>
            <div className="form-group">
              <label htmlFor="special-requests">Special Requests <span>(optional)</span></label>
              <textarea
                id="special-requests"
                value={form.specialRequests}
                onChange={e => setForm(f => ({ ...f, specialRequests: e.target.value }))}
                maxLength={1000}
                rows={3}
                placeholder="Dietary needs, allergies, or seating preferences"
              />
            </div>
            {menu && (
              <section className="preorder-section" aria-labelledby="preorder-heading">
                <h3 id="preorder-heading">Preorder from {restaurant.name} <span>(optional)</span></h3>
                <p>Select dishes from this restaurant's menu to have ready for your visit.</p>
                {Object.entries(menu).map(([category, items]) => (
                  <div className="preorder-category" key={category}>
                    <h4>{category.charAt(0).toUpperCase() + category.slice(1)}</h4>
                    {items.map(item => (
                      <div className="preorder-item" key={item.name}>
                        <div>
                          <strong>{item.name}</strong>
                          <span>{item.price}</span>
                          <p>{item.desc}</p>
                        </div>
                        <label>
                          Qty
                          <input
                            type="number"
                            min={0}
                            max={20}
                            value={preorder[item.name] || 0}
                            onChange={e => setPreorder(current => ({ ...current, [item.name]: Number(e.target.value) }))}
                            aria-label={`Quantity of ${item.name}`}
                          />
                        </label>
                      </div>
                    ))}
                  </div>
                ))}
              </section>
            )}
            {error && <p className="message error" style={{display:'block'}}>{error}</p>}
            <div className="form-actions">
              <button type="button" className="btn btn-secondary" onClick={() => setSelected(null)}>Back</button>
              <button type="submit" className="btn">Confirm Reservation</button>
            </div>
          </form>
        </section>
      )}
    </main>
  )
}
