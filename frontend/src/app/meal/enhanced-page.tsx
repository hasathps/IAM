'use client'

import { useEffect, useState } from 'react'
import { useRouter } from 'next/navigation'
import { useAuthStore } from '@/store/authStore'
import Navbar from '@/components/Navbar'
import { mealService, Meal, DailyNutritionStats, MealRequest, FoodItemRequest } from '@/services/mealService'

export default function EnhancedMealPage() {
  const router = useRouter()
  const { isAuthenticated } = useAuthStore()
  
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0])
  const [selectedMealType, setSelectedMealType] = useState('BREAKFAST')
  const [isLoading, setIsLoading] = useState(false)
  const [meals, setMeals] = useState<Meal[]>([])
  const [nutritionStats, setNutritionStats] = useState<DailyNutritionStats | null>(null)
  const [showAddForm, setShowAddForm] = useState(false)
  const [showDetailedNutrition, setShowDetailedNutrition] = useState(false)
  
  // Multiple foods support
  const [foodItems, setFoodItems] = useState<FoodItemRequest[]>([
    { description: '', quantity: undefined, unit: 'g' }
  ])
  const [singleFoodMode, setSingleFoodMode] = useState(true)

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
      setShowAddForm(false)
      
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

  const getMealTypeColor = (mealType: string) => {
    switch (mealType) {
      case 'BREAKFAST': return 'from-amber-50 to-orange-50 border-amber-500 text-amber-700'
      case 'LUNCH': return 'from-green-50 to-emerald-50 border-green-500 text-green-700'
      case 'DINNER': return 'from-orange-50 to-red-50 border-orange-500 text-orange-700'
      case 'SNACK': return 'from-purple-50 to-pink-50 border-purple-500 text-purple-700'
      case 'OTHER': return 'from-gray-50 to-gray-100 border-gray-500 text-gray-700'
      default: return 'from-gray-50 to-gray-100 border-gray-500 text-gray-700'
    }
  }

  const getMealTypeIcon = (mealType: string) => {
    switch (mealType) {
      case 'BREAKFAST': return '🌅'
      case 'LUNCH': return '☀️'
      case 'DINNER': return '🌙'
      case 'SNACK': return '🍿'
      case 'OTHER': return '🍽️'
      default: return '🍽️'
    }
  }

  const formatNutrient = (value: number | undefined, unit: string) => {
    if (value === undefined || value === null) return '0'
    return `${Math.round(value * 100) / 100}${unit}`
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
              Comprehensive AI Meal Tracker
            </h1>
            <p className="mt-2 text-gray-600 text-lg">Track complete nutrition with AI-powered food recognition</p>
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
            <div className="mb-8">
              <div className="flex justify-between items-center mb-4">
                <h2 className="text-2xl font-bold text-gray-900">Daily Nutrition Overview</h2>
                <button
                  onClick={() => setShowDetailedNutrition(!showDetailedNutrition)}
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
                >
                  {showDetailedNutrition ? 'Hide Details' : 'Show Detailed Nutrition'}
                </button>
              </div>
              
              {/* Basic Macronutrients */}
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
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
                        {formatNutrient(nutritionStats.totalProtein, 'g')}
                      </p>
                      <p className="text-xs text-green-600">
                        / {formatNutrient(nutritionStats.goals.targetProtein, 'g')}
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
                        {formatNutrient(nutritionStats.totalCarbohydrates, 'g')}
                      </p>
                      <p className="text-xs text-yellow-600">
                        / {formatNutrient(nutritionStats.goals.targetCarbohydrates, 'g')}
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
                        {formatNutrient(nutritionStats.totalFat, 'g')}
                      </p>
                      <p className="text-xs text-red-600">
                        / {formatNutrient(nutritionStats.goals.targetFat, 'g')}
                      </p>
                    </div>
                  </div>
                </div>
              </div>

              {/* Additional Macronutrients */}
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
                <div className="bg-gradient-to-br from-purple-50 to-violet-50 rounded-xl shadow-lg p-4 border-l-4 border-purple-500">
                  <p className="text-sm text-purple-700 font-semibold">Fiber</p>
                  <p className="text-xl font-bold text-purple-900">
                    {formatNutrient(nutritionStats.totalFiber, 'g')}
                  </p>
                </div>
                <div className="bg-gradient-to-br from-teal-50 to-cyan-50 rounded-xl shadow-lg p-4 border-l-4 border-teal-500">
                  <p className="text-sm text-teal-700 font-semibold">Water</p>
                  <p className="text-xl font-bold text-teal-900">
                    {formatNutrient(nutritionStats.totalWater, 'ml')}
                  </p>
                </div>
                <div className="bg-gradient-to-br from-orange-50 to-amber-50 rounded-xl shadow-lg p-4 border-l-4 border-orange-500">
                  <p className="text-sm text-orange-700 font-semibold">Sugar</p>
                  <p className="text-xl font-bold text-orange-900">
                    {formatNutrient(nutritionStats.totalSugar, 'g')}
                  </p>
                </div>
                <div className="bg-gradient-to-br from-gray-50 to-slate-50 rounded-xl shadow-lg p-4 border-l-4 border-gray-500">
                  <p className="text-sm text-gray-700 font-semibold">Sodium</p>
                  <p className="text-xl font-bold text-gray-900">
                    {formatNutrient(nutritionStats.totalSodium, 'mg')}
                  </p>
                </div>
              </div>

              {/* Detailed Micronutrients */}
              {showDetailedNutrition && (
                <div className="bg-white rounded-xl shadow-lg p-6 border border-gray-200">
                  <h3 className="text-lg font-semibold text-gray-900 mb-4">Detailed Micronutrients</h3>
                  
                  {/* Vitamins */}
                  <div className="mb-6">
                    <h4 className="text-md font-medium text-gray-800 mb-3">Vitamins</h4>
                    <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-3">
                      <div className="text-sm">
                        <span className="font-medium">Vitamin A:</span> {formatNutrient(nutritionStats.totalVitaminA, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Vitamin C:</span> {formatNutrient(nutritionStats.totalVitaminC, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Vitamin D:</span> {formatNutrient(nutritionStats.totalVitaminD, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Vitamin E:</span> {formatNutrient(nutritionStats.totalVitaminE, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Vitamin K:</span> {formatNutrient(nutritionStats.totalVitaminK, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Thiamin (B1):</span> {formatNutrient(nutritionStats.totalThiamin, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Riboflavin (B2):</span> {formatNutrient(nutritionStats.totalRiboflavin, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Niacin (B3):</span> {formatNutrient(nutritionStats.totalNiacin, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Vitamin B6:</span> {formatNutrient(nutritionStats.totalVitaminB6, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Folate:</span> {formatNutrient(nutritionStats.totalFolate, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Vitamin B12:</span> {formatNutrient(nutritionStats.totalVitaminB12, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Choline:</span> {formatNutrient(nutritionStats.totalCholine, 'mg')}
                      </div>
                    </div>
                  </div>

                  {/* Minerals */}
                  <div>
                    <h4 className="text-md font-medium text-gray-800 mb-3">Minerals</h4>
                    <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-3">
                      <div className="text-sm">
                        <span className="font-medium">Calcium:</span> {formatNutrient(nutritionStats.totalCalcium, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Iron:</span> {formatNutrient(nutritionStats.totalIron, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Magnesium:</span> {formatNutrient(nutritionStats.totalMagnesium, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Phosphorus:</span> {formatNutrient(nutritionStats.totalPhosphorus, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Potassium:</span> {formatNutrient(nutritionStats.totalPotassium, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Zinc:</span> {formatNutrient(nutritionStats.totalZinc, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Copper:</span> {formatNutrient(nutritionStats.totalCopper, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Manganese:</span> {formatNutrient(nutritionStats.totalManganese, 'mg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Selenium:</span> {formatNutrient(nutritionStats.totalSelenium, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Chromium:</span> {formatNutrient(nutritionStats.totalChromium, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Iodine:</span> {formatNutrient(nutritionStats.totalIodine, 'mcg')}
                      </div>
                      <div className="text-sm">
                        <span className="font-medium">Fluoride:</span> {formatNutrient(nutritionStats.totalFluoride, 'mg')}
                      </div>
                    </div>
                  </div>
                </div>
              )}
            </div>
          )}

          {/* Add Meal Form */}
          <div className="mb-8">
            <button
              onClick={() => setShowAddForm(!showAddForm)}
              className="mb-4 px-6 py-3 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors flex items-center space-x-2"
            >
              <span>+</span>
              <span>Add Meal</span>
            </button>

            {showAddForm && (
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
                        <option value="OTHER">Other</option>
                      </select>
                    </div>

                    <div className="flex items-center space-x-4">
                      <label className="flex items-center">
                        <input
                          type="radio"
                          checked={singleFoodMode}
                          onChange={() => setSingleFoodMode(true)}
                          className="mr-2"
                        />
                        Single Food
                      </label>
                      <label className="flex items-center">
                        <input
                          type="radio"
                          checked={!singleFoodMode}
                          onChange={() => setSingleFoodMode(false)}
                          className="mr-2"
                        />
                        Multiple Foods
                      </label>
                    </div>
                  </div>

                  {/* Food Items */}
                  <div className="space-y-4">
                    <h3 className="text-lg font-semibold text-gray-900">
                      {singleFoodMode ? 'Food Item' : 'Food Items'}
                    </h3>
                    
                    {foodItems.map((item, index) => (
                      <div key={index} className="grid grid-cols-1 md:grid-cols-4 gap-4 p-4 bg-gray-50 rounded-lg">
                        <div className="md:col-span-2">
                          <label className="block text-sm font-medium text-gray-700 mb-1">Food Description</label>
                          <input
                            type="text"
                            value={item.description}
                            onChange={(e) => updateFoodItem(index, 'description', e.target.value)}
                            placeholder="e.g., rice, chicken breast, apple"
                            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                            required
                          />
                        </div>
                        
                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1">Quantity</label>
                          <input
                            type="number"
                            value={item.quantity || ''}
                            onChange={(e) => updateFoodItem(index, 'quantity', e.target.value ? parseFloat(e.target.value) : undefined)}
                            placeholder="100"
                            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                            required
                          />
                        </div>
                        
                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1">Unit</label>
                          <select
                            value={item.unit}
                            onChange={(e) => updateFoodItem(index, 'unit', e.target.value)}
                            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                          >
                            <option value="g">grams (g)</option>
                            <option value="kg">kilograms (kg)</option>
                            <option value="ml">milliliters (ml)</option>
                            <option value="l">liters (l)</option>
                            <option value="cups">cups</option>
                            <option value="pieces">pieces</option>
                          </select>
                        </div>
                        
                        {!singleFoodMode && foodItems.length > 1 && (
                          <div className="md:col-span-4 flex justify-end">
                            <button
                              type="button"
                              onClick={() => removeFoodItem(index)}
                              className="px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors"
                            >
                              Remove This Food
                            </button>
                          </div>
                        )}
                      </div>
                    ))}
                    
                    {!singleFoodMode && (
                      <button
                        type="button"
                        onClick={addFoodItem}
                        className="px-4 py-2 bg-green-500 text-white rounded-lg hover:bg-green-600 transition-colors"
                      >
                        + Add Another Food
                      </button>
                    )}
                  </div>

                  <div className="flex space-x-4">
                    <button
                      type="submit"
                      disabled={isLoading}
                      className="px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50"
                    >
                      {isLoading ? 'Adding...' : 'Add Meal'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setShowAddForm(false)}
                      className="px-6 py-2 bg-gray-300 text-gray-700 rounded-lg hover:bg-gray-400 transition-colors"
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              </div>
            )}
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
              meals.map((meal) => (
                <div key={meal.id} className={`bg-gradient-to-br ${getMealTypeColor(meal.mealType)} rounded-xl shadow-lg p-6 border-l-4`}>
                  <div className="flex items-start justify-between">
                    <div className="flex items-start space-x-4">
                      <div className="text-3xl">{getMealTypeIcon(meal.mealType)}</div>
                      <div className="flex-1">
                        <h3 className="text-lg font-semibold text-gray-900">{meal.foodName}</h3>
                        <p className="text-sm text-gray-600">{meal.foodDescription}</p>
                        
                        {/* Basic Nutrition */}
                        <div className="mt-3 grid grid-cols-2 md:grid-cols-4 gap-2 text-sm">
                          <div>
                            <span className="font-medium">Calories:</span> {Math.round(meal.calories)}
                          </div>
                          <div>
                            <span className="font-medium">Protein:</span> {formatNutrient(meal.protein, 'g')}
                          </div>
                          <div>
                            <span className="font-medium">Carbs:</span> {formatNutrient(meal.carbohydrates, 'g')}
                          </div>
                          <div>
                            <span className="font-medium">Fat:</span> {formatNutrient(meal.fat, 'g')}
                          </div>
                          <div>
                            <span className="font-medium">Fiber:</span> {formatNutrient(meal.fiber, 'g')}
                          </div>
                          <div>
                            <span className="font-medium">Water:</span> {formatNutrient(meal.water, 'ml')}
                          </div>
                          <div>
                            <span className="font-medium">Sugar:</span> {formatNutrient(meal.sugar, 'g')}
                          </div>
                          <div>
                            <span className="font-medium">Sodium:</span> {formatNutrient(meal.sodium, 'mg')}
                          </div>
                        </div>

                        {/* Individual Food Items (if multiple foods) */}
                        {meal.foodItems && meal.foodItems.length > 0 && (
                          <div className="mt-4">
                            <h4 className="text-sm font-semibold text-gray-800 mb-2">Individual Foods:</h4>
                            <div className="space-y-2">
                              {meal.foodItems.map((foodItem, index) => (
                                <div key={index} className="bg-white bg-opacity-50 rounded-lg p-3">
                                  <div className="flex justify-between items-start">
                                    <div>
                                      <p className="font-medium text-sm">{foodItem.foodName}</p>
                                      <p className="text-xs text-gray-600">{foodItem.description}</p>
                                    </div>
                                    <div className="text-xs text-gray-600">
                                      {formatNutrient(foodItem.calories, ' cal')} | {formatNutrient(foodItem.protein, 'g prot')}
                                    </div>
                                  </div>
                                </div>
                              ))}
                            </div>
                          </div>
                        )}
                      </div>
                    </div>
                    <button
                      onClick={() => handleDeleteMeal(meal.id)}
                      className="text-red-500 hover:text-red-700 transition-colors"
                    >
                      <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </main>
    </div>
  )
}
