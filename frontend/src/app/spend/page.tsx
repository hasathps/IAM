'use client'

import { useEffect, useState } from 'react'
import { useRouter } from 'next/navigation'
import { useAuthStore } from '@/store/authStore'
import Navbar from '@/components/Navbar'
import ExpenseChart from '@/components/ExpenseChart'
import expenseService, { Expense, ExpenseStats } from '@/services/expenseService'

export default function SpendPage() {
  const router = useRouter()
  const { isAuthenticated } = useAuthStore()
  const [expenses, setExpenses] = useState<Expense[]>([])
  const [stats, setStats] = useState<ExpenseStats | null>(null)
  const [loading, setLoading] = useState(true)
  const [showAddForm, setShowAddForm] = useState(false)
  const [filter, setFilter] = useState<'daily' | 'monthly' | 'yearly'>('daily')
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0])
  const [selectedMonth, setSelectedMonth] = useState(new Date().toISOString().slice(0, 7)) // YYYY-MM format
  const [selectedYear, setSelectedYear] = useState(new Date().getFullYear().toString())
  const [currentPage, setCurrentPage] = useState(1)
  const [itemsPerPage] = useState(5) // Show 5 expenses per page
  const [monthlyIncome, setMonthlyIncome] = useState('')
  
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    amount: '',
    category: 'FOOD',
    date: new Date().toISOString().split('T')[0],
    paymentMethod: 'Cash'
  })

  useEffect(() => {
    if (!isAuthenticated) {
      router.push('/login')
      return
    }
    loadData()
  }, [isAuthenticated, router])

  const loadData = async () => {
    try {
      setLoading(true)
      const [expensesData, statsData] = await Promise.all([
        expenseService.getAllExpenses(),
        expenseService.getExpenseStats()
      ])
      setExpenses(expensesData)
      setStats(statsData)
    } catch (error) {
      console.error('Failed to load expenses:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      await expenseService.createExpense({
        ...formData,
        amount: parseFloat(formData.amount)
      })
      // Clear form but keep it open
      setFormData({
        title: '',
        description: '',
        amount: '',
        category: 'FOOD',
        date: new Date().toISOString().split('T')[0],
        paymentMethod: 'Cash'
      })
      loadData()
    } catch (error) {
      console.error('Failed to create expense:', error)
    }
  }

  const handleDelete = async (id: string) => {
    if (confirm('Are you sure you want to delete this expense?')) {
      try {
        await expenseService.deleteExpense(id)
        loadData()
      } catch (error) {
        console.error('Failed to delete expense:', error)
      }
    }
  }

  const filterExpenses = () => {
    switch (filter) {
      case 'daily':
        return expenses.filter(e => e.date === selectedDate)
      case 'monthly':
        return expenses.filter(e => e.date.startsWith(selectedMonth))
      case 'yearly':
        return expenses.filter(e => e.date.startsWith(selectedYear))
      default:
        return expenses
    }
  }

  const getChartData = (expenses: Expense[]) => {
    const categoryTotals = expenses.reduce((acc, expense) => {
      acc[expense.category] = (acc[expense.category] || 0) + expense.amount
      return acc
    }, {} as Record<string, number>)

    const colors = [
      '#32CBFF', // Primary blue
      '#00a3e0', // Darker blue
      '#007ab3', // Dark blue
      '#005280', // Very dark blue
      '#FFD700', // Yellow
      '#FFA500', // Orange
      '#FF8C00', // Dark orange
      '#FF6B35', // Red-orange
      '#4A90E2', // Light blue
      '#7B68EE', // Medium slate blue
      '#20B2AA'  // Light sea green
    ]

    return Object.entries(categoryTotals)
      .map(([category, amount], index) => ({
        category: categories.find(c => c.value === category)?.label || category,
        amount,
        color: colors[index % colors.length]
      }))
      .sort((a, b) => b.amount - a.amount)
  }

  const getCurrentFilterExpenses = () => {
    return filterExpenses()
  }

  // Pagination logic
  const allFilteredExpenses = getCurrentFilterExpenses()
  const totalPages = Math.ceil(allFilteredExpenses.length / itemsPerPage)
  const startIndex = (currentPage - 1) * itemsPerPage
  const endIndex = startIndex + itemsPerPage
  const currentExpenses = allFilteredExpenses.slice(startIndex, endIndex)

  // Reset to page 1 when filter changes
  const handleFilterChange = (newFilter: 'daily' | 'monthly' | 'yearly') => {
    setFilter(newFilter)
    setCurrentPage(1)
  }

  const handlePageChange = (page: number) => {
    setCurrentPage(page)
    // Scroll to top of expenses list
    const expensesElement = document.getElementById('expenses-list')
    if (expensesElement) {
      expensesElement.scrollIntoView({ behavior: 'smooth' })
    }
  }

  // Monthly income calculations
  const getMonthlySpending = () => {
    const monthlyExpenses = getCurrentFilterExpenses()
    return monthlyExpenses.reduce((sum, expense) => sum + expense.amount, 0)
  }

  const getRemainingMoney = () => {
    const income = parseFloat(monthlyIncome) || 0
    const spending = getMonthlySpending()
    return income - spending
  }

  const getRemainingPercentage = () => {
    const income = parseFloat(monthlyIncome) || 0
    if (income === 0) return 0
    const remaining = getRemainingMoney()
    return Math.max(0, (remaining / income) * 100)
  }

  const getRemainingColor = () => {
    const percentage = getRemainingPercentage()
    if (percentage >= 50) return 'text-primary-600' // Shine blue for high remaining
    if (percentage >= 25) return 'text-yellow-600' // Yellow for medium remaining
    return 'text-red-600' // Red for low remaining
  }

  const getProgressBarColor = () => {
    const percentage = getRemainingPercentage()
    if (percentage >= 50) return 'shine-gradient' // Shine blue gradient for high remaining
    if (percentage >= 25) return 'bg-yellow-500' // Yellow for medium remaining
    return 'bg-red-500' // Red for low remaining
  }

  const categories = [
    { value: 'FOOD', label: 'Food & Dining', icon: '🍔' },
    { value: 'TRANSPORTATION', label: 'Transportation', icon: '🚗' },
    { value: 'SHOPPING', label: 'Shopping', icon: '🛍️' },
    { value: 'ENTERTAINMENT', label: 'Entertainment', icon: '🎬' },
    { value: 'UTILITIES', label: 'Utilities', icon: '💡' },
    { value: 'HEALTHCARE', label: 'Healthcare', icon: '🏥' },
    { value: 'EDUCATION', label: 'Education', icon: '📚' },
    { value: 'RENT', label: 'Rent/Housing', icon: '🏠' },
    { value: 'INSURANCE', label: 'Insurance', icon: '🛡️' },
    { value: 'SAVINGS', label: 'Savings', icon: '💰' },
    { value: 'OTHER', label: 'Other', icon: '📌' }
  ]

  if (!isAuthenticated || loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-primary-600"></div>
      </div>
    )
  }


  return (
    <div className="min-h-screen bg-white relative">
      {/* Blue accent strips */}
      <div className="absolute top-0 left-0 w-full h-1 shine-gradient"></div>
      <div className="absolute top-40 right-0 w-1 h-64 shine-gradient opacity-50"></div>
      
      <Navbar />

      <main className="max-w-7xl mx-auto py-8 sm:px-6 lg:px-8">
        <div className="px-4">
          {/* Header */}
          <div className="flex justify-between items-center mb-8">
            <div>
              <h1 className="text-4xl font-extrabold bg-gradient-to-r from-primary-600 to-primary-500 bg-clip-text text-transparent">
                Spend Tracker
              </h1>
              <p className="mt-2 text-gray-600 text-lg">Track your daily, monthly, and annual expenses</p>
            </div>
            <button
              onClick={() => setShowAddForm(!showAddForm)}
              className="shine-gradient text-white px-6 py-3 rounded-xl font-semibold shadow-lg hover:shadow-xl transform hover:scale-105 transition-all duration-200 glow-effect flex items-center space-x-2"
            >
              <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
              </svg>
              <span>Add Expense</span>
            </button>
          </div>

          {/* Add Expense Form */}
          {showAddForm && (
            <div className="bg-white rounded-xl shadow-xl p-6 mb-8 border-l-4 border-primary-500">
              <h2 className="text-xl font-bold text-gray-800 mb-4">Add New Expense</h2>
              <form onSubmit={handleSubmit} className="space-y-4">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-semibold text-gray-700 mb-1">Title *</label>
                    <input
                      type="text"
                      required
                      value={formData.title}
                      onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                      placeholder="e.g., Groceries"
                    />
                  </div>
                    <div>
                      <label className="block text-sm font-semibold text-gray-700 mb-1">Amount (LKR) *</label>
                      <input
                        type="number"
                        step="1"
                        min="0"
                        required
                        value={formData.amount}
                        onChange={(e) => setFormData({ ...formData, amount: e.target.value })}
                        onWheel={(e) => {
                          e.currentTarget.blur()
                          const delta = e.deltaY > 0 ? -1 : 1
                          const currentValue = parseFloat(formData.amount) || 0
                          const newValue = Math.max(0, currentValue + delta)
                          setFormData({ ...formData, amount: newValue.toString() })
                        }}
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                        placeholder="0"
                      />
                    </div>
                  <div>
                    <label className="block text-sm font-semibold text-gray-700 mb-1">Category *</label>
                    <select
                      required
                      value={formData.category}
                      onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                    >
                      {categories.map(cat => (
                        <option key={cat.value} value={cat.value}>{cat.icon} {cat.label}</option>
                      ))}
                    </select>
                  </div>
                  <div>
                    <label className="block text-sm font-semibold text-gray-700 mb-1">Date *</label>
                    <input
                      type="date"
                      required
                      value={formData.date}
                      onChange={(e) => setFormData({ ...formData, date: e.target.value })}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-semibold text-gray-700 mb-1">Payment Method</label>
                    <select
                      value={formData.paymentMethod}
                      onChange={(e) => setFormData({ ...formData, paymentMethod: e.target.value })}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                    >
                      <option value="Cash">Cash</option>
                      <option value="Credit Card">Credit Card</option>
                      <option value="Debit Card">Debit Card</option>
                      <option value="UPI">UPI</option>
                      <option value="Net Banking">Net Banking</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-sm font-semibold text-gray-700 mb-1">Description</label>
                    <input
                      type="text"
                      value={formData.description}
                      onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                      placeholder="Optional notes"
                    />
                  </div>
                </div>
                <div className="flex space-x-3">
                  <button
                    type="submit"
                    className="shine-gradient text-white px-6 py-2 rounded-lg font-semibold shadow-md hover:shadow-lg transition-all"
                  >
                    Save Expense
                  </button>
                  <button
                    type="button"
                    onClick={() => setShowAddForm(false)}
                    className="bg-gray-200 text-gray-700 px-6 py-2 rounded-lg font-semibold hover:bg-gray-300 transition-all"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          )}

          {/* Stats Cards */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
            {/* Today Card */}
            <div className="relative overflow-hidden bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50 p-6 rounded-2xl border border-blue-100/50 shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
              <div className="absolute top-0 right-0 w-20 h-20 bg-gradient-to-br from-blue-400/20 to-indigo-400/20 rounded-full -mr-10 -mt-10"></div>
              <div className="relative z-10">
                <div className="flex items-center justify-between mb-4">
                  <div className="p-3 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-xl shadow-lg">
                    <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                  </div>
                </div>
                <div>
                  <p className="text-sm font-medium text-blue-600/80 mb-1">Today</p>
                  <p className="text-2xl font-bold text-gray-800">LKR {stats?.totalToday?.toFixed(2) || '0.00'}</p>
                </div>
              </div>
            </div>

            {/* This Month Card */}
            <div className="relative overflow-hidden bg-gradient-to-br from-green-50 via-emerald-50 to-teal-50 p-6 rounded-2xl border border-green-100/50 shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
              <div className="absolute top-0 right-0 w-20 h-20 bg-gradient-to-br from-green-400/20 to-emerald-400/20 rounded-full -mr-10 -mt-10"></div>
              <div className="relative z-10">
                <div className="flex items-center justify-between mb-4">
                  <div className="p-3 bg-gradient-to-br from-green-500 to-emerald-600 rounded-xl shadow-lg">
                    <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
                    </svg>
                  </div>
                </div>
                <div>
                  <p className="text-sm font-medium text-green-600/80 mb-1">This Month</p>
                  <p className="text-2xl font-bold text-gray-800">LKR {stats?.totalThisMonth?.toFixed(2) || '0.00'}</p>
                </div>
              </div>
            </div>

            {/* This Year Card */}
            <div className="relative overflow-hidden bg-gradient-to-br from-orange-50 via-amber-50 to-yellow-50 p-6 rounded-2xl border border-orange-100/50 shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
              <div className="absolute top-0 right-0 w-20 h-20 bg-gradient-to-br from-orange-400/20 to-amber-400/20 rounded-full -mr-10 -mt-10"></div>
              <div className="relative z-10">
                <div className="flex items-center justify-between mb-4">
                  <div className="p-3 bg-gradient-to-br from-orange-500 to-amber-600 rounded-xl shadow-lg">
                    <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 8v8m-4-5v5m-4-2v2m-2 4h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                  </div>
                </div>
                <div>
                  <p className="text-sm font-medium text-orange-600/80 mb-1">This Year</p>
                  <p className="text-2xl font-bold text-gray-800">LKR {stats?.totalThisYear?.toFixed(2) || '0.00'}</p>
                </div>
              </div>
            </div>

            {/* Transactions Card */}
            <div className="relative overflow-hidden bg-gradient-to-br from-purple-50 via-pink-50 to-rose-50 p-6 rounded-2xl border border-purple-100/50 shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
              <div className="absolute top-0 right-0 w-20 h-20 bg-gradient-to-br from-purple-400/20 to-pink-400/20 rounded-full -mr-10 -mt-10"></div>
              <div className="relative z-10">
                <div className="flex items-center justify-between mb-4">
                  <div className="p-3 bg-gradient-to-br from-purple-500 to-pink-600 rounded-xl shadow-lg">
                    <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
                    </svg>
                  </div>
                </div>
                <div>
                  <p className="text-sm font-medium text-purple-600/80 mb-1">Transactions</p>
                  <p className="text-2xl font-bold text-gray-800">{stats?.totalTransactions || 0}</p>
                </div>
              </div>
            </div>
          </div>

          {/* Filter Tabs */}
          <div className="bg-white rounded-xl shadow-lg p-4 mb-6 border-t-2 border-primary-500">
            <div className="flex flex-wrap items-center gap-4">
              <div className="flex space-x-2">
                {['daily', 'monthly', 'yearly'].map((filterType) => (
                  <button
                    key={filterType}
                    onClick={() => handleFilterChange(filterType as any)}
                    className={`px-4 py-2 rounded-lg font-semibold capitalize transition-all ${
                      filter === filterType
                        ? 'shine-gradient text-white shadow-md'
                        : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                    }`}
                  >
                    {filterType}
                  </button>
                ))}
              </div>
              
              {/* Date/Month/Year Picker */}
              {filter === 'daily' && (
                <input
                  type="date"
                  value={selectedDate}
                  onChange={(e) => setSelectedDate(e.target.value)}
                  className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                />
              )}
              
              {filter === 'monthly' && (
                <div className="flex items-center space-x-4">
                  <input
                    type="month"
                    value={selectedMonth}
                    onChange={(e) => setSelectedMonth(e.target.value)}
                    className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
                  />
                  <div className="flex items-center space-x-2">
                    <label className="text-sm font-medium text-gray-700">Monthly Income (LKR):</label>
                    <input
                      type="number"
                      step="1"
                      min="0"
                      value={monthlyIncome}
                      onChange={(e) => setMonthlyIncome(e.target.value)}
                      className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 w-32"
                      placeholder="Optional"
                    />
                  </div>
                </div>
              )}
              
              {filter === 'yearly' && (
                <input
                  type="number"
                  min="2020"
                  max="2030"
                  value={selectedYear}
                  onChange={(e) => setSelectedYear(e.target.value)}
                  className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 w-24"
                  placeholder="2024"
                />
              )}
            </div>
          </div>

          {/* Charts Section */}
          {filter === 'monthly' && (
            <div className="mb-8">
              <ExpenseChart
                data={getChartData(getCurrentFilterExpenses())}
                title={`Monthly Spending Breakdown - ${new Date(selectedMonth + '-01').toLocaleDateString('en-US', { month: 'long', year: 'numeric' })}`}
                total={getCurrentFilterExpenses().reduce((sum, e) => sum + e.amount, 0)}
              />
            </div>
          )}

          {/* Monthly Income Progress Bar */}
          {filter === 'monthly' && monthlyIncome && (
            <div className="bg-white rounded-xl shadow-xl p-6 mb-8 border-t-4 border-primary-500">
              <h3 className="text-xl font-bold text-gray-800 mb-4">Monthly Budget Overview</h3>
              
              <div className="space-y-4">
                {/* Income and Spending Summary */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  <div className="text-center p-4 bg-primary-50 rounded-lg border border-primary-200">
                    <p className="text-sm text-gray-600 font-semibold">Monthly Income</p>
                    <p className="text-2xl font-bold text-primary-600">LKR {parseFloat(monthlyIncome).toFixed(2)}</p>
                  </div>
                  <div className="text-center p-4 bg-red-50 rounded-lg border border-red-200">
                    <p className="text-sm text-gray-600 font-semibold">Total Spending</p>
                    <p className="text-2xl font-bold text-red-600">LKR {getMonthlySpending().toFixed(2)}</p>
                  </div>
                  <div className="text-center p-4 bg-gray-50 rounded-lg border border-gray-200">
                    <p className="text-sm text-gray-600 font-semibold">Remaining Money</p>
                    <p className={`text-2xl font-bold ${getRemainingColor()}`}>
                      LKR {getRemainingMoney().toFixed(2)}
                    </p>
                  </div>
                </div>

                {/* Progress Bar */}
                <div className="space-y-3">
                  <div className="flex justify-between items-center">
                    <span className="text-sm font-medium text-gray-700">Budget Usage</span>
                    <span className="text-sm font-medium text-gray-700">
                      {((getMonthlySpending() / parseFloat(monthlyIncome)) * 100).toFixed(1)}% used
                    </span>
                  </div>
                  <div className="relative w-full bg-gray-100 rounded-full h-6 shadow-inner">
                    <div 
                      className={`h-6 rounded-full transition-all duration-700 ease-out shadow-lg ${getProgressBarColor()}`}
                      style={{ 
                        width: `${Math.min(100, (getMonthlySpending() / parseFloat(monthlyIncome)) * 100)}%` 
                      }}
                    >
                      <div className="h-6 rounded-full bg-gradient-to-r from-white/20 to-transparent"></div>
                    </div>
                  </div>
                  <div className="flex justify-between text-xs text-gray-500">
                    <span>LKR 0</span>
                    <span>LKR {parseFloat(monthlyIncome).toFixed(0)}</span>
                  </div>
                </div>

                {/* Status Message */}
                <div className={`p-4 rounded-lg text-center border ${
                  getRemainingPercentage() >= 50 ? 'bg-primary-50 text-primary-800 border-primary-200' :
                  getRemainingPercentage() >= 25 ? 'bg-yellow-50 text-yellow-800 border-yellow-200' :
                  'bg-red-50 text-red-800 border-red-200'
                }`}>
                  {getRemainingPercentage() >= 50 ? (
                    <p className="font-medium">💰 Great! You have plenty of money left this month!</p>
                  ) : getRemainingPercentage() >= 25 ? (
                    <p className="font-medium">⚠️ Moderate spending. Keep an eye on your budget.</p>
                  ) : (
                    <p className="font-medium">🚨 High spending! Consider reducing expenses.</p>
                  )}
                </div>
              </div>
            </div>
          )}
          
          {filter === 'yearly' && (
            <div className="mb-8">
              <ExpenseChart
                data={getChartData(getCurrentFilterExpenses())}
                title={`Yearly Spending Breakdown - ${selectedYear}`}
                total={getCurrentFilterExpenses().reduce((sum, e) => sum + e.amount, 0)}
              />
            </div>
          )}

          {/* Expenses List */}
          <div id="expenses-list" className="bg-white rounded-xl shadow-xl p-6 border-t-4 border-primary-500">
            <div className="flex justify-between items-center mb-4">
              <h2 className="text-xl font-bold text-gray-800">
                {filter === 'daily' && `Daily Expenses - ${new Date(selectedDate).toLocaleDateString()}`}
                {filter === 'monthly' && `Monthly Expenses - ${new Date(selectedMonth + '-01').toLocaleDateString('en-US', { month: 'long', year: 'numeric' })}`}
                {filter === 'yearly' && `Yearly Expenses - ${selectedYear}`}
              </h2>
              {allFilteredExpenses.length > 0 && (
                <div className="text-sm text-gray-600">
                  Showing {startIndex + 1}-{Math.min(endIndex, allFilteredExpenses.length)} of {allFilteredExpenses.length} expenses
                </div>
              )}
            </div>
            
            {allFilteredExpenses.length === 0 ? (
              <div className="text-center py-12">
                <svg className="mx-auto h-16 w-16 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4" />
                </svg>
                <p className="mt-4 text-gray-600 font-medium">No expenses found</p>
                <p className="text-sm text-gray-500">Add your first expense to start tracking!</p>
              </div>
            ) : (
              <div className="space-y-3">
                {currentExpenses.map((expense) => {
                  const category = categories.find(c => c.value === expense.category)
                  return (
                    <div key={expense.id} className="p-4 bg-gray-50 rounded-lg border border-gray-200 hover:border-primary-300 transition-all hover:shadow-md">
                      <div className="flex items-center justify-between">
                        <div className="flex items-center space-x-4 flex-1">
                          <div className="h-12 w-12 bg-primary-100 rounded-lg flex items-center justify-center text-2xl">
                            {category?.icon || '📌'}
                          </div>
                          <div className="flex-1">
                            <h3 className="font-bold text-gray-900">{expense.title}</h3>
                            <div className="flex items-center space-x-3 mt-1">
                              <span className="text-sm text-gray-600">{category?.label}</span>
                              <span className="text-sm text-gray-500">•</span>
                              <span className="text-sm text-gray-600">{new Date(expense.date).toLocaleDateString()}</span>
                              {expense.paymentMethod && (
                                <>
                                  <span className="text-sm text-gray-500">•</span>
                                  <span className="text-sm text-gray-600">{expense.paymentMethod}</span>
                                </>
                              )}
                            </div>
                            {expense.description && (
                              <p className="text-sm text-gray-500 mt-1">{expense.description}</p>
                            )}
                          </div>
                        </div>
                        <div className="flex items-center space-x-4">
                          <p className="text-2xl font-bold text-primary-600">LKR {expense.amount.toFixed(2)}</p>
                          <button
                            onClick={() => handleDelete(expense.id)}
                            className="text-red-500 hover:text-red-700 hover:bg-red-50 p-2 rounded-lg transition-all"
                          >
                            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                            </svg>
                          </button>
                        </div>
                      </div>
                    </div>
                  )
                })}
              </div>
            )}

            {/* Pagination Controls */}
            {totalPages > 1 && (
              <div className="mt-6 flex items-center justify-between">
                <div className="text-sm text-gray-600">
                  Page {currentPage} of {totalPages}
                </div>
                <div className="flex items-center space-x-2">
                  {/* Previous Button */}
                  <button
                    onClick={() => handlePageChange(currentPage - 1)}
                    disabled={currentPage === 1}
                    className={`px-3 py-2 rounded-lg text-sm font-medium transition-all ${
                      currentPage === 1
                        ? 'bg-gray-100 text-gray-400 cursor-not-allowed'
                        : 'bg-primary-100 text-primary-700 hover:bg-primary-200'
                    }`}
                  >
                    Previous
                  </button>

                  {/* Page Numbers */}
                  <div className="flex items-center space-x-1">
                    {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => {
                      // Show first page, last page, current page, and pages around current
                      const showPage = 
                        page === 1 || 
                        page === totalPages || 
                        (page >= currentPage - 1 && page <= currentPage + 1)
                      
                      if (!showPage) {
                        // Show ellipsis for gaps
                        if (page === currentPage - 2 || page === currentPage + 2) {
                          return <span key={page} className="px-2 text-gray-400">...</span>
                        }
                        return null
                      }

                      return (
                        <button
                          key={page}
                          onClick={() => handlePageChange(page)}
                          className={`px-3 py-2 rounded-lg text-sm font-medium transition-all ${
                            currentPage === page
                              ? 'shine-gradient text-white shadow-md'
                              : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                          }`}
                        >
                          {page}
                        </button>
                      )
                    })}
                  </div>

                  {/* Next Button */}
                  <button
                    onClick={() => handlePageChange(currentPage + 1)}
                    disabled={currentPage === totalPages}
                    className={`px-3 py-2 rounded-lg text-sm font-medium transition-all ${
                      currentPage === totalPages
                        ? 'bg-gray-100 text-gray-400 cursor-not-allowed'
                        : 'bg-primary-100 text-primary-700 hover:bg-primary-200'
                    }`}
                  >
                    Next
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      </main>
    </div>
  )
}
