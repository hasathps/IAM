import axios from 'axios'

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api'

export interface LoginResponse {
  token: string
  type: string
  id: string
  username: string
  email: string
  roles: string[]
}

export interface SignupData {
  username: string
  email: string
  password: string
  firstName?: string
  lastName?: string
  roles?: string[]
}

class AuthService {
  async login(username: string, password: string): Promise<LoginResponse> {
    const response = await axios.post(`${API_URL}/auth/login`, {
      username,
      password,
    })
    return response.data
  }

  async register(data: SignupData): Promise<any> {
    const response = await axios.post(`${API_URL}/auth/signup`, data)
    return response.data
  }

  getToken(): string | null {
    if (typeof window !== 'undefined') {
      return localStorage.getItem('token')
    }
    return null
  }

  logout(): void {
    if (typeof window !== 'undefined') {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
}

export default new AuthService()

