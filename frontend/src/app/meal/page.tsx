'use client'

import { useEffect, useState } from 'react'
import { useRouter } from 'next/navigation'
import { useAuthStore } from '@/store/authStore'
import Navbar from '@/components/Navbar'
import { mealService, Meal, DailyNutritionStats, MealRequest, FoodItemRequest } from '@/services/mealService'

export default function MealPage() {
  const router = useRouter()
  const { isAuthenticated } = useAuthStore()
  
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0])
  const [selectedMealType, setSelectedMealType] = useState('BREAKFAST')
  const [isLoading, setIsLoading] = useState(false)
  const [meals, setMeals] = useState<Meal[]>([])
  const [nutritionStats, setNutritionStats] = useState<DailyNutritionStats | null>(null)
  const [showAddForm, setShowAddForm] = useState(true)
  const [foodItems, setFoodItems] = useState<FoodItemRequest[]>([
    { description: '', quantity: undefined, unit: 'g' }
  ])
  const [expandedMeals, setExpandedMeals] = useState<Set<string>>(new Set())

  useEffect(() => {
    if (!isAuthenticated) {
      router.push('/login')
    }
  }, [isAuthenticated, router])

  useEffect(() => {
    if (isAuthenticated) {
      loadDailyData()
    }
  }, [isAuthenticated, selectedDate])

  const loadDailyData = async () => {
    try {
      setIsLoading(true)
      const [mealsData, statsData] = await Promise.all([
        mealService.getDailyMeals(selectedDate),
        mealService.getDailyNutritionStats(selectedDate)
      ])
      setMeals(mealsData)
      setNutritionStats(statsData)
    } catch (error) {
      console.error('Error loading daily data:', error)
    } finally {
      setIsLoading(false)
    }
  }

  const addFoodItem = () => {
    setFoodItems([...foodItems, { description: '', quantity: undefined, unit: 'g' }])
  }

  const removeFoodItem = (index: number) => {
    if (foodItems.length > 1) {
      setFoodItems(foodItems.filter((_, i) => i !== index))
    }
  }

  const updateFoodItem = (index: number, field: keyof FoodItemRequest, value: any) => {
    const updated = [...foodItems]
    updated[index] = { ...updated[index], [field]: value }
    setFoodItems(updated)
  }

  const handleAddMeal = async (e: React.FormEvent) => {
    e.preventDefault()
    
    const validFoodItems = foodItems.filter(item => item.description.trim())
    if (validFoodItems.length === 0) return

    try {
      setIsLoading(true)
      
      // Check authentication before making the request
      const authStatus = mealService.checkAuthStatus()
      
      if (!authStatus.hasToken) {
        alert('Please login again. Your session has expired.')
        router.push('/login')
        return
      }
      
      const mealRequest: MealRequest = {
        mealType: selectedMealType,
        date: selectedDate,
        foodItems: validFoodItems
      }

      await mealService.addMeal(mealRequest)
      
      // Reset form
      setFoodItems([{ description: '', quantity: undefined, unit: 'g' }])
      
      // Reload data
      await loadDailyData()
    } catch (error: any) {
      console.error('Error adding meal:', error)
      if (error.message?.includes('authentication')) {
        alert('Authentication error. Please login again.')
        router.push('/login')
      } else {
        alert(`Error adding meal: ${error.message || 'Please try again.'}`)
      }
    } finally {
      setIsLoading(false)
    }
  }

  const handleDeleteMeal = async (mealId: string) => {
    if (!confirm('Are you sure you want to delete this meal?')) return

    try {
      setIsLoading(true)
      await mealService.deleteMeal(mealId)
      await loadDailyData()
    } catch (error) {
      console.error('Error deleting meal:', error)
      alert('Error deleting meal. Please try again.')
    } finally {
      setIsLoading(false)
    }
  }

  const toggleMealExpansion = (mealId: string) => {
    const newExpanded = new Set(expandedMeals)
    if (newExpanded.has(mealId)) {
      newExpanded.delete(mealId)
    } else {
      newExpanded.add(mealId)
    }
    setExpandedMeals(newExpanded)
  }

  const getMealTypeColor = (mealType: string) => {
    switch (mealType) {
      case 'BREAKFAST': return 'from-amber-50 to-orange-50 border-amber-500 text-amber-700'
      case 'LUNCH': return 'from-green-50 to-emerald-50 border-green-500 text-green-700'
      case 'DINNER': return 'from-orange-50 to-red-50 border-orange-500 text-orange-700'
      case 'SNACK': return 'from-purple-50 to-pink-50 border-purple-500 text-purple-700'
      default: return 'from-gray-50 to-gray-100 border-gray-500 text-gray-700'
    }
  }

  const getMealTypeIcon = (mealType: string) => {
    switch (mealType) {
      case 'BREAKFAST': return '🌅'
      case 'LUNCH': return '☀️'
      case 'DINNER': return '🌙'
      case 'SNACK': return '🍿'
      default: return '🍽️'
    }
  }

  if (!isAuthenticated) {
    return null
  }

  return (
    <div className="min-h-screen bg-white relative">
      {/* Blue accent strips */}
      <div className="absolute top-0 left-0 w-full h-1 shine-gradient"></div>
      <div className="absolute bottom-40 left-0 w-1 h-64 shine-gradient opacity-50"></div>
      
      <Navbar />

      <main className="max-w-7xl mx-auto py-8 sm:px-6 lg:px-8">
        <div className="px-4">
          {/* Header */}
          <div className="mb-8">
            <h1 className="text-4xl font-extrabold bg-gradient-to-r from-primary-600 to-primary-500 bg-clip-text text-transparent">
              AI-Powered Meal Tracker
            </h1>
            <p className="mt-2 text-gray-600 text-lg">Track your nutrition with AI-powered food recognition</p>
          </div>

          {/* Date Selector */}
          <div className="mb-6">
            <label className="block text-sm font-medium text-gray-700 mb-2">Select Date</label>
            <input
              type="date"
              value={selectedDate}
              onChange={(e) => setSelectedDate(e.target.value)}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            />
          </div>

          {/* Daily Nutrition Overview */}
          {nutritionStats && (
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
              <div className="bg-gradient-to-br from-blue-50 to-indigo-50 rounded-xl shadow-lg p-6 border-l-4 border-blue-500">
              <div className="flex items-center space-x-3">
                  <div className="h-12 w-12 bg-blue-100 rounded-xl flex items-center justify-center">
                    <span className="text-2xl">🔥</span>
                </div>
                <div>
                    <p className="text-sm text-blue-700 font-semibold">Calories</p>
                    <p className="text-2xl font-bold text-blue-900">
                      {Math.round(nutritionStats.totalCalories)}
                    </p>
                    <p className="text-xs text-blue-600">
                      / {Math.round(nutritionStats.goals.targetCalories)}
                    </p>
                </div>
              </div>
            </div>

            <div className="bg-gradient-to-br from-green-50 to-emerald-50 rounded-xl shadow-lg p-6 border-l-4 border-green-500">
              <div className="flex items-center space-x-3">
                <div className="h-12 w-12 bg-green-100 rounded-xl flex items-center justify-center">
                    <span className="text-2xl">🥩</span>
                </div>
                <div>
                    <p className="text-sm text-green-700 font-semibold">Protein</p>
                    <p className="text-2xl font-bold text-green-900">
                      {Math.round(nutritionStats.totalProtein)}g
                    </p>
                    <p className="text-xs text-green-600">
                      / {Math.round(nutritionStats.goals.targetProtein)}g
                    </p>
                </div>
              </div>
            </div>

              <div className="bg-gradient-to-br from-yellow-50 to-amber-50 rounded-xl shadow-lg p-6 border-l-4 border-yellow-500">
              <div className="flex items-center space-x-3">
                  <div className="h-12 w-12 bg-yellow-100 rounded-xl flex items-center justify-center">
                    <span className="text-2xl">🍞</span>
                </div>
                <div>
                    <p className="text-sm text-yellow-700 font-semibold">Carbs</p>
                    <p className="text-2xl font-bold text-yellow-900">
                      {Math.round(nutritionStats.totalCarbohydrates)}g
                    </p>
                    <p className="text-xs text-yellow-600">
                      / {Math.round(nutritionStats.goals.targetCarbohydrates)}g
                    </p>
                </div>
              </div>
            </div>

              <div className="bg-gradient-to-br from-red-50 to-pink-50 rounded-xl shadow-lg p-6 border-l-4 border-red-500">
              <div className="flex items-center space-x-3">
                  <div className="h-12 w-12 bg-red-100 rounded-xl flex items-center justify-center">
                    <span className="text-2xl">🥑</span>
                </div>
                <div>
                    <p className="text-sm text-red-700 font-semibold">Fat</p>
                    <p className="text-2xl font-bold text-red-900">
                      {Math.round(nutritionStats.totalFat)}g
                    </p>
                    <p className="text-xs text-red-600">
                      / {Math.round(nutritionStats.goals.targetFat)}g
                    </p>
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* Add Meal Form */}
          <div className="mb-8">
            <h2 className="text-2xl font-bold text-gray-900 mb-6">Add New Meal</h2>
            
            <div className="bg-white rounded-xl shadow-lg p-6 border border-gray-200">
              <form onSubmit={handleAddMeal} className="space-y-4">
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-2">Meal Type</label>
                      <select
                        value={selectedMealType}
                        onChange={(e) => setSelectedMealType(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                      >
                        <option value="BREAKFAST">Breakfast</option>
                        <option value="LUNCH">Lunch</option>
                        <option value="DINNER">Dinner</option>
                        <option value="SNACK">Snack</option>
                      </select>
                    </div>
                  </div>

                  {/* Food Items Table */}
                  <div className="space-y-4">
                    <div>
                      <h3 className="text-lg font-semibold text-gray-900">Food Items</h3>
                    </div>
                    
                    <div className="overflow-x-auto">
                      <table className="min-w-full bg-white border border-gray-200 rounded-lg">
                        <thead className="bg-gray-50">
                          <tr>
                            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Food Name</th>
                            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Quantity</th>
                            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Unit</th>
                          </tr>
                        </thead>
                        <tbody className="bg-white divide-y divide-gray-200">
                          {foodItems.map((item, index) => (
                            <tr key={index} className="hover:bg-gray-50">
                              <td className="px-4 py-3 whitespace-nowrap">
                                <input
                                  type="text"
                                  value={item.description}
                                  onChange={(e) => updateFoodItem(index, 'description', e.target.value)}
                                  placeholder="e.g., samba rice, fish, chicken"
                                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                                  required
                                />
                              </td>
                              <td className="px-4 py-3 whitespace-nowrap">
                                <input
                                  type="number"
                                  value={item.quantity || ''}
                                  onChange={(e) => updateFoodItem(index, 'quantity', e.target.value ? parseFloat(e.target.value) : undefined)}
                                  placeholder="100"
                                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                                  required
                                />
                              </td>
                              <td className="px-4 py-3 whitespace-nowrap">
                                <div className="flex items-center space-x-2">
                                  <select
                                    value={item.unit}
                                    onChange={(e) => updateFoodItem(index, 'unit', e.target.value)}
                                    className="flex-1 px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                                  >
                                    <option value="g">g</option>
                                    <option value="kg">kg</option>
                                    <option value="ml">ml</option>
                                    <option value="l">l</option>
                                    <option value="cups">cups</option>
                                    <option value="pieces">pieces</option>
                                  </select>
                                  {foodItems.length > 1 && (
                                    <button
                                      type="button"
                                      onClick={() => removeFoodItem(index)}
                                      className="w-6 h-6 bg-red-500 text-white rounded-full hover:bg-red-600 transition-colors flex items-center justify-center"
                                    >
                                      ×
                                    </button>
                                  )}
                                </div>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>

                  <div className="flex justify-between items-center">
                    <button
                      type="submit"
                      disabled={isLoading}
                      className="px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50"
                    >
                      {isLoading ? 'Adding...' : 'Add Meal'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setFoodItems([...foodItems, { description: '', quantity: undefined, unit: 'g' }])}
                      className="w-8 h-8 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors flex items-center justify-center"
                    >
                      +
                    </button>
                  </div>
                </form>
            </div>
          </div>

          {/* Meals List */}
          <div className="space-y-4">
            <h2 className="text-2xl font-bold text-gray-900">Today's Meals</h2>
            
            {isLoading ? (
              <div className="text-center py-8">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 mx-auto"></div>
                <p className="mt-2 text-gray-600">Loading meals...</p>
              </div>
            ) : meals.length === 0 ? (
              <div className="text-center py-8">
                <p className="text-gray-600">No meals recorded for this date.</p>
              </div>
            ) : (
              meals.map((meal) => {
                const isExpanded = expandedMeals.has(meal.id)
                return (
                  <div key={meal.id} className={`bg-gradient-to-br ${getMealTypeColor(meal.mealType)} rounded-xl shadow-lg border-l-4 overflow-hidden`}>
                    {/* Meal Header - Always Visible */}
                    <div className="p-4">
                      <div className="flex items-center justify-between">
                        <div className="flex items-center space-x-4">
                          <div className="text-2xl">{getMealTypeIcon(meal.mealType)}</div>
                          <div>
                            <h3 className="text-lg font-semibold text-gray-900">{meal.mealType}</h3>
                            <p className="text-sm text-gray-600">{new Date(meal.date).toLocaleDateString()}</p>
                          </div>
                        </div>
                        <div className="flex items-center space-x-3">
                          <div className="text-right">
                            <div className="text-lg font-bold text-gray-900">{Math.round(meal.calories)} cal</div>
                            <div className="text-sm text-gray-600">
                              P: {Math.round(meal.protein)}g | C: {Math.round(meal.carbohydrates)}g | F: {Math.round(meal.fat)}g
                            </div>
                          </div>
                          <button
                            onClick={() => toggleMealExpansion(meal.id)}
                            className="p-2 bg-white bg-opacity-70 rounded-lg hover:bg-opacity-90 transition-all group"
                            title={isExpanded ? "Hide Details" : "Show Details"}
                          >
                            <svg 
                              className={`h-5 w-5 transition-all duration-200 ${isExpanded ? 'text-blue-600' : 'text-gray-600 group-hover:text-blue-500'}`} 
                              fill="none" 
                              viewBox="0 0 24 24" 
                              stroke="currentColor"
                            >
                              {isExpanded ? (
                                // Eye with slash (hide) - simplified
                                <>
                                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 3l18 18" />
                                </>
                              ) : (
                                // Eye (show) - simplified
                                <>
                                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                                </>
                              )}
                            </svg>
                          </button>
                          <button
                            onClick={() => handleDeleteMeal(meal.id)}
                            className="text-red-500 hover:text-red-700 transition-colors p-1"
                          >
                            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                            </svg>
                          </button>
                        </div>
                      </div>
                      
                      {/* Food Items Summary - Always Visible */}
                      <div className="mt-3">
                        <div className="flex flex-wrap gap-2">
                          {meal.foodItems && meal.foodItems.length > 0 ? (
                            meal.foodItems.map((foodItem, index) => (
                              <span key={index} className="px-2 py-1 bg-white bg-opacity-60 rounded-md text-sm">
                                {foodItem.quantity}{foodItem.unit} {foodItem.foodName}
                              </span>
                            ))
                          ) : (
                            <span className="px-2 py-1 bg-white bg-opacity-60 rounded-md text-sm">
                              {meal.quantity}{meal.unit} {meal.foodName}
                            </span>
                          )}
                        </div>
                      </div>
                    </div>

                    {/* Expandable Details */}
                    {isExpanded && (
                      <div className="border-t border-white border-opacity-30 bg-white bg-opacity-20 p-4">
                        <div className="space-y-4">
                          {/* Basic Nutrition */}
                          <div>
                            <h4 className="text-sm font-semibold text-gray-800 mb-2">Nutrition Summary</h4>
                            <div className="grid grid-cols-2 md:grid-cols-4 gap-3 text-sm">
                              <div className="bg-white bg-opacity-50 rounded-lg p-2">
                                <div className="font-medium">Calories</div>
                                <div className="text-lg font-bold">{Math.round(meal.calories)}</div>
                              </div>
                              <div className="bg-white bg-opacity-50 rounded-lg p-2">
                                <div className="font-medium">Protein</div>
                                <div className="text-lg font-bold">{Math.round(meal.protein)}g</div>
                              </div>
                              <div className="bg-white bg-opacity-50 rounded-lg p-2">
                                <div className="font-medium">Carbs</div>
                                <div className="text-lg font-bold">{Math.round(meal.carbohydrates)}g</div>
                              </div>
                              <div className="bg-white bg-opacity-50 rounded-lg p-2">
                                <div className="font-medium">Fat</div>
                                <div className="text-lg font-bold">{Math.round(meal.fat)}g</div>
                              </div>
                            </div>
                          </div>

                          {/* Fiber and Water */}
                          <div>
                            <h4 className="text-sm font-semibold text-gray-800 mb-2">Additional Nutrients</h4>
                            <div className="grid grid-cols-2 md:grid-cols-4 gap-2 text-sm">
                              <div>Fiber: {Math.round(meal.fiber || 0)}g</div>
                              <div>Sugar: {Math.round(meal.sugar || 0)}g</div>
                              <div>Water: {Math.round(meal.water || 0)}ml</div>
                              <div>Sodium: {Math.round(meal.sodium || 0)}mg</div>
                            </div>
                          </div>

                          {/* Vitamins */}
                          <div>
                            <h4 className="text-sm font-semibold text-gray-800 mb-2">Vitamins</h4>
                            <div className="grid grid-cols-2 md:grid-cols-4 gap-2 text-xs">
                              {meal.vitaminA && <div><span className="font-medium">Vitamin A:</span> {Math.round(meal.vitaminA)}mcg</div>}
                              {meal.vitaminC && <div><span className="font-medium">Vitamin C:</span> {Math.round(meal.vitaminC)}mg</div>}
                              {meal.vitaminD && <div><span className="font-medium">Vitamin D:</span> {Math.round(meal.vitaminD)}mcg</div>}
                              {meal.vitaminE && <div><span className="font-medium">Vitamin E:</span> {Math.round(meal.vitaminE)}mg</div>}
                              {meal.vitaminK && <div><span className="font-medium">Vitamin K:</span> {Math.round(meal.vitaminK)}mcg</div>}
                              {meal.thiamin && <div><span className="font-medium">Thiamin (B1):</span> {Math.round(meal.thiamin)}mg</div>}
                              {meal.riboflavin && <div><span className="font-medium">Riboflavin (B2):</span> {Math.round(meal.riboflavin)}mg</div>}
                              {meal.niacin && <div><span className="font-medium">Niacin (B3):</span> {Math.round(meal.niacin)}mg</div>}
                              {meal.vitaminB6 && <div><span className="font-medium">Vitamin B6:</span> {Math.round(meal.vitaminB6)}mg</div>}
                              {meal.folate && <div><span className="font-medium">Folate (B9):</span> {Math.round(meal.folate)}mcg</div>}
                              {meal.vitaminB12 && <div><span className="font-medium">Vitamin B12:</span> {Math.round(meal.vitaminB12)}mcg</div>}
                              {meal.biotin && <div><span className="font-medium">Biotin (B7):</span> {Math.round(meal.biotin)}mcg</div>}
                              {meal.pantothenicAcid && <div><span className="font-medium">Pantothenic Acid (B5):</span> {Math.round(meal.pantothenicAcid)}mg</div>}
                              {meal.choline && <div><span className="font-medium">Choline:</span> {Math.round(meal.choline)}mg</div>}
                            </div>
                          </div>

                          {/* Minerals */}
                          <div>
                            <h4 className="text-sm font-semibold text-gray-800 mb-2">Minerals</h4>
                            <div className="grid grid-cols-2 md:grid-cols-4 gap-2 text-xs">
                              {meal.calcium && <div><span className="font-medium">Calcium:</span> {Math.round(meal.calcium)}mg</div>}
                              {meal.iron && <div><span className="font-medium">Iron:</span> {Math.round(meal.iron)}mg</div>}
                              {meal.magnesium && <div><span className="font-medium">Magnesium:</span> {Math.round(meal.magnesium)}mg</div>}
                              {meal.phosphorus && <div><span className="font-medium">Phosphorus:</span> {Math.round(meal.phosphorus)}mg</div>}
                              {meal.potassium && <div><span className="font-medium">Potassium:</span> {Math.round(meal.potassium)}mg</div>}
                              {meal.zinc && <div><span className="font-medium">Zinc:</span> {Math.round(meal.zinc)}mg</div>}
                              {meal.copper && <div><span className="font-medium">Copper:</span> {Math.round(meal.copper)}mg</div>}
                              {meal.manganese && <div><span className="font-medium">Manganese:</span> {Math.round(meal.manganese)}mg</div>}
                              {meal.selenium && <div><span className="font-medium">Selenium:</span> {Math.round(meal.selenium)}mcg</div>}
                              {meal.chromium && <div><span className="font-medium">Chromium:</span> {Math.round(meal.chromium)}mcg</div>}
                              {meal.molybdenum && <div><span className="font-medium">Molybdenum:</span> {Math.round(meal.molybdenum)}mcg</div>}
                              {meal.iodine && <div><span className="font-medium">Iodine:</span> {Math.round(meal.iodine)}mcg</div>}
                              {meal.fluoride && <div><span className="font-medium">Fluoride:</span> {Math.round(meal.fluoride)}mg</div>}
                            </div>
                          </div>

                          {/* Individual Food Items (if multiple foods) */}
                          {meal.foodItems && meal.foodItems.length > 0 && (
                            <div>
                              <h4 className="text-sm font-semibold text-gray-800 mb-2">Individual Foods</h4>
                              <div className="space-y-3">
                                {meal.foodItems.map((foodItem, index) => (
                                  <div key={index} className="bg-white bg-opacity-50 rounded-lg p-3 border border-gray-200">
                                    <div className="flex justify-between items-start mb-2">
                                      <div>
                                        <p className="font-medium text-sm">{foodItem.foodName}</p>
                                        <p className="text-xs text-gray-600">{foodItem.description}</p>
                                      </div>
                                      <div className="text-xs text-gray-600 text-right">
                                        <div>{Math.round(foodItem.calories)} cal</div>
                                        <div>{Math.round(foodItem.protein)}g prot</div>
                                      </div>
                                    </div>
                                    
                                    {/* Individual Food Nutrition */}
                                    <div className="grid grid-cols-2 md:grid-cols-4 gap-1 text-xs text-gray-700">
                                      <div>Carbs: {Math.round(foodItem.carbohydrates || 0)}g</div>
                                      <div>Fat: {Math.round(foodItem.fat || 0)}g</div>
                                      <div>Fiber: {Math.round(foodItem.fiber || 0)}g</div>
                                      <div>Sodium: {Math.round(foodItem.sodium || 0)}mg</div>
                                      {(foodItem as any).vitaminA && <div>Vit A: {Math.round((foodItem as any).vitaminA)}mcg</div>}
                                      {(foodItem as any).vitaminC && <div>Vit C: {Math.round((foodItem as any).vitaminC)}mg</div>}
                                      {(foodItem as any).calcium && <div>Calcium: {Math.round((foodItem as any).calcium)}mg</div>}
                                      {(foodItem as any).iron && <div>Iron: {Math.round((foodItem as any).iron)}mg</div>}
                                      {(foodItem as any).potassium && <div>Potassium: {Math.round((foodItem as any).potassium)}mg</div>}
                                      {(foodItem as any).magnesium && <div>Magnesium: {Math.round((foodItem as any).magnesium)}mg</div>}
                                      {(foodItem as any).zinc && <div>Zinc: {Math.round((foodItem as any).zinc)}mg</div>}
                                      {(foodItem as any).vitaminD && <div>Vit D: {Math.round((foodItem as any).vitaminD)}mcg</div>}
                                      {(foodItem as any).vitaminE && <div>Vit E: {Math.round((foodItem as any).vitaminE)}mg</div>}
                                      {(foodItem as any).vitaminK && <div>Vit K: {Math.round((foodItem as any).vitaminK)}mcg</div>}
                                      {(foodItem as any).thiamin && <div>Thiamin: {Math.round((foodItem as any).thiamin)}mg</div>}
                                      {(foodItem as any).riboflavin && <div>Riboflavin: {Math.round((foodItem as any).riboflavin)}mg</div>}
                                      {(foodItem as any).niacin && <div>Niacin: {Math.round((foodItem as any).niacin)}mg</div>}
                                      {(foodItem as any).vitaminB6 && <div>Vit B6: {Math.round((foodItem as any).vitaminB6)}mg</div>}
                                      {(foodItem as any).folate && <div>Folate: {Math.round((foodItem as any).folate)}mcg</div>}
                                      {(foodItem as any).vitaminB12 && <div>Vit B12: {Math.round((foodItem as any).vitaminB12)}mcg</div>}
                                      {(foodItem as any).phosphorus && <div>Phosphorus: {Math.round((foodItem as any).phosphorus)}mg</div>}
                                      {(foodItem as any).copper && <div>Copper: {Math.round((foodItem as any).copper)}mg</div>}
                                      {(foodItem as any).manganese && <div>Manganese: {Math.round((foodItem as any).manganese)}mg</div>}
                                      {(foodItem as any).selenium && <div>Selenium: {Math.round((foodItem as any).selenium)}mcg</div>}
                                      {(foodItem as any).chromium && <div>Chromium: {Math.round((foodItem as any).chromium)}mcg</div>}
                                      {(foodItem as any).molybdenum && <div>Molybdenum: {Math.round((foodItem as any).molybdenum)}mcg</div>}
                                      {(foodItem as any).iodine && <div>Iodine: {Math.round((foodItem as any).iodine)}mcg</div>}
                                      {(foodItem as any).fluoride && <div>Fluoride: {Math.round((foodItem as any).fluoride)}mg</div>}
                                      {(foodItem as any).biotin && <div>Biotin: {Math.round((foodItem as any).biotin)}mcg</div>}
                                      {(foodItem as any).pantothenicAcid && <div>Pantothenic Acid: {Math.round((foodItem as any).pantothenicAcid)}mg</div>}
                                      {(foodItem as any).choline && <div>Choline: {Math.round((foodItem as any).choline)}mg</div>}
                                      {foodItem.water && <div>Water: {Math.round(foodItem.water)}ml</div>}
                                      {foodItem.sugar && <div>Sugar: {Math.round(foodItem.sugar)}g</div>}
                                    </div>
                                  </div>
                                ))}
                              </div>
                            </div>
                          )}
                        </div>
                      </div>
                    )}
                  </div>
                )
              })
            )}
          </div>
        </div>
      </main>
    </div>
  )
}

