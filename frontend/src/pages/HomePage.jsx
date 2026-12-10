import React, { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'

const RESTAURANTS = [
  {
    id: 'the-reserve',
    name: 'The Reserve',
    cuisine: 'Fine Dining',
    desc: 'Seasonal tasting menus in an intimate, candlelit setting.',
    rating: '⭐ 4.9',
    img: 'https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=600&q=80',
  },
  {
    id: 'ember-oak',
    name: 'Ember & Oak',
    cuisine: 'Steakhouse',
    desc: 'Open-fire grills, dry-aged cuts, and bold red wines.',
    rating: '⭐ 4.8',
    img: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=600&q=80',
  },
  {
    id: 'saffron-garden',
    name: 'Saffron Garden',
    cuisine: 'Indian Fusion',
    desc: 'Vibrant spices meet modern plating in every dish.',
    rating: '⭐ 4.7',
    img: 'https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=600&q=80',
  },
  {
    id: 'la-maison',
    name: 'La Maison',
    cuisine: 'French Bistro',
    desc: 'Classic French cuisine with a contemporary twist.',
    rating: '⭐ 4.8',
    img: 'https://images.unsplash.com/photo-1550966871-3ed3cdb5ed0c?w=600&q=80',
  },
  {
    id: 'sakura-table',
    name: 'Sakura Table',
    cuisine: 'Japanese',
    desc: 'Omakase sushi and ramen crafted by Tokyo-trained chefs.',
    rating: '⭐ 4.9',
    img: 'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=600&q=80',
  },
  {
    id: 'coastal-catch',
    name: 'Coastal Catch',
    cuisine: 'Seafood',
    desc: 'Fresh-off-the-boat seafood with harbour views.',
    rating: '⭐ 4.6',
    img: 'https://images.unsplash.com/photo-1559339352-11d035aa65de?w=600&q=80',
  },
]

export default function HomePage() {
  const [query, setQuery] = useState('')
  const [sortBy, setSortBy] = useState('featured')
  const restaurants = useMemo(() => {
    const normalizedQuery = query.trim().toLocaleLowerCase()
    const filtered = RESTAURANTS.filter(restaurant =>
      `${restaurant.name} ${restaurant.cuisine}`.toLocaleLowerCase().includes(normalizedQuery))
    if (sortBy === 'rating') {
      return [...filtered].sort((a, b) => Number(b.rating.match(/\d+(?:\.\d+)?/)?.[0]) - Number(a.rating.match(/\d+(?:\.\d+)?/)?.[0]))
    }
    return filtered
  }, [query, sortBy])

  return (
    <>
      <section className="hero" style={{ position: 'relative', overflow: 'hidden' }}>
        <img
          src="https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=1400&q=80"
          alt="Restaurant interior"
          style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', objectFit: 'cover', opacity: 0.35 }}
        />
        <div className="hero-content" style={{ position: 'relative' }}>
          <h1>Fine Dining,<br />Perfectly Reserved</h1>
          <p>Discover the city's best restaurants and book your table in seconds.</p>
          <div className="hero-actions">
            <Link to="/reserve" className="btn btn-lg">Reserve a Table</Link>
            <Link to="/menu" className="btn btn-lg btn-outline">View Menus</Link>
          </div>
        </div>
      </section>

      <main className="container">
        <section className="features-grid">
          {[
            { icon: '🗓', title: 'Easy Booking', desc: 'Browse available time slots and reserve your table in under a minute.' },
            { icon: '🍷', title: 'Curated Menus', desc: 'Every restaurant has its own seasonal menu crafted with care.' },
            { icon: '✨', title: 'Private Events', desc: 'Host birthdays, anniversaries, and corporate dinners with us.' },
            { icon: '📍', title: 'Prime Location', desc: 'Located in the heart of the city, easily accessible by all transport.' },
          ].map(f => (
            <div className="feature-card" key={f.title}>
              <span className="feature-icon">{f.icon}</span>
              <h3>{f.title}</h3>
              <p>{f.desc}</p>
            </div>
          ))}
        </section>

        <section className="restaurants-section">
          <h2>Our Restaurants</h2>
          <p>Six unique dining experiences, one seamless reservation platform.</p>
          <div className="form-row" style={{ alignItems: 'flex-end' }}>
            <div className="form-group">
              <label htmlFor="restaurant-search">Search by name or cuisine</label>
              <input
                id="restaurant-search"
                type="search"
                value={query}
                onChange={event => setQuery(event.target.value)}
                placeholder="e.g. Japanese"
              />
            </div>
            <div className="form-group">
              <label htmlFor="restaurant-sort">Sort restaurants</label>
              <select id="restaurant-sort" value={sortBy} onChange={event => setSortBy(event.target.value)}>
                <option value="featured">Featured</option>
                <option value="rating">Highest rated</option>
              </select>
            </div>
          </div>
          <div className="restaurants-grid">
            {restaurants.map(r => (
              <div className="restaurant-card" key={r.id}>
                <Link to={`/menu/${r.id}`}>
                  <img src={r.img} alt={r.name} loading="lazy" />
                </Link>
                <div className="restaurant-card-body">
                  <div className="cuisine">{r.cuisine}</div>
                  <h3><Link to={`/menu/${r.id}`} style={{ color: 'inherit', textDecoration: 'none' }}>{r.name}</Link></h3>
                  <p>{r.desc}</p>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span className="rating">{r.rating}</span>
                    <div style={{ display: 'flex', gap: '0.4rem' }}>
                      <Link to={`/menu/${r.id}`} className="btn btn-sm btn-outline-dark">Menu</Link>
                      <Link to={`/reserve/${r.id}`} className="btn btn-sm">Book</Link>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
          {restaurants.length === 0 && <p role="status">No restaurants match your search.</p>}
        </section>

        <section className="card cta-card">
          <div className="cta-content">
            <div>
              <h2>Ready for an unforgettable evening?</h2>
              <p>Tables fill up fast — secure yours today.</p>
            </div>
            <Link to="/reserve" className="btn btn-lg">Book Now</Link>
          </div>
        </section>
      </main>
    </>
  )
}
