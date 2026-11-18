import React from 'react'
import { Link } from 'react-router-dom'

export default function AboutPage() {
  return (
    <>
      <div className="page-hero">
        <h1>About The Reserve</h1>
        <p>Our story, our team, our passion for food.</p>
      </div>
      <main className="container">
        <div className="about-grid">
          <div className="card">
            <h2>Our Story</h2>
            <p>Founded in 2010, The Reserve began as a small family bistro with a simple mission: serve honest, beautiful food made from the finest local ingredients. Over the years we've grown into one of the city's most beloved dining destinations, while never losing sight of what matters — the people at the table.</p>
            <p style={{ marginTop: '1rem' }}>Every dish tells a story of the farmers, fishers, and artisans who supply us. We believe great food starts long before it reaches the kitchen.</p>
          </div>
          <div className="card">
            <h2>Our Philosophy</h2>
            <ul className="about-list">
              {['🌿 Seasonal, locally sourced ingredients', '🔥 Open-fire cooking techniques', '🍷 Carefully curated wine pairings', '♻️ Zero-waste kitchen practices', '🤝 Fair wages and staff wellbeing'].map(i => <li key={i}>{i}</li>)}
            </ul>
          </div>
        </div>

        <div className="team-grid">
          <h2 style={{ marginBottom: '1.5rem' }}>Meet the Team</h2>
          <div className="team-cards">
            {[
              { avatar: '👨‍🍳', name: 'Marco Rossi', role: 'Executive Chef', bio: '15 years of Michelin-starred experience across Europe.' },
              { avatar: '👩‍🍳', name: 'Aisha Patel', role: 'Pastry Chef', bio: 'Award-winning desserts that redefine indulgence.' },
              { avatar: '🍷', name: 'James Okafor', role: 'Head Sommelier', bio: 'Curates our 300-label wine cellar with precision.' },
            ].map(m => (
              <div className="team-card" key={m.name}>
                <div className="team-avatar">{m.avatar}</div>
                <h3>{m.name}</h3>
                <p>{m.role}</p>
                <small>{m.bio}</small>
              </div>
            ))}
          </div>
        </div>

        <div className="card" style={{ textAlign: 'center', padding: '2.5rem' }}>
          <h2>Visit Us</h2>
          <p style={{ margin: '0.5rem 0' }}>📍 12 Harbour Lane, City Centre</p>
          <p style={{ margin: '0.5rem 0' }}>📞 +1 (555) 012-3456</p>
          <p style={{ margin: '0.5rem 0' }}>✉️ hello@thereserve.com</p>
          <p style={{ margin: '0.5rem 0' }}>🕐 Mon–Sun: 11:00 AM – 10:00 PM</p>
          <Link to="/reserve" className="btn" style={{ marginTop: '1.5rem', display: 'inline-block' }}>Make a Reservation</Link>
        </div>
      </main>
    </>
  )
}
