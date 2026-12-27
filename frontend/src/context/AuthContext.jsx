import { createContext, useContext, useMemo, useState } from 'react'
import { api } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('krikbuzz.user') || 'null')
    } catch {
      return null
    }
  })

  async function authenticate(path, details) {
    const { data } = await api.post(`/auth/${path}`, details)
    localStorage.setItem('krikbuzz.token', data.token)
    localStorage.setItem('krikbuzz.user', JSON.stringify(data.user))
    setUser(data.user)
    return data.user
  }

  function logout() {
    localStorage.removeItem('krikbuzz.token')
    localStorage.removeItem('krikbuzz.user')
    setUser(null)
  }

  const value = useMemo(() => ({
    user,
    signup: (details) => authenticate('signup', details),
    login: (details) => authenticate('login', details),
    logout,
  }), [user])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}
