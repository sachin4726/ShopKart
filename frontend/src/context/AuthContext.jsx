import { createContext, useContext, useState } from 'react'
import api from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('shopkart_user')) } catch { return null }
  })

  async function login(email, password) {
    const { data } = await api.post('/auth/login', { email, password })
    localStorage.setItem('shopkart_token', data.token)
    localStorage.setItem('shopkart_user', JSON.stringify(data))
    setUser(data)
  }

  async function register(name, email, password, phone) {
    const { data } = await api.post('/auth/register', { name, email, password, phone: phone || null })
    localStorage.setItem('shopkart_token', data.token)
    localStorage.setItem('shopkart_user', JSON.stringify(data))
    setUser(data)
  }

  function updateUser(partial) {
    setUser(prev => {
      if (!prev) return prev
      const next = { ...prev, ...partial }
      localStorage.setItem('shopkart_user', JSON.stringify(next))
      return next
    })
  }

  function logout() {
    localStorage.removeItem('shopkart_token')
    localStorage.removeItem('shopkart_user')
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, register, updateUser, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
