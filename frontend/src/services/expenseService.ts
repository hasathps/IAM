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

export interface Expense {
  id: string
  userId: string
  title: string
  description?: string
  amount: number
  category: string
  date: string
  paymentMethod?: string
  createdAt: string
}

export interface ExpenseRequest {
  title: string
  description?: string
  amount: number
  category: string
  date: string
  paymentMethod?: string
}

export interface ExpenseStats {
  totalToday: number
  totalThisWeek: number
  totalThisMonth: number
  totalThisYear: number
  categoryBreakdown: { [key: string]: number }
  totalTransactions: number
}

class ExpenseService {
  async createExpense(data: ExpenseRequest): Promise<Expense> {
    const response = await axios.post(`${API_URL}/expenses`, data, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getAllExpenses(): Promise<Expense[]> {
    const response = await axios.get(`${API_URL}/expenses`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getDailyExpenses(date: string): Promise<Expense[]> {
    const response = await axios.get(`${API_URL}/expenses/daily?date=${date}`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getMonthlyExpenses(year: number, month: number): Promise<Expense[]> {
    const response = await axios.get(`${API_URL}/expenses/monthly?year=${year}&month=${month}`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getYearlyExpenses(year: number): Promise<Expense[]> {
    const response = await axios.get(`${API_URL}/expenses/yearly?year=${year}`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getExpenseStats(): Promise<ExpenseStats> {
    const response = await axios.get(`${API_URL}/expenses/stats`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async getExpensesByRange(startDate: string, endDate: string): Promise<Expense[]> {
    const response = await axios.get(`${API_URL}/expenses/range?startDate=${startDate}&endDate=${endDate}`, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async updateExpense(id: string, data: ExpenseRequest): Promise<Expense> {
    const response = await axios.put(`${API_URL}/expenses/${id}`, data, {
      headers: getAuthHeader(),
    })
    return response.data
  }

  async deleteExpense(id: string): Promise<void> {
    await axios.delete(`${API_URL}/expenses/${id}`, {
      headers: getAuthHeader(),
    })
  }
}

export default new ExpenseService()

