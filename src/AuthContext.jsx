import React, { createContext, useContext, useState } from 'react'

const AuthContext = createContext(null)

const sanitizeUser = (user) => {
  if (!user) return null
  const { password, _pw, ...safeUser } = user
  return safeUser
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const storedUser = sessionStorage.getItem('user')
      if (!storedUser) return null
      const safeUser = sanitizeUser(JSON.parse(storedUser))
      if (safeUser?.role === 'admin') {
        sessionStorage.removeItem('user')
        return null
      }
      return safeUser
    } catch {
      return null
    }
  })
  const [adminPassword, setAdminPassword] = useState('')

  const signIn = (u, adminCredential = '') => {
    const safeUser = sanitizeUser(u)
    try {
      if (safeUser?.role === 'admin') sessionStorage.removeItem('user')
      else if (safeUser) sessionStorage.setItem('user', JSON.stringify(safeUser))
      else sessionStorage.removeItem('user')
    } catch {}
    setUser(safeUser)
    setAdminPassword(u?.role === 'admin' ? u._pw ?? adminCredential : '')
  }

  const signOut = () => {
    try { sessionStorage.removeItem('user') } catch {}
    setUser(null)
    setAdminPassword('')
  }

  return <AuthContext.Provider value={{ user, adminPassword, signIn, signOut }}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
