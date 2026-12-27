import axios from 'axios'

const configuredBase = import.meta.env.VITE_API_BASE_URL?.trim()

export const api = axios.create({
  baseURL: configuredBase || '/api',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('krikbuzz.token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

export function socketUrl(matchId, since = 0) {
  const apiUrl = new URL(api.defaults.baseURL, window.location.origin)
  apiUrl.protocol = apiUrl.protocol === 'https:' ? 'wss:' : 'ws:'
  apiUrl.pathname = '/ws'
  apiUrl.search = new URLSearchParams({ matchId, since: String(since) }).toString()
  return apiUrl.toString()
}
