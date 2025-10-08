import { useAuthStore } from '@/store/authStore';
import authService from './authService';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

export interface MealRequest {
  mealType: string;
  foodDescription?: string; // For single food (backward compatibility)
  quantity?: number;
  unit?: string;
  foodItems?: FoodItemRequest[]; // For multiple foods
  date?: string;
}

export interface FoodItemRequest {
  description: string;
  quantity?: number;
  unit?: string;
}

export interface Meal {
  id: string;
  userId: string;
  mealType: string;
  foodDescription: string;
  quantity?: number;
  unit?: string;
  foodName: string;
  
  // Basic Macronutrients
  calories: number;
  protein: number;
  carbohydrates: number;
  fat: number;
  fiber: number;
  sugar: number;
  sodium: number;
  water: number;
  
  // Micronutrients
  vitaminA?: number;
  vitaminC?: number;
  vitaminD?: number;
  vitaminE?: number;
  vitaminK?: number;
  thiamin?: number;
  riboflavin?: number;
  niacin?: number;
  vitaminB6?: number;
  folate?: number;
  vitaminB12?: number;
  biotin?: number;
  pantothenicAcid?: number;
  choline?: number;
  
  // Minerals
  calcium?: number;
  iron?: number;
  magnesium?: number;
  phosphorus?: number;
  potassium?: number;
  zinc?: number;
  copper?: number;
  manganese?: number;
  selenium?: number;
  chromium?: number;
  molybdenum?: number;
  iodine?: number;
  fluoride?: number;
  
  additionalNutrients?: Record<string, number>;
  foodItems?: FoodItem[];
  date: string;
  createdAt: string;
  updatedAt: string;
}

export interface FoodItem {
  foodName: string;
  description: string;
  quantity?: number;
  unit?: string;
  
  // Basic Macronutrients
  calories: number;
  protein: number;
  carbohydrates: number;
  fat: number;
  fiber: number;
  sugar: number;
  sodium: number;
  water: number;
  
  // Vitamins
  vitaminA?: number;
  vitaminC?: number;
  vitaminD?: number;
  vitaminE?: number;
  vitaminK?: number;
  thiamin?: number;
  riboflavin?: number;
  niacin?: number;
  vitaminB6?: number;
  folate?: number;
  vitaminB12?: number;
  biotin?: number;
  pantothenicAcid?: number;
  choline?: number;
  
  // Minerals
  calcium?: number;
  iron?: number;
  magnesium?: number;
  phosphorus?: number;
  potassium?: number;
  zinc?: number;
  copper?: number;
  manganese?: number;
  selenium?: number;
  chromium?: number;
  molybdenum?: number;
  iodine?: number;
  fluoride?: number;
}

export interface DailyNutritionStats {
  date: string;
  
  // Basic Macronutrients
  totalCalories: number;
  totalProtein: number;
  totalCarbohydrates: number;
  totalFat: number;
  totalFiber: number;
  totalSugar: number;
  totalSodium: number;
  totalWater: number;
  
  // Micronutrients
  totalVitaminA?: number;
  totalVitaminC?: number;
  totalVitaminD?: number;
  totalVitaminE?: number;
  totalVitaminK?: number;
  totalThiamin?: number;
  totalRiboflavin?: number;
  totalNiacin?: number;
  totalVitaminB6?: number;
  totalFolate?: number;
  totalVitaminB12?: number;
  totalBiotin?: number;
  totalPantothenicAcid?: number;
  totalCholine?: number;
  
  // Minerals
  totalCalcium?: number;
  totalIron?: number;
  totalMagnesium?: number;
  totalPhosphorus?: number;
  totalPotassium?: number;
  totalZinc?: number;
  totalCopper?: number;
  totalManganese?: number;
  totalSelenium?: number;
  totalChromium?: number;
  totalMolybdenum?: number;
  totalIodine?: number;
  totalFluoride?: number;
  
  caloriesByMealType: Record<string, number>;
  topFoods: Array<{
    foodName: string;
    totalCalories: number;
    mealCount: number;
  }>;
  goals: {
    targetCalories: number;
    targetProtein: number;
    targetCarbohydrates: number;
    targetFat: number;
    targetFiber: number;
    targetWater: number;
    // ... all other target nutrients
  };
  progressPercentages: Record<string, number>;
}

class MealService {
  private async getAuthHeaders() {
    // Try to get token from authStore first
    let token = useAuthStore.getState().token;
    
    // If not found in authStore, try localStorage directly
    if (!token) {
      token = authService.getToken();
    }
    
    if (!token) {
      throw new Error('No authentication token found. Please login again.');
    }
    
    return {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    };
  }

  // Debug method to check authentication status
  checkAuthStatus() {
    const authState = useAuthStore.getState();
    const localStorageToken = authService.getToken();
    
    console.log('Auth Debug Info:', {
      authStoreToken: authState.token ? 'present' : 'missing',
      authStoreUser: authState.user ? 'present' : 'missing',
      authStoreAuthenticated: authState.isAuthenticated,
      localStorageToken: localStorageToken ? 'present' : 'missing',
      localStorageUser: typeof window !== 'undefined' ? localStorage.getItem('user') ? 'present' : 'missing' : 'N/A'
    });
    
    return {
      hasToken: !!(authState.token || localStorageToken),
      isAuthenticated: authState.isAuthenticated,
      token: authState.token || localStorageToken
    };
  }

  async addMeal(mealRequest: MealRequest): Promise<Meal> {
    const response = await fetch(`${API_BASE_URL}/meals/add`, {
      method: 'POST',
      headers: await this.getAuthHeaders(),
      body: JSON.stringify(mealRequest),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to add meal');
    }

    return response.json();
  }

  async getDailyMeals(date?: string): Promise<Meal[]> {
    const url = new URL(`${API_BASE_URL}/meals/daily`);
    if (date) {
      url.searchParams.append('date', date);
    }

    const response = await fetch(url.toString(), {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch daily meals');
    }

    return response.json();
  }

  async getDailyNutritionStats(date?: string): Promise<DailyNutritionStats> {
    const url = new URL(`${API_BASE_URL}/meals/daily/stats`);
    if (date) {
      url.searchParams.append('date', date);
    }

    const response = await fetch(url.toString(), {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch nutrition stats');
    }

    return response.json();
  }

  async getMealsByType(mealType: string, date?: string): Promise<Meal[]> {
    const url = new URL(`${API_BASE_URL}/meals/meal-type`);
    url.searchParams.append('mealType', mealType);
    if (date) {
      url.searchParams.append('date', date);
    }

    const response = await fetch(url.toString(), {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch meals by type');
    }

    return response.json();
  }

  async getMealsByDateRange(startDate: string, endDate: string): Promise<Meal[]> {
    const url = new URL(`${API_BASE_URL}/meals/range`);
    url.searchParams.append('startDate', startDate);
    url.searchParams.append('endDate', endDate);

    const response = await fetch(url.toString(), {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch meals by date range');
    }

    return response.json();
  }

  async getAllMeals(): Promise<Meal[]> {
    const response = await fetch(`${API_BASE_URL}/meals/all`, {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch all meals');
    }

    return response.json();
  }

  async updateMeal(id: string, mealRequest: MealRequest): Promise<Meal> {
    const response = await fetch(`${API_BASE_URL}/meals/${id}`, {
      method: 'PUT',
      headers: await this.getAuthHeaders(),
      body: JSON.stringify(mealRequest),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to update meal');
    }

    return response.json();
  }

  async deleteMeal(id: string): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/meals/${id}`, {
      method: 'DELETE',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to delete meal');
    }
  }
}

export const mealService = new MealService();
