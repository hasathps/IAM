import { create } from 'zustand'
import { persist } from 'zustand/middleware'

interface User {
  id: string
  username: string
  email: string
  roles: string[]
}

interface AuthState {
  token: string | null
  user: User | null
  isAuthenticated: boolean
  setAuth: (token: string, user: User) => void
  logout: () => void
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      token: null,
      user: null,
      isAuthenticated: false,
      setAuth: (token, user) => {
        if (typeof window !== 'undefined') {
          localStorage.setItem('token', token)
          localStorage.setItem('user', JSON.stringify(user))
        }
        set({ token, user, isAuthenticated: true })
      },
      logout: () => {
        if (typeof window !== 'undefined') {
          localStorage.removeItem('token')
          localStorage.removeItem('user')
        }
        set({ token: null, user: null, isAuthenticated: false })
      },
    }),
    {
      name: 'auth-storage',
      onRehydrateStorage: () => (state) => {
        // Initialize from localStorage if available
        if (typeof window !== 'undefined' && state) {
          const token = localStorage.getItem('token')
          const userStr = localStorage.getItem('user')
          
          if (token && userStr) {
            try {
              const user = JSON.parse(userStr)
              state.token = token
              state.user = user
              state.isAuthenticated = true
            } catch (error) {
              console.error('Error parsing user data from localStorage:', error)
              // Clear invalid data
              localStorage.removeItem('token')
              localStorage.removeItem('user')
            }
          }
        }
      },
    }
  )
)

