import axios from 'axios'

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api'

const getAuthHeader = () => {
  if (typeof window === 'undefined') return {}
  
  const token = localStorage.getItem('token')
  if (token) {
    return { Authorization: `Bearer ${token}` }
  }
  return {}
}

class TestService {
  async getPublicContent(): Promise<string> {
    const response = await axios.get(`${API_URL}/test/all`)
    return response.data
  }

  async getUserBoard(): Promise<string> {
    const response = await axios.get(`${API_URL}/test/user`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getModeratorBoard(): Promise<string> {
    const response = await axios.get(`${API_URL}/test/mod`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getAdminBoard(): Promise<string> {
    const response = await axios.get(`${API_URL}/test/admin`, {
      headers: getAuthHeader(),
    })
    return response.data
  }
}

export default new TestService()

