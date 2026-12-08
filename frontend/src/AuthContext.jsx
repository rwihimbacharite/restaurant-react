import React, { createContext, useContext, useState } from 'react'
import { logout } from './api'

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
      return sanitizeUser(JSON.parse(storedUser))
    } catch {
      return null
    }
  })

  const signIn = (u) => {
    const safeUser = sanitizeUser(u)
    try {
      if (safeUser) sessionStorage.setItem('user', JSON.stringify(safeUser))
      else sessionStorage.removeItem('user')
    } catch {}
    setUser(safeUser)
  }

  const signOut = async () => {
    let logoutError
    try { await logout() } catch (error) { logoutError = error }
    try { sessionStorage.removeItem('user') } catch {}
    setUser(null)
    if (logoutError) throw logoutError
  }

  return <AuthContext.Provider value={{ user, signIn, signOut }}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
